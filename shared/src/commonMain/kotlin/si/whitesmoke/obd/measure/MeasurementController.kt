package si.whitesmoke.obd.measure

import si.whitesmoke.obd.platform.Lock
import si.whitesmoke.obd.platform.withLock

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import si.whitesmoke.obd.data.AppStore
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.obd.ObdManager
import si.whitesmoke.obd.obd.pid.PidKeys

/**
 * Poveže merilnike z živim tokom hitrosti (FS-MER-05, FS-ZAV-03). Med meritvijo se hitrost bere prednostno.
 */
class MeasurementController(private val obd: ObdManager, private val repo: AppStore) {
    private val lock = Lock()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var timer: AccelerationTimer? = null
    private var brakeMonitor: BrakingMonitor? = null
    private var brakeTest: BrakeTest? = null

    private val _brakeSpec = MutableStateFlow(BrakeSpec.PRESETS.first())
    val brakeSpec: StateFlow<BrakeSpec> = _brakeSpec.asStateFlow()

    private val _brakeTestState = MutableStateFlow<BrakeTestState>(BrakeTestState.Idle)
    val brakeTestState: StateFlow<BrakeTestState> = _brakeTestState.asStateFlow()

    private val _timerState = MutableStateFlow<TimerState>(TimerState.Idle)
    val timerState: StateFlow<TimerState> = _timerState.asStateFlow()

    /** zakaj zadnji poskus ni štel; meritev se je sama pripravila na novo (kot pri namenskih merilnikih) */
    private val _lastAbort = MutableStateFlow<AbortReason?>(null)
    val lastAbort: StateFlow<AbortReason?> = _lastAbort.asStateFlow()

    private val _spec = MutableStateFlow(RunSpec.ZERO_100)
    val spec: StateFlow<RunSpec> = _spec.asStateFlow()

    private val _brakeWatching = MutableStateFlow(false)
    val brakeWatching: StateFlow<Boolean> = _brakeWatching.asStateFlow()

    private val _lastBrake = MutableStateFlow<BrakeEvent?>(null)
    val lastBrake: StateFlow<BrakeEvent?> = _lastBrake.asStateFlow()

    init {
        scope.launch {
            obd.speedSamples.collect { s ->
                lock.withLock {
                    timer?.let { t ->
                        val st = t.feed(s.timeMs, s.kmh)
                        _timerState.value = st
                        if (st is TimerState.Finished) { repo.addAccel(st.result); _lastAbort.value = null; stopTimer(keepState = true) }
                        if (st is TimerState.Running) _lastAbort.value = null
                        // neuspel poskus: takoj pripravi novega, da vozniku ni treba segati po telefonu
                        if (st is TimerState.Aborted) {
                            _lastAbort.value = st.reason
                            timer = AccelerationTimer(_spec.value, demo = isDemo).also { n -> _timerState.value = n.feed(s.timeMs, s.kmh) }
                        }
                    }
                    brakeTest?.let { b ->
                        val st = b.feed(s.timeMs, s.kmh)
                        _brakeTestState.value = st
                        if (st is BrakeTestState.Finished) { repo.addBrake(st.event); _lastBrake.value = st.event; stopBrakeTest(keepState = true) }
                    }
                    // med ciljnim zaviranjem samodejno zaznavanje ne zapiše istega dogodka še enkrat
                    if (brakeTest == null) brakeMonitor?.feed(s.timeMs, s.kmh)?.let { e -> repo.addBrake(e); _lastBrake.value = e }
                }
            }
        }
    }

    private val isDemo get() = (obd.state.value as? ConnectionState.Connected)?.demo == true

    fun select(spec: RunSpec) { if (timer == null) _spec.value = spec }

    fun arm() { lock.withLock {
        timer = AccelerationTimer(_spec.value, demo = isDemo)
        _lastAbort.value = null
        _timerState.value = TimerState.NeedsSetup
        updateDemand()
    } }

    fun cancel() = lock.withLock { stopTimer(keepState = false) }

    private fun stopTimer(keepState: Boolean) {
        timer = null
        if (!keepState) _timerState.value = TimerState.Idle
        updateDemand()
    }

    fun setBrakeWatching(on: Boolean) { lock.withLock {
        brakeMonitor = if (on) BrakingMonitor(demo = isDemo) else null
        _brakeWatching.value = on
        updateDemand()
    } }

    fun selectBrake(spec: BrakeSpec) { if (brakeTest == null) _brakeSpec.value = spec }

    fun armBrake() { lock.withLock {
        brakeTest = BrakeTest(_brakeSpec.value, demo = isDemo)
        _brakeTestState.value = BrakeTestState.Approach(null, false)
        updateDemand()
    } }

    fun cancelBrake() = lock.withLock { stopBrakeTest(keepState = false) }

    private fun stopBrakeTest(keepState: Boolean) {
        brakeTest = null
        if (!keepState) _brakeTestState.value = BrakeTestState.Idle
        updateDemand()
    }

    private fun updateDemand() {
        val active = timer != null || brakeMonitor != null || brakeTest != null
        obd.setSpeedPriority(active)
        obd.setDemand("measure", if (active) setOf(PidKeys.SPEED) else emptySet())
    }

    /** Demo: sproži simulirano speljevanje s polnim plinom. */
    fun demoLaunch() { obd.demoVehicle?.startLaunch() }

    /** Demo: pospeši do [kmh] in močno zavri. */
    fun demoBrake(kmh: Double) { obd.demoVehicle?.startBrakeTest(kmh) }
}
