package si.whitesmoke.obd.health

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import si.whitesmoke.obd.data.SettingsRepository
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.obd.DtcKind
import si.whitesmoke.obd.obd.DtcResult
import si.whitesmoke.obd.obd.ObdManager
import si.whitesmoke.obd.obd.monitor.MonitorResult

/**
 * Spremljanje zdravja vozila (FS-HLT-01 … -06): vsaki 2 s požene [HealthAnalyzer] nad zadnjimi vrednostmi,
 * vodi povzetek vožnje ([DriveTracker]) in ga ob koncu shrani (ne v demo načinu). Ob povezavi vklopi redko branje
 * ključnih senzorjev v ozadju, če je to v nastavitvah dovoljeno.
 */
class HealthMonitor(private val obd: ObdManager, private val settings: SettingsRepository) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val tracker = DriveTracker()

    private val _insights = MutableStateFlow<List<Insight>>(emptyList())
    val insights: StateFlow<List<Insight>> = _insights.asStateFlow()

    /** število opozoril (WARN + DANGER) za značko na prvi strani */
    val warningCount: Int get() = _insights.value.count { it.severity >= Severity.WARN }

    init {
        // branje v ozadju: samo ob povezavi in če je vklopljeno
        scope.launch {
            combine(obd.state, settings.settings) { st, s -> st is ConnectionState.Connected && s.healthBackground }
                .collect { on -> obd.setBackgroundDemand(if (on) HealthKeys.BACKGROUND.toSet() else emptySet(), HealthKeys.BACKGROUND_INTERVAL_MS) }
        }
        scope.launch {
            var wasConnected = false
            while (true) {
                delay(2_000)
                val now = System.nanoTime() / 1e6
                val connected = obd.state.value is ConnectionState.Connected
                val demo = obd.demoVehicle != null
                if (!connected) {
                    if (wasConnected) tracker.finish(now)?.let { if (!demo) settings.addDrive(it) }
                    wasConnected = false
                    _insights.value = emptyList()
                    continue
                }
                wasConnected = true
                val values = obd.values.value
                fun v(k: Int) = values[k]?.takeIf { now - it.timeMs < 30_000 }?.value
                tracker.sample(now, ::v)?.let { if (!demo) settings.addDrive(it) }
                val dtc = obd.dtc.value as? DtcResult.Codes
                val vehicle = settings.activeVehicle
                _insights.value = HealthAnalyzer.analyze(HealthInput(
                    value = ::v,
                    history = { k, w -> obd.history(k, w) },
                    spec = vehicle.spec,
                    runningMin = tracker.runningMinutes(now),
                    storedCodes = dtc?.byKind?.get(DtcKind.STORED).orEmpty(),
                    pendingCodes = dtc?.byKind?.get(DtcKind.PENDING).orEmpty(),
                    monitor = (obd.monitor.value as? MonitorResult.Tests)?.tests.orEmpty(),
                    drives = if (demo) emptyList() else settings.drives.value,
                ))
            }
        }
    }
}
