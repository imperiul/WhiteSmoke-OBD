package si.whitesmoke.obd.obd.discover

import kotlin.concurrent.Volatile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import si.whitesmoke.obd.i18n.L
import si.whitesmoke.obd.obd.EcuBus
import si.whitesmoke.obd.obd.elm.DiscoveryPermit
import si.whitesmoke.obd.obd.elm.Elm327Session
import si.whitesmoke.obd.obd.elm.ElmResponseParser
import si.whitesmoke.obd.obd.ev.HvDecoder
import si.whitesmoke.obd.obd.ev.HvEcu
import si.whitesmoke.obd.obd.modules.DiagModule
import si.whitesmoke.obd.obd.modules.ModuleCatalog
import si.whitesmoke.obd.obd.modules.ModuleFamily
import si.whitesmoke.obd.obd.modules.ModuleKind
import si.whitesmoke.obd.obd.raw.RawFamily
import si.whitesmoke.obd.obd.toyota.ToyotaEcu
import si.whitesmoke.obd.obd.toyota.ToyotaHybridDecoder
import si.whitesmoke.obd.platform.nanoTime

/**
 * Iskanje neobjavljenih podatkov (FS-ISK, odločitev lastnika 27. 12. 2026): uporabnik v svojem avtu požene iskanje, aplikacija
 * krmilnike po vrsti vpraša po vseh identifikatorjih in zapiše, kateri obstajajo. SAMO BRANJE (21xx / 22xxxx) z
 * [DiscoveryPermit]; ukazov za upravljanje se tako ne išče in ne ugiba. Pomen se določi s primerjavo: kaj se spremeni, ko uporabnik
 * nekaj odpre ali vklopi. Najdeno je »neznano«, dokler ga uporabnik sam ne poimenuje, in se ne uporablja za opozorila.
 */
object Discovery {
    /** Krmilniki, ki jih je pri znamki dovoljeno vprašati: znani naslovi brez zračnih blazin. */
    fun candidates(make: String?, wide: Boolean): List<DiagModule> {
        val family = ModuleFamily.of(make)
        val toyota = if (family == ModuleFamily.TOYOTA) ToyotaEcu.entries.map { e ->
            DiagModule(HvEcu(e.tx, e.rx), when (e) {
                ToyotaEcu.HYBRID -> ModuleKind.HYBRID; ToyotaEcu.BATTERY -> ModuleKind.HV_BATTERY; ToyotaEcu.BRAKES -> ModuleKind.BRAKES
                ToyotaEcu.AIRBAG -> ModuleKind.AIRBAG; ToyotaEcu.METER -> ModuleKind.CLUSTER; ToyotaEcu.CLIMATE -> ModuleKind.CLIMATE
            })
        } else emptyList()
        val known = toyota + ModuleCatalog.forFamily(family, wide)
        val raw = RawFamily.of(make)?.commands.orEmpty().map { it.ecu }.distinct().map { DiagModule(it, ModuleKind.UNKNOWN) }
        val airbags = known.filter { it.kind == ModuleKind.AIRBAG }.map { it.address }.toSet() + if (family == ModuleFamily.BMW) setOf("6F1/01") else emptySet()
        return (known + raw).filter { it.address !in airbags && it.tx != "7DF" && it.tx != "DB33F1" }.distinctBy { it.address }
    }

    /**
     * Identifikatorji, ki se nikoli ne berejo: identifikacija krmilnika in vozila (F1xx, 80–9F pri starejšem zapisu) in zrcaljeni
     * Mode 09 (F8xx) – tam so VIN in serijske številke.
     */
    fun isPrivate(cmd: String): Boolean = when {
        cmd.startsWith("22") -> cmd.startsWith("22F1") || cmd.startsWith("22F8")
        else -> cmd.length != 4 || cmd.substring(2).toInt(16) in 0x80..0x9F
    }

    /** Daljše besedilo ali del VIN: vsebina se ne shrani in ne pokaže. */
    fun isText(b: IntArray, vin: String?): Boolean {
        val s = b.joinToString("") { val c = it.toChar(); if (c in '0'..'9' || c in 'A'..'Z' || c in 'a'..'z') c.toString() else " " }
        if (s.split(' ').any { it.length >= 6 }) return true
        return vin != null && vin.length >= 5 && vin.windowed(4).any { it in s }
    }

    /**
     * Krmilniki, ki se med vožnjo ne preiskujejo (FS-ISK-08): zavore, volan in asistenca, pa tudi tisti, za katere ne vemo, kaj so.
     * Pridejo na vrsto, ko avto stoji, ali če uporabnik to izrecno dovoli ([DiscoveryData.driveAll]).
     */
    fun standingOnly(m: DiagModule): Boolean = m.kind in setOf(
        ModuleKind.BRAKES, ModuleKind.BRAKE_BOOSTER, ModuleKind.STEERING, ModuleKind.ASSIST, ModuleKind.RADAR, ModuleKind.CORNER_RADAR, ModuleKind.CAMERA, ModuleKind.UNKNOWN,
    )

    /** Skupina znamk z enakimi krmilniki: najdeno v enem avtu velja kot namig le v drugem avtu iste skupine (FS-ISK-10). */
    fun groupOf(make: String?): String? = ModuleFamily.of(make)?.name ?: RawFamily.of(make)?.name ?: make?.trim()?.lowercase()?.ifEmpty { null }

    /** oznaka v [DiscoveryUnit.quick] za starejši zapis 21xx (stran F1 se sicer nikoli ne išče) */
    internal const val OLD_PAGE = 0xF1

