package si.whitesmoke.obd.obd

import kotlin.math.abs
import kotlin.concurrent.Volatile
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.withLock
import si.whitesmoke.obd.i18n.L
import si.whitesmoke.obd.i18n.tr
import si.whitesmoke.obd.obd.control.CarAction
import si.whitesmoke.obd.obd.control.CarCoding
import si.whitesmoke.obd.obd.control.CarSetting
import si.whitesmoke.obd.obd.control.ControlFamily
import si.whitesmoke.obd.obd.control.ControlResult
import si.whitesmoke.obd.obd.control.ControlRunner
import si.whitesmoke.obd.obd.elm.ClearPermit
import si.whitesmoke.obd.obd.elm.ControlPermit
import si.whitesmoke.obd.obd.elm.DiscoveryPermit
import si.whitesmoke.obd.obd.elm.CommandPolicy
import si.whitesmoke.obd.obd.elm.Elm327Initializer
import si.whitesmoke.obd.obd.elm.Elm327Session
import si.whitesmoke.obd.obd.elm.ElmInfo
import si.whitesmoke.obd.obd.elm.ElmResponseParser
import si.whitesmoke.obd.obd.elm.ElmStatus
import si.whitesmoke.obd.obd.elm.LinkStats
import si.whitesmoke.obd.obd.ev.HvChoice
import si.whitesmoke.obd.obd.monitor.MonitorResult
import si.whitesmoke.obd.obd.monitor.MonitorTests
import si.whitesmoke.obd.obd.monitor.Readiness
import si.whitesmoke.obd.obd.dtc.CodeStyle
import si.whitesmoke.obd.obd.pid.DtcDecoder
import si.whitesmoke.obd.obd.pid.PidBatch
import si.whitesmoke.obd.obd.pid.PidCatalog
import si.whitesmoke.obd.obd.discover.CompareStage
import si.whitesmoke.obd.obd.discover.Discovery
import si.whitesmoke.obd.obd.discover.DiscoveryData
import si.whitesmoke.obd.obd.discover.DiscoveryReader
import si.whitesmoke.obd.obd.discover.DiscoveryReport
import si.whitesmoke.obd.obd.discover.DiscoveryStop
import si.whitesmoke.obd.obd.discover.DiscoveryStore
import si.whitesmoke.obd.obd.discover.DiscoveryUnit
import si.whitesmoke.obd.obd.discover.FoundChange
import si.whitesmoke.obd.obd.raw.RawData
import si.whitesmoke.obd.obd.raw.RawFamily
import si.whitesmoke.obd.obd.raw.RawReader
import si.whitesmoke.obd.obd.pid.PidKeys
import si.whitesmoke.obd.obd.pid.PidScale
import si.whitesmoke.obd.obd.pid.SupportedPids
import si.whitesmoke.obd.obd.body.BodyData
import si.whitesmoke.obd.obd.body.BodyFamily
import si.whitesmoke.obd.obd.body.BodyReader
import si.whitesmoke.obd.obd.car.CarData
import si.whitesmoke.obd.obd.car.CarFamily
import si.whitesmoke.obd.obd.car.CarItem
import si.whitesmoke.obd.obd.car.CarReader
import si.whitesmoke.obd.obd.toyota.HybridData
import si.whitesmoke.obd.obd.modules.DiagModule
import si.whitesmoke.obd.obd.modules.ModuleBus
import si.whitesmoke.obd.obd.modules.ModuleCatalog
import si.whitesmoke.obd.obd.modules.ModuleFamily
import si.whitesmoke.obd.obd.toyota.BatteryTest
import si.whitesmoke.obd.obd.toyota.ToyotaEcu
import si.whitesmoke.obd.obd.toyota.ToyotaHybridCatalog
import si.whitesmoke.obd.obd.toyota.ToyotaHybridDecoder
import si.whitesmoke.obd.obd.transport.ObdIoException
import si.whitesmoke.obd.obd.transport.ObdTransport
import si.whitesmoke.obd.obd.vin.EcuInfo
import si.whitesmoke.obd.obd.vin.VinDecoder
import si.whitesmoke.obd.obd.vin.VinInfo
import si.whitesmoke.obd.platform.Lock
import si.whitesmoke.obd.platform.concurrentMap
import si.whitesmoke.obd.platform.hex
import si.whitesmoke.obd.platform.nanoTime
import si.whitesmoke.obd.platform.currentTimeMillis
import si.whitesmoke.obd.measure.HybridPower
import si.whitesmoke.obd.measure.DynoHighest
import si.whitesmoke.obd.measure.DynoPoint
import si.whitesmoke.obd.measure.DynoPull
import si.whitesmoke.obd.measure.DynoRecorder
import si.whitesmoke.obd.measure.EnginePeak
import si.whitesmoke.obd.measure.PowerRecord
import si.whitesmoke.obd.platform.withLock
import si.whitesmoke.obd.sim.DemoCar
import si.whitesmoke.obd.sim.Fault
import si.whitesmoke.obd.sim.SimSecret
import si.whitesmoke.obd.sim.SimulatedElm327Transport
import si.whitesmoke.obd.sim.VehicleSimulator

sealed interface ConnectionState {
    data object Disconnected : ConnectionState
    data class Connecting(val step: String) : ConnectionState
    data class Connected(val label: String, val demo: Boolean) : ConnectionState
    data class Failed(val message: String) : ConnectionState
}

data class LiveValue(val key: Int, val value: Double, val timeMs: Double, val min: Double, val max: Double)

data class Sample(val timeMs: Double, val value: Double)

/** Vzorec hitrosti s časovnim žigom (sredina med pošiljanjem in odgovorom) za meritve. */
data class SpeedSample(val timeMs: Double, val kmh: Double)

data class Diagnostics(
    val elmVersion: String? = null,
    val protocol: String? = null,
    val avgResponseMs: Double = 0.0,
    val ok: Long = 0,
    val failed: Long = 0,
    val supportedCount: Int = 0,
    val skippedCommands: List<String> = emptyList(),
    val speedHz: Double = 0.0,
    val lastProblem: String? = null,
    /** zmogljiv adapter (čip STN): hitri način in več vrednosti v eni poizvedbi */
    val capable: Boolean = false,
)

/** Vrsta kode napake: shranjena (03), čakajoča (07 – še ni potrjena) ali trajna (0A – ne izgine z brisanjem). */
enum class DtcKind(val mode: String, val responseByte: Int) { STORED("03", 0x43), PENDING("07", 0x47), PERMANENT("0A", 0x4A) }

/** Napake drugega krmilnika (FS-TOY-05). */
sealed interface EcuDtc {
    enum class Method { UDS, KWP, OBD }
    data class Codes(val codes: List<String>, val method: Method, val partial: Boolean = false) : EcuDtc
    /** krmilnik se ni odzval (vozilo ga nima ali adapter naslova ne podpira) */
    data object NoResponse : EcuDtc
}

/**
 * Napake vseh krmilnikov drugih znamk (FS-MOD): [results] = krmilniki, ki so se odzvali (in vodilo, po katerem);
 * [msUnreachable] = nekateri krmilniki so lahko na vodilu MS-CAN, ki ga ta adapter ne doseže.
 */
data class ModuleScan(
    val family: ModuleFamily?,
    val results: Map<DiagModule, EcuDtc.Codes>,
    val asked: Int,
    val msUnreachable: Boolean,
    val done: Boolean,
    /** razširjeno iskanje po naslovih drugih znamk je že opravljeno */
    val wider: Boolean = false,
    /** povezava se je med branjem prekinila – vsi krmilniki niso bili vprašani, zato molk ne pomeni »brez napak« */
    val interrupted: Boolean = false,
)

sealed interface DtcResult {
    /** kode po vrstah; [unsupported] = vrste, ki jih vozilo ali adapter ne podpira (npr. 0A pri starejših vozilih) */
    data class Codes(
        val byKind: Map<DtcKind, List<String>>, val unsupported: Set<DtcKind> = emptySet(),
        /** odgovor ni prišel v celoti – kod je lahko še več */
        val partial: Boolean = false,
    ) : DtcResult {
        /** vse različne kode, v vrstnem redu: shranjene, čakajoče, trajne */
        val codes: List<String> get() = DtcKind.entries.flatMap { byKind[it].orEmpty() }.distinct()
        fun kindsOf(code: String): List<DtcKind> = DtcKind.entries.filter { code in byKind[it].orEmpty() }
    }
    data class Failed(val message: String) : DtcResult
}

/**
 * Srce aplikacije (FS-ELM-06): povezava, inicializacija, prilagodljivo branje samo zahtevanih (prikazanih)
 * senzorjev, zgodovina vrednosti in diagnostika. Vse poizvedbe gredo skozi Elm327Session (samo branje, ena naenkrat).
 */
class ObdManager {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var job: Job? = null
    private var transport: ObdTransport? = null
    /** vodilo trenutne povezave; null, dokler adapter ni pripravljen */
    @Volatile private var bus: EcuBus? = null
    private val info: ElmInfo? get() = bus?.info
    private val stats = LinkStats()

    @Volatile var profile: PollingProfile = PollingProfile.ECONOMY

    /** zmogljiv adapter (OBDLink …) vedno deluje v hitrem načinu; izbira v Nastavitvah velja za navadne in klone */
    private val effective: PollingProfile get() = if (info?.capable == true) PollingProfile.FAST else profile

