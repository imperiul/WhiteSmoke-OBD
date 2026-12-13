package si.whitesmoke.obd.obd


import si.whitesmoke.obd.i18n.tr
import kotlin.concurrent.Volatile
import si.whitesmoke.obd.platform.Lock
import si.whitesmoke.obd.platform.withLock
import si.whitesmoke.obd.platform.concurrentMap
import si.whitesmoke.obd.platform.hex
import si.whitesmoke.obd.platform.nanoTime

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import si.whitesmoke.obd.obd.elm.ClearPermit
import si.whitesmoke.obd.obd.elm.CommandPolicy
import si.whitesmoke.obd.obd.elm.Elm327Initializer
import si.whitesmoke.obd.obd.elm.Elm327Session
import si.whitesmoke.obd.obd.elm.ElmInfo
import si.whitesmoke.obd.obd.elm.ElmReply
import si.whitesmoke.obd.obd.elm.ElmResponseParser
import si.whitesmoke.obd.obd.elm.ElmStatus
import si.whitesmoke.obd.obd.elm.LinkStats
import si.whitesmoke.obd.obd.pid.DtcDecoder
import si.whitesmoke.obd.obd.pid.PidCatalog
import si.whitesmoke.obd.obd.pid.PidKeys
import si.whitesmoke.obd.obd.pid.PidBatch
import si.whitesmoke.obd.obd.pid.SupportedPids
import si.whitesmoke.obd.obd.transport.ObdTransport
import si.whitesmoke.obd.obd.monitor.MonitorResult
import si.whitesmoke.obd.obd.monitor.MonitorTests
import si.whitesmoke.obd.obd.vin.EcuInfo
import si.whitesmoke.obd.obd.vin.VinDecoder
import si.whitesmoke.obd.i18n.L
import si.whitesmoke.obd.obd.vin.VinInfo
import si.whitesmoke.obd.sim.SimulatedElm327Transport
import si.whitesmoke.obd.sim.VehicleSimulator
import si.whitesmoke.obd.obd.toyota.HybridData
import si.whitesmoke.obd.obd.toyota.ToyotaEcu
import si.whitesmoke.obd.obd.toyota.ToyotaHybridCatalog
import si.whitesmoke.obd.obd.toyota.ToyotaHybridDecoder
import kotlinx.coroutines.sync.withLock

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
    data class Codes(val codes: List<String>, val method: Method) : EcuDtc
    /** krmilnik se ni odzval (vozilo ga nima ali adapter naslova ne podpira) */
    data object NoResponse : EcuDtc
}

sealed interface DtcResult {
    /** kode po vrstah; [unsupported] = vrste, ki jih vozilo ali adapter ne podpira (npr. 0A pri starejših vozilih) */
    data class Codes(val byKind: Map<DtcKind, List<String>>, val unsupported: Set<DtcKind> = emptySet()) : DtcResult {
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
    private var session: Elm327Session? = null
    private var info: ElmInfo? = null
    private val stats = LinkStats()

    @Volatile var profile: PollingProfile = PollingProfile.ECONOMY

    /** zmogljiv adapter (OBDLink …) vedno deluje v hitrem načinu; izbira v Nastavitvah velja za navadne in klone */
    private val effective: PollingProfile get() = if (info?.capable == true) PollingProfile.FAST else profile

    private val _state = MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)
    val state: StateFlow<ConnectionState> = _state.asStateFlow()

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

    /** podatki o krmilniku motorja (Mode 09: ime, kalibracija, CVN) */
    private val _ecu = MutableStateFlow<EcuInfo?>(null)
    val ecu: StateFlow<EcuInfo?> = _ecu.asStateFlow()

    /** zadnji rezultati samopreverjanj (Mode 06) */
    private val _readiness = MutableStateFlow<si.whitesmoke.obd.obd.monitor.Readiness?>(null)
    val readiness: StateFlow<si.whitesmoke.obd.obd.monitor.Readiness?> = _readiness.asStateFlow()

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

    /** Senzorji, katerih graf naj teče naprej tudi izven zaslona (kartice prve strani). */
    fun setCharted(keys: Set<Int>) { charted = keys }

    /** Vrednost iz telefona (GPS, FS-GPS-01): samo v pomnilniku za prikaz v živo, nikoli se ne shrani. */
    fun publishLocal(key: Int, v: Double) = publish(key, v, nanoTime() / 1e6)

    /** Med meritvijo se hitrost bere pogosteje (vsak drugi ukaz). */
    fun setSpeedPriority(on: Boolean) { speedPriority = on }