    internal fun hex(v: Int, n: Int) = v.toString(16).uppercase().padStart(n, '0')

    /** strani (prvi bajt identifikatorja), ki se ne iščejo: zasebne in zrcaljeni standardni podatki, ki so že med senzorji */
    val SKIPPED_PAGES = setOf(0xF1, 0xF4, 0xF5, 0xF6, 0xF7, 0xF8)
    val PAGES = (0..0xFF).filter { it !in SKIPPED_PAGES }
    /** hitro iskanje: na vsaki strani le mesta, kjer se skupine podatkov običajno začnejo */
    val QUICK = listOf(0x00, 0x01, 0x02, 0x03, 0x05, 0x10, 0x11, 0x20, 0x21, 0x40, 0x41, 0x80, 0xA0, 0xA1, 0xC0, 0xE0)
    val OLD_IDS = (0..0xFF).map { "21" + hex(it, 2) }.filter { !isPrivate(it) }
}

/** Odgovor na najdeni identifikator; [bytes] = null: vsebina je besedilo (morda VIN ali serijska številka) in ni shranjena. */
class FoundValue(val bytes: IntArray?)

data class DiscoveryUnit(
    val module: DiagModule,
    /** na drugem vodilu (MS-CAN) */
    val ms: Boolean = false,
    /** ukaz → zadnji odgovor; null = znan iz prejšnjega iskanja, v tej povezavi še ne prebran */
    val found: Map<String, FoundValue?> = emptyMap(),
    /** v celoti pregledane strani */
    val pages: Set<Int> = emptySet(),
    val quickDone: Boolean = false,
    /** strani, pri katerih je hitro iskanje že opravljeno – da se prekinjeno nadaljuje, ne začne znova */
    val quick: Set<Int> = emptySet(),
    /** obstajajo, a jih krmilnik brez prijave servisa ne pove (te prijave aplikacija ne poskuša) */
    val locked: Set<String> = emptySet(),
) {
    val key: String get() = module.address
    val fullDone: Boolean get() = pages.size >= Discovery.PAGES.size
    /** koliko odstotkov začetega iskanja je opravljenih */
    val percent: Int get() = ((quick + pages).size * 100 / (Discovery.PAGES.size + 1)).coerceAtMost(99)
}

/** Bajt, ki se je med primerjavo spremenil; [returned] = po vrnitvi v prvotno stanje je spet enak ([a]), null = še ni preverjeno. */
data class FoundChange(val unit: String, val cmd: String, val byte: Int, val a: Int, val b: Int, val returned: Boolean? = null) {
    val mask: Int get() = a xor b
    val key: String get() = "$unit $cmd $byte"
}

/** Podatek, ki ga je uporabnik poimenoval sam. */
data class NamedFind(val name: String, val change: FoundChange, /** prevzeto iz drugega vozila, tu še nepreverjeno */ val learned: Boolean = false)

/** Začeto iskanje, ki se ob naslednji vožnji nadaljuje samo. */
data class PendingSearch(val units: Set<String>, val all: Boolean)

/** Kar je bilo najdeno v drugih vozilih iste skupine znamk: krmilnik → ukazi, in imena. */
class Learned(val commands: Map<String, Set<String>> = emptyMap(), val named: List<NamedFind> = emptyList())

enum class DiscoveryStep { IDLE, UNITS, SEARCH, SNAPSHOT }

/** Kje je primerjava: nič, izhodišče prebrano, sprememba prebrana, vrnitev prebrana. */
enum class CompareStage { NONE, BASE, CHANGED, BACK }
enum class DiscoveryStop { USER, LOW_VOLTAGE, SILENT, /** povezava je končana (ugasnjen avto) */ LOST }

data class DiscoveryData(
    val units: List<DiscoveryUnit> = emptyList(),
    val step: DiscoveryStep = DiscoveryStep.IDLE,
    val current: String? = null,
    val done: Int = 0,
    val total: Int = 0,
    /** ocena iz dejanske hitrosti tega iskanja; null = še ni znana */
    val remainingS: Int? = null,
    /** avto se premika, na vrsti pa je nekaj, kar se bere le v mirovanju */
    val paused: Boolean = false,
    val stopped: DiscoveryStop? = null,
    val unitsSearched: Boolean = false,
    val stage: CompareStage = CompareStage.NONE,
    val changes: List<FoundChange> = emptyList(),
    val named: List<NamedFind> = emptyList(),
    /** trenutne vrednosti poimenovanih podatkov ([FoundChange.key] → bajt) */
    val live: Map<String, Int> = emptyMap(),
    val pending: PendingSearch? = null,
    /** uporabnik dovoli tudi zavore, volan in asistenco med vožnjo */
    val driveAll: Boolean = false,
    /** imena iz drugih vozil, ki jih je uporabnik tu odstranil ([FoundChange.key]) */
    val dropped: Set<String> = emptySet(),
    /** koliko podatkov je znanih iz drugih vozil iste skupine */
    val fromOthers: Int = 0,
) {
    val running: Boolean get() = step != DiscoveryStep.IDLE
    val foundCount: Int get() = units.sumOf { it.found.size }
}

/** Izvaja iskanje v kratkih kosih znotraj bralne zanke, da ostali podatki tečejo naprej. */
internal class DiscoveryReader(private val vin: () -> String?) {
    private val _data = MutableStateFlow(DiscoveryData())
    val data: StateFlow<DiscoveryData> = _data.asStateFlow()