    private val _state = MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)
    val state: StateFlow<ConnectionState> = _state.asStateFlow()

    /** Počaka, da se povezovanje začne: brez avta spremljanje v ozadju povsem miruje (FS-ELM-10). */
    suspend fun awaitConnection() { _state.first { it is ConnectionState.Connecting || it is ConnectionState.Connected } }

    private val _values = MutableStateFlow<Map<Int, LiveValue>>(emptyMap())
    val values: StateFlow<Map<Int, LiveValue>> = _values.asStateFlow()

    private val _supported = MutableStateFlow<Set<Int>>(emptySet())
    val supported: StateFlow<Set<Int>> = _supported.asStateFlow()

    /** vrednosti večvrednostnih PID-ov, ki jih vozilo ne pošilja (bit v bajtu A ni postavljen) – skrijejo se */
    private val _unavailable = MutableStateFlow<Set<Int>>(emptySet())
    val unavailable: StateFlow<Set<Int>> = _unavailable.asStateFlow()

    /** zadnje prebrane napake (ostanejo vidne ob menjavi zavihka; ob novi povezavi se pobrišejo) */
    private val _dtc = MutableStateFlow<DtcResult?>(null)
    val dtc: StateFlow<DtcResult?> = _dtc.asStateFlow()

    sealed interface ClearResult {
        data object Cleared : ClearResult
        /** krmilnik je zavrnil (npr. 22 = pogoji niso izpolnjeni – motor teče ali vozilo vozi) */
        data class Refused(val nrc: String) : ClearResult
        data class Failed(val reason: String) : ClearResult
        data object NotConnected : ClearResult
    }

    /** podatki o vozilu, prebrani iz VIN (ukaz 0902) – null, če vozilo VIN ne pošlje */
    private val _vehicle = MutableStateFlow<VinInfo?>(null)
    val vehicle: StateFlow<VinInfo?> = _vehicle.asStateFlow()

    /** kar o zmožnostih vozila ugotovimo ob povezavi; null = ni znano */
    data class EngineFacts(
        /** gorivo po krmilniku (PID 0x51) */
        val fuelCode: Int? = null,
        /** vrsta motorja iz PID 0x01: true = dizel */
        val diesel: Boolean? = null,
        /** ali vozilo pozna samopreverjanja (Mode 06) */
        val selfTests: Boolean? = null,
    )

    private val _engine = MutableStateFlow(EngineFacts())
    val engine: StateFlow<EngineFacts> = _engine.asStateFlow()

    /** podatki o krmilniku motorja (Mode 09: ime, kalibracija, CVN) */
    private val _ecu = MutableStateFlow<EcuInfo?>(null)
    val ecu: StateFlow<EcuInfo?> = _ecu.asStateFlow()

    /** zadnji rezultati samopreverjanj (Mode 06) */
    private val _readiness = MutableStateFlow<Readiness?>(null)
    val readiness: StateFlow<Readiness?> = _readiness.asStateFlow()

    private val _monitor = MutableStateFlow<MonitorResult?>(null)
    val monitor: StateFlow<MonitorResult?> = _monitor.asStateFlow()

    private val _diagnostics = MutableStateFlow(Diagnostics())
    val diagnostics: StateFlow<Diagnostics> = _diagnostics.asStateFlow()

    private val _log = MutableStateFlow<List<String>>(emptyList())
    val log: StateFlow<List<String>> = _log.asStateFlow()

    private val _speed = MutableSharedFlow<SpeedSample>(extraBufferCapacity = 256)
    val speedSamples: SharedFlow<SpeedSample> = _speed

    /** Simulirano vozilo, ko teče Demo način (za scenarije speljevanja in zaviranja). */
    @Volatile var demoVehicle: VehicleSimulator? = null
        private set
    /** katero izmišljeno vozilo teče v demo načinu; pri [DemoCar.MIXED] zasloni pokažejo vse naenkrat */
    @Volatile var demoCar: DemoCar = DemoCar.MIXED
        private set

    /** demo, ki odgovarja kot vsa vozila hkrati (zasloni tedaj ne izbirajo po znamki) */
    fun mixedDemo(): Boolean = (state.value as? ConnectionState.Connected)?.demo == true && demoCar == DemoCar.MIXED

    /** vsi trenutno prikazani ključi (GpsSource po tem ve, ali naj posluša GPS) */
    private val _demanded = MutableStateFlow<Set<Int>>(emptySet())
    val demanded: StateFlow<Set<Int>> = _demanded.asStateFlow()

    // kdo kaj prikazuje: zaslon → ključi
    private val demand = concurrentMap<String, Set<Int>>()
    @Volatile private var speedPriority = false
    /** senzorji za opozorila, ki se berejo redko tudi neprikazani (FS-HLT-06, odločitev lastnika 7. 12. 2026) */
    @Volatile private var background: Set<Int> = emptySet()
    @Volatile private var backgroundIntervalMs = 4_000.0
    private val lastRead = concurrentMap<Int, Double>()
    private val histories = concurrentMap<Int, SeriesHistory>()
    /** kartice na prvi strani: berejo se redko tudi, ko niso na zaslonu, da graf nima lukenj (FS-GRF-03) */
    @Volatile private var charted: Set<Int> = emptySet()
    /** ostali senzorji po vrsti, en na [ROUND_ROBIN_MS] – graf v Senzorjih ima podatke že, ko ga uporabnik odpre */
    private var roundRobin = 0
    private var lastRoundRobinMs = 0.0
    private var batchFailures = 0
    private var lastLabel: String? = null
    /** zaporedni odgovori NO DATA po PID – vozilo PID navaja kot podprt, a ga ne pošilja */
    private val noData = concurrentMap<Int, Int>()
    private val speedTimes = ArrayDeque<Double>()
    private val historyLock = Lock()
    private val speedLock = Lock()
    private var suffixDisabled = false
    private var lastVoltageMs = 0.0

    /** Zaslon sporoči, katere senzorje trenutno prikazuje (FS-ELM-05: bere se samo prikazano). */
    fun setDemand(owner: String, keys: Set<Int>) {
        if (keys.isEmpty()) demand.remove(owner) else demand[owner] = keys
        _demanded.value = demand.values.flatten().toSet()
    }

    /** Ključi, ki naj se berejo tudi neprikazani – redko, vsak približno enkrat na [intervalMs]; prazno = izklopljeno. */
    fun setBackgroundDemand(keys: Set<Int>, intervalMs: Double = 4_000.0) {
        background = keys
        backgroundIntervalMs = intervalMs
    }

    /** »Beri vse« (FS-ELM-09): vsi podprti senzorji se berejo po vrsti, tudi neprikazani; prikazani imajo prednost. */
    @Volatile private var readAll = false
    fun setReadAll(on: Boolean) { readAll = on }

    /** beleženje navora in moči za rekord tudi, ko je na zaslonu kaj drugega (FS-NAV-03, zahteva lastnika 21. 12. 2026) */
    @Volatile private var torqueRecording = false
    private var lastTorqueMs = 0.0
    fun setTorqueRecording(on: Boolean) { torqueRecording = on }

    private var lastElectricMs = 0.0

    /**
     * Ali je na vrsti elektromotor (FS-NAV-04): vsak krog, dokler je kartica navora na zaslonu ali pogon močno vleče, sicer v
     * ozadju na [ELECTRIC_IDLE_MS]. Ne med meritvijo – za drug krmilnik je treba preklopiti naslov, kar bi redčilo hitrost.
     */
    private fun electricDue(s: EcuBus, nowMs: Double): Boolean {
        if (speedPriority) return false
        if (powerDemand.isNotEmpty()) return hybridReader.canRead(s) && hybridReader.hvChoice != null
        if (!torqueRecording || !hybridReader.powerReadable(s)) return false
        return pulling(nowMs) || nowMs - lastElectricMs >= ELECTRIC_IDLE_MS
    }

    private val powerDemand = concurrentMap<String, Boolean>()
    /** Kartica navora sporoči, da kaže tudi elektromotor. */
    fun setElectricPowerDemand(owner: String, on: Boolean) { if (on) powerDemand[owner] = true else powerDemand.remove(owner) }

    /** motor ali električni del močno vleče */
    private fun pulling(nowMs: Double): Boolean = hybridPower.pulling(nowMs) ||
        (_values.value[PidKeys.ACTUAL_TORQUE]?.takeIf { nowMs - it.timeMs < 5_000 }?.value ?: 0.0) >= TORQUE_PULL_PCT

    private suspend fun pollHybrid(s: EcuBus): Boolean {
        val now = nanoTime() / 1e6
        if (hybridReader.wanted(s)) { hybridReader.poll(s); return true }
        if (!electricDue(s, now)) return false
        lastElectricMs = now
        hybridReader.poll(s, powerOnly = true)
        return true
    }

    /**
     * Ali je navor za rekord na vrsti: ob mirni vožnji na [TORQUE_IDLE_MS], da poceni adapterji ostanejo odzivni; ko motor
     * vleče (vsaj [TORQUE_PULL_PCT] % navora), vsak krog, da vrha ne zgreši. Med meritvijo pospeška ali zaviranja le
     * pri adapterju, ki navor prebere v isti poizvedbi s hitrostjo – sicer bi trpela natančnost meritve.
     */
    private fun torqueDue(nowMs: Double): Boolean {
        if (!torqueRecording || !PidCatalog.available(PidKeys.ENGINE_POWER, _supported.value, _unavailable.value) || _supported.value.isEmpty()) return false
        if (speedPriority) return batching
        return pulling(nowMs) || nowMs - lastTorqueMs >= TORQUE_IDLE_MS
    }

    /** Senzorji, katerih graf naj teče naprej tudi izven zaslona (kartice prve strani). */
    fun setCharted(keys: Set<Int>) { charted = keys }

    /** Vrednost iz telefona (GPS, FS-GPS-01): samo v pomnilniku za prikaz v živo, nikoli se ne shrani. */
    fun publishLocal(key: Int, v: Double) = publish(key, v, nanoTime() / 1e6)

    /** Ukaz iz terminala (FS-TRM-01): le, kar dovoli [Terminal]; gre skozi isto vrsto kot branje. null = ni povezave. */
    suspend fun terminal(command: String): si.whitesmoke.obd.obd.elm.ElmReply? {
        if (si.whitesmoke.obd.obd.elm.Terminal.refusal(command) != null) throw si.whitesmoke.obd.obd.elm.ReadOnlyViolation(command)
        val s = bus ?: return null
        return safely({ null }) { s.exec(si.whitesmoke.obd.obd.elm.CommandPolicy.normalize(command), 6_000) }
    }

    /** Med meritvijo se hitrost bere pogosteje (vsak drugi ukaz). */
    fun setSpeedPriority(on: Boolean) { speedPriority = on }

    /** [nimh] = simulirani hibrid ima baterijo NiMH brez ločenega krmilnika (le za preizkuse prikaza) */
    fun connectDemo(nimh: Boolean = false, car: DemoCar = DemoCar.MIXED, fault: Fault = Fault.NONE, stn: Boolean = false, vin: String? = null, secret: Boolean = false) {
        demoCar = car
        val t = SimulatedElm327Transport(VehicleSimulator(car = car, fault = fault), stn = stn, vin = vin ?: car.vin)
        t.toyota.nimh = nimh
        if (secret) { t.secret = SimSecret(auto = true); t.speedOverride = 0 }
        demoVehicle = t.vehicle
        connect(t, demo = true)
    }

    /**
     * [reopen] ustvari nov prenos do istega adapterja: če se povezava med vožnjo prekine, se aplikacija sama poveže
     * znova (do [RECONNECT_MAX]-krat), grafi pa se nadaljujejo (FS-POV-06, 12. 12. 2026).
     */
    fun connect(t: ObdTransport, demo: Boolean = false, reopen: (() -> ObdTransport?)? = null) {
        disconnect()
        if (!demo) demoVehicle = null
        transport = t
        stats.reset()
        suffixDisabled = false
        _values.value = emptyMap()
        _unavailable.value = emptySet()
        _dtc.value = null
        _vehicle.value = null
        _ecu.value = null
        _engine.value = EngineFacts()
        pidScale = PidScale.NONE
        _monitor.value = null
        _readiness.value = null
        _ecuCodes.value = emptyMap()
        _modules.value = null
        _freeze.value = null
        resetPeaks(); shownPowerMs = 0.0
        hybridReader.reset()
        carReader.reset()
        bodyReader.reset()
        rawReader.reset(); rawAuto = false
        discoveryReader.disconnected(); discoveryReady = false
        lastRead.clear()
        // isti adapter (ponovna povezava): zgodovina grafov ostane, sicer gre za drugo vozilo
        if (demo || t.label != lastLabel) histories.clear()
        lastLabel = t.label
        batchFailures = 0
        noData.clear()
        _diagnostics.value = Diagnostics()
        _state.value = ConnectionState.Connecting("…")
        job = scope.launch {
          var t = t
          var attempt = 0
          var wasConnected = false
          while (true) {
            try {
                _state.value = ConnectionState.Connecting(if (attempt == 0) t.label else "${t.label} · $attempt/$RECONNECT_MAX")
                t.open()
                val s = Elm327Session(t, stats, ::appendLog)
                val i = Elm327Initializer(s) { step -> _state.value = ConnectionState.Connecting(step) }
                    .initialize(effective.optionalAtCommands)
                val b = EcuBus(s, i, ::appendLog)
                bus = b
                _supported.value = i.supported
                _diagnostics.update {
                    it.copy(elmVersion = listOfNotNull(i.device, i.stnChip).joinToString(" · ").ifEmpty { i.version }, capable = i.capable, protocol = i.protocolName, supportedCount = i.supported.size,
                        skippedCommands = i.skippedCommands)
                }
                readVin(b)
                readEcuInfo(b)
                readEngineFacts(b)
                _state.value = ConnectionState.Connected(t.label, demo)
                wasConnected = true
                attempt = 0
                pollLoop(b)
                return@launch
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                runCatching { t.close() }
                ensureActive() // prekinil jo je uporabnik – stanja (morda že nove) povezave ne spreminja
                bus = null
                // samo prekinjena povezava, ki je že delovala; neuspel prvi poskus uporabnik ponovi sam
                val next = if (wasConnected && attempt < RECONNECT_MAX) {
                    attempt++
                    appendLog(tr("Povezava prekinjena (${e.message}) – poskus $attempt/$RECONNECT_MAX", "Connection lost (${e.message}) – attempt $attempt/$RECONNECT_MAX"))
                    _state.value = ConnectionState.Connecting("${t.label} · $attempt/$RECONNECT_MAX")
                    delay(RECONNECT_DELAY_MS * attempt)
                    reopen?.invoke()
                } else null
                if (next == null) {
                    discoveryReader.stop(DiscoveryStop.SILENT)
                    _state.value = ConnectionState.Failed(e.message ?: (e::class.simpleName ?: "Exception"))
                    return@launch
                }
                t = next
                transport = next
            }
          }
        }
    }

    fun disconnect() {
        job?.cancel()
        job = null
        runCatching { transport?.close() }
        transport = null
        bus = null
        discoveryReader.stop(DiscoveryStop.LOST)
        _state.value = ConnectionState.Disconnected
    }

    /**
     * Branja na zahtevo kliče vmesnik; če se povezava medtem prekine, uporabnik dobi sporočilo ([failed]) – napaka ne
     * sme ustaviti aplikacije. Ponovno povezovanje ureja zanka branja.
     */
    private inline fun <T> safely(failed: (Exception) -> T, block: () -> T): T = try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        failed(e)
    }

    /**
     * Pasivno branje napak: shranjene (03), čakajoče (07) in trajne (0A; odločitev 7. 12. 2026). Brisanja ni.
     * 03 je obvezen; 07 in 0A sta neobvezna – če ju vozilo ali poceni klon ne podpira, se to le zabeleži.
     */
    suspend fun readCodes(): DtcResult = safely({ e -> DtcResult.Failed(e.message ?: "").also { _dtc.value = it } }) {
        val s = bus ?: return DtcResult.Failed(tr("Ni povezave.", "Not connected."))
        val byKind = mutableMapOf<DtcKind, List<String>>()
        val unsupported = mutableSetOf<DtcKind>()
        var partial = false
        for (kind in DtcKind.entries) {
            val (r, m) = s.ask(kind.mode, 5_000)
            val codes = DtcDecoder.decode(m.list, s.info.isCan)
            when {
                // odgovor brez berljivih kod ni isto kot »ni napak«
                r.status == ElmStatus.OK && m.list.isNotEmpty() && (m.complete || codes.isNotEmpty()) -> { byKind[kind] = codes; if (!m.complete) partial = true }
                r.status == ElmStatus.NO_DATA -> byKind[kind] = emptyList()
                else -> if (kind == DtcKind.STORED) {
                    val failed = DtcResult.Failed(if (r.isOk) tr("odgovor ni razumljiv", "unreadable answer") else r.status.name)
                    _dtc.value = failed
                    return failed
                } else unsupported += kind
            }
        }
        DtcResult.Codes(byKind, unsupported, partial).also { _dtc.value = it }
    }

    /**
     * Brisanje napak OBD (Mode 04, FS-DTC-09, odločitev lastnika 7. 12. 2026): pokliče se šele po dvojni potrditvi v
     * vmesniku. Izbriše shranjene in čakajoče napake ter zamrznjene podatke krmilnikov motorja (in menjalnika), ugasne
     * lučko MIL in ponastavi samopreverjanja. Trajnih napak (0A) ne izbriše. Ne popravi vzroka.
     */
    suspend fun clearCodes(): ClearResult {
        val s = bus ?: return ClearResult.NotConnected
        val r = runCatching { s.exec(CommandPolicy.CLEAR_CODES, 10_000, ClearPermit()) }.getOrElse { return ClearResult.Failed(it.message ?: "") }
        // glave ostanejo pri nekaterih klonih vklopljene, zato se odgovor razčleni enako kot ostali
        val cleared = ElmResponseParser.messages(r.lines, 0x04, s.info.isCan).list.isNotEmpty()
        val rows = r.lines.map { it.uppercase().replace(Regex("[^0-9A-F]"), "") }
        val refused = rows.firstOrNull { it.contains("7F04") }
        val result = when {
            cleared -> ClearResult.Cleared // vsaj en krmilnik je izbrisal
            refused != null -> ClearResult.Refused(refused.substringAfter("7F04").take(2))
            else -> ClearResult.Failed(r.status.name)
        }
        if (result == ClearResult.Cleared) {
            _freeze.value = null
            _readiness.value = null
            _monitor.value = null
            runCatching { readCodes() }
        }
        return result
    }

    /** Pripravljenost za tehnični pregled iz PID 0101 (FS-RDY-01, Mode 01 – samo branje). */
    suspend fun readReadiness(): Readiness? {
        val s = bus ?: return null
        val r = runCatching { s.exec("0101", 3_000) }.getOrNull()?.takeIf { it.isOk } ?: return null
        val d = Readiness.merge(ElmResponseParser.extractAll(r.lines, 0x41, 0x01)) ?: return null
        return Readiness.decode(d).also { _readiness.value = it }
    }

    /**
     * Samopreverjanja krmilnika (Mode 06, FS-M06-01, odločitev lastnika 7. 12. 2026): najprej podprti nadzorniki
     * (0600, 0620 …), nato rezultati vsakega. Samo branje. Starejši (ne-CAN) zapis ni podprt.
     */
    suspend fun readMonitorTests(): MonitorResult = safely({ e -> MonitorResult.Failed(e.message ?: "").also { _monitor.value = it } }) {
        val s = bus ?: return MonitorResult.Failed(tr("Ni povezave.", "Not connected.")).also { _monitor.value = it }
        if (info?.isCan == false) {
            return MonitorResult.NotSupported(L(
                "Samopreverjanja aplikacija bere pri vozilih s protokolom CAN (večina od leta 2008). To vozilo uporablja starejši protokol.",
                "Self-tests are read on CAN vehicles (most from 2008 on). This vehicle uses an older protocol.",
            )).also { _monitor.value = it }
        }
        val mids = mutableSetOf<Int>()
        for (base in MonitorTests.RANGES) {
            val r = s.exec("06" + base.hex(), 3_000)
            if (!r.isOk) break
            // vsak krmilnik pove svoje: motor, menjalnik …
            val found = ElmResponseParser.messages(r.lines, 0x06, isCan = true).list.flatMap { MonitorTests.supported(base, it) }.toSet()
            if (found.isEmpty()) break
            mids += found
            if ((base + 0x20) !in found) break
        }
        val wanted = mids.filter { it % 0x20 != 0 }.sorted()
        if (wanted.isEmpty()) {
            if (_engine.value.selfTests != true) _engine.update { it.copy(selfTests = false) }
            return MonitorResult.NotSupported(L(
                "Vozilo ne sporoča rezultatov samopreverjanj (Mode 06).", "The vehicle does not report self-test results (Mode 06).",
            )).also { _monitor.value = it }
        }
        val tests = wanted.flatMap { mid ->
            val (_, m) = s.ask("06" + mid.hex(), 3_000)
            if (m.complete) m.list.flatMap(MonitorTests::parse).filter { it.mid == mid } else emptyList()
        }
        val result = MonitorResult.Tests(tests)
        _monitor.value = result
        appendLog(tr("Mode 06: ${tests.size} preizkusov, ${tests.count { !it.passed }} izven razpona", "Mode 06: ${tests.size} tests, ${tests.count { !it.passed }} out of range"))
        result
    }

    /** Gorivo, vrsta motorja in podpora samopreverjanj – enkrat ob povezavi, da se nepodprto sploh ne ponudi. */
    /** merilo senzorjev povezanega vozila (PID 4F, 50) */
    @Volatile var pidScale: PidScale = PidScale.NONE
        private set

    private suspend fun readEngineFacts(s: EcuBus) {
        suspend fun pid(p: Int): IntArray? = if (p !in _supported.value) null else
            runCatching { s.exec("01" + p.hex(), 2_000) }.getOrNull()?.takeIf { it.isOk }?.let { ElmResponseParser.extractMode01(it.lines, p) }
        // merilo mora biti znano pred prvo prikazano vrednostjo; ob izgubljenem odgovoru se vpraša še enkrat
        pidScale = PidScale.of(pid(PidScale.RANGES) ?: pid(PidScale.RANGES), pid(PidScale.MAF_RANGE) ?: pid(PidScale.MAF_RANGE))
        if (!pidScale.isDefault) appendLog(tr("Vozilo uporablja svoje merilo senzorjev (PID 4F/50) – upoštevano", "The vehicle uses its own sensor scaling (PID 4F/50) – applied"))
        val tests = if (!s.info.isCan) false else runCatching { s.exec("0600", 2_000) }.getOrNull()?.let { r ->
            when {
                r.isOk -> MonitorTests.supported(0x00, ElmResponseParser.frameBytes(r.lines)).isNotEmpty()
                r.status == ElmStatus.NO_DATA -> false
                else -> null
            }
        }
        val status = runCatching { s.exec("0101", 2_000) }.getOrNull()?.takeIf { it.isOk }?.let { Readiness.merge(ElmResponseParser.extractAll(it.lines, 0x41, 0x01)) }
        _engine.value = EngineFacts(pid(0x51)?.firstOrNull(), status?.let(Readiness::decode)?.diesel, tests)
    }

    /** Ime krmilnika, kalibracija in CVN (Mode 09). Neuspeh ni napaka – mnoga vozila tega ne pošljejo. */
    private suspend fun readEcuInfo(s: EcuBus) {
        var name: String? = null
        var cal = emptyList<String>()
        var cvn = emptyList<String>()
        /** odgovori posameznih krmilnikov; nepopolni se ne kažejo. Na starejših protokolih je odgovor v več vrsticah. */
        suspend fun ask(cmd: String): List<IntArray> {
            val (r, m) = runCatching { s.ask(cmd, 3_000) }.getOrNull() ?: return emptyList()
            return if (!r.isOk || !m.complete) emptyList() else if (s.info.isCan) m.list else listOf(ElmResponseParser.frameBytes(r.lines))
        }
        name = ask("090A").firstNotNullOfOrNull { EcuInfo.ecuName(it) }
        cal = ask("0904").flatMap { EcuInfo.ascii(it, 0x04, 16) }.distinct()
        cvn = ask("0906").flatMap { EcuInfo.cvn(it) }.distinct()
        val e = EcuInfo(name, cal, cvn)
        if (!e.isEmpty) _ecu.value = e
    }

    private val _freeze = MutableStateFlow<FreezeFrame?>(null)
    /** zadnja prebrana zamrznjena slika (null = še ni prebrana) */
    val freezeFrame: StateFlow<FreezeFrame?> = _freeze.asStateFlow()

    /** Zamrznjena slika ob napaki (Mode 02, okvir 0). Prazna, če je vozilo nima. */
    suspend fun readFreezeFrame(): FreezeFrame? {
        val s = bus ?: return null
        suspend fun frame(pid: Int): IntArray? = runCatching { s.ask("02" + pid.hex() + "00", 2_000) }.getOrNull()
            ?.second?.takeIf { it.complete }?.list?.firstNotNullOfOrNull { FreezeFrame.payload(it, pid) }
        val pids = mutableSetOf<Int>()
        for (base in listOf(0x00, 0x20, 0x40, 0x60)) {
            val m = frame(base)?.takeIf { it.size >= 4 }?.copyOf(4) ?: break
            pids += SupportedPids.decode(base, m)
            if (!SupportedPids.hasNext(base, pids)) break
        }
        val code = if (0x02 in pids) frame(0x02)?.takeIf { it.size >= 2 && (it[0] != 0 || it[1] != 0) }?.let { DtcDecoder.code(it[0], it[1]) } else null
        val values = pids.filter { it % 0x20 != 0 && it > 0x02 }.sorted().flatMap { pid -> frame(pid)?.let { FreezeFrame.decode(pid, it, pidScale) }.orEmpty() }
        // brez sprožilne kode slika ni veljavna (krmilnik vrača ničle)
        return FreezeFrame(code, if (0x02 in pids && code == null) emptyList() else values).also { _freeze.value = it }
    }

    /** Branje VIN (ukaz 0902, dovoljen 6. 12. 2026). Neuspeh ni napaka – mnoga starejša vozila VIN ne pošljejo. */
    private suspend fun readVin(s: EcuBus) {
        val (r, m) = runCatching { s.ask("0902", 5_000) }.getOrNull() ?: return
        if (r.status != ElmStatus.OK) return
        // isti VIN lahko pošlje več krmilnikov hkrati
        val vin = (if (s.info.isCan) m.list.firstNotNullOfOrNull(VinDecoder::parse) else VinDecoder.parseResponse(r.lines)) ?: return
        _vehicle.value = VinDecoder.decode(vin)
        appendLog("VIN: $vin")
    }

    fun history(key: Int, windowMs: Double): List<Sample> {
        val h = histories[key] ?: return emptyList()
        return historyLock.withLock { h.last?.let { l -> h.since(l.timeMs - windowMs) } ?: emptyList() }
    }

    /** Za graf: okno do tega trenutka, vključno z zadnjim vzorcem pred njim (črta se začne na levem robu). */
    fun chartHistory(key: Int, windowMs: Double): List<Sample> {
        val h = histories[key] ?: return emptyList()
        return historyLock.withLock { h.since(nanoTime() / 1e6 - windowMs, lead = true) }
    }

    // ------------------------------------------------- hibridna in električna vozila (FS-TOY, FS-EV) – HybridReader

    private val hybridPower = HybridPower()
    private val hybridReader = HybridReader({ _supported.value }, hybridPower)
    /** električni del in skupna moč za kartico navora (FS-NAV-04), zadnjih [windowMs] */
    fun motorPoints(windowMs: Double) = hybridPower.motorPoints(nanoTime() / 1e6 - windowMs)
    fun batteryPoints(windowMs: Double) = hybridPower.batteryPoints(nanoTime() / 1e6 - windowMs)
    fun combinedPoints(windowMs: Double) = hybridPower.combinedPoints(nanoTime() / 1e6 - windowMs)
    fun electricPeak() = hybridPower.electric()
    fun combinedPeak() = hybridPower.combined()
    val hybrid: StateFlow<HybridData?> = hybridReader.data

    /** povezano je električno vozilo (ne hibrid) – za oceno baterije v poročilu */
    val electricDrive: Boolean get() = hybridReader.hvChoice?.electric == true

    fun setHybridDemand(owner: String, on: Boolean) = hybridReader.setDemand(owner, on)
    /** test pogonske baterije (FS-TOY-10): upornost po blokih med vožnjo */
    val batteryTest: StateFlow<BatteryTest.State?> = hybridReader.testState
    fun startBatteryTest() = hybridReader.startTest()
    fun stopBatteryTest() = hybridReader.stopTest()
    fun clearBatteryTest() = hybridReader.clearTest()

    /** Katera znamka in pogon se berejo (izbere vmesnik po profilu vozila, HvChooser). */
    fun setHybridChoice(c: HvChoice?) = hybridReader.setChoice(c)

    val canReadHybrid: Boolean get() = bus?.let(hybridReader::canRead) == true

    /** Zajem za razvijalca: surovi odgovori kot besedilo za kopiranje (brez VIN). */
    suspend fun captureHv(onProgress: (Int, Int) -> Unit = { _, _ -> }): String =
        safely({ e -> e.message ?: "" }) { bus?.let { hybridReader.captureHv(it, _vehicle.value, onProgress) } ?: "" }

    suspend fun captureToyota(onProgress: (Int, Int) -> Unit = { _, _ -> }): String =
        safely({ e -> e.message ?: "" }) { bus?.let { hybridReader.captureToyota(it, _vehicle.value, _ecuCodes.value, onProgress) } ?: "" }

    /** Ali se drugi krmilniki pri tem vozilu lahko naslavljajo (11-bitni CAN). */
    val canAddressEcus: Boolean get() = bus?.canAddressEcus == true

    // ------------------------------------------------------------ stanje naprav: luči, vrata, klima (FS-NAP) – BodyReader

    private val bodyReader = BodyReader()
    /** med meritvijo pospeška ali zaviranja ima hitrost prednost */
    private fun bodyWanted(s: EcuBus) = !speedPriority && bodyReader.wanted(s)
    val body: StateFlow<BodyData?> = bodyReader.data
    fun setBodyDemand(on: Boolean) = bodyReader.setDemand(on)
    fun setBodyFamily(f: BodyFamily?) = bodyReader.setFamily(f)
    fun resetBody() = bodyReader.reset()
    val canReadBody: Boolean get() = bus?.info?.isCan == true

    suspend fun captureBody(onProgress: (Int, Int) -> Unit = { _, _ -> }): String =
        safely({ e -> e.message ?: "" }) { bus?.let { bodyReader.capture(it, _vehicle.value, onProgress) } ?: "" }

    // ------------------------------------------------- podatki več krmilnikov: kilometri, pnevmatike, olje … (FS-KRM) – CarReader

    private val carReader = CarReader()
    private fun carWanted(s: EcuBus) = !speedPriority && carReader.wanted(s)
    val car: StateFlow<CarData?> = carReader.data
    fun setCarDemand(on: Boolean) = carReader.setDemand(on)
    /** podatki krmilnikov, ki so trenutno na prvi strani */
    fun setCarFocus(owner: String, items: Set<CarItem>) = carReader.setFocus(owner, items)
    fun setCarFamily(f: CarFamily?) = carReader.setFamily(f)
    fun resetCar() = carReader.reset()

    suspend fun captureCar(onProgress: (Int, Int) -> Unit = { _, _ -> }): String =
        safely({ e -> e.message ?: "" }) { bus?.let { carReader.capture(it, _vehicle.value, onProgress) } ?: "" }

    // ------------------------------------------------------------ vsi javno znani podatki (FS-VSE) – RawReader

    private val rawReader = RawReader()
    val raw: StateFlow<RawData?> = rawReader.data
    /** ukazi, na katere je vozilo odgovorilo – shranijo se pri vozilu, da naslednjič ni treba iskati znova */
    val rawKnown: Set<String> get() = rawReader.knownKeys
    private var rawAuto = false
    fun setRawFamily(f: RawFamily?, saved: Set<String>) = rawReader.setFamily(f, saved)
    fun startRaw(onlyKnown: Boolean = false) = rawReader.start(onlyKnown)
    fun stopRaw() = rawReader.stop()
    fun setRawVisible(keys: Set<String>) = rawReader.setVisible(keys)

    private suspend fun pollRaw(s: EcuBus): Boolean {
        if (speedPriority) return false
        // »Beri vse«: iskanje se enkrat na povezavo začne samo, če pri tem vozilu še ni bilo opravljeno
        if (readAll && !rawAuto && !carWanted(s)) { rawAuto = true; if (rawReader.data.value?.searched == false) rawReader.start() }
        if (!rawReader.wanted(s)) return false
        rawReader.poll(s)
        return true
    }

    // ------------------------------------------------------------ iskanje neobjavljenih podatkov (FS-ISK) – DiscoveryReader

    private val discoveryReader = DiscoveryReader { _vehicle.value?.vin }
    val discovery: StateFlow<DiscoveryData> = discoveryReader.data
    /** vozilo, ki mu pripada najdeno (null = demo: ne shrani se) */
    var discoveryVehicle: String? = null
        private set
    private var discoveryMake: String? = null
    private var discoveryFor: String? = null
    /** v tej povezavi je že znano, kateremu vozilu pripada iskanje – šele tedaj se sme nadaljevati samo */
    @Volatile private var discoveryReady = false

    /** Znamka in prej najdeno; [vehicleId] null = demo. Ob istem vozilu se nič ne spremeni. */
    fun setDiscovery(vehicleId: String?, make: String?, saved: String?, others: List<Pair<String?, String>> = emptyList()) {
        discoveryReady = _state.value is ConnectionState.Connected
        val id = "$vehicleId/$make"
        if (id == discoveryFor) return
        discoveryReader.stop(DiscoveryStop.LOST)
        discoveryFor = id; discoveryVehicle = vehicleId; discoveryMake = make
        val modules = (Discovery.candidates(make, false) + Discovery.candidates(make, true)).distinctBy { it.address }
        discoveryReader.reset(DiscoveryStore.read(saved, modules), DiscoveryStore.learn(make, others, modules))
    }

    /** kar je na tem krmilniku že javno znano */
    fun knownCommands(u: DiscoveryUnit): Set<String> =
        RawFamily.of(discoveryMake)?.commands.orEmpty().filter { it.ecu.header == u.module.tx && it.ecu.ext == u.module.ecu.ext }.map { it.cmd }.toSet() +
            (if (ModuleFamily.of(discoveryMake) == ModuleFamily.TOYOTA) ToyotaEcu.byTx(u.module.tx)?.let { ToyotaHybridCatalog.allowed[it] }.orEmpty().map { "22" + it.toString(16).uppercase().padStart(4, '0') } else emptyList())

    fun findUnits() { bus?.let { discoveryReader.startUnits(Discovery.candidates(discoveryMake, it.wideAddress)) } }
    fun startDiscovery(units: Set<String>, all: Boolean) = discoveryReader.startSearch(units, all, ::knownCommands)
    fun discoverySnapshot(stage: CompareStage, units: Set<String>) = discoveryReader.snapshot(stage, units)
    fun stopDiscovery() = discoveryReader.stop()
    fun resumeDiscovery() = discoveryReader.resume(::knownCommands)
    fun setDiscoveryWhileDriving(all: Boolean) = discoveryReader.setDriveAll(all)
    fun watchDiscovery(unit: String?, cmd: String?) = discoveryReader.watch(unit, cmd)
    /** zapis za shranjevanje pri vozilu */
    fun discoveryText(d: DiscoveryData): String = DiscoveryStore.write(d, discoveryMake)
    fun clearDiscoveryCompare() = discoveryReader.clearCompare()
    fun nameDiscovery(c: FoundChange, name: String) = discoveryReader.name(c, name)
    fun setDiscoveryLive(on: Boolean) = discoveryReader.setLive(on)
    fun discoveryReport(): String = DiscoveryReport.text(discovery.value, discoveryMake, _vehicle.value?.modelYear, ::knownCommands)

    private suspend fun pollDiscovery(s: EcuBus): Boolean {
        if (speedPriority || !s.info.isCan) return false
        // začeto iskanje se nadaljuje samo, ko avto deluje: motor teče ali pa pretvornik polni akumulator (hibrid, električni avto)
        if (discoveryReady && discoveryReader.resumable() &&
            ((_values.value[PidKeys.RPM_PID]?.value ?: 0.0) > 0.0 || (_values.value[PidKeys.ADAPTER_VOLTAGE]?.value ?: 0.0) >= CHARGING_V)) discoveryReader.resume(::knownCommands)
        if (!discoveryReader.wanted()) return false
        var standing: Boolean? = null
        if (discovery.value.running) {
            // med vožnjo se bere le del krmilnikov (Discovery.standingOnly); ob ugasnjenem motorju pazi na akumulator
            val speed = _values.value[PidKeys.SPEED]
            // stara hitrost ne pove, ali avto stoji: počaka na svežo (zanka jo med iskanjem bere vsaki 2 s)
            if (PidKeys.SPEED in _supported.value && PidKeys.SPEED !in _unavailable.value && nanoTime() / 1e6 - (speed?.timeMs ?: 0.0) > DISCOVERY_FRESH_MS) return false
            standing = speed?.let { it.value <= 0.0 }?.takeIf { PidKeys.SPEED !in _unavailable.value }
            val engine = (_values.value[PidKeys.RPM_PID]?.value ?: 0.0) > 0.0
            if (!engine && (_values.value[PidKeys.ADAPTER_VOLTAGE]?.value ?: 99.0) < MIN_DISCOVERY_V) { discoveryReader.stop(DiscoveryStop.LOW_VOLTAGE); return false }
        }
        discoveryReader.poll(s, DiscoveryPermit(Discovery.candidates(discoveryMake, s.wideAddress).map { it.address }.toSet()), standing)
        return true
    }

    private val _ecuCodes = MutableStateFlow<Map<ToyotaEcu, EcuDtc>>(emptyMap())
    /** napake drugih krmilnikov (ABS/VSC, zračne blazine, hibrid …) – zadnje branje */
    val ecuCodes: StateFlow<Map<ToyotaEcu, EcuDtc>> = _ecuCodes.asStateFlow()

    /** Napake vseh znanih krmilnikov (samo branje): UDS 19 02, sicer KWP 13, sicer 03. */
    suspend fun readEcuCodes(onProgress: (ToyotaEcu) -> Unit = {}): Map<ToyotaEcu, EcuDtc> {
        val s = bus ?: return emptyMap()
        if (!s.canAddressEcus) return emptyMap()
        val out = linkedMapOf<ToyotaEcu, EcuDtc>()
        for (ecu in ToyotaEcu.entries) {
            onProgress(ecu)
            out[ecu] = safely({ null }) { s.withEcu(ecu, ::readOneEcu) } ?: EcuDtc.NoResponse
            _ecuCodes.value = out.toMap()
        }
        return out
    }

    private suspend fun readOneEcu(s: Elm327Session): EcuDtc {
        readUds(s, CodeStyle.SAE)?.let { return it }
        val kwp = s.execute("13", 2_000).lines
        ToyotaHybridDecoder.legacyCodes(ElmResponseParser.frameBytes(kwp), 0x53)?.let { return EcuDtc.Codes(it, EcuDtc.Method.KWP, ElmResponseParser.isCutShort(kwp)) }
        val obd = s.execute("03", 2_000).lines
        ToyotaHybridDecoder.legacyCodes(ElmResponseParser.frameBytes(obd), 0x43)?.let { return EcuDtc.Codes(it, EcuDtc.Method.OBD, ElmResponseParser.isCutShort(obd)) }
        return EcuDtc.NoResponse
    }

    private val _modules = MutableStateFlow<ModuleScan?>(null)
    /** napake krmilnikov drugih znamk (FS-MOD) – zadnje branje */
    val modules: StateFlow<ModuleScan?> = _modules.asStateFlow()

    /** Ali adapter doseže drugo vodilo (MS-CAN): le čip STN; null = še ni znano. */
    val msCanCapable: Boolean? get() = bus?.let { if (!it.info.capable || it.msCanRefused) false else null }

    /** Ali je krmilnike mogoče naslavljati (vozilo s CAN, 11- ali 29-bitni naslovi). */
    val canReadModules: Boolean get() = bus?.info?.isCan == true

    /**
     * Napake vseh znanih krmilnikov znamke [make] (samo branje, FS-MOD-01): najprej glavno vodilo, nato – le z
     * zmogljivim adapterjem – krmilniki, ki so lahko na vodilu MS-CAN in se na glavnem niso odzvali. [wider] = razširjeno
     * iskanje (FS-MOD-05): vpraša še znane naslove drugih znamk in rezultate doda k že prebranim.
     */
    suspend fun readModuleCodes(make: String?, wider: Boolean = false, onProgress: (DiagModule) -> Unit = {}): ModuleScan? {
        val s = bus ?: return null
        if (!s.info.isCan) return null
        val family = ModuleFamily.of(make)
        val before = _modules.value?.takeIf { wider && it.family == family }
        val list = if (wider) ModuleCatalog.others(family, s.wideAddress) else ModuleCatalog.forFamily(family, s.wideAddress)
        val found = linkedMapOf<DiagModule, EcuDtc.Codes>()
        before?.results?.let { found.putAll(it) }
        val asked = list.size + (before?.asked ?: 0)
        var lost = false
        fun publish(done: Boolean, ms: Boolean) {
            _modules.value = ModuleScan(family, found.toMap(), asked, ms || before?.msUnreachable == true, done, wider, lost)
        }
        /** null = ni odgovora; ob prekinjeni povezavi se branje ustavi */
        suspend fun ask(m: DiagModule, obd: Boolean): EcuDtc? =
            safely({ e -> if (e is ObdIoException || bus !== s) lost = true; null }) { s.withModule(m) { e -> readOneModule(e, obd, CodeStyle.of(family)) } }
        publish(false, false)
        val silent = mutableListOf<DiagModule>()
        for (m in list) {
            onProgress(m)
            val r = ask(m, m.obd)
            if (lost) break
            if (r is EcuDtc.Codes) found[m] = r else silent += m
            publish(false, false)
        }
        val msCandidates = silent.filter { it.msPossible }
        var unreachable = false
        if (msCandidates.isNotEmpty() && !lost) {
            for (m in msCandidates) {
                val ms = m.copy(bus = ModuleBus.MS)
                onProgress(ms)
                val r = ask(ms, false)
                if (lost) break
                if (r is EcuDtc.Codes) found[ms] = r
                if (s.msCanRefused || !s.info.capable) { unreachable = true; break }
                publish(false, false)
            }
        }
        appendLog(tr("Krmilniki: odzvalo se jih je ${found.size} od $asked", "Control units: ${found.size} of $asked responded") +
            if (unreachable) tr(" (MS-CAN ni na voljo)", " (MS-CAN not available)") else "")
        publish(true, unreachable)
        return _modules.value
    }

    /**
     * Napake UDS; če krmilnik prosi za čas (7F 19 78) ali se del odgovora izgubi, vpraša največ trikrat. Nepopoln odgovor
     * je označen ([EcuDtc.Codes.partial]), da se manjkajoče kode ne zamolčijo.
     */
    private suspend fun readUds(s: Elm327Session, style: CodeStyle): EcuDtc.Codes? {
        var best: EcuDtc.Codes? = null
        repeat(3) {
            val lines = s.execute(ModuleCatalog.READ_UDS, 2_000).lines
            val b = ElmResponseParser.frameBytes(lines)
            val cut = ElmResponseParser.isCutShort(lines)
            val codes = ToyotaHybridDecoder.udsCodes(b, style)
            if (codes != null) {
                if (!cut) return EcuDtc.Codes(codes, EcuDtc.Method.UDS)
                if (best == null || codes.size > best!!.codes.size) best = EcuDtc.Codes(codes, EcuDtc.Method.UDS, partial = true)
            } else if (ToyotaHybridDecoder.negative(b, 0x19) != 0x78) return best
        }
        return best
    }

    private suspend fun readOneModule(s: Elm327Session, obd: Boolean, style: CodeStyle): EcuDtc {
        val uds = readUds(s, style)
        // notranje številke niso berljive: motor in menjalnik povesta še standardne kode (Mode 03)
        if (uds != null && !(obd && uds.codes.any(CodeStyle::isInternal))) return uds
        if (obd) {
            val m = ElmResponseParser.messages(s.execute(ModuleCatalog.READ_OBD, 2_000).lines, 0x03, isCan = true)
            if (m.list.isNotEmpty()) {
                val std = DtcDecoder.decode(m.list, isCan = true)
                return if (uds == null) EcuDtc.Codes(std, EcuDtc.Method.OBD, partial = !m.complete)
                else EcuDtc.Codes(std + uds.codes, uds.method, partial = uds.partial || !m.complete)
            }
        }
        return uds ?: EcuDtc.NoResponse
    }

    /**
     * Brisanje napak drugega krmilnika (odločitev lastnika 8. 12. 2026): le za [ToyotaEcu.clearAllowed], le po dvojni
     * potrditvi v vmesniku in le z ukazom, s katerim je krmilnik napake poslal (UDS 14, KWP 14 ali 04).
     */
    suspend fun clearEcuCodes(ecu: ToyotaEcu): ClearResult = safely({ e -> ClearResult.Failed(e.message ?: "") }) {
        val s = bus ?: return ClearResult.NotConnected
        if (!ecu.clearAllowed) return ClearResult.Failed("—")
        val method = (_ecuCodes.value[ecu] as? EcuDtc.Codes)?.method ?: return ClearResult.Failed("—")
        val (cmd, ok, service) = when (method) {
            EcuDtc.Method.UDS -> Triple(CommandPolicy.CLEAR_UDS, 0x54, 0x14)
            EcuDtc.Method.KWP -> Triple(CommandPolicy.CLEAR_KWP, 0x54, 0x14)
            EcuDtc.Method.OBD -> Triple(CommandPolicy.CLEAR_CODES, 0x44, 0x04)
        }
        val result = s.withEcu(ecu) { e ->
            val r = e.execute(cmd, 10_000, ClearPermit())
            val bytes = ElmResponseParser.frameBytes(r.lines)
            val nrc = ToyotaHybridDecoder.negative(bytes, service)
            when {
                bytes.firstOrNull() == ok || (nrc == null && ok in bytes) -> ClearResult.Cleared
                nrc != null -> ClearResult.Refused(nrc.hex())
                else -> ClearResult.Failed(r.status.name)
            }
        } ?: ClearResult.Failed("ATSH")
        appendLog(tr("Brisanje napak ${ecu.tx}: $result", "Clearing codes ${ecu.tx}: $result"))
        if (result == ClearResult.Cleared) {
            val again = safely({ null }) { s.withEcu(ecu, ::readOneEcu) } ?: EcuDtc.NoResponse
            _ecuCodes.update { it + (ecu to again) }
        }
        result
    }

    // ------------------------------------------------------------------------ upravljanje funkcij vozila (FS-UPR)

    /** Skupna varovala: povezava, znamka iz VIN se mora ujemati, vozilo mora dokazano mirovati (hitrost, prebrana prav zdaj). */
    private suspend fun guarded(family: ControlFamily, what: String, block: suspend (EcuBus) -> ControlResult): ControlResult {
        val result = safely({ e -> ControlResult.Failed(e.message ?: "") }) {
            val s = bus ?: return ControlResult.NotConnected
            val make = _vehicle.value?.make
            when {
                !s.info.isCan -> ControlResult.Silent
                make != null && ControlFamily.of(make) != family -> ControlResult.WrongMake
                else -> when (ControlRunner.speed(s)) {
                    null -> ControlResult.SpeedUnknown
                    0 -> block(s)
                    else -> ControlResult.Moving
                }
            }
        }
        appendLog(tr("Upravljanje – $what: $result", "Control – $what: $result"))
        return result
    }

    /** Izvede dejanje iz [ControlFamily.actions]. Pokliče se šele po potrditvi uporabnika v vmesniku, nikoli iz ozadja. */
    suspend fun runAction(family: ControlFamily, action: CarAction): ControlResult {
        if (action !in family.actions) return ControlResult.WrongMake
        return guarded(family, action.id) { ControlRunner.run(it, action, ControlPermit()) }
    }

    /** Trenutna vrednost nastavitve (samo branje); null = ni znana, zato je ni mogoče spremeniti. */
    suspend fun readSetting(setting: CarSetting): Int? = safely({ null }) { bus?.takeIf { it.info.isCan }?.let { ControlRunner.read(it, setting) } }

    /** Zapiše nastavitev iz [ControlFamily.settings]; [before] dobi prvotno vrednost pred zapisom. */
    suspend fun writeSetting(family: ControlFamily, setting: CarSetting, value: Int, before: (Int) -> Unit): ControlResult {
        if (setting !in family.settings) return ControlResult.WrongMake
        return guarded(family, "${setting.id} = $value") { ControlRunner.write(it, setting, value, ControlPermit(), before) }
    }

    /** Nastavitve v kodirnem zapisu, ki jih povezani avto pozna (samo branje): id → trenutna vrednost. */
    suspend fun readCodings(family: ControlFamily): Map<String, Int> =
        safely({ emptyMap() }) { bus?.takeIf { it.info.isCan }?.let { ControlRunner.readCodings(it, family.codings) } ?: emptyMap() }

    /** Spremeni eno nastavitev v kodirnem zapisu; poleg mirovanja preveri ugasnjen motor in napetost (FS-UPR-07). */
    suspend fun writeCoding(family: ControlFamily, coding: CarCoding, value: Int, before: (Int) -> Unit): ControlResult {
        if (coding !in family.codings || _vehicle.value?.make == null) return ControlResult.WrongMake
        return guarded(family, "${coding.id} = $value") { b ->
            when {
                ControlRunner.engineRuns(b) -> ControlResult.EngineRunning
                (ControlRunner.volts(b) ?: 0.0) < MIN_CODING_V -> ControlResult.LowVoltage
                else -> ControlRunner.writeCoding(b, coding, value, si.whitesmoke.obd.service.Days.of(currentTimeMillis()), before)
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ branje

    private suspend fun CoroutineScope.pollLoop(s: EcuBus) {
        var failures = 0
        while (isActive) {
            val sup = _supported.value
            // senzorji, ki jih vozilo ne pošilja (_unavailable), se ne berejo
            fun readable(k: Int) = (k == PidKeys.ADAPTER_VOLTAGE || PidCatalog[k]?.pid in sup) && k !in _unavailable.value
            val wanted = demand.values.flatten().toSet()
            val nowMs = nanoTime() / 1e6
            // prikazani senzorji vsak krog; senzorji za opozorila (ozadje) le, ko so »na vrsti«, in ne med meritvijo
            val due = if (speedPriority) emptyList() else background.filter {
                it !in wanted && readable(it) && nowMs - (lastRead[it] ?: 0.0) >= backgroundIntervalMs
            }
            val chartDue = if (speedPriority) emptyList() else charted.filter {
                it !in wanted && it !in due && readable(it) && nowMs - (lastRead[it] ?: 0.0) >= CHARTED_INTERVAL_MS
            }
            // »Beri vse«: vsak krog nekaj najdlje nebranih podprtih senzorjev (prikazani ostanejo hitri tudi pri poceni klonih)
            val allDue = if (speedPriority || !readAll) emptyList() else PidCatalog.displayable(sup).map { it.key }.filter {
                it !in wanted && it !in due && it !in chartDue && !PidKeys.isGps(it) && it != PidKeys.ADAPTER_VOLTAGE && readable(it) &&
                    !(PidKeys.isStatic(it) && _values.value[it] != null) && nowMs - (lastRead[it] ?: 0.0) >= READ_ALL_INTERVAL_MS
            }.sortedBy { lastRead[it] ?: 0.0 }.take(READ_ALL_PER_ROUND)
            // en dodaten senzor po vrsti (le, če je branje v ozadju dovoljeno)
            val extra = if (speedPriority || readAll || background.isEmpty() || nowMs - lastRoundRobinMs < ROUND_ROBIN_MS) emptyList() else {
                val rest = PidCatalog.displayable(sup).map { it.key }.filter {
                    it !in wanted && it !in due && it !in chartDue && !PidKeys.isGps(it) && it != PidKeys.ADAPTER_VOLTAGE && readable(it)
                }
                lastRoundRobinMs = nowMs
                if (rest.isEmpty()) emptyList() else listOf(rest[roundRobin++ % rest.size])
            }
            // ali motor teče ali se avto pelje, mora biti znano tudi, ko tega nihče ne prikazuje (FS-OZD-03)
            // pri iskanju neobjavljenih podatkov mora biti sveže znano, ali avto stoji in kakšna je napetost (FS-ISK-03)
            val aliveMs = if (discovery.value.running) DISCOVERY_ALIVE_MS else ALIVE_MS
            val alive = if (speedPriority) emptyList() else listOf(PidKeys.RPM_PID, PidKeys.SPEED, PidKeys.ADAPTER_VOLTAGE).filter {
                it !in wanted && readable(it) && nowMs - (_values.value[it]?.timeMs ?: 0.0) >= aliveMs && nowMs - (lastRead[it] ?: 0.0) >= aliveMs
            }
            // nespremenljive vrednosti (vrsta goriva, referenčni navor …) se preberejo le enkrat na povezavo
            val torque = if (torqueDue(nowMs)) { lastTorqueMs = nowMs; listOf(PidKeys.ENGINE_POWER) } else emptyList()
            val keys = (wanted.filter { readable(it) } + due + chartDue + allDue + extra + torque + alive).distinct().filter { !(PidKeys.isStatic(it) && _values.value[it] != null) }
            if (PidKeys.ADAPTER_VOLTAGE in keys && nowMs - lastVoltageMs >= effective.voltageEveryMs) {
                readVoltage(s)
                lastVoltageMs = nowMs
                lastRead[PidKeys.ADAPTER_VOLTAGE] = nowMs
            }
            // več prikazanih vrednosti istega PID (npr. turbo A in B) = ena poizvedba
            val pids = keys.filter { it != PidKeys.ADAPTER_VOLTAGE }.mapNotNull { PidCatalog[it]?.pid }.distinct().toMutableList()
            (due + chartDue + allDue + extra + alive).forEach { lastRead[it] = nowMs }
            // navor in moč (FS-NAV-01): poleg dejanskega navora še vrtljaji, enkrat referenčni navor, redko trenje
            if (keys.any { PidKeys.isDerived(it) }) {
                // navor in vrtljaji drug za drugim na začetku kroga: čim bolj hkraten par (in ista združena poizvedba)
                pids.remove(PidKeys.ACTUAL_TORQUE); pids.add(0, PidKeys.ACTUAL_TORQUE)
                if (PidKeys.RPM_PID in sup) { pids.remove(PidKeys.RPM_PID); pids.add(1, PidKeys.RPM_PID) }
                if (_values.value[PidKeys.REFERENCE_TORQUE] == null && PidKeys.REFERENCE_TORQUE !in pids) pids += PidKeys.REFERENCE_TORQUE
                // trenje z vrtljaji narašča, pedal pove, ali je plin do konca: med močnim pospeševanjem oba pogosteje
                // (zmogljiv adapter ju prebere v isti poizvedbi z navorom, zato vsakič)
                val every = if (!pulling(nowMs)) 2_500.0 else if (batching) 0.0 else 900.0
                val pedal = listOf(PidKeys.RELATIVE_PEDAL, PidKeys.PEDAL).firstOrNull { it in sup && it !in _unavailable.value }
                for (k in listOfNotNull(PidKeys.FRICTION_TORQUE.takeIf { it in sup && it !in _unavailable.value }, pedal)) {
                    if (k !in pids && nowMs - (lastRead[k] ?: 0.0) >= every) { pids += k; lastRead[k] = nowMs }
                }
            }
            if (speedPriority && PidKeys.SPEED in sup && PidKeys.SPEED !in pids) pids += PidKeys.SPEED
            if (pids.isEmpty()) {
                val ecus = pollHybrid(s) || bodyWanted(s) || carWanted(s)
                if (bodyWanted(s)) bodyReader.poll(s)
                if (carWanted(s)) carReader.poll(s)
                val raw = pollRaw(s)
                val search = pollDiscovery(s)
                delay(if (ecus || raw || search) 50 else 300)
                publishStats(); continue
            }

            val cycle = if (speedPriority && pids.size > 1) {
                pids.filter { it != PidKeys.SPEED }.flatMap { listOf(PidKeys.SPEED, it) }
            } else pids

            // zmogljiv adapter na CAN: več vrednosti v eni poizvedbi (hitrost je v vsaki skupini med meritvijo)
            val groups = if (batching) {
                if (speedPriority) pids.filter { it != PidKeys.SPEED }.let { r -> if (r.isEmpty()) listOf(listOf(PidKeys.SPEED)) else PidBatch.group(r, PidBatch.MAX - 1).flatMap { g ->
                    if (PidBatch.lengthOf(g.first()) != null) listOf(listOf(PidKeys.SPEED) + g) else listOf(listOf(PidKeys.SPEED), g) } }
                else PidBatch.group(pids)
            } else cycle.map { listOf(it) }
            for (g in groups) {
                if (!isActive) break
                val ok = if (g.size > 1) readBatch(s, g) else readPid(s, g.first())
                failures = if (ok) 0 else failures + 1
                if (!batching && effective.interCommandDelayMs > 0) delay(effective.interCommandDelayMs)
            }
            if (isActive) pollHybrid(s)
            if (isActive && bodyWanted(s)) bodyReader.poll(s)
            if (isActive && carWanted(s)) carReader.poll(s)
            if (isActive) pollRaw(s)
            if (isActive) pollDiscovery(s)
            if (failures >= 12) {
                _diagnostics.update { it.copy(lastProblem = tr("Vozilo ne odgovarja na poizvedbe – je kontakt vključen?", "The vehicle does not answer – is the ignition on?")) }
                delay(1_000)
            } else if (failures == 0 && _diagnostics.value.lastProblem != null) {
                _diagnostics.update { it.copy(lastProblem = null) }
            }
            publishStats()
        }
    }

    private val batching: Boolean get() = info?.capable == true && info?.isCan == true && batchFailures < BATCH_FAILURES_MAX

    /** Več PID-ov v eni poizvedbi; po več nerazumljivih odgovorih se ta način za to povezavo izklopi. */
    private suspend fun readBatch(s: EcuBus, pids: List<Int>): Boolean {
        val r = s.exec(PidBatch.command(pids), effective.timeoutMs)
        val m = if (r.isOk) PidBatch.parse(r.lines, pids) else null
        if (m == null) {
            if (++batchFailures == BATCH_FAILURES_MAX) appendLog(tr("Združene poizvedbe: vozilo jih ne podpira – berem posamično", "Combined requests: not supported by the vehicle – reading one by one"))
            var any = false
            for (p in pids) any = readPid(s, p) || any
            return any
        }
        batchFailures = 0
        val t = r.sampleTimeNanos / 1e6
        var any = false
        for (p in pids) m[p]?.let { any = publishPid(p, it, t) || any }
        // PID, ki ga v skupnem odgovoru ni, preberi posamično (tam velja tudi pravilo skritih senzorjev)
        for (p in pids) if (p !in m) any = readPid(s, p) || any
        return any
    }

    private suspend fun readPid(s: EcuBus, pid: Int): Boolean {
        val defs = PidCatalog.forPid(pid)
        if (defs.isEmpty()) return false
        val useSuffix = effective.singleResponseSuffix && !suffixDisabled && pid != 0x01 && // stanje pošlje vsak krmilnik zase
            PidBatch.lengthOf(pid) != null // »en odgovor« pomeni en okvir: daljši odgovori bi se odrezali
        val r = s.exec(defs.first().command + if (useSuffix) "1" else "", effective.timeoutMs)
        if (r.status == ElmStatus.UNKNOWN_COMMAND && useSuffix) { suffixDisabled = true; return false }
        if (r.status == ElmStatus.NO_DATA) {
            // senzor, ki je v tej povezavi že poslal vrednost, obstaja: avto molči le začasno (kontakt, start-stop), zato se ne skrije
            if (defs.any { it.key in _values.value }) return false
            // po NO_DATA_LIMIT zaporednih NO DATA se senzor skrije in ne bere več (ne upočasnjuje ostalih)
            val n = (noData[pid] ?: 0) + 1
            noData[pid] = n
            if (n == NO_DATA_LIMIT) {
                _unavailable.update { u -> u + defs.map { it.key } }
                appendLog(tr("PID ${pid.hex()}: vozilo ne pošilja podatka – senzor skrit", "PID ${pid.hex()}: the vehicle sends no data – sensor hidden"))
            }
            return false
        }
        if (!r.isOk) return false
        val rows = ElmResponseParser.extractAll(r.lines, 0x41, pid)
        val data = (if (pid == 0x01) Readiness.merge(rows) else rows.firstOrNull()) ?: return false
        return publishPid(pid, data, r.sampleTimeNanos / 1e6)
    }

    /** Objavi vse vrednosti enega PID; false, če v odgovoru ni nobene uporabne. */
    private fun publishPid(pid: Int, data: IntArray, t: Double): Boolean {
        val defs = PidCatalog.forPid(pid)
        noData.remove(pid)
        var any = false
        val missing = mutableSetOf<Int>()
        for (def in defs) {
            val v = def.decodeOrNull(data)?.let { pidScale.apply(def.key, it) }
            if (v != null) { publish(def.key, v, t); any = true } else if (!def.isWaiting(data)) missing += def.key
        }
        // odgovor je prišel, a te vrednosti v njem ni (senzor ne obstaja) → skrij jo na seznamih
        if (any && missing.isNotEmpty() && !_unavailable.value.containsAll(missing)) _unavailable.update { it + missing }
        if (!any) return false
        val v = _values.value[pid]?.value ?: return true
        if (pid == PidKeys.SPEED) {
            _speed.tryEmit(SpeedSample(t, v))
            speedLock.withLock {
                speedTimes.addLast(t)
                while (speedTimes.isNotEmpty() && speedTimes.first() < t - 5_000) speedTimes.removeFirst()
            }
        }
        return true
    }

    private suspend fun readVoltage(s: EcuBus) {
        val r = s.exec("ATRV", 1_500)
        val v = r.lines.firstNotNullOfOrNull { Regex("(\\d+[.,]\\d+)").find(it)?.groupValues?.get(1) }
            ?.replace(',', '.')?.toDoubleOrNull() ?: return
        publish(PidKeys.ADAPTER_VOLTAGE, v, r.sampleTimeNanos / 1e6)
    }

    private fun publish(key: Int, v: Double, t: Double) {
        val h = histories.getOrPut(key) { SeriesHistory() }
        historyLock.withLock { h.add(Sample(t, v)) }
        _values.update { m ->
            val old = m[key]
            m + (key to LiveValue(key, v, t, minOf(old?.min ?: v, v), maxOf(old?.max ?: v, v)))
        }
        if (key == PidKeys.RELATIVE_PEDAL || key == PidKeys.PEDAL && PidKeys.RELATIVE_PEDAL !in _values.value) historyLock.withLock {
            dyno.pedal(t, if (key == PidKeys.PEDAL) DynoRecorder.fullPedal(null, v) else DynoRecorder.fullPedal(v, null))
        }
        if (key == PidKeys.ACTUAL_TORQUE || key == PidKeys.RPM_PID) derive(key)
    }

    // ------------------------------------------------------------- navor in moč motorja (FS-NAV-01, izračun)

    private val dyno = DynoRecorder()
    private var shownPowerMs = 0.0
    private val _peak = MutableStateFlow<EnginePeak?>(null)
    /** največja moč in navor v tej povezavi (ali od »Ponastavi«) */
    val peak: StateFlow<EnginePeak?> = _peak.asStateFlow()

    /** pari vrtljaji–navor–moč za graf (zadnja ura); pri vsakem je čas, da se lahko riše tudi skozi čas */
    fun dynoPoints(windowMs: Double): List<DynoPoint> {
        val from = nanoTime() / 1e6 - windowMs
        return historyLock.withLock { dyno.points(from) }
    }

    /** Toyotin hibrid nima prestav: vrtljaje motorja izbira elektronika, zato poteg po vrtljajih ne pokaže zmogljivosti. */
    val gearless: Boolean get() = hybridReader.hvChoice?.toyota == true && hybridReader.data.value?.responding == true

    /** krivulja najboljšega potega v eni prestavi (FS-NAV-05); null = takega potega še ni bilo */
    fun dynoPull(): DynoPull? = if (gearless) null else historyLock.withLock { dyno.pull }

    /** najvišje potrjene vrednosti po vrtljajih pri katerem koli plinu (FS-NAV-06) – prikaz, dokler ni pravega potega */
    fun dynoHighest(): DynoHighest = historyLock.withLock { dyno.highest }

    /** začetek beleženja = ključ zapisa (0 = še ni podatkov); en sam za motor in električni del */
    private var powerStartMs = 0L
    private var powerNet = false

    fun resetPeaks() { historyLock.withLock { _peak.value = null; dyno.reset(); powerStartMs = 0L }; hybridPower.reset() }

    /** Največji navor in moč s krivuljo od povezave ali zadnje ponastavitve (FS-NAV-02); null = še ni podatkov. */
    fun powerSession(): PowerRecord? {
        val electric = hybridPower.electric(); val combined = hybridPower.combined()
        val pull = dynoPull()
        return historyLock.withLock {
            val p = _peak.value
            if (p == null && electric == null) return@withLock null
            if (powerStartMs == 0L) powerStartMs = currentTimeMillis()
            PowerRecord(powerStartMs, p?.kw ?: 0.0, p?.kwRpm ?: 0.0, p?.nm ?: 0.0, p?.nmRpm ?: 0.0,
                p == null || powerNet, if (p == null) emptyList() else pull?.curve.orEmpty(), electric, combined, checked = true, fullThrottle = pull?.fullThrottle == true)
        }
    }

    /**
     * Navor = (dejanski % − trenje %) × referenčni navor / 100 (SAE J1979 PID 62, 8E, 63); moč = navor × vrtljaji / 9549,3.
     * Za graf po vrtljajih in rekord skrbi [DynoRecorder]: vrtljaji, preračunani na trenutek navora, in trenje, staro največ
     * [FRICTION_FRESH_MS] (z vrtljaji hitro narašča). Trenutna številka na zaslonu sme biti iz nekoliko starejših vrednosti.
     * Če vozilo trenje podpira, a vrednosti (še) ni, se ne računa – sicer bi se mešale vrednosti s trenjem in brez.
     */
    private fun derive(key: Int) {
        val m = _values.value
        val pct = m[PidKeys.ACTUAL_TORQUE]
        val ref = m[PidKeys.REFERENCE_TORQUE]?.value?.takeIf { it > 0 }
        val rpm = m[PidKeys.RPM_PID]
        val hasFriction = PidKeys.FRICTION_TORQUE in _supported.value && PidKeys.FRICTION_TORQUE !in _unavailable.value
        val friction = m[PidKeys.FRICTION_TORQUE]?.takeIf { pct != null && pct.timeMs - it.timeMs < 30_000 }
        val nm = if (pct == null || ref == null || friction == null && hasFriction) null else (pct.value - (friction?.value ?: 0.0)) * ref / 100
        val point = historyLock.withLock {
            val p = when {
                key == PidKeys.RPM_PID -> dyno.rpm(rpm!!.timeMs, rpm.value)
                nm == null || friction != null && pct!!.timeMs - friction.timeMs > FRICTION_FRESH_MS -> null
                else -> dyno.torque(pct!!.timeMs, nm)
            }
            if (p != null) {
                if (powerStartMs == 0L) powerStartMs = currentTimeMillis()
                powerNet = friction != null
                if (dyno.peak != _peak.value) _peak.value = dyno.peak
            }
            p
        }
        if (nm == null || pct == null) return
        if (key == PidKeys.ACTUAL_TORQUE) publish(PidKeys.ENGINE_TORQUE, nm, pct.timeMs)
        if (point != null) {
            shownPowerMs = point.timeMs
            publish(PidKeys.ENGINE_POWER, point.kw, point.timeMs)
            hybridPower.addEngine(point.timeMs, point.kw)
        } else if (key == PidKeys.RPM_PID && pct.timeMs > shownPowerMs && abs(rpm!!.timeMs - pct.timeMs) < 1_500) {
            shownPowerMs = pct.timeMs
            publish(PidKeys.ENGINE_POWER, nm * rpm.value / 9549.3, pct.timeMs)
        }
    }

    private fun publishStats() {
        val snap = stats.snapshot()
        val hz = speedLock.withLock {
            if (speedTimes.size < 2) 0.0 else (speedTimes.size - 1) * 1000.0 / (speedTimes.last() - speedTimes.first())
        }
        _diagnostics.update { it.copy(avgResponseMs = snap.avgResponseMs, ok = snap.ok, failed = snap.failed, speedHz = hz) }
    }

    private fun appendLog(line: String) {
        _log.update { (it + line).takeLast(60) }
    }

    companion object {
        /** koliko zaporednih NO DATA, preden se senzor skrije */
        const val NO_DATA_LIMIT = 5

        const val CHARTED_INTERVAL_MS = 2_500.0
        /** »Beri vse«: vsak senzor približno na 3 s, največ 4 dodatni na krog */
        const val READ_ALL_INTERVAL_MS = 3_000.0
        const val READ_ALL_PER_ROUND = 4
        const val ROUND_ROBIN_MS = 1_500.0
        const val FRICTION_FRESH_MS = 5_000.0
        const val MIN_DISCOVERY_V = 11.9
        const val CHARGING_V = 13.0
        /** beleženje navora v ozadju: presledek ob mirni vožnji in meja, od katere se bere vsak krog */
        const val TORQUE_IDLE_MS = 1_500.0
        const val TORQUE_PULL_PCT = 45.0
        /** električni del v ozadju: zahteva preklop naslova krmilnika, zato redkeje */
        const val ELECTRIC_IDLE_MS = 3_000.0
        const val BATCH_FAILURES_MAX = 3
        /** vrtljaji, hitrost in napetost za samodejno prekinitev se obnovijo vsaj tako pogosto */
        const val ALIVE_MS = 15_000.0
        const val DISCOVERY_ALIVE_MS = 2_000.0
        const val DISCOVERY_FRESH_MS = 8_000.0
        /** najnižja napetost za zapis kodiranja */
        const val MIN_CODING_V = 12.0
        const val RECONNECT_MAX = 5
        const val RECONNECT_DELAY_MS = 1_500L
    }
}