    fun connectDemo() {
        val t = SimulatedElm327Transport()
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
        _monitor.value = null
        _readiness.value = null
        _hybrid.value = null
        _ecuCodes.value = emptyMap()
        _freeze.value = null
        clearHybrid()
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
                val s = Elm327Session(t, stats) { line -> appendLog(line) }
                session = s
                val i = Elm327Initializer(s) { step -> _state.value = ConnectionState.Connecting(step) }
                    .initialize(effective.optionalAtCommands)
                info = i
                _supported.value = i.supported
                _diagnostics.update {
                    it.copy(elmVersion = listOfNotNull(i.device, i.stnChip).joinToString(" · ").ifEmpty { i.version }, capable = i.capable, protocol = i.protocolName, supportedCount = i.supported.size,
                        skippedCommands = i.skippedCommands)
                }
                readVin(s)
                readEcuInfo(s)
                _state.value = ConnectionState.Connected(t.label, demo)
                wasConnected = true
                attempt = 0
                pollLoop(s)
                return@launch
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                runCatching { t.close() }
                session = null
                // samo prekinjena povezava, ki je že delovala; neuspel prvi poskus uporabnik ponovi sam
                val next = if (wasConnected && attempt < RECONNECT_MAX) {
                    attempt++
                    appendLog(tr("Povezava prekinjena (${e.message}) – poskus $attempt/$RECONNECT_MAX", "Connection lost (${e.message}) – attempt $attempt/$RECONNECT_MAX"))
                    _state.value = ConnectionState.Connecting("${t.label} · $attempt/$RECONNECT_MAX")
                    delay(RECONNECT_DELAY_MS * attempt)
                    reopen?.invoke()
                } else null
                if (next == null) {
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
        session = null
        _state.value = ConnectionState.Disconnected
    }

    /**
     * Pasivno branje napak: shranjene (03), čakajoče (07) in trajne (0A; odločitev 7. 12. 2026). Brisanja ni.
     * 03 je obvezen; 07 in 0A sta neobvezna – če ju vozilo ali poceni klon ne podpira, se to le zabeleži.
     */
    suspend fun readCodes(): DtcResult {
        val s = session ?: return DtcResult.Failed(tr("Ni povezave.", "Not connected."))
        val byKind = mutableMapOf<DtcKind, List<String>>()
        val unsupported = mutableSetOf<DtcKind>()
        for (kind in DtcKind.entries) {
            val r = exec(s, kind.mode, 5_000)
            when (r.status) {
                ElmStatus.OK -> byKind[kind] = DtcDecoder.decode(ElmResponseParser.allBytes(r.lines), info?.isCan ?: true, kind.responseByte)
                ElmStatus.NO_DATA -> byKind[kind] = emptyList()
                else -> if (kind == DtcKind.STORED) {
                    val failed = DtcResult.Failed(r.status.name)
                    _dtc.value = failed
                    return failed
                } else unsupported += kind
            }
        }
        val result = DtcResult.Codes(byKind, unsupported)
        _dtc.value = result
        return result
    }

    /**
     * Brisanje napak OBD (Mode 04, FS-DTC-09, odločitev lastnika 7. 12. 2026): pokliče se šele po dvojni potrditvi v
     * vmesniku. Izbriše shranjene in čakajoče napake ter zamrznjene podatke krmilnikov motorja (in menjalnika), ugasne
     * lučko MIL in ponastavi samopreverjanja. Trajnih napak (0A) ne izbriše. Ne popravi vzroka.
     */
    suspend fun clearCodes(): ClearResult {
        val s = session ?: return ClearResult.NotConnected
        val r = runCatching { exec(s, CommandPolicy.CLEAR_CODES, 10_000, ClearPermit()) }.getOrElse { return ClearResult.Failed(it.message ?: "") }
        val rows = r.lines.map { it.uppercase().replace(Regex("[^0-9A-F]"), "").replace(Regex("^[0-9A-F]{3}(?=44|7F)"), "") }
        val refused = rows.firstOrNull { it.contains("7F04") }
        val result = when {
            rows.any { it.startsWith("44") } -> ClearResult.Cleared // vsaj en krmilnik je izbrisal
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
    suspend fun readReadiness(): si.whitesmoke.obd.obd.monitor.Readiness? {
        val s = session ?: return null
        val r = runCatching { exec(s, "0101", 3_000) }.getOrNull()?.takeIf { it.isOk } ?: return null
        val d = ElmResponseParser.extractMode01(r.lines, 0x01) ?: return null
        return si.whitesmoke.obd.obd.monitor.Readiness.decode(d).also { _readiness.value = it }
    }

    /**
     * Samopreverjanja krmilnika (Mode 06, FS-M06-01, odločitev lastnika 7. 12. 2026): najprej podprti nadzorniki
     * (0600, 0620 …), nato rezultati vsakega. Samo branje. Starejši (ne-CAN) zapis ni podprt.
     */
    suspend fun readMonitorTests(): MonitorResult {
        val s = session ?: return MonitorResult.Failed(tr("Ni povezave.", "Not connected.")).also { _monitor.value = it }
        if (info?.isCan == false) {
            return MonitorResult.NotSupported(L(
                "Samopreverjanja aplikacija bere pri vozilih s protokolom CAN (večina od leta 2008). To vozilo uporablja starejši protokol.",
                "Self-tests are read on CAN vehicles (most from 2008 on). This vehicle uses an older protocol.",
            )).also { _monitor.value = it }
        }
        val mids = mutableSetOf<Int>()
        for (base in MonitorTests.RANGES) {
            val r = exec(s, "06" + base.hex(), 3_000)
            if (!r.isOk) break
            val found = MonitorTests.supported(base, ElmResponseParser.frameBytes(r.lines))
            if (found.isEmpty()) break
            mids += found
            if ((base + 0x20) !in found) break
        }
        val wanted = mids.filter { it % 0x20 != 0 }.sorted()
        if (wanted.isEmpty()) {
            return MonitorResult.NotSupported(L(
                "Vozilo ne sporoča rezultatov samopreverjanj (Mode 06).", "The vehicle does not report self-test results (Mode 06).",
            )).also { _monitor.value = it }
        }
        val tests = wanted.flatMap { mid ->
            val r = exec(s, "06" + mid.hex(), 3_000)
            if (r.isOk) MonitorTests.parse(ElmResponseParser.frameBytes(r.lines)).filter { it.mid == mid } else emptyList()
        }
        val result = MonitorResult.Tests(tests)
        _monitor.value = result
        appendLog(tr("Mode 06: ${tests.size} preizkusov, ${tests.count { !it.passed }} izven razpona", "Mode 06: ${tests.size} tests, ${tests.count { !it.passed }} out of range"))
        return result
    }

    /** Ime krmilnika, kalibracija in CVN (Mode 09). Neuspeh ni napaka – mnoga vozila tega ne pošljejo. */
    private suspend fun readEcuInfo(s: Elm327Session) {
        var name: String? = null
        var cal = emptyList<String>()
        var cvn = emptyList<String>()
        runCatching { exec(s, "090A", 3_000) }.getOrNull()?.takeIf { it.isOk }?.let { name = EcuInfo.ecuName(ElmResponseParser.frameBytes(it.lines)) }
        runCatching { exec(s, "0904", 3_000) }.getOrNull()?.takeIf { it.isOk }?.let { cal = EcuInfo.ascii(ElmResponseParser.frameBytes(it.lines), 0x04, 16) }
        runCatching { exec(s, "0906", 3_000) }.getOrNull()?.takeIf { it.isOk }?.let { cvn = EcuInfo.cvn(ElmResponseParser.frameBytes(it.lines)) }
        val e = EcuInfo(name, cal, cvn)
        if (!e.isEmpty) _ecu.value = e
    }

    private val _freeze = MutableStateFlow<FreezeFrame?>(null)
    /** zadnja prebrana zamrznjena slika (null = še ni prebrana) */
    val freezeFrame: StateFlow<FreezeFrame?> = _freeze.asStateFlow()

    /** Zamrznjena slika ob napaki (Mode 02, okvir 0). Prazna, če je vozilo nima. */
    suspend fun readFreezeFrame(): FreezeFrame? {
        val s = session ?: return null
        suspend fun frame(pid: Int): IntArray? = runCatching { exec(s, "02" + pid.hex() + "00", 2_000) }.getOrNull()
            ?.takeIf { it.isOk }?.let { FreezeFrame.payload(ElmResponseParser.frameBytes(it.lines), pid) }
        val pids = mutableSetOf<Int>()
        for (base in listOf(0x00, 0x20, 0x40, 0x60)) {
            val m = frame(base)?.takeIf { it.size >= 4 }?.copyOf(4) ?: break
            pids += SupportedPids.decode(base, m)
            if (!SupportedPids.hasNext(base, pids)) break
        }
        val code = if (0x02 in pids) frame(0x02)?.takeIf { it.size >= 2 && (it[0] != 0 || it[1] != 0) }?.let { DtcDecoder.code(it[0], it[1]) } else null
        val values = pids.filter { it % 0x20 != 0 && it > 0x02 }.sorted().flatMap { pid -> frame(pid)?.let { FreezeFrame.decode(pid, it) }.orEmpty() }
        // brez sprožilne kode slika ni veljavna (krmilnik vrača ničle)
        return FreezeFrame(code, if (0x02 in pids && code == null) emptyList() else values).also { _freeze.value = it }
    }

    /** Branje VIN (ukaz 0902, dovoljen 6. 12. 2026). Neuspeh ni napaka – mnoga starejša vozila VIN ne pošljejo. */
    private suspend fun readVin(s: Elm327Session) {
        val r = runCatching { exec(s, "0902", 5_000) }.getOrNull() ?: return
        if (r.status != ElmStatus.OK) return
        val vin = VinDecoder.parseResponse(r.lines) ?: return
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

    // ------------------------------------------------------------------------- Toyota / Lexus (FS-TOY, 8. 12. 2026)

    /**
     * Vse poizvedbe na privzetem naslovu gredo skozi [exec], izbira drugega krmilnika ([withEcu]) pa zaklene vodilo
     * za ves čas – tako se standardna poizvedba nikoli ne pošlje drugemu krmilniku (CommandPolicy bi jo tudi zavrnila).
     */
    private val busLock = kotlinx.coroutines.sync.Mutex()

    private suspend fun exec(s: Elm327Session, command: String, timeoutMs: Long, permit: ClearPermit? = null) =
        busLock.withLock { s.execute(command, timeoutMs, permit) }

    /** Ali vozilo uporablja 11-bitni CAN – le tam se krmilniki naslavljajo z ATSH (Toyota od ~2008). */
    val canAddressEcus: Boolean get() = info?.protocolCode in setOf("6", "8")

    private val _hybrid = MutableStateFlow<HybridData?>(null)
    /** zadnji podatki hibridnega sistema (null = še nič prebrano) */
    val hybrid: StateFlow<HybridData?> = _hybrid.asStateFlow()

    private val hybridOwners = concurrentMap<String, Boolean>()
    private val hybridDemand: Boolean get() = hybridOwners.isNotEmpty()
    private var lastHybridMs = 0.0
    private var lastHybridSlowMs = 0.0
    private val resistance = si.whitesmoke.obd.obd.toyota.BatteryResistance()
    private val hybridMisses = concurrentMap<Int, Int>()

    /** Zaslon Hibrid sporoči, da prikazuje podatke (bere se samo prikazano – FS-ELM-05). */
    fun setHybridDemand(owner: String, on: Boolean) { if (on) hybridOwners[owner] = true else hybridOwners.remove(owner) }

    private val _ecuCodes = MutableStateFlow<Map<ToyotaEcu, EcuDtc>>(emptyMap())
    /** napake drugih krmilnikov (ABS/VSC, zračne blazine, hibrid …) – zadnje branje */
    val ecuCodes: StateFlow<Map<ToyotaEcu, EcuDtc>> = _ecuCodes.asStateFlow()

    /**
     * Izbere krmilnik (ATSH + ATCRA), izvede [block] in se vrne na privzeti naslov. Če adapter naslova ne potrdi,
     * se ne pošlje nič in vrne null.
     */
    private suspend fun <T> withEcu(s: Elm327Session, ecu: ToyotaEcu, block: suspend () -> T): T? = busLock.withLock {
        try {
            s.execute("ATSH" + ecu.tx, 1_500)
            if (s.header != ecu.tx) return@withLock null
            s.execute("ATCRA" + ecu.rx, 1_500) // filter odgovorov; kloni brez podpore vrnejo "?" – ni nujen
            block()
        } finally {
            restoreHeader(s)
        }
    }

    private suspend fun restoreHeader(s: Elm327Session) {
        runCatching { s.execute("ATAR", 1_000) }
        val wide = info?.protocolCode == "7" || info?.protocolCode == "9"
        runCatching { s.execute("ATSH" + if (wide) CommandPolicy.DEFAULT_HEADER_29 else CommandPolicy.DEFAULT_HEADER, 1_500) }
        if (s.header != null) {
            // adapter ni potrdil vrnitve – ponastavitev in osnovne nastavitve (kot ob povezavi)
            appendLog(tr("Naslov ni potrjen – ponastavitev vmesnika", "Address not confirmed – resetting the adapter"))
            runCatching { s.execute("ATZ", 3_000) }
            delay(300)
            for (c in listOf("ATE0", "ATL0", "ATS0", "ATH0", "ATSP0")) runCatching { s.execute(c, 1_500) }
        }
    }

    // ---------------------------------------------------------------- druge znamke: električna in hibridna (FS-EV)

    @Volatile private var hvChoice: si.whitesmoke.obd.obd.ev.HvChoice? = null
    @Volatile private var hvActive: si.whitesmoke.obd.obd.ev.HvVariant? = null
    private val hvMisses = concurrentMap<String, Int>()
    private val hvSign = si.whitesmoke.obd.obd.ev.CurrentSign()
    private var hvNextProbeMs = 0.0

    /** Katera znamka in pogon se berejo (izbere vmesnik po profilu vozila, [si.whitesmoke.obd.obd.ev.HvChooser]). */
    fun setHybridChoice(c: si.whitesmoke.obd.obd.ev.HvChoice?) {
        if (c == hvChoice) return
        hvChoice = c
        _hybrid.value = null
        clearHybrid()
    }

    private fun clearHybrid() {
        hybridMisses.clear(); resistance.clear(); hvMisses.clear(); hvSign.clear()
        hvActive = null; hvNextProbeMs = 0.0; lastHybridSlowMs = 0.0
    }

    /** Ali se napredni podatki pri tem vozilu sploh lahko berejo (druge znamke: vsak CAN, Toyota: 11-bitni). */
    val canReadHybrid: Boolean get() = if (hvChoice?.toyota != false) canAddressEcus else info?.isCan == true

    /**
     * Kot [withEcu], za krmilnike iz HvCatalog: po potrebi še protokol (11/29 bitov), prednost naslova in potrditev
     * večokvirnih odgovorov. Vse so nastavitve adapterja; na koncu se vrnejo na prejšnje.
     */
    private suspend fun <T> withHvEcu(s: Elm327Session, ecu: si.whitesmoke.obd.obd.ev.HvEcu?, block: suspend () -> T): T? = busLock.withLock {
        if (ecu == null) return@withLock block() // standardni PID-i na privzetem naslovu
        val code = info?.protocolCode
        val switch = ecu.extended != (code == "7" || code == "9")
        fun ok(r: ElmReply) = r.lines.any { it.trim().equals("OK", true) }
        var flow = false
        try {
            if (switch && !ok(s.execute(if (ecu.extended) "ATSP7" else "ATSP6", 1_500))) return@withLock null
            if (ecu.priority != null && !ok(s.execute("ATCP" + ecu.priority, 1_500))) return@withLock null
            s.execute("ATSH" + ecu.header, 1_500)
            if (s.header != ecu.header) return@withLock null
            s.execute("ATCRA" + ecu.rx, 1_500)
            if (ecu.flow) {
                // brez potrditve pošlje krmilnik le prvi okvir; če je adapter ne zna, delajo vsaj kratki odgovori
                flow = ok(s.execute("ATFCSH" + ecu.header, 1_000)) && ok(s.execute("ATFCSD300000", 1_000)) && ok(s.execute("ATFCSM1", 1_000))
            }
            block()
        } finally {
            if (flow) runCatching { s.execute("ATFCSM0", 1_000) }
            if (ecu.priority != null && ecu.priority != "18") runCatching { s.execute("ATCP18", 1_000) }
            if (switch && code != null) runCatching { s.execute("ATSP$code", 1_500) }
            restoreHeader(s)
        }
    }

    /** Prebere [commands] (združene po krmilnikih) in vpiše vrednosti v [start]. */
    private suspend fun readHv(
        s: Elm327Session, v: si.whitesmoke.obd.obd.ev.HvVariant, commands: List<si.whitesmoke.obd.obd.ev.HvCommand>, start: HybridData,
    ): HybridData {
        var d = start
        for ((ecu, list) in commands.groupBy { it.ecu }) {
            val todo = list.filter { (hvMisses[v.id + it.cmd + ecu?.header] ?: 0) < NO_DATA_LIMIT && (ecu != null || it.cmd.drop(2).toInt(16) in _supported.value) }
            if (todo.isEmpty()) continue
            withHvEcu(s, ecu) {
                for (c in todo) {
                    val key = v.id + c.cmd + ecu?.header
                    val r = s.execute(c.cmd, if (c.cells != null) 2_000 else 1_200)
                    val p = si.whitesmoke.obd.obd.ev.HvDecoder.payload(r.lines, c.cmd)
                    if (p != null) {
                        d = si.whitesmoke.obd.obd.ev.HvDecoder.apply(d, v, c, p)
                        hvMisses.remove(key)
                        continue
                    }
                    val nrc = ToyotaHybridDecoder.negative(ElmResponseParser.frameBytes(r.lines), c.cmd.take(2).toInt(16))
                    val known = nrc == 0x11 || nrc == 0x12 || nrc == 0x31
                    hvMisses[key] = if (known) NO_DATA_LIMIT else (hvMisses[key] ?: 0) + 1
                }
            }
        }
        return d
    }

    /** Po vrsti preizkusi znane zapise izbrane znamke; obvelja prvi, ki vrne smiselno napetost ali napolnjenost. */
    private suspend fun probeHv(s: Elm327Session, choice: si.whitesmoke.obd.obd.ev.HvChoice) {
        for (v in choice.variants) {
            if (hvChoice != choice) return
            // dve osnovni poizvedbi zadoščata za prepoznavo
            val d = readHv(s, v, v.fast.take(2), HybridData())
            if (si.whitesmoke.obd.obd.ev.HvDecoder.confirms(d)) {
                hvMisses.clear()
                hvActive = v
                _hybrid.value = d.copy(variant = v.id, responding = true)
                appendLog(tr("Baterija: odgovoril je zapis ${v.id}", "Battery: format ${v.id} answered"))
                return
            }
        }
        hvMisses.clear()
        hvNextProbeMs = nanoTime() / 1e6 + HV_PROBE_RETRY_MS
        appendLog(tr("Baterija: znani zapisi (${choice.variants.joinToString { it.id }}) ne vrnejo podatkov", "Battery: known formats (${choice.variants.joinToString { it.id }}) return no data"))
        _hybrid.value = HybridData(noResponse = true)
    }

    private suspend fun pollHv(s: Elm327Session, choice: si.whitesmoke.obd.obd.ev.HvChoice) {
        val now = nanoTime() / 1e6
        if (now - lastHybridMs < HYBRID_INTERVAL_MS) return
        lastHybridMs = now
        val v = hvActive ?: run { if (now >= hvNextProbeMs) probeHv(s, choice); return }
        val slow = now - lastHybridSlowMs >= HYBRID_SLOW_MS
        if (slow) lastHybridSlowMs = now
        val before = (_hybrid.value ?: HybridData()).let { if (hvSign.inverted && it.hvCurrent != null) it.copy(hvCurrent = -it.hvCurrent) else it }
        var d = readHv(s, v, if (slow) v.commands else v.fast, before)
        val u = d.hvVoltage; val a = d.hvCurrent
        if (u != null && a != null) {
            val was = hvSign.inverted
            hvSign.add(u, a)
            if (was != hvSign.inverted) { resistance.clear(); appendLog(tr("Baterija: predznak toka popravljen po napetosti", "Battery: current sign corrected from the voltage")) }
            if (hvSign.inverted) d = d.copy(hvCurrent = -a)
            resistance.add(u, d.hvCurrent ?: a)
        }
        // vsi osnovni ukazi so utihnili (kontakt izključen, drugo vozilo) – ponovno prepoznavanje
        if (v.fast.all { (hvMisses[v.id + it.cmd + it.ecu?.header] ?: 0) >= NO_DATA_LIMIT }) {
            hvActive = null; hvMisses.clear(); hvNextProbeMs = now + HV_PROBE_RETRY_MS
            _hybrid.value = HybridData(noResponse = true)
            return
        }
        if (hvChoice == choice) _hybrid.value = d.copy(variant = v.id, responding = true, resistanceMilliOhm = resistance.milliOhm)
    }

    /** Zajem za razvijalca pri drugih znamkah (FS-EV-06): surovi odgovori vseh znanih zapisov izbrane znamke. */
    suspend fun captureHv(onProgress: (Int, Int) -> Unit = { _, _ -> }): String {
        val s = session ?: return ""
        val choice = hvChoice ?: return ""
        val sb = StringBuilder()
        sb.appendLine("WhiteSmoke OBD – ${choice.family.name} ${if (choice.electric) "EV" else "hybrid"} capture")
        sb.appendLine("adapter: ${info?.version} · protocol: ${info?.protocolCode} ${info?.protocolName} · active: ${hvActive?.id}")
        _vehicle.value?.let { sb.appendLine("vehicle: ${it.make ?: "?"} ${it.modelYear ?: ""}") }
        val total = choice.variants.sumOf { it.commands.size }
        var done = 0
        for (v in choice.variants) {
            sb.appendLine("== ${v.id}")
            for ((ecu, list) in v.commands.groupBy { it.ecu }) {
                val ok = withHvEcu(s, ecu) {
                    for (c in list) {
                        val r = s.execute(c.cmd, 2_000)
                        sb.appendLine("${ecu?.header ?: "OBD"} ${c.cmd}: " + if (r.status == ElmStatus.OK) r.lines.joinToString(" | ") else r.status.name)
                        onProgress(++done, total)
                    }
                }
                if (ok == null) { sb.appendLine("${ecu?.header}: not confirmed by the adapter"); done += list.size }
            }
        }
        return sb.toString()
    }

    private suspend fun pollHybrid(s: Elm327Session) {
        hvChoice?.let { if (!it.toyota) { pollHv(s, it); return } }
        val now = nanoTime() / 1e6
        if (now - lastHybridMs < HYBRID_INTERVAL_MS) return
        lastHybridMs = now
        val slow = now - lastHybridSlowMs >= HYBRID_SLOW_MS
        if (slow) lastHybridSlowMs = now
        var d = _hybrid.value ?: HybridData()
        val unsupported = d.unsupported.toMutableSet()
        var responding = d.responding
        suspend fun read(did: Int, timeoutMs: Long) {
            if (did in unsupported) return
            val r = s.execute(ToyotaHybridCatalog.command(did), timeoutMs)
            val bytes = ElmResponseParser.frameBytes(r.lines)
            val p = ToyotaHybridDecoder.payload(bytes, did)
            if (p != null) {
                d = ToyotaHybridDecoder.apply(d, did, p)
                responding = true
                hybridMisses.remove(did)
                return
            }
            val nrc = ToyotaHybridDecoder.negative(bytes, 0x22)
            val misses = (hybridMisses[did] ?: 0) + 1
            hybridMisses[did] = misses
            // 11/12/31 = krmilnik identifikatorja ne pozna; po več zaporednih neuspehih se ne bere več
            if (nrc == 0x11 || nrc == 0x12 || nrc == 0x31 || misses >= NO_DATA_LIMIT) {
                unsupported += did
                appendLog(tr("Toyota ${did.hex(4)}: ni podatka – ne berem več", "Toyota ${did.hex(4)}: no data – no longer read"))
            }
        }
        withEcu(s, ToyotaEcu.HYBRID) {
            ToyotaHybridCatalog.fastHybrid.forEach { read(it, 1_000) }
            if (slow) ToyotaHybridCatalog.slowHybrid.forEach { read(it, 1_000) }
        }
        if (slow) withEcu(s, ToyotaEcu.BATTERY) { ToyotaHybridCatalog.slowBattery.forEach { read(it, 2_000) } }
        val u = d.hvVoltage; val a = d.hvCurrent
        if (u != null && a != null) resistance.add(u, a)
        _hybrid.value = d.copy(unsupported = unsupported, responding = responding, resistanceMilliOhm = resistance.milliOhm)
    }

    /** Napake vseh znanih krmilnikov (samo branje): UDS 19 02, sicer KWP 13, sicer 03. */
    suspend fun readEcuCodes(onProgress: (ToyotaEcu) -> Unit = {}): Map<ToyotaEcu, EcuDtc> {
        val s = session ?: return emptyMap()
        if (!canAddressEcus) return emptyMap()
        val out = linkedMapOf<ToyotaEcu, EcuDtc>()
        for (ecu in ToyotaEcu.entries) {
            onProgress(ecu)
            out[ecu] = withEcu(s, ecu) { readOneEcu(s) } ?: EcuDtc.NoResponse
            _ecuCodes.value = out.toMap()
        }
        return out
    }

    private suspend fun readOneEcu(s: Elm327Session): EcuDtc {
        val uds = ElmResponseParser.frameBytes(s.execute("19020D", 2_000).lines)
        ToyotaHybridDecoder.udsCodes(uds)?.let { return EcuDtc.Codes(it, EcuDtc.Method.UDS) }
        val kwp = ElmResponseParser.frameBytes(s.execute("13", 2_000).lines)
        ToyotaHybridDecoder.legacyCodes(kwp, 0x53)?.let { return EcuDtc.Codes(it, EcuDtc.Method.KWP) }
        val obd = ElmResponseParser.frameBytes(s.execute("03", 2_000).lines)
        ToyotaHybridDecoder.legacyCodes(obd, 0x43)?.let { return EcuDtc.Codes(it, EcuDtc.Method.OBD) }
        return EcuDtc.NoResponse
    }

    /**
     * Brisanje napak drugega krmilnika (odločitev lastnika 8. 12. 2026): le za [ToyotaEcu.clearAllowed], le po dvojni
     * potrditvi v vmesniku in le z ukazom, s katerim je krmilnik napake poslal (UDS 14, KWP 14 ali 04).
     */
    suspend fun clearEcuCodes(ecu: ToyotaEcu): ClearResult {
        val s = session ?: return ClearResult.NotConnected
        if (!ecu.clearAllowed) return ClearResult.Failed("—")
        val method = (_ecuCodes.value[ecu] as? EcuDtc.Codes)?.method ?: return ClearResult.Failed("—")
        val (cmd, ok, service) = when (method) {
            EcuDtc.Method.UDS -> Triple(CommandPolicy.CLEAR_UDS, 0x54, 0x14)
            EcuDtc.Method.KWP -> Triple(CommandPolicy.CLEAR_KWP, 0x54, 0x14)
            EcuDtc.Method.OBD -> Triple(CommandPolicy.CLEAR_CODES, 0x44, 0x04)
        }
        val result = withEcu(s, ecu) {
            val r = s.execute(cmd, 10_000, ClearPermit())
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
            val again = withEcu(s, ecu) { readOneEcu(s) } ?: EcuDtc.NoResponse
            _ecuCodes.update { it + (ecu to again) }
        }
        return result
    }

    /**
     * Zajem za razvijalca (FS-TOY-04): vsi dovoljeni identifikatorji obeh krmilnikov in napake, kot jih vrne vozilo –
     * besedilo za kopiranje. VIN ni vključen (le proizvajalec in letnik).
     */
    suspend fun captureToyota(onProgress: (Int, Int) -> Unit = { _, _ -> }): String {
        val s = session ?: return ""
        val sb = StringBuilder()
        sb.appendLine("WhiteSmoke OBD – Toyota capture")
        sb.appendLine("adapter: ${info?.version} · protocol: ${info?.protocolCode} ${info?.protocolName}")
        _vehicle.value?.let { sb.appendLine("vehicle: ${it.make ?: "?"} ${it.modelYear ?: ""}") }
        val total = ToyotaHybridCatalog.allowed.values.sumOf { it.size }
        var done = 0
        for ((ecu, dids) in ToyotaHybridCatalog.allowed) {
            sb.appendLine("== ${ecu.tx} → ${ecu.rx}")
            val ok = withEcu(s, ecu) {
                for (did in dids.sorted()) {
                    val r = s.execute(ToyotaHybridCatalog.command(did), 1_500)
                    if (r.status == ElmStatus.OK) sb.appendLine("22${did.hex(4)}: " + r.lines.joinToString(" | "))
                    else sb.appendLine("22${did.hex(4)}: ${r.status}")
                    onProgress(++done, total)
                }
            }
            if (ok == null) { sb.appendLine("ATSH ${ecu.tx}: not confirmed by the adapter"); done += dids.size }
        }
        _ecuCodes.value.forEach { (ecu, r) -> sb.appendLine("DTC ${ecu.tx}: $r") }
        return sb.toString()
    }

    // ------------------------------------------------------------------------------------------------ branje

    private suspend fun kotlinx.coroutines.CoroutineScope.pollLoop(s: Elm327Session) {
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
            // en dodaten senzor po vrsti (le, če je branje v ozadju dovoljeno)
            val extra = if (speedPriority || background.isEmpty() || nowMs - lastRoundRobinMs < ROUND_ROBIN_MS) emptyList() else {
                val rest = PidCatalog.displayable(sup).map { it.key }.filter {
                    it !in wanted && it !in due && it !in chartDue && !PidKeys.isGps(it) && it != PidKeys.ADAPTER_VOLTAGE && readable(it)
                }
                lastRoundRobinMs = nowMs
                if (rest.isEmpty()) emptyList() else listOf(rest[roundRobin++ % rest.size])
            }
            val keys = wanted.filter { readable(it) } + due + chartDue + extra
            if (PidKeys.ADAPTER_VOLTAGE in keys && nowMs - lastVoltageMs >= effective.voltageEveryMs) {
                readVoltage(s)
                lastVoltageMs = nowMs
                lastRead[PidKeys.ADAPTER_VOLTAGE] = nowMs
            }
            // več prikazanih vrednosti istega PID (npr. turbo A in B) = ena poizvedba
            val pids = keys.filter { it != PidKeys.ADAPTER_VOLTAGE }.mapNotNull { PidCatalog[it]?.pid }.distinct().toMutableList()
            (due + chartDue + extra).forEach { lastRead[it] = nowMs }
            if (speedPriority && PidKeys.SPEED in sup && PidKeys.SPEED !in pids) pids += PidKeys.SPEED
            if (pids.isEmpty()) {
                if (hybridDemand && canReadHybrid) { pollHybrid(s); delay(50) } else delay(300)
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
            if (hybridDemand && canReadHybrid && isActive) pollHybrid(s)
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
    private suspend fun readBatch(s: Elm327Session, pids: List<Int>): Boolean {
        val r = exec(s, PidBatch.command(pids), effective.timeoutMs)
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

    private suspend fun readPid(s: Elm327Session, pid: Int): Boolean {
        val defs = PidCatalog.forPid(pid)
        if (defs.isEmpty()) return false
        val useSuffix = effective.singleResponseSuffix && !suffixDisabled
        val r = exec(s, defs.first().command + if (useSuffix) "1" else "", effective.timeoutMs)
        if (r.status == ElmStatus.UNKNOWN_COMMAND && useSuffix) { suffixDisabled = true; return false }
        if (r.status == ElmStatus.NO_DATA) {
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
        val data = ElmResponseParser.extractMode01(r.lines, pid) ?: return false
        return publishPid(pid, data, r.sampleTimeNanos / 1e6)
    }

    /** Objavi vse vrednosti enega PID; false, če v odgovoru ni nobene uporabne. */
    private fun publishPid(pid: Int, data: IntArray, t: Double): Boolean {
        val defs = PidCatalog.forPid(pid)
        noData.remove(pid)
        var any = false
        val missing = mutableSetOf<Int>()
        for (def in defs) {
            val v = def.decodeOrNull(data)
            if (v != null) { publish(def.key, v, t); any = true } else missing += def.key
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

    private suspend fun readVoltage(s: Elm327Session) {
        val r = exec(s, "ATRV", 1_500)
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

        /** Toyota hibrid: hitri podatki največ vsakih 700 ms, počasni (temperature, celice) vsakih 5 s */
        const val HYBRID_INTERVAL_MS = 700.0
        const val HYBRID_SLOW_MS = 5_000.0
        /** kdaj se po neuspešnem prepoznavanju baterije poskusi znova */
        const val HV_PROBE_RETRY_MS = 30_000.0

        const val CHARTED_INTERVAL_MS = 2_500.0
        const val ROUND_ROBIN_MS = 1_500.0
        const val BATCH_FAILURES_MAX = 3
        const val RECONNECT_MAX = 5
        const val RECONNECT_DELAY_MS = 1_500L
    }
}
