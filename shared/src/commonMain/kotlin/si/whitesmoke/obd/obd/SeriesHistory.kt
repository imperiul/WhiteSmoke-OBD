package si.whitesmoke.obd.obd

/**
 * Zgodovina ene vrednosti za grafe do 1 ure (FS-GRF-02, zahteva lastnika 12. 12. 2026), samo v pomnilniku.
 * Zadnjih 5 minut ostane v polni ločljivosti, starejše se stisne v okna po 10 s, od katerih ostaneta najmanjša in
 * največja vrednost – konice so zato vidne tudi na enournem grafu, poraba pomnilnika pa je omejena.
 * Vzorci so zapisani kot gola števila (16 bajtov na vzorec); objekti nastanejo le za obdobje, ki ga graf riše.
 * Ni varna za več niti – kličoči jo zaklene.
 */
class SeriesHistory(
    private val rawMs: Double = 5 * 60_000.0,
    private val maxRaw: Int = 3_000,
    private val bucketMs: Double = 10_000.0,
    private val totalMs: Double = 60 * 60_000.0,
) {
    private val raw = SampleRing()
    private val old = SampleRing()
    private var bucketStart = Double.NaN
    private var lo: Sample? = null
    private var hi: Sample? = null

    val last: Sample? get() = raw.lastOrNull()

    fun add(s: Sample) {
        raw.addLast(s)
        while (raw.size > maxRaw || raw.time(0) < s.timeMs - rawMs) compress(raw.removeFirst())
        while (old.isNotEmpty() && old.time(0) < s.timeMs - totalMs - bucketMs) old.removeFirst()
    }

    private fun compress(s: Sample) {
        if (bucketStart.isNaN() || s.timeMs >= bucketStart + bucketMs) {
            bucket().forEach(old::addLast)
            bucketStart = s.timeMs; lo = s; hi = s
            return
        }
        if (s.value < lo!!.value) lo = s
        if (s.value > hi!!.value) hi = s
    }

    private fun bucket(): List<Sample> {
        val a = lo ?: return emptyList(); val b = hi ?: return emptyList()
        return if (a === b) listOf(a) else if (a.timeMs <= b.timeMs) listOf(a, b) else listOf(b, a)
    }

    /** Vzorci od [fromMs] naprej; z [lead] tudi zadnji vzorec pred tem, da se črta grafa začne na levem robu. */
    fun since(fromMs: Double, lead: Boolean = false): List<Sample> {
        val out = ArrayList<Sample>()
        var before: Sample? = null
        // vrstni red delov je tudi časovni red: stisnjeno, tekoče okno, zadnjih 5 minut
        fun take(r: SampleRing) {
            val i = r.firstFrom(fromMs)
            if (out.isEmpty() && i > 0) before = r[i - 1]
            for (k in i until r.size) out += r[k]
        }
        if (raw.isEmpty() || raw.time(0) > fromMs) {
            take(old)
            bucket().forEach { if (it.timeMs >= fromMs || out.isNotEmpty()) out += it else before = it }
        }
        take(raw)
        if (lead) before?.let { out.add(0, it) }
        return out
    }
}

/** Krožna vrsta vzorcev, urejenih po času; raste po potrebi. */
internal class SampleRing {
    private var t = DoubleArray(16)
    private var v = DoubleArray(16)
    private var head = 0
    var size = 0; private set

    fun isEmpty() = size == 0
    fun isNotEmpty() = size > 0
    private fun at(i: Int) = (head + i) and (t.size - 1)
    fun time(i: Int): Double = t[at(i)]
    operator fun get(i: Int) = Sample(t[at(i)], v[at(i)])
    fun lastOrNull(): Sample? = if (size == 0) null else get(size - 1)

    fun addLast(s: Sample) {
        if (size == t.size) {
            val nt = DoubleArray(size * 2); val nv = DoubleArray(size * 2)
            for (i in 0 until size) { nt[i] = t[at(i)]; nv[i] = v[at(i)] }
            t = nt; v = nv; head = 0
        }
        val i = at(size); t[i] = s.timeMs; v[i] = s.value; size++
    }

    fun removeFirst(): Sample = get(0).also { head = at(1); size-- }

    /** Prvi vzorec s časom [ms] ali pozneje (bisekcija); [size], če ga ni. */
    fun firstFrom(ms: Double): Int {
        var lo = 0; var hi = size
        while (lo < hi) { val m = (lo + hi) / 2; if (time(m) < ms) lo = m + 1 else hi = m }
        return lo
    }
}
