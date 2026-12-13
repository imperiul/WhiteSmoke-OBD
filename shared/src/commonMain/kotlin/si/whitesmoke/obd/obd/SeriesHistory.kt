package si.whitesmoke.obd.obd

/**
 * Zgodovina ene vrednosti za grafe do 1 ure (FS-GRF-02, zahteva lastnika 12. 12. 2026), samo v pomnilniku.
 * Zadnjih 5 minut ostane v polni ločljivosti, starejše se stisne v okna po 10 s, od katerih ostaneta najmanjša in
 * največja vrednost – konice so zato vidne tudi na enournem grafu, poraba pomnilnika pa je omejena.
 * Ni varna za več niti – kličoči jo zaklene.
 */
class SeriesHistory(
    private val rawMs: Double = 5 * 60_000.0,
    private val maxRaw: Int = 3_000,
    private val bucketMs: Double = 10_000.0,
    private val totalMs: Double = 60 * 60_000.0,
) {
    private val raw = ArrayDeque<Sample>()
    private val old = ArrayDeque<Sample>()
    private var bucketStart = Double.NaN
    private var lo: Sample? = null
    private var hi: Sample? = null

    val last: Sample? get() = raw.lastOrNull()

    fun add(s: Sample) {
        raw.addLast(s)
        while (raw.size > maxRaw || raw.first().timeMs < s.timeMs - rawMs) compress(raw.removeFirst())
        while (old.isNotEmpty() && old.first().timeMs < s.timeMs - totalMs - bucketMs) old.removeFirst()
    }

    private fun compress(s: Sample) {
        if (bucketStart.isNaN() || s.timeMs >= bucketStart + bucketMs) {
            old.addAll(bucket())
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
        val all = if (raw.isNotEmpty() && raw.first().timeMs <= fromMs) raw.toList() else old + bucket() + raw
        val i = all.indexOfFirst { it.timeMs >= fromMs }
        if (i < 0) return if (lead) all.takeLast(1) else emptyList()
        return all.subList(if (lead && i > 0) i - 1 else i, all.size)
    }
}