    /** [quick] in [pages] = koliko vprašanj na strani še manjka; [hint] = le preverjanje najdenega v drugih vozilih */
    private class Job(val unit: String, val queue: ArrayDeque<String>, val pages: MutableMap<Int, Int> = mutableMapOf(), val quick: MutableMap<Int, Int> = mutableMapOf(), val hint: Boolean = false)

    private var probe = ArrayDeque<DiagModule>()
    private var jobs = ArrayDeque<Job>()
    private var silent = 0
    private val quiet = mutableSetOf<String>()
    /** ali krmilnik pravilno odgovori na več identifikatorjev hkrati (preverjeno z že najdenim); ključ manjka = še ni znano */
    private val groups = mutableMapOf<String, Boolean>()
    private var learned = Learned()
    private var resumeAt = 0.0
    @Volatile private var watched: Pair<String, String>? = null
    private var startedMs = 0.0
    private var lastPollMs = 0.0
    private var workMs = 0.0
    private var next = CompareStage.NONE
    /** teče le preverjanje najdenega v drugih vozilih */
    private var searchHint = false
    private var pass = 0
    private val base = mutableMapOf<String, IntArray>()
    private val noisy = mutableSetOf<String>()
    private var lastLiveMs = 0.0
    private var budget = BUDGET_MS
    @Volatile private var liveOn = false
    /** povečan ob vsakem začetku in ustavitvi: zapozneli odgovor se ne sme zapisati drugemu iskanju */
    @Volatile private var epoch = 0

    fun reset(saved: DiscoverySaved, from: Learned) {
        learned = from; resumeAt = 0.0
        clean()
        _data.value = adopt(DiscoveryData(units = saved.units, unitsSearched = saved.units.isNotEmpty(), named = saved.named, pending = saved.pending, driveAll = saved.driveAll, dropped = saved.dropped, fromOthers = from.commands.values.sumOf { it.size }))
    }

    /** Imena iz drugih vozil za podatke, ki obstajajo tudi tukaj. */
    private fun adopt(d: DiscoveryData): DiscoveryData {
        val have = d.named.map { it.change.key }.toSet() + d.dropped
        val new = learned.named.filter { n -> n.change.key !in have && d.units.any { it.key == n.change.unit && n.change.cmd in it.found } }
        return if (new.isEmpty()) d else d.copy(named = d.named + new.map { it.copy(learned = true) })
    }

    private fun clean() {
        epoch++; groups.clear(); quiet.clear(); jobs = ArrayDeque(); probe = ArrayDeque(); base.clear(); noisy.clear(); next = CompareStage.NONE
    }

    /** Nova povezava: najdeno ostane, vrednosti pa so od prej in ne veljajo več. */
    fun disconnected() {
        val d = _data.value
        clean()
        // skrito besedilo ostane označeno kot skrito
        _data.value = DiscoveryData(units = d.units.map { u -> u.copy(found = u.found.mapValues { (_, v) -> v?.takeIf { it.bytes == null } }) }, unitsSearched = d.units.isNotEmpty(),
            named = d.named, pending = d.pending, driveAll = d.driveAll, dropped = d.dropped, stopped = d.stopped, fromOthers = d.fromOthers)
    }

    private fun begin(step: DiscoveryStep, total: Int) {
        epoch++; silent = 0; startedMs = now(); workMs = 0.0; lastPollMs = now()
        _data.value = _data.value.copy(step = step, done = 0, total = total, remainingS = null, stopped = null, current = null, paused = false)
    }

    fun stop(why: DiscoveryStop = DiscoveryStop.USER) {
        // le uporabnik iskanje zares konča; po ugasnjenem avtu, molku ali nizki napetosti se nadaljuje samo
        if (why == DiscoveryStop.USER) _data.update { it.copy(pending = null) } else resumeAt = now() + RESUME_MS
        if (!_data.value.running) return
        epoch++
        jobs = ArrayDeque(); probe = ArrayDeque()
        _data.value = _data.value.copy(step = DiscoveryStep.IDLE, stopped = why, current = null, paused = false)
    }

    fun startUnits(list: List<DiagModule>) {
        jobs = ArrayDeque()
        probe = ArrayDeque(list)
        begin(DiscoveryStep.UNITS, list.size)
    }

    /** [units] = ključi krmilnikov; [all] = vsi identifikatorji, sicer hitro (verjetna mesta in strani, kjer je kaj najdeno). */
    fun startSearch(units: Set<String>, all: Boolean, known: (DiscoveryUnit) -> Set<String>) {
        probe = ArrayDeque(); searchHint = false
        jobs = ArrayDeque(_data.value.units.filter { it.key in units }.map { u ->
            val job = Job(u.key, ArrayDeque())
            // najprej, kar je bilo najdeno v drugih vozilih iste skupine
            job.queue += hints(u)
            if (!u.quickDone && Discovery.OLD_PAGE !in u.quick) { job.queue += Discovery.OLD_IDS; job.quick[Discovery.OLD_PAGE] = Discovery.OLD_IDS.size }
            // strani, kjer so že najdeni ali javno znani podatki, se pregledajo v celoti
            val sure = (u.found.keys + known(u)).filter { it.startsWith("22") && it.length == 6 }.map { it.substring(2, 4).toInt(16) }.toSet()
            for (p in Discovery.PAGES.filter { it !in u.pages }.sortedByDescending { it in sure }) {
                if (all || p in sure) addPage(job, p) else if (!u.quickDone && p !in u.quick) {
                    Discovery.QUICK.forEach { job.queue += "22" + Discovery.hex(p, 2) + Discovery.hex(it, 2) }
                    job.quick[p] = Discovery.QUICK.size
                }
            }
            job
        }.filter { it.queue.isNotEmpty() })
        _data.update { it.copy(pending = PendingSearch(units, all)) }
        begin(DiscoveryStep.SEARCH, jobs.sumOf { it.queue.size })
        if (jobs.isEmpty()) finish()
    }

