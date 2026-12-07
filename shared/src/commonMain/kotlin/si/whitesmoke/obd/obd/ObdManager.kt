package si.whitesmoke.obd.obd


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
import si.whitesmoke.obd.obd.elm.ElmResponseParser
import si.whitesmoke.obd.obd.elm.ElmStatus
import si.whitesmoke.obd.obd.elm.LinkStats
import si.whitesmoke.obd.obd.pid.DtcDecoder
import si.whitesmoke.obd.obd.pid.PidCatalog
import si.whitesmoke.obd.obd.pid.PidKeys
import si.whitesmoke.obd.obd.transport.ObdTransport
import si.whitesmoke.obd.obd.monitor.MonitorResult
import si.whitesmoke.obd.obd.monitor.MonitorTests
import si.whitesmoke.obd.obd.vin.EcuInfo
import si.whitesmoke.obd.obd.vin.VinDecoder
import si.whitesmoke.obd.i18n.L
import si.whitesmoke.obd.obd.vin.VinInfo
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
)

/** Vrsta kode napake: shranjena (03), čakajoča (07 – še ni potrjena) ali trajna (0A – ne izgine z brisanjem). */
enum class DtcKind(val mode: String, val responseByte: Int) { STORED("03", 0x43), PENDING("07", 0x47), PERMANENT("0A", 0x4A) }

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
    private val histories = concurrentMap<Int, ArrayDeque<Sample>>()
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

    /** Vrednost iz telefona (GPS, FS-GPS-01): samo v pomnilniku za prikaz v živo, nikoli se ne shrani. */
    fun publishLocal(key: Int, v: Double) = publish(key, v, nanoTime() / 1e6)

    /** Med meritvijo se hitrost bere pogosteje (vsak drugi ukaz). */
    fun setSpeedPriority(on: Boolean) { speedPriority = on }

    fun connectDemo() {
        val t = SimulatedElm327Transport()
        demoVehicle = t.vehicle
        connect(t, demo = true)
    }

    fun connect(t: ObdTransport, demo: Boolean = false) {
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
        lastRead.clear()
        histories.clear()
        noData.clear()
        _diagnostics.value = Diagnostics()
        _state.value = ConnectionState.Connecting("…")
        job = scope.launch {
            try {
                _state.value = ConnectionState.Connecting(t.label)
                t.open()
                val s = Elm327Session(t, stats) { line -> appendLog(line) }
                session = s
                val i = Elm327Initializer(s) { step -> _state.value = ConnectionState.Connecting(step) }
                    .initialize(profile.optionalAtCommands)
                info = i
                _supported.value = i.supported
                _diagnostics.update {
                    it.copy(elmVersion = i.version, protocol = i.protocolName, supportedCount = i.supported.size,
                        skippedCommands = i.skippedCommands)
                }
                readVin(s)
                readEcuInfo(s)
                _state.value = ConnectionState.Connected(t.label, demo)
                pollLoop(s)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.value = ConnectionState.Failed(e.message ?: (e::class.simpleName ?: "Exception"))
                runCatching { t.close() }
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
        val s = session ?: return DtcResult.Failed("Ni povezave.")
        val byKind = mutableMapOf<DtcKind, List<String>>()
        val unsupported = mutableSetOf<DtcKind>()
        for (kind in DtcKind.entries) {
            val r = s.execute(kind.mode, 5_000)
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
        val r = runCatching { s.execute(CommandPolicy.CLEAR_CODES, 10_000, ClearPermit()) }.getOrElse { return ClearResult.Failed(it.message ?: "") }
        val rows = r.lines.map { it.uppercase().replace(Regex("[^0-9A-F]"), "").replace(Regex("^[0-9A-F]{3}(?=44|7F)"), "") }
        val refused = rows.firstOrNull { it.contains("7F04") }
        val result = when {
            rows.any { it.startsWith("44") } -> ClearResult.Cleared // vsaj en krmilnik je izbrisal
            refused != null -> ClearResult.Refused(refused.substringAfter("7F04").take(2))
            else -> ClearResult.Failed(r.status.name)
        }
        if (result == ClearResult.Cleared) {
            _readiness.value = null
            _monitor.value = null
            runCatching { readCodes() }
        }
        return result
    }

    /** Pripravljenost za tehnični pregled iz PID 0101 (FS-RDY-01, Mode 01 – samo branje). */
    suspend fun readReadiness(): si.whitesmoke.obd.obd.monitor.Readiness? {
        val s = session ?: return null
        val r = runCatching { s.execute("0101", 3_000) }.getOrNull()?.takeIf { it.isOk } ?: return null
        val d = ElmResponseParser.extractMode01(r.lines, 0x01) ?: return null
        return si.whitesmoke.obd.obd.monitor.Readiness.decode(d).also { _readiness.value = it }
    }

    /**
     * Samopreverjanja krmilnika (Mode 06, FS-M06-01, odločitev lastnika 7. 12. 2026): najprej podprti nadzorniki
     * (0600, 0620 …), nato rezultati vsakega. Samo branje. Starejši (ne-CAN) zapis ni podprt.
     */
    suspend fun readMonitorTests(): MonitorResult {
        val s = session ?: return MonitorResult.Failed("Ni povezave.").also { _monitor.value = it }
        if (info?.isCan == false) {
            return MonitorResult.NotSupported(L(
                "Samopreverjanja aplikacija bere pri vozilih s protokolom CAN (večina od leta 2008). To vozilo uporablja starejši protokol.",
                "Self-tests are read on CAN vehicles (most from 2008 on). This vehicle uses an older protocol.",
            )).also { _monitor.value = it }
        }
        val mids = mutableSetOf<Int>()
        for (base in MonitorTests.RANGES) {
            val r = s.execute("06" + base.hex(), 3_000)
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
            val r = s.execute("06" + mid.hex(), 3_000)
            if (r.isOk) MonitorTests.parse(ElmResponseParser.frameBytes(r.lines)).filter { it.mid == mid } else emptyList()
        }
        val result = MonitorResult.Tests(tests)
        _monitor.value = result
        appendLog("Mode 06: ${tests.size} preizkusov, ${tests.count { !it.passed }} izven razpona")
        return result
    }

    /** Ime krmilnika, kalibracija in CVN (Mode 09). Neuspeh ni napaka – mnoga vozila tega ne pošljejo. */
    private suspend fun readEcuInfo(s: Elm327Session) {
        var name: String? = null
        var cal = emptyList<String>()
        var cvn = emptyList<String>()
        runCatching { s.execute("090A", 3_000) }.getOrNull()?.takeIf { it.isOk }?.let { name = EcuInfo.ecuName(ElmResponseParser.frameBytes(it.lines)) }
        runCatching { s.execute("0904", 3_000) }.getOrNull()?.takeIf { it.isOk }?.let { cal = EcuInfo.ascii(ElmResponseParser.frameBytes(it.lines), 0x04, 16) }
        runCatching { s.execute("0906", 3_000) }.getOrNull()?.takeIf { it.isOk }?.let { cvn = EcuInfo.cvn(ElmResponseParser.frameBytes(it.lines)) }
        val e = EcuInfo(name, cal, cvn)
        if (!e.isEmpty) _ecu.value = e
    }

    /** Branje VIN (ukaz 0902, dovoljen 6. 12. 2026). Neuspeh ni napaka – mnoga starejša vozila VIN ne pošljejo. */
    private suspend fun readVin(s: Elm327Session) {
        val r = runCatching { s.execute("0902", 5_000) }.getOrNull() ?: return
        if (r.status != ElmStatus.OK) return
        val vin = VinDecoder.parseResponse(r.lines) ?: return
        _vehicle.value = VinDecoder.decode(vin)
        appendLog("VIN: $vin")
    }

    fun history(key: Int, windowMs: Double): List<Sample> {
        val h = histories[key] ?: return emptyList()
        historyLock.withLock {
            val last = h.lastOrNull()?.timeMs ?: return emptyList()
            return h.filter { it.timeMs >= last - windowMs }
        }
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
            val keys = wanted.filter { readable(it) } + due
            if (PidKeys.ADAPTER_VOLTAGE in keys && nowMs - lastVoltageMs >= profile.voltageEveryMs) {
                readVoltage(s)
                lastVoltageMs = nowMs
                lastRead[PidKeys.ADAPTER_VOLTAGE] = nowMs
            }
            // več prikazanih vrednosti istega PID (npr. turbo A in B) = ena poizvedba
            val pids = keys.filter { it != PidKeys.ADAPTER_VOLTAGE }.mapNotNull { PidCatalog[it]?.pid }.distinct().toMutableList()
            due.forEach { lastRead[it] = nowMs }
            if (speedPriority && PidKeys.SPEED in sup && PidKeys.SPEED !in pids) pids += PidKeys.SPEED
            if (pids.isEmpty()) { delay(300); publishStats(); continue }

            val cycle = if (speedPriority && pids.size > 1) {
                pids.filter { it != PidKeys.SPEED }.flatMap { listOf(PidKeys.SPEED, it) }
            } else pids

            for (pid in cycle) {
                if (!isActive) break
                val ok = readPid(s, pid)
                failures = if (ok) 0 else failures + 1
                if (profile.interCommandDelayMs > 0) delay(profile.interCommandDelayMs)
            }
            if (failures >= 12) {
                _diagnostics.update { it.copy(lastProblem = "Vozilo ne odgovarja na poizvedbe – je kontakt vključen?") }
                delay(1_000)
            } else if (failures == 0 && _diagnostics.value.lastProblem != null) {
                _diagnostics.update { it.copy(lastProblem = null) }
            }
            publishStats()
        }
    }

    private suspend fun readPid(s: Elm327Session, pid: Int): Boolean {
        val defs = PidCatalog.forPid(pid)
        if (defs.isEmpty()) return false
        val useSuffix = profile.singleResponseSuffix && !suffixDisabled
        val r = s.execute(defs.first().command + if (useSuffix) "1" else "", profile.timeoutMs)
        if (r.status == ElmStatus.UNKNOWN_COMMAND && useSuffix) { suffixDisabled = true; return false }
        if (r.status == ElmStatus.NO_DATA) {
            // po NO_DATA_LIMIT zaporednih NO DATA se senzor skrije in ne bere več (ne upočasnjuje ostalih)
            val n = (noData[pid] ?: 0) + 1
            noData[pid] = n
            if (n == NO_DATA_LIMIT) {
                _unavailable.update { u -> u + defs.map { it.key } }
                appendLog("PID ${pid.hex()}: vozilo ne pošilja podatka – senzor skrit")
            }
            return false
        }
        if (!r.isOk) return false
        val data = ElmResponseParser.extractMode01(r.lines, pid) ?: return false
        noData.remove(pid)
        val t = r.sampleTimeNanos / 1e6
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
        val r = s.execute("ATRV", 1_500)
        val v = r.lines.firstNotNullOfOrNull { Regex("(\\d+[.,]\\d+)").find(it)?.groupValues?.get(1) }
            ?.replace(',', '.')?.toDoubleOrNull() ?: return
        publish(PidKeys.ADAPTER_VOLTAGE, v, r.sampleTimeNanos / 1e6)
    }

    private fun publish(key: Int, v: Double, t: Double) {
        val h = histories.getOrPut(key) { ArrayDeque() }
        historyLock.withLock {
            h.addLast(Sample(t, v))
            while (h.size > 4000 || (h.isNotEmpty() && h.first().timeMs < t - 5 * 60_000)) h.removeFirst()
        }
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
    }
}
