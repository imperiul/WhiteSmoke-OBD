package si.whitesmoke.obd.obd.raw

import kotlin.concurrent.Volatile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import si.whitesmoke.obd.obd.EcuBus
import si.whitesmoke.obd.obd.elm.ElmResponseParser
import si.whitesmoke.obd.obd.ev.HvDecoder
import si.whitesmoke.obd.obd.toyota.ToyotaHybridDecoder
import si.whitesmoke.obd.platform.concurrentMap
import si.whitesmoke.obd.platform.nanoTime

/** Zadnji odgovor na ukaz; [signals] = vrednosti, ki jih je avto že poslal, [bytes] = null, če zadnje branje ni uspelo. */
class RawAnswer(val signals: List<RawSignal>, val bytes: IntArray?)

/** Kaj je avto poslal (FS-VSE-02): [answers] = ukaz → podatki odgovora, v vrstnem redu kataloga. */
data class RawData(
    val family: RawFamily,
    val answers: Map<RawCommand, RawAnswer> = emptyMap(),
    val running: Boolean = false,
    /** iskanje je bilo končano (v tej ali prejšnji povezavi) */
    val searched: Boolean = false,
    val done: Int = 0,
    val total: Int = 0,
)

/**
 * Poišče vse, kar avto pošilja: vsak ukaz znamke iz [RawCatalog] vpraša enkrat, krmilnik, ki molči, preskoči. Bere v kratkih kosih,
 * da ostali podatki tečejo naprej. Pozneje se osvežuje le tisto, kar je na zaslonu.
 */
internal class RawReader {
    private val _data = MutableStateFlow<RawData?>(null)
    val data: StateFlow<RawData?> = _data.asStateFlow()

    @Volatile private var family: RawFamily? = null
    @Volatile private var running = false
    @Volatile private var searched = false
    @Volatile private var visible: Set<String> = emptySet()
    private val answers = concurrentMap<String, RawAnswer>()
    /** ukazi, na katere je ta avto že kdaj odgovoril (shranjeno pri vozilu) */
    @Volatile private var known: Set<String> = emptySet()
    @Volatile private var queue: List<RawCommand> = emptyList()
    private val readAt = concurrentMap<String, Double>()
    private val alive = mutableSetOf<String>()
    private val quiet = mutableMapOf<String, Int>()
    private val dead = mutableSetOf<String>()
    @Volatile private var partial = false
    private var done = 0
    private var total = 0
    /** povečan ob vsaki ponastavitvi: odgovor prejšnjega vozila se ne sme zapisati novemu */
    @Volatile private var epoch = 0

    val knownKeys: Set<String> get() = known

    fun setFamily(f: RawFamily?, saved: Set<String>) {
        if (f == family && (saved == known || running)) return
        family = f; known = saved
        reset()
    }

    fun reset() {
        epoch++
        running = false; queue = emptyList(); answers.clear(); readAt.clear(); alive.clear(); quiet.clear(); dead.clear(); done = 0; total = 0
        searched = known.isNotEmpty()
        publish()
    }

    /** Začne iskanje; [onlyKnown] = le ukazi, na katere je ta avto že odgovoril (hitro), sicer vse znova. */
    fun start(onlyKnown: Boolean = false) {
        val f = family ?: return
        partial = onlyKnown
        epoch++
        answers.clear(); alive.clear(); quiet.clear(); dead.clear(); done = 0
        queue = f.commands.filter { !onlyKnown || it.key in known }.groupBy { it.ecuKey }.values.sortedByDescending { l -> l.any { it.key in known } }.flatMap { l -> l.sortedByDescending { (if (it.key in known) 2 else 0) + if (it.confirmed) 1 else 0 } }
        total = queue.size
        running = true
        publish()
    }

    fun stop() { if (!running) return; running = false; queue = emptyList(); publish() }

    fun setVisible(keys: Set<String>) { visible = keys }

    fun wanted(bus: EcuBus): Boolean = bus.info.isCan && family != null && (running || refresh().isNotEmpty())

    private fun refresh(): List<RawCommand> {
        val v = visible
        if (v.isEmpty() || running) return emptyList()
        val now = nanoTime() / 1e6
        return family?.commands.orEmpty().filter { it.key in v && it.key in known && now - (readAt[it.key] ?: -1e12) > REFRESH_MS }
    }

    /** Prebere en kos. Vrne true, ko se je iskanje s tem kosom končalo (ključe nato shrani vozilo). */
    suspend fun poll(bus: EcuBus): Boolean {
        val f = family ?: return false
        val e = epoch
        val searching = running
        val list = if (searching) queue else refresh()
        val first = list.firstOrNull()
        if (first == null) { if (searching) return finish(); return false }
        val part = list.takeWhile { it.ecuKey == first.ecuKey }.take(CHUNK)
        var used = 0
        val until = nanoTime() / 1e6 + if (visible.isNotEmpty() || searching) BUDGET_MS else BUDGET_MS / 2
        val ok = bus.withHvEcu(first.ecu) { s ->
            for (c in part) {
                if (nanoTime() / 1e6 > until && used > 0 || epoch != e) break
                used++
                val r = s.execute(c.cmd, 1_000)
                if (epoch != e) break
                readAt[c.key] = nanoTime() / 1e6
                val p = HvDecoder.payload(r.lines, c.cmd)
                val old = answers[c.key]
                if (p != null) {
                    alive += c.ecuKey
                    val seen = c.signals.filter { it.read(p) != null || old?.signals?.contains(it) == true }
                    if (seen.isNotEmpty()) answers[c.key] = RawAnswer(seen, p)
                    continue
                }
                // stara številka se ne sme kazati kot sveža
                if (old != null) answers[c.key] = RawAnswer(old.signals, null)
                if (ToyotaHybridDecoder.negative(ElmResponseParser.frameBytes(r.lines), c.cmd.take(2).toInt(16)) != null) { alive += c.ecuKey; continue }
                val q = (quiet[c.ecuKey] ?: 0) + 1; quiet[c.ecuKey] = q
                if (c.ecuKey !in alive && q >= QUIET_LIMIT) { dead += c.ecuKey; break }
            }
        }
        if (epoch != e || family != f) return false
        if (!searching) { publish(); return false }
        if (!running) return false
        // adapter naslova ne potrdi ali krmilnik molči: vsi njegovi ukazi odpadejo
        if (ok == null) dead += first.ecuKey
        queue = queue.drop(used).let { q -> if (first.ecuKey in dead) q.dropWhile { it.ecuKey == first.ecuKey } else q }
        done = total - queue.size
        if (queue.isEmpty()) return finish()
        publish()
        return false
    }

    private fun finish(): Boolean {
        running = false; searched = true; known = if (partial) known + answers.keys else answers.keys.toSet(); done = total
        publish()
        return true
    }

    private fun publish() {
        val f = family ?: run { _data.value = null; return }
        // po koncu iskanja se številka, ki je dolgo nismo osvežili, obdrži – zaslon pove, da so vidne vrednosti sveže
        _data.value = RawData(f, if (answers.isEmpty()) emptyMap() else f.commands.mapNotNull { c -> answers[c.key]?.let { c to it } }.toMap(), running, searched, done, total)
    }

    private companion object {
        const val CHUNK = 16
        const val BUDGET_MS = 1_200.0
        const val REFRESH_MS = 3_000.0
        /** toliko ukazov brez odgovora na začetku = krmilnika v avtu ni */
        const val QUIET_LIMIT = 3
    }
}