    private fun hints(u: DiscoveryUnit): List<String> = learned.commands[u.key].orEmpty().filter { it !in u.found && !Discovery.isPrivate(it) }

    /** Po iskanju krmilnikov: takoj preveri, kaj od najdenega v drugih vozilih obstaja tudi tukaj (nekaj sekund do minut). */
    private fun startHints(): Boolean {
        jobs = ArrayDeque(_data.value.units.map { Job(it.key, ArrayDeque(hints(it)), hint = true) }.filter { it.queue.isNotEmpty() })
        if (jobs.isEmpty()) return false
        begin(DiscoveryStep.SEARCH, jobs.sumOf { it.queue.size })
        return true
    }

    /** Ali je čas za nadaljevanje začetega iskanja; pogoje avta preveri ObdManager. */
    fun resumable(): Boolean = _data.value.let { !it.running && it.pending != null } && now() >= resumeAt

    fun resume(known: (DiscoveryUnit) -> Set<String>) { _data.value.pending?.let { startSearch(it.units, it.all, known) } }

    fun setDriveAll(on: Boolean) = _data.update { it.copy(driveAll = on) }

    /** Podatek, ki ga uporabnik gleda v podrobnostih: bere se sproti. */
    fun watch(unit: String?, cmd: String?) { watched = if (unit != null && cmd != null) unit to cmd else null }

    private fun addPage(job: Job, p: Int) {
        if (p in job.pages) return
        job.pages[p] = 256; job.quick.remove(p)
        val start = "22" + Discovery.hex(p, 2)
        job.queue.removeAll { it.startsWith(start) }
        (0..0xFF).forEach { job.queue += "22" + Discovery.hex(p, 2) + Discovery.hex(it, 2) }
    }

    /** Prebere stanje vseh najdenih podatkov izbranih krmilnikov za primerjavo. */
    fun snapshot(stage: CompareStage, units: Set<String>) {
        next = stage; pass = 0; probe = ArrayDeque()
        if (stage == CompareStage.BASE) { base.clear(); noisy.clear(); _data.value = _data.value.copy(changes = emptyList(), stage = CompareStage.NONE) }
        val only = if (stage == CompareStage.BACK) _data.value.changes.map { it.unit + " " + it.cmd }.toSet() else null
        fill(units) { u, c -> if (stage == CompareStage.BASE) true else if (only != null) "$u $c" in only else "$u $c" in base && "$u $c" !in noisy }
        begin(DiscoveryStep.SNAPSHOT, jobs.sumOf { it.queue.size } * if (stage == CompareStage.BASE) 2 else 1)
        if (jobs.isEmpty()) finish()
    }

    private fun fill(units: Set<String>, take: (String, String) -> Boolean) {
        jobs = ArrayDeque(_data.value.units.filter { it.key in units }.map { u ->
            Job(u.key, ArrayDeque(u.found.filter { (c, v) -> (v == null || v.bytes != null) && take(u.key, c) }.keys))
        }.filter { it.queue.isNotEmpty() })
    }

    fun clearCompare() { base.clear(); noisy.clear(); _data.value = _data.value.copy(stage = CompareStage.NONE, changes = emptyList()) }

    fun name(change: FoundChange, name: String) {
        val clean = name.replace(Regex("[\\t\\r\\n]"), " ").trim().take(60)
        _data.update { d -> val rest = d.named.filter { it.change.key != change.key }
            if (clean.isEmpty()) d.copy(named = rest, dropped = d.dropped + change.key) else d.copy(named = rest + NamedFind(clean, change)) }
    }

    fun setLive(on: Boolean) { liveOn = on }

    private fun setPaused(on: Boolean) { val d = _data.value; if (d.running && d.paused != on) _data.value = d.copy(paused = on); if (on) lastPollMs = now() }

    fun wanted(): Boolean = _data.value.running || liveDue()
    private fun liveDue() = (liveOn && _data.value.named.isNotEmpty() || watched != null) && now() - lastLiveMs > LIVE_MS

    /** Naslednji krmilnik pride na vrh vrste; false = med vožnjo ni ničesar, kar bi se smelo brati. */
    private fun choose(standing: Boolean?): Boolean {
        if (_data.value.step == DiscoveryStep.UNITS) {
            if (standing != false || _data.value.driveAll) return true
            // med vožnjo najprej vsi, ki jih je dovoljeno vprašati; zavore ipd. ostanejo za postanek
            val m = probe.firstOrNull { !Discovery.standingOnly(it) } ?: return probe.isEmpty()
            if (m !== probe.first()) { probe.remove(m); probe.addFirst(m) }
            return true
        }
        // primerjava le v mirovanju
        if (_data.value.step != DiscoveryStep.SEARCH) return standing != false
        val late = _data.value.units.filter { Discovery.standingOnly(it.module) }.map { it.key }.toSet()
        // postanek (semafor, parkirišče) se izkoristi za tiste, ki med vožnjo čakajo
        val job = (if (standing == true) jobs.firstOrNull { it.unit in late } ?: jobs.firstOrNull() else jobs.firstOrNull { it.unit !in late || _data.value.driveAll }) ?: return standing == true
        if (job !== jobs.first()) { jobs.remove(job); jobs.addFirst(job) }
        return true
    }

