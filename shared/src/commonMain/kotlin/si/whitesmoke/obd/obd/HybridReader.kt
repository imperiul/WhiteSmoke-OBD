package si.whitesmoke.obd.obd

import kotlin.concurrent.Volatile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import si.whitesmoke.obd.i18n.tr
import si.whitesmoke.obd.obd.elm.Elm327Session
import si.whitesmoke.obd.obd.elm.ElmResponseParser
import si.whitesmoke.obd.obd.elm.ElmStatus
import si.whitesmoke.obd.obd.ev.CurrentSign
import si.whitesmoke.obd.obd.ev.HvCatalog
import si.whitesmoke.obd.obd.ev.HvChoice
import si.whitesmoke.obd.obd.ev.HvCommand
import si.whitesmoke.obd.obd.ev.HvDecoder
import si.whitesmoke.obd.obd.ev.HvKey
import si.whitesmoke.obd.obd.ev.HvVariant
import si.whitesmoke.obd.obd.toyota.BatteryResistance
import si.whitesmoke.obd.obd.toyota.BatteryTest
import si.whitesmoke.obd.obd.toyota.CellBalance
import si.whitesmoke.obd.obd.toyota.HybridData
import si.whitesmoke.obd.obd.toyota.ToyotaEcu
import si.whitesmoke.obd.obd.toyota.ToyotaHybridCatalog
import si.whitesmoke.obd.obd.toyota.ToyotaHybridDecoder
import si.whitesmoke.obd.obd.vin.VinInfo
import si.whitesmoke.obd.platform.concurrentMap
import si.whitesmoke.obd.platform.hex
import si.whitesmoke.obd.platform.nanoTime

/**
 * Napredni podatki pogonske baterije in hibridnega sklopa: Toyota / Lexus (FS-TOY) ter električna in hibridna vozila
 * drugih znamk (FS-EV). Samo branje iz zaprtih katalogov; [supported] = standardni PID-i, ki jih vozilo pozna.
 */
