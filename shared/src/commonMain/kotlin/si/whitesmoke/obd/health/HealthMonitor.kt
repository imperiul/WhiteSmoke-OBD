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
import si.whitesmoke.obd.data.AppStore
import si.whitesmoke.obd.data.FuelType
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.obd.DtcKind
import si.whitesmoke.obd.obd.EcuDtc
import si.whitesmoke.obd.obd.DtcResult
import si.whitesmoke.obd.obd.ObdManager
import si.whitesmoke.obd.obd.monitor.MonitorResult
import si.whitesmoke.obd.platform.nanoTime

/**
 * Spremljanje zdravja vozila (FS-HLT-01 … -06): vsaki 2 s požene [HealthAnalyzer] nad zadnjimi vrednostmi,
 * vodi povzetek vožnje ([DriveTracker]) in ga ob koncu shrani (ne v demo načinu). Ob povezavi vklopi redko branje
 * ključnih senzorjev v ozadju, če je to v nastavitvah dovoljeno.
 */
class HealthMonitor(private val obd: ObdManager, private val settings: AppStore) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val tracker = DriveTracker()
    /** kode, za katere se trenutno berejo dokazi */
    private var evidenceFor: List<String> = emptyList()
    @kotlin.concurrent.Volatile private var background = false

    private val _insights = MutableStateFlow<List<Insight>>(emptyList())
    val insights: StateFlow<List<Insight>> = _insights.asStateFlow()

    init {
        // branje v ozadju: samo ob povezavi in če je vklopljeno
        scope.launch {
            combine(obd.state, settings.healthBackground) { st, bg -> st is ConnectionState.Connected && bg }
                .collect { on ->
                    background = on
                    obd.setTorqueRecording(on)
                    obd.setBackgroundDemand(if (on) HealthKeys.BACKGROUND.toSet() else emptySet(), HealthKeys.BACKGROUND_INTERVAL_MS)
                }
        }
        // »Beri vse« (FS-ELM-09): vsi podprti senzorji in hibridni podatki, tudi neprikazani
        scope.launch {
            combine(obd.state, settings.readAll) { st, all -> st is ConnectionState.Connected && all }
                .collect { on -> obd.setReadAll(on); obd.setHybridDemand("read-all", on) }
        }
        // končano iskanje vseh podatkov: odgovori se zapomnijo pri vozilu (v demu ne)
        scope.launch {
            var ran = false
            obd.raw.collect { d ->
                if (ran && d != null && !d.running && d.searched && d.done == d.total && obd.demoVehicle == null) settings.saveRawKnown(obd.rawKnown)
                ran = d?.running == true
            }
        }
        // iskanje neobjavljenih podatkov: najdeno se shrani ob koncu, ob preimenovanju in med dolgim iskanjem vsake pol minute
        scope.launch {
            var saved = ""; var at = 0.0
            obd.discovery.collect { d ->
                val id = obd.discoveryVehicle ?: return@collect
                val now = nanoTime() / 1e6
                if (d.units.isEmpty() || d.running && now - at < 30_000) return@collect
                val text = obd.discoveryText(d)
                at = now
                if ("$id\n$text" != saved) { saved = "$id\n$text"; settings.saveDiscovery(id, text) }
            }
        }
        scope.launch {
            var wasConnected = false
            while (true) {
                delay(2_000)
                val now = nanoTime() / 1e6
                val connected = obd.state.value is ConnectionState.Connected
                val demo = obd.demoVehicle != null
                // kratka prekinitev s samodejno ponovno povezavo ni konec vožnje
                if (!connected && wasConnected && obd.state.value is ConnectionState.Connecting) continue
                if (!connected) {
                    evidenceFor = emptyList()
                    if (wasConnected) tracker.finish(now)?.let { if (!demo) settings.addDrive(it) }
                    wasConnected = false
                    _insights.value = emptyList()
                    obd.awaitConnection()
                    continue
                }
                wasConnected = true
                val values = obd.values.value
                fun v(k: Int) = values[k]?.takeIf { now - it.timeMs < 30_000 }?.value
                tracker.sample(now, ::v)?.let { if (!demo) settings.addDrive(it) }
                val dtc = obd.dtc.value as? DtcResult.Codes
                // dokazi za vzrok: samo ob prebranih kodah in le meritve, ki jih zadevajo (FS-HLT-10)
                val wanted = dtc?.codes.orEmpty()
                if (wanted != evidenceFor) {
                    evidenceFor = wanted
                    if (background) obd.setBackgroundDemand(HealthKeys.BACKGROUND.toSet() + HealthKeys.evidence(wanted), HealthKeys.BACKGROUND_INTERVAL_MS)
                    obd.setCarFocus("cause", if (HealthKeys.aboutCylinders(wanted)) si.whitesmoke.obd.obd.car.CarItem.CYLINDERS else emptySet())
                }
                val service = if (demo) emptyList() else settings.carLog.value.insights(si.whitesmoke.obd.service.Days.of(si.whitesmoke.obd.platform.currentTimeMillis()))
                _insights.value = service + si.whitesmoke.obd.obd.car.CarChecks.insights(obd.car.value, values[si.whitesmoke.obd.obd.car.CarChecks.ODOMETER_PID]?.value) + HealthAnalyzer.analyze(HealthInput(
                    value = ::v,
                    history = { k, w -> obd.history(k, w) },
                    spec = settings.activeSpec,
                    runningMin = tracker.runningMinutes(now),
                    storedCodes = dtc?.byKind?.get(DtcKind.STORED).orEmpty(),
                    pendingCodes = dtc?.byKind?.get(DtcKind.PENDING).orEmpty(),
                    reportedFuel = obd.engine.value.let { f -> FuelType.reported(f.fuelCode, f.diesel) },
                    otherCodes = obd.ecuCodes.value.values.filterIsInstance<EcuDtc.Codes>().flatMap { it.codes } +
                        obd.modules.value?.results?.filterKeys { it.kind != si.whitesmoke.obd.obd.modules.ModuleKind.ENGINE }?.values?.flatMap { it.codes }.orEmpty(),
                    monitor = (obd.monitor.value as? MonitorResult.Tests)?.tests.orEmpty(),
                    make = obd.vehicle.value?.make ?: settings.activeMake.takeIf { !demo } ,
                    car = obd.car.value?.values.orEmpty(),
                    freeze = obd.freezeFrame.value,
                    drives = if (demo) emptyList() else settings.drives.value,
                ))
            }
        }
    }
}