    /** En kos dela; vrne true, ko se je iskanje končalo (najdeno se nato shrani pri vozilu). [standing] = avto stoji; null = hitrosti ne pošilja. */
    suspend fun poll(bus: EcuBus, permit: DiscoveryPermit, standing: Boolean?): Boolean {
        val d = _data.value
        val e = epoch
        if (d.running) { val go = choose(standing); setPaused(!go); if (!go) return false }
        budget = if (standing == true) BUDGET_MS else MOVING_BUDGET_MS
        val t = now()
        if (d.running) { workMs += t - lastPollMs; lastPollMs = t }
        when (d.step) {
            DiscoveryStep.UNITS -> pollUnit(bus, permit, e)
            DiscoveryStep.SEARCH, DiscoveryStep.SNAPSHOT -> pollJob(bus, permit, e)
            DiscoveryStep.IDLE -> { if (liveDue()) pollLive(bus, permit, e); return false }
        }
        return e == epoch && !_data.value.running
    }

    /** null = krmilnik na tem naslovu ne odgovarja */
    private suspend fun answers(s: Elm327Session, permit: DiscoveryPermit): Boolean =
        PROBES.any { c -> ask(s, c, permit).let { it is Reply.Data || it is Reply.No } }

    private suspend fun pollUnit(bus: EcuBus, permit: DiscoveryPermit, e: Int) {
        val m = probe.firstOrNull() ?: return finish()
        var ms = false
        var ok = bus.withHvEcu(m.ecu) { answers(it, permit) } == true
        if (!ok && m.msPossible && bus.info.capable && !bus.msCanRefused) { ms = true; ok = bus.withHvEcu(m.ecu, true) { answers(it, permit) } == true }
        if (e != epoch) return
        probe.removeFirst()
        val d = _data.value
        val old = d.units.firstOrNull { it.key == m.address }
        val units = if (!ok || old != null) d.units else d.units + DiscoveryUnit(m, ms)
        _data.value = d.copy(units = units, done = d.done + 1, current = m.title.get())
        if (probe.isEmpty()) finish()
    }

    private suspend fun pollJob(bus: EcuBus, permit: DiscoveryPermit, e: Int) {
        val job = jobs.firstOrNull() ?: return finish()
        val unit = _data.value.units.firstOrNull { it.key == job.unit } ?: run { jobs.removeFirst(); return }
        val search = _data.value.step == DiscoveryStep.SEARCH
        val quick = unit.quick.toMutableSet(); val missed = ArrayDeque<String>(); var single = 0
        val found = LinkedHashMap(unit.found); val pages = unit.pages.toMutableSet(); val locked = unit.locked.toMutableSet()
        var asked = 0
        var lost = false
        val until = now() + budget
        val ran = bus.withHvEcu(unit.module.ecu, unit.ms) { s ->
            while (job.queue.isNotEmpty() && e == epoch && (now() < until || asked == 0)) {
                val c = job.queue.first()
                if (Discovery.isPrivate(c)) { job.queue.removeFirst(); asked++; page(job, c, pages, quick); continue }
                // več identifikatorjev v eni poizvedbi: »nobenega ne poznam« velja za vse, vse drugo se vpraša posamično
                if (search && single <= 0 && groups[unit.key] == true) {
                    val g = job.queue.take(if (unit.module.ecu.ext != null) 2 else 3).takeWhile { it.length == 6 && it.startsWith("22") && !Discovery.isPrivate(it) }
                    if (g.size > 1) {
                        val none = noneOf(s, g, permit)
                        if (e != epoch) break
                        if (none) { silent = 0; g.forEach { job.queue.removeFirst(); asked++; page(job, it, pages, quick) }; continue }
                        single = g.size
                    }
                }
                single--
                val r = ask(s, c, permit)
                if (e != epoch) break
                if (r == Reply.Silence && ++silent >= if (unit.key in quiet) QUIET_LIMIT else SILENT_LIMIT) {
                    // nekateri krmilniki na neznan identifikator molčijo namesto »ne poznam«: preveri z ukazom, na katerega je že odgovoril
                    val good = found.filterValues { it != null }.keys.lastOrNull()
                    if (if (good != null) ask(s, good, permit) is Reply.Data else answers(s, permit)) { quiet += unit.key; silent = 0 } else { lost = true; break }
                }
                if (r != Reply.Silence) silent = 0
                job.queue.removeFirst(); asked++
                when (r) {
                    is Reply.Data -> {
                        val text = Discovery.isText(r.bytes, vin())
                        found[c] = FoundValue(if (text) null else r.bytes)
                        locked -= c
                        if (search) {
                            if (c.startsWith("22")) c.substring(2, 4).toInt(16).let { if (it !in pages && it !in job.pages && !job.hint) addPage(job, it) }
                        } else if (!text) compare(job.unit, c, r.bytes)
                    }
                    is Reply.No -> when {
                        r.code in LOCKED -> if (locked.size < MAX_LOCKED) locked += c
                        // storitve krmilnik ne pozna: vsi ostali ukazi te vrste odpadejo
                        search && r.code in UNSUPPORTED && found.keys.none { it.startsWith(c.take(2)) } -> {
                            val kind = c.take(2)
                            val n = job.queue.size
                            job.queue.removeAll { it.startsWith(kind) }
                            asked += n - job.queue.size
                            if (kind == "22") { job.pages.clear(); pages += Discovery.PAGES }
                        }
                    }
                    Reply.Silence -> Unit
                }
                if (search) page(job, c, pages, quick)
                if (search && r is Reply.No && r.code == 0x31 && c.length == 6) { missed += c; if (missed.size > 2) missed.removeFirst() }
                if (search && groups[unit.key] == null && missed.size == 2) found.entries.firstOrNull { (k, v) -> k.length == 6 && v?.bytes != null }?.key?.let { groups[unit.key] = answersGroup(s, missed, it, unit.module.ecu.ext != null, permit) }
            }
        }
        if (e != epoch) return
        if (ran == null || lost) {
            // brez kontakta molčijo vsi; en sam krmilnik, ki je utihnil, pa se preskoči
            silent = 0
            if (jobs.size <= 1 || ran != null && !anyone(bus, permit, job.unit)) { store(unit, found, pages, locked, quick, false, asked); return stop(DiscoveryStop.SILENT) }
            asked += job.queue.size; job.queue.clear()
            store(unit, found, pages, locked, quick, false, asked)
            jobs.removeFirst()
            return if (jobs.isEmpty()) finish() else Unit
        }
        store(unit, found, pages, locked, quick, search && job.queue.isEmpty(), asked)
        if (job.queue.isEmpty()) jobs.removeFirst()
        if (jobs.isEmpty()) finish()
    }