internal class HybridReader(
    private val supported: () -> Set<Int>,
    /** pravkar prebrane vrednosti elektromotorja in baterije za graf in rekord (FS-NAV-04) */
    private val power: si.whitesmoke.obd.measure.HybridPower? = null,
) {

    private val _data = MutableStateFlow<HybridData?>(null)
    /** zadnji podatki hibridnega sistema (null = še nič prebrano) */
    val data: StateFlow<HybridData?> = _data.asStateFlow()

    private val owners = concurrentMap<String, Boolean>()
    private var lastMs = 0.0
    private var lastSlowMs = 0.0
    private val resistance = BatteryResistance()
    private var balance: CellBalance? = null
    /** ali so bile napetosti celic ali blokov v tem krogu res prebrane (vse) – stare se ne štejejo k oceni */
    private var cellsFresh = false

    /** Doda krog branja k oceni po celicah; [fresh] = napetosti so bile prebrane v tem krogu. */
    private fun rate(d: HybridData, fresh: Boolean = cellsFresh): CellBalance.Result? {
        val a = d.hvCurrent ?: return balance?.result
        val v = d.comparable.ifEmpty { if (d.cellMax != null && d.cellMin != null && d.cellMax >= d.cellMin) listOf(d.cellMax, d.cellMin) else emptyList() }
        if (v.isEmpty()) return balance?.result
        val b = balance ?: CellBalance(blocks = d.cells.size < 4 && d.blocks.isNotEmpty(),
            loadA = if (hvChoice?.electric == true) CellBalance.LOAD_EV else CellBalance.LOAD_HYBRID).also { balance = it }
        b.add(a, v.takeIf { fresh })
        return b.result
    }
    // ------------------------------------------------------------------ test baterije (FS-TOY-10)

    @Volatile private var test: BatteryTest? = null
    private val _test = MutableStateFlow<BatteryTest.State?>(null)
    /** stanje testa baterije; null = test ni bil zagnan */
    val testState: StateFlow<BatteryTest.State?> = _test.asStateFlow()

    fun startTest() { test = BatteryTest(); publishTest(true) }

    /** Ustavi test; izračun (če ga je dovolj) ostane prikazan. */
    fun stopTest() { publishTest(false); test = null }

    fun clearTest() { test = null; _test.value = null }

    private fun publishTest(running: Boolean) {
        val t = test ?: return
        val d = _data.value
        _test.value = BatteryTest.State(running, t.count, t.minA, t.maxA, t.progress, t.result(),
            d?.comparable?.size ?: 0, d != null && d.cells.size < 4 && d.blocks.isNotEmpty())
    }

    /** Vzorec za test; [ampsBefore]/[ampsAfter] = tok pred in po branju napetosti. */
    private fun feedTest(ampsBefore: Double?, ampsAfter: Double?, d: HybridData) {
        val t = test ?: return
        if (ampsBefore == null || ampsAfter == null || !cellsFresh) return
        t.add(ampsBefore, ampsAfter, d.comparable)
        publishTest(true)
    }

    /** zaporedni neuspehi po identifikatorju (Toyota) */
    private val misses = concurrentMap<Int, Int>()

    /** Zaslon sporoči, da prikazuje podatke (bere se samo prikazano – FS-ELM-05). */
    fun setDemand(owner: String, on: Boolean) { if (on) owners[owner] = true else owners.remove(owner) }

    /** Ali kdo podatke prikazuje in jih to vozilo lahko da. */
    fun wanted(bus: EcuBus): Boolean = owners.isNotEmpty() && canRead(bus)

    /**
     * Ali naj se za rekord navora in moči v ozadju bere električni del (FS-NAV-04): vozilo je že odgovorilo ali kaže, da
     * je hibrid (PID 5B), in vsaj eden od obeh podatkov ni označen kot neznan. Sicer bi zaman upočasnjevali branje.
     */
    fun powerReadable(bus: EcuBus): Boolean {
        val c = hvChoice ?: return false
        if (!canRead(bus)) return false
        if (!c.toyota || hvActive != null) return hvActive != null
        val d = _data.value
        if (d != null && ToyotaHybridCatalog.powerHybrid.all { it in d.unsupported }) return false
        return d?.responding == true || 0x5B in supported()
    }

    /** Ali se napredni podatki pri tem vozilu sploh lahko berejo (druge znamke: vsak CAN, Toyota: 11-bitni). */
    fun canRead(bus: EcuBus): Boolean = if (hvChoice?.toyota != false) bus.canAddressEcus else bus.info.isCan

    // ---------------------------------------------------------------- druge znamke: električna in hibridna (FS-EV)

    @Volatile var hvChoice: HvChoice? = null; private set
    @Volatile private var hvActive: HvVariant? = null
    private val hvMisses = concurrentMap<String, Int>()
    private val hvSign = CurrentSign()
    private var hvNextProbeMs = 0.0
    /** Toyota / Lexus: ali je po povezavi že preverjeno, kateri zapis vozilo uporablja (novejši 7D2 ali starejši 7E2) */
    private var toyotaTried = false

    /** Katera znamka in pogon se berejo (izbere vmesnik po profilu vozila, HvChooser). */
    fun setChoice(c: HvChoice?) {
        if (c == hvChoice) return
        hvChoice = c
        reset()
    }

    fun reset() {
        _data.value = null
        misses.clear(); resistance.clear(); balance = null; hvMisses.clear(); hvSign.clear(); test = null; _test.value = null
        hvActive = null; hvNextProbeMs = 0.0; lastSlowMs = 0.0; toyotaTried = false
    }

    /** čas in moč baterije iz zadnjega kroga [readHv]; null = napetost ali tok v tem krogu nista prišla */
    private var freshPower: Pair<Double, Double>? = null

    /** Prebere [commands] (združene po krmilnikih) in vpiše vrednosti v [start]. */
    private suspend fun readHv(
        bus: EcuBus, v: HvVariant, commands: List<HvCommand>, start: HybridData,
    ): HybridData {
        var d = start
        var cellOk = 0; var cellAsked = 0
        // le vrednosti iz tega kroga – za sočasno napetost in tok
        var fresh = HybridData(); var freshMs = 0.0
        for ((ecu, list) in commands.groupBy { it.ecu }) {
            val todo = list.filter { (hvMisses[v.id + it.cmd + ecu?.header] ?: 0) < ObdManager.NO_DATA_LIMIT && (ecu != null || it.cmd.drop(2).toInt(16) in supported()) }
            if (todo.isEmpty()) continue
            bus.withHvEcu(ecu) { s ->
                for (c in todo) {
                    val key = v.id + c.cmd + ecu?.header
                    val r = s.execute(c.cmd, if (c.cells != null) 2_000 else 1_200)
                    val p = HvDecoder.payload(r.lines, c.cmd)
                    if (c.cells != null || c.fields.any { it.key == HvKey.CELL_MIN || it.key == HvKey.CELL_MAX }) { cellAsked++; if (p != null) cellOk++ }
                    if (p != null) {
                        d = HvDecoder.apply(d, v, c, p)
                        val before = fresh
                        fresh = HvDecoder.apply(fresh, v, c, p)
                        if (fresh.hvCurrent != before.hvCurrent) freshMs = r.sampleTimeNanos / 1e6
                        hvMisses.remove(key)
                        continue
                    }
                    val nrc = ToyotaHybridDecoder.negative(ElmResponseParser.frameBytes(r.lines), c.cmd.take(2).toInt(16))
                    val known = nrc == 0x11 || nrc == 0x12 || nrc == 0x31
                    hvMisses[key] = if (known) ObdManager.NO_DATA_LIMIT else (hvMisses[key] ?: 0) + 1
                }
            }
        }
        cellsFresh = cellAsked > 0 && cellOk == cellAsked
        freshPower = fresh.powerKw?.let { freshMs to it }
        return d
    }

    /** Po vrsti preizkusi znane zapise izbrane znamke; obvelja prvi, ki vrne smiselno napetost ali napolnjenost. */
    private suspend fun probeHv(bus: EcuBus, choice: HvChoice) {
        for (v in choice.variants) {
            if (hvChoice != choice) return
            // dve osnovni poizvedbi zadoščata za prepoznavo
            val d = readHv(bus, v, v.fast.take(2), HybridData())
            if (HvDecoder.confirms(d)) {
                hvMisses.clear()
                hvActive = v
                _data.value = d.copy(variant = v.id, responding = true)
                bus.log(tr("Baterija: odgovoril je zapis ${v.id}", "Battery: format ${v.id} answered"))
                return
            }
        }
        hvMisses.clear()
        hvNextProbeMs = nanoTime() / 1e6 + PROBE_RETRY_MS
        bus.log(tr("Baterija: znani zapisi (${choice.variants.joinToString { it.id }}) ne vrnejo podatkov", "Battery: known formats (${choice.variants.joinToString { it.id }}) return no data"))
        _data.value = HybridData(noResponse = true)
    }

    /**
     * Hibridi Toyota / Lexus pred platformo TNGA (npr. CT 200h, Prius do 2015) na naslovu 7D2 molčijo: podatke pošilja
     * krmilnik 7E2 v starejšem zapisu. Preveri se enkrat na povezavo (FS-TOY-11).
     */
    private suspend fun pickToyota(bus: EcuBus, choice: HvChoice) {
        toyotaTried = true
        val newer = bus.withEcu(ToyotaEcu.HYBRID) { s ->
            // vsak odgovor, tudi zavrnitev, pove, da krmilnik na tem naslovu je
            listOf(ToyotaHybridCatalog.SOC, ToyotaHybridCatalog.HV_POWER).any { did ->
                val b = ElmResponseParser.frameBytes(s.execute(ToyotaHybridCatalog.command(did), 1_000).lines)
                ToyotaHybridDecoder.payload(b, did) != null || ToyotaHybridDecoder.negative(b, 0x22) != null
            }
        } ?: false
        if (newer) return
        for (v in choice.variants) {
            val d = readHv(bus, v, v.fast.filter { it.ecu != null }.take(2), HybridData())
            if (hvChoice != choice) return
            hvMisses.clear()
            if (HvDecoder.confirms(d)) {
                hvActive = v
                _data.value = d.copy(variant = v.id, responding = true)
                bus.log(tr("Hibrid: vozilo uporablja starejši zapis (${v.id})", "Hybrid: the vehicle uses the older format (${v.id})"))
                return
            }
        }
    }

    private suspend fun pollHv(bus: EcuBus, choice: HvChoice, powerOnly: Boolean) {
        val now = nanoTime() / 1e6
        if (now - lastMs < INTERVAL_MS) return
        lastMs = now
        val v = hvActive ?: run { if (now >= hvNextProbeMs) probeHv(bus, choice); return }
        val slow = !powerOnly && now - lastSlowMs >= SLOW_MS
        if (slow) lastSlowMs = now
        val before = (_data.value ?: HybridData()).let { if (hvSign.inverted && it.hvCurrent != null) it.copy(hvCurrent = -it.hvCurrent) else it }
        // med testom baterije se celice berejo vsak krog
        var d = readHv(bus, v, if (slow || test != null) v.commands else v.fast, before)
        val u = d.hvVoltage; val a = d.hvCurrent
        if (u != null && a != null) {
            val was = hvSign.inverted
            hvSign.add(u, a)
            if (was != hvSign.inverted) { resistance.clear(); balance = null; bus.log(tr("Baterija: predznak toka popravljen po napetosti", "Battery: current sign corrected from the voltage")) }
            if (hvSign.inverted) d = d.copy(hvCurrent = -a)
            resistance.add(u, d.hvCurrent ?: a)
        }
        val rpm = d.motorRpm; val nm = d.motorTorque
        if (rpm != null && nm != null && v.fast.any { c -> c.fields.any { it.key == HvKey.TORQUE } }) power?.addMotor(now, rpm, nm)
        freshPower?.let { (t, kw) -> power?.addBattery(t, if (hvSign.inverted) -kw else kw) }
        // vsi osnovni ukazi so utihnili (kontakt izključen, drugo vozilo) – ponovno prepoznavanje
        if (v.fast.all { (hvMisses[v.id + it.cmd + it.ecu?.header] ?: 0) >= ObdManager.NO_DATA_LIMIT }) {
            hvActive = null; hvMisses.clear(); hvNextProbeMs = now + PROBE_RETRY_MS; toyotaTried = false
            _data.value = HybridData(noResponse = true)
            return
        }
        if (hvChoice == choice) _data.value = d.copy(variant = v.id, responding = true, resistanceMilliOhm = resistance.milliOhm, balance = rate(d))
        if (hvChoice == choice) feedTest(d.hvCurrent, d.hvCurrent, d)
    }

    /** Zajem za razvijalca pri drugih znamkah (FS-EV-06): surovi odgovori vseh znanih zapisov izbrane znamke. */
    suspend fun captureHv(bus: EcuBus, vehicle: VinInfo?, onProgress: (Int, Int) -> Unit): String {
        val choice = hvChoice ?: return ""
        val sb = StringBuilder()
        sb.appendLine("WhiteSmoke OBD – ${choice.family.name} ${if (choice.electric) "EV" else "hybrid"} capture")
        sb.appendLine("adapter: ${bus.info.version} · protocol: ${bus.info.protocolCode} ${bus.info.protocolName} · active: ${hvActive?.id}")
        vehicle?.let { sb.appendLine("vehicle: ${it.make ?: "?"} ${it.modelYear ?: ""}") }
        val total = choice.variants.sumOf { it.commands.size }
        var done = 0
        for (v in choice.variants) {
            sb.appendLine("== ${v.id}")
            for ((ecu, list) in v.commands.groupBy { it.ecu }) {
                val ok = bus.withHvEcu(ecu) { s ->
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

    /** En krog branja; [powerOnly] = le moč baterije in elektromotor (graf in rekord navora in moči), brez počasnih podatkov. */
    suspend fun poll(bus: EcuBus, powerOnly: Boolean = false) {
        hvChoice?.let {
            if (it.toyota && !toyotaTried) pickToyota(bus, it)
            if (!it.toyota || hvActive != null) { pollHv(bus, it, powerOnly); return }
        }
        val now = nanoTime() / 1e6
        if (now - lastMs < INTERVAL_MS) return
        lastMs = now
        val slow = !powerOnly && now - lastSlowMs >= SLOW_MS
        if (slow) lastSlowMs = now
        var d = _data.value ?: HybridData()
        val unsupported = d.unsupported.toMutableSet()
        var responding = d.responding
        cellsFresh = false
        // isti identifikator lahko pozna le eden od krmilnikov, zato se neuspehi štejejo za vsakega posebej
        suspend fun read(s: Elm327Session, ecu: ToyotaEcu, did: Int, timeoutMs: Long) {
            val key = if (ecu == ToyotaEcu.BATTERY) did or BATTERY_KEY else did
            if (key in unsupported) return
            val r = s.execute(ToyotaHybridCatalog.command(did), timeoutMs)
            val bytes = ElmResponseParser.frameBytes(r.lines)
            val p = ToyotaHybridDecoder.payload(bytes, did)
            if (p != null) {
                d = ToyotaHybridDecoder.apply(d, did, p)
                // v graf in rekord gredo samo vrednosti iz tega odgovora, nikoli stare
                if (power != null && did in ToyotaHybridCatalog.powerHybrid) {
                    val f = ToyotaHybridDecoder.apply(HybridData(), did, p)
                    val t = r.sampleTimeNanos / 1e6
                    f.powerKw?.let { power.addBattery(t, it) }
                    if (f.motorRpm != null && f.motorTorque != null) power.addMotor(t, f.motorRpm, f.motorTorque)
                }
                if (did == ToyotaHybridCatalog.CELL_VOLTAGES || did == ToyotaHybridCatalog.BLOCK_VOLTAGES) cellsFresh = true
                responding = true
                misses.remove(key)
                return
            }
            val nrc = ToyotaHybridDecoder.negative(bytes, 0x22)
            val n = (misses[key] ?: 0) + 1
            misses[key] = n
            // 11/12/31 = krmilnik identifikatorja ne pozna; po več zaporednih neuspehih se ne bere več
            if (nrc == 0x11 || nrc == 0x12 || nrc == 0x31 || n >= ObdManager.NO_DATA_LIMIT) {
                unsupported += key
                bus.log(tr("Toyota ${ecu.tx} ${did.hex(4)}: ni podatka – ne berem več", "Toyota ${ecu.tx} ${did.hex(4)}: no data – no longer read"))
            }
        }
        // test baterije: napetosti blokov ali celic vsak krog, tok tik pred in tik po njih (FS-TOY-10)
        var before: Double? = null; var after: Double? = null
        val testing = test != null && !slow
        bus.withEcu(ToyotaEcu.HYBRID) { s ->
            (if (powerOnly) ToyotaHybridCatalog.powerHybrid else ToyotaHybridCatalog.fastHybrid).forEach { read(s, ToyotaEcu.HYBRID, it, 1_000) }
            if (testing && d.blocks.isNotEmpty()) {
                before = d.hvCurrent
                read(s, ToyotaEcu.HYBRID, ToyotaHybridCatalog.BLOCK_VOLTAGES, 2_000)
                read(s, ToyotaEcu.HYBRID, ToyotaHybridCatalog.HV_POWER, 1_000)
                after = d.hvCurrent
            }
            if (slow) ToyotaHybridCatalog.slowHybrid.forEach { read(s, ToyotaEcu.HYBRID, it, if (it == ToyotaHybridCatalog.BLOCK_VOLTAGES) 2_000 else 1_000) }
        }
        if (slow) bus.withEcu(ToyotaEcu.BATTERY) { s -> ToyotaHybridCatalog.slowBattery.forEach { read(s, ToyotaEcu.BATTERY, it, 2_000) } }
        if (testing && d.blocks.isEmpty() && d.cells.isNotEmpty()) {
            before = d.hvCurrent
            bus.withEcu(ToyotaEcu.BATTERY) { s -> read(s, ToyotaEcu.BATTERY, ToyotaHybridCatalog.CELL_VOLTAGES, 2_000) }
            bus.withEcu(ToyotaEcu.HYBRID) { s -> read(s, ToyotaEcu.HYBRID, ToyotaHybridCatalog.HV_POWER, 1_000) }
            after = d.hvCurrent
        }
        val u = d.hvVoltage; val a = d.hvCurrent
        if (u != null && a != null) resistance.add(u, a)
        _data.value = d.copy(unsupported = unsupported, responding = responding, resistanceMilliOhm = resistance.milliOhm, balance = rate(d))
        if (before != null) feedTest(before, after, d)
    }

    /**
     * Zajem za razvijalca (FS-TOY-04): vsi dovoljeni identifikatorji obeh krmilnikov in napake, kot jih vrne vozilo –
     * besedilo za kopiranje. VIN ni vključen (le proizvajalec in letnik).
     */
    suspend fun captureToyota(bus: EcuBus, vehicle: VinInfo?, codes: Map<ToyotaEcu, EcuDtc>, onProgress: (Int, Int) -> Unit): String {
        val sb = StringBuilder()
        sb.appendLine("WhiteSmoke OBD – Toyota capture")
        sb.appendLine("adapter: ${bus.info.version} · protocol: ${bus.info.protocolCode} ${bus.info.protocolName}")
        vehicle?.let { sb.appendLine("vehicle: ${it.make ?: "?"} ${it.modelYear ?: ""}") }
        // starejši zapis (7E2, Mode 21) – brez njega poročilo z vozil pred TNGA ne bi povedalo ničesar
        HvCatalog.toyotaOlder.commands.filter { it.ecu != null }.groupBy { it.ecu }.forEach { (ecu, list) ->
            sb.appendLine("== ${ecu!!.header} → ${ecu.rx}")
            bus.withHvEcu(ecu) { s ->
                for (c in list) { val r = s.execute(c.cmd, 1_500); sb.appendLine("${c.cmd}: " + if (r.status == ElmStatus.OK) r.lines.joinToString(" | ") else r.status.name) }
            }
        }
        val total = ToyotaHybridCatalog.allowed.values.sumOf { it.size }
        var done = 0
        for ((ecu, dids) in ToyotaHybridCatalog.allowed) {
            sb.appendLine("== ${ecu.tx} → ${ecu.rx}")
            val ok = bus.withEcu(ecu) { s ->
                for (did in dids.sorted()) {
                    val r = s.execute(ToyotaHybridCatalog.command(did), 1_500)
                    if (r.status == ElmStatus.OK) sb.appendLine("22${did.hex(4)}: " + r.lines.joinToString(" | "))
                    else sb.appendLine("22${did.hex(4)}: ${r.status}")
                    onProgress(++done, total)
                }
            }
            if (ok == null) { sb.appendLine("ATSH ${ecu.tx}: not confirmed by the adapter"); done += dids.size }
        }
        codes.forEach { (ecu, r) -> sb.appendLine("DTC ${ecu.tx}: $r") }
        return sb.toString()
    }

    private companion object {
        /** oznaka identifikatorjev krmilnika baterije v seznamu nepodprtih */
        const val BATTERY_KEY = 0x10000
        /** hitri podatki največ vsakih 700 ms, počasni (temperature, celice) vsakih 5 s */
        const val INTERVAL_MS = 700.0
        const val SLOW_MS = 5_000.0
        /** kdaj se po neuspešnem prepoznavanju baterije poskusi znova */
        const val PROBE_RETRY_MS = 30_000.0
    }
}
