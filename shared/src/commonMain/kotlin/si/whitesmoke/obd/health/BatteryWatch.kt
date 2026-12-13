package si.whitesmoke.obd.health

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.obd.LiveValue
import si.whitesmoke.obd.obd.ObdManager
import si.whitesmoke.obd.obd.pid.PidKeys

/** Poveže [BatteryMonitor] z živimi vrednostmi: napetost iz ATRV (ali PID 42), vrtljaji iz PID 0C. */
class BatteryWatch(private val obd: ObdManager) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var monitor = BatteryMonitor()
    private val _state = MutableStateFlow(BatteryMonitor.State())
    val state: StateFlow<BatteryMonitor.State> = _state.asStateFlow()

    /** senzorja, ki ju kartica »Akumulator in polnjenje« potrebuje */
    val keys = setOf(PidKeys.ADAPTER_VOLTAGE, PidKeys.RPM)

    init {
        scope.launch {
            var lastT = -1.0
            obd.values.collect { values ->
                if (obd.state.value !is ConnectionState.Connected) { monitor = BatteryMonitor(); _state.value = BatteryMonitor.State(); return@collect }
                val v = values[PidKeys.ADAPTER_VOLTAGE] ?: values[0x42]
                val rpm = values[PidKeys.RPM]
                val t = maxOf(v?.timeMs ?: -1.0, rpm?.timeMs ?: -1.0)
                if (t <= lastT) return@collect
                lastT = t
                // vrednost, starejša od 10 s, ne velja
                fun fresh(x: LiveValue?) = x?.takeIf { t - it.timeMs < 10_000 }?.value
                _state.value = monitor.feed(t, fresh(v), fresh(rpm))
            }
        }
    }
}