    /** Krmilnik pravilno obravnava več identifikatorjev, če med neznanimi najde znanega na zadnjem mestu. */
    private suspend fun answersGroup(s: Elm327Session, missed: List<String>, good: String, short: Boolean, permit: DiscoveryPermit): Boolean {
        val r = s.execute("22" + (missed.takeLast(if (short) 1 else 2) + good).joinToString("") { it.drop(2) }, TIMEOUT_MS, permit)
        return HvDecoder.payload(r.lines, good) != null
    }

    /** true le ob izrecnem »nobenega od teh ne poznam« (31) */
    private suspend fun noneOf(s: Elm327Session, g: List<String>, permit: DiscoveryPermit): Boolean {
        val r = s.execute("22" + g.joinToString("") { it.drop(2) }, TIMEOUT_MS, permit)
        val b = ElmResponseParser.frameBytes(r.lines)
        return b.firstOrNull() == 0x7F && ToyotaHybridDecoder.negative(b, 0x22) == 0x31
    }

    private suspend fun anyone(bus: EcuBus, permit: DiscoveryPermit, except: String): Boolean =
        _data.value.units.filter { it.key != except }.take(2).any { u -> bus.withHvEcu(u.module.ecu, u.ms) { answers(it, permit) } == true }

    private fun page(job: Job, c: String, pages: MutableSet<Int>, quick: MutableSet<Int>) {
        if (job.hint) return
        val p = if (c.startsWith("22")) c.substring(2, 4).toInt(16) else Discovery.OLD_PAGE
        // namigi iz drugih vozil niso del štetja strani
        if (p == Discovery.OLD_PAGE || c.drop(4).toInt(16) in Discovery.QUICK) job.quick[p]?.let { n -> if (n <= 1) { job.quick.remove(p); quick += p } else job.quick[p] = n - 1 }
        if (p == Discovery.OLD_PAGE) return
        val left = (job.pages[p] ?: return) - 1
        job.pages[p] = left
        if (left <= 0) pages += p
    }

    private fun store(u: DiscoveryUnit, found: Map<String, FoundValue?>, pages: Set<Int>, locked: Set<String>, quick: Set<Int>, complete: Boolean, asked: Int) {
        val done = u.quickDone || complete && jobs.firstOrNull()?.hint != true
        val new = u.copy(found = found.toMap(), pages = pages.toSet(), locked = locked.toSet(), quickDone = done, quick = if (done) emptySet() else quick.toSet())
        val spent = workMs + now() - lastPollMs
        _data.update { d ->
        val done = d.done + asked
        val left = if (d.step == DiscoveryStep.SNAPSHOT) (d.total - done).coerceAtLeast(0) else jobs.sumOf { it.queue.size }
        adopt(d.copy(
            units = d.units.map { if (it.key == u.key) new else it }, done = done, total = done + left, current = u.module.title.get(),
            remainingS = if (done >= MIN_FOR_ESTIMATE) (spent / done * left / 1000).toInt() else null,
        ))
        }
    }

    private fun compare(unit: String, c: String, b: IntArray) {
        val k = "$unit $c"
        val old = base[k]
        when (next) {
            CompareStage.BASE -> if (old == null) base[k] = b else if (!old.contentEquals(b)) {
                // kar se spreminja samo od sebe (števci, temperature), za primerjavo ni uporabno – po bajtih
                if (old.size != b.size) noisy += k else old.indices.filter { old[it] != b[it] }.forEach { noisy += "$k $it" }
            }
            CompareStage.CHANGED -> if (old != null && old.size == b.size) {
                val list = old.indices.filter { old[it] != b[it] && "$k $it" !in noisy }.map { FoundChange(unit, c, it, old[it], b[it]) }
                if (list.isNotEmpty()) _data.value = _data.value.copy(changes = _data.value.changes.filter { it.unit != unit || it.cmd != c } + list)
            }
            CompareStage.BACK -> _data.value = _data.value.copy(changes = _data.value.changes.map {
                if (it.unit == unit && it.cmd == c) it.copy(returned = b.getOrNull(it.byte) == it.a) else it
            })
            CompareStage.NONE -> Unit
        }
    }

    private fun finish() {
        val d = _data.value
        val hint = d.step == DiscoveryStep.SEARCH && searchHint
        if (d.step == DiscoveryStep.UNITS && startHints()) { searchHint = true; _data.update { it.copy(unitsSearched = true) }; return }
        searchHint = false
        if (d.step == DiscoveryStep.SNAPSHOT) {
            // izhodišče se prebere dvakrat, da se pokaže, kaj se spreminja samo od sebe
            if (next == CompareStage.BASE && pass++ == 0) {
                fill(base.keys.map { it.substringBefore(' ') }.toSet()) { u, c -> "$u $c" in base }
                if (jobs.isNotEmpty()) return
            }
            _data.value = _data.value.copy(stage = next, changes = _data.value.changes.sortedByDescending { it.returned == true })
        }
        _data.value = _data.value.copy(step = DiscoveryStep.IDLE, current = null, paused = false, remainingS = null, unitsSearched = d.unitsSearched || d.step == DiscoveryStep.UNITS,
            pending = if (d.step == DiscoveryStep.SEARCH && !hint) null else d.pending)
    }

    private suspend fun pollLive(bus: EcuBus, permit: DiscoveryPermit, e: Int) {
        lastLiveMs = now()
        val d = _data.value
        val live = mutableMapOf<String, Int>()
        for ((key, list) in d.named.groupBy { it.change.unit }) {
            val u = d.units.firstOrNull { it.key == key } ?: continue
            bus.withHvEcu(u.module.ecu, u.ms) { s ->
                for ((cmd, items) in list.groupBy { it.change.cmd }) {
                    if (e != epoch) break
                    val r = ask(s, cmd, permit) as? Reply.Data ?: continue
                    items.forEach { n -> r.bytes.getOrNull(n.change.byte)?.let { live[n.change.key] = it } }
                }
            }
        }
        watched?.let { (key, cmd) ->
            val u = d.units.firstOrNull { it.key == key && cmd in it.found } ?: return@let
            val r = bus.withHvEcu(u.module.ecu, u.ms) { ask(it, cmd, permit) } as? Reply.Data ?: return@let
            val v = FoundValue(if (Discovery.isText(r.bytes, vin())) null else r.bytes)
            if (e == epoch) _data.update { x -> x.copy(units = x.units.map { if (it.key == key) it.copy(found = it.found + (cmd to v)) else it }) }
        }
        if (e == epoch) _data.update { it.copy(live = live) }
    }

    private sealed interface Reply {
        class Data(val bytes: IntArray) : Reply
        class No(val code: Int) : Reply
        data object Silence : Reply
    }

    private suspend fun ask(s: Elm327Session, cmd: String, permit: DiscoveryPermit): Reply {
        var tries = 0
        while (true) {
            val r = s.execute(cmd, TIMEOUT_MS, permit)
            HvDecoder.payload(r.lines, cmd)?.let { return if (it.isEmpty()) Reply.No(0x31) else Reply.Data(it) }
            val no = ToyotaHybridDecoder.negative(ElmResponseParser.frameBytes(r.lines), cmd.take(2).toInt(16)) ?: return Reply.Silence
            // zaseden (21) ali še pripravlja odgovor (78): vpraša se še enkrat
            if ((no == 0x21 || no == 0x78) && tries++ < 2) continue
            return Reply.No(no)
        }
    }

    private fun now() = nanoTime() / 1e6

    private companion object {
        /** vsak krmilnik z diagnostiko odgovori vsaj z »ne poznam« */
        val PROBES = listOf("220100", "2101")
        const val TIMEOUT_MS = 1_000L
        const val BUDGET_MS = 3_000.0
        /** med vožnjo krajši kosi, da opozorila in prikaz tečejo naprej */
        const val MOVING_BUDGET_MS = 1_500.0
        const val RESUME_MS = 60_000.0
        const val LIVE_MS = 1_000.0
        const val SILENT_LIMIT = 6
        /** krmilnik, ki na neznane identifikatorje molči */
        const val QUIET_LIMIT = 256
        const val MAX_LOCKED = 500
        const val MIN_FOR_ESTIMATE = 60
        /** 33 = varnostna prijava, 22 = pogoji niso izpolnjeni */
        val LOCKED = setOf(0x33, 0x22, 0x34)
        /** 11 = storitve ni, 7F = v tej seji je ni */
        val UNSUPPORTED = setOf(0x11, 0x7F)
    }
}

class DiscoverySaved(val units: List<DiscoveryUnit>, val named: List<NamedFind>, val pending: PendingSearch? = null, val driveAll: Boolean = false, val dropped: Set<String> = emptySet())

/** Zapis najdenega pri vozilu: le naslovi, identifikatorji in uporabnikova imena – brez vrednosti (razen obeh stanj poimenovanega bita). */
object DiscoveryStore {
    /** [make] se zapiše, da je znano, za katera druga vozila je najdeno uporabno. */
    fun write(d: DiscoveryData, make: String? = null): String = (listOfNotNull(
        make?.let { "M\t" + it.replace(Regex("\\s+"), " ") }, if (d.driveAll) "D\t1" else null, d.pending?.let { "P\t" + (if (it.all) "1" else "0") + "\t" + it.units.joinToString(",") },
    ) + d.dropped.map { "X\t$it" } + d.units.map { u ->
        listOf("U", u.key, if (u.ms) "1" else "0", if (u.quickDone) "1" else "0", ranges(u.pages), u.found.keys.joinToString(","), u.found.filterValues { it != null && it.bytes == null }.keys.joinToString(","), u.locked.joinToString(","), ranges(u.quick)).joinToString("\t")
    } + d.named.map { n -> n.change.let { listOf("N", it.unit, it.cmd, it.byte, it.a, it.b, n.name, if (n.learned) "1" else "0").joinToString("\t") } }).joinToString("\n")

    /** Naslov mora biti med dovoljenimi za to znamko ([modules]); vse drugo se izpusti. */
    fun read(text: String?, modules: List<DiagModule>): DiscoverySaved {
        val byKey = modules.associateBy { it.address }
        val units = mutableListOf<DiscoveryUnit>(); val named = mutableListOf<NamedFind>()
        var pending: PendingSearch? = null; var driveAll = false; val dropped = mutableSetOf<String>()
        fun cmds(s: String) = s.split(',').filter { CMD.matches(it) && !Discovery.isPrivate(it) }
        for (line in text?.lines().orEmpty()) runCatching {
            val f = line.split('\t')
            when (f[0]) {
                "D" -> { driveAll = f[1] == "1"; return@runCatching }
                "P" -> { pending = PendingSearch(f[2].split(',').filter { it in byKey }.toSet(), f[1] == "1"); return@runCatching }
                "X" -> { dropped += f[1]; return@runCatching }
            }
            val m = byKey[f[1]] ?: return@runCatching
            if (f[0] == "U") {
                val hidden = cmds(f[6]).toSet()
                units += DiscoveryUnit(m, f[2] == "1", cmds(f[5]).associateWith { if (it in hidden) FoundValue(null) else null }, pages(f[4]), f[3] == "1",
                    quick = pages(f.getOrElse(8) { "" }, true), locked = cmds(f[7]).toSet())
            } else if (f[0] == "N" && cmds(f[2]).size == 1) named += NamedFind(f[6].take(60), FoundChange(f[1], f[2], f[3].toInt(), f[4].toInt() and 0xFF, f[5].toInt() and 0xFF, true), f.getOrNull(7) == "1")
        }
        val list = units.distinctBy { it.key }
        return DiscoverySaved(list, named.distinctBy { it.change.key }, pending?.let { p -> p.copy(units = p.units.filter { k -> list.any { it.key == k } }.toSet()) }?.takeIf { it.units.isNotEmpty() }, driveAll, dropped)
    }

    /** Ali zapis [text] sodi k skupini znamke [make] (brez podatka o znamki: da). */
    fun fits(text: String?, make: String?): Boolean =
        makeOf(text ?: "")?.let { it == "" || make == null || Discovery.groupOf(it) == Discovery.groupOf(make) } ?: true

    private fun makeOf(t: String) = t.lineSequence().firstOrNull { it.startsWith("M\t") }?.drop(2)

    /** Kaj je iz zapisov drugih vozil ([texts]: znamka po profilu in zapis) uporabno pri [make]: le ista skupina znamk. */
    fun learn(make: String?, texts: List<Pair<String?, String>>, modules: List<DiagModule>): Learned {
        val group = Discovery.groupOf(make) ?: return Learned()
        val same = texts.filter { (m, t) -> Discovery.groupOf(makeOf(t) ?: m) == group }.map { read(it.second, modules) }
        return Learned(
            same.flatMap { it.units }.groupBy { it.key }.mapValues { (_, u) -> u.flatMap { it.found.keys }.toSet() },
            // prevzeto ime se ne širi naprej, dokler ga uporabnik ne potrdi
            same.flatMap { it.named }.filter { !it.learned }.distinctBy { it.change.key },
        )
    }

    private fun ranges(p: Set<Int>) = p.sorted().joinToString("") { Discovery.hex(it, 2) }
    private fun pages(s: String, old: Boolean = false) = s.chunked(2).mapNotNull { it.toIntOrNull(16) }.filter { it in Discovery.PAGES || old && it == Discovery.OLD_PAGE }.toSet()
    private val CMD = Regex("^(21[0-9A-F]{2}|22[0-9A-F]{4})$")
}

/** Poročilo za razvijalca: kaj obstaja in kaj se je spremenilo; brez VIN in brez vrednosti, ki jih uporabnik ni primerjal. */
object DiscoveryReport {
    fun text(d: DiscoveryData, make: String?, year: Int?, known: (DiscoveryUnit) -> Set<String>): String = buildString {
        appendLine("WhiteSmoke OBD – discovered data (read only)")
        appendLine("Make: ${make ?: "?"}" + (year?.let { ", $it" } ?: ""))
        for (u in d.units) {
            val k = known(u)
            appendLine()
            appendLine("[${u.module.address}] ${u.module.label.en} – ${u.found.size} found, ${u.locked.size} locked, pages ${u.pages.size}/${Discovery.PAGES.size}")
            if (u.found.isNotEmpty()) appendLine(u.found.entries.sortedBy { it.key }.joinToString(" ") { (c, v) ->
                c + (if (c in k) "*" else "") + (v?.let { ":" + (it.bytes?.size?.toString() ?: "text") } ?: "")
            })
        }
        fun line(c: FoundChange) = "[${c.unit}] ${c.cmd} byte ${c.byte}: ${Discovery.hex(c.a, 2)} -> ${Discovery.hex(c.b, 2)}"
        if (d.named.isNotEmpty()) { appendLine(); appendLine("Named by the user:"); d.named.forEach { appendLine(line(it.change) + " = " + it.name + if (it.learned) " (from another car, not checked)" else "") } }
        val rest = d.changes.filter { c -> d.named.none { it.change.key == c.key } }
        if (rest.isNotEmpty()) { appendLine(); appendLine("Changed in the last comparison:"); rest.forEach { appendLine(line(it) + if (it.returned == true) " (returned)" else "") } }
        appendLine(); append("* = already publicly known")
    }
}
