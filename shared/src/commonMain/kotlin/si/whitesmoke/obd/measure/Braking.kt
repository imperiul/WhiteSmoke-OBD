package si.whitesmoke.obd.measure

import si.whitesmoke.obd.platform.currentTimeMillis

import kotlin.math.max

const val G = 9.80665

/**
 * Izračun zaustavne poti (FS-ZAV-01): reakcijska pot + zavorna pot pri enakomernem pojemku.
 *   reakcijska = v · t_r,   zavorna = v² / (2 · a),   v v m/s.
 */
object StoppingDistance {
    fun reactionM(kmh: Double, reactionS: Double) = kmh / 3.6 * reactionS
    fun brakingM(kmh: Double, decel: Double): Double = if (decel <= 0) Double.POSITIVE_INFINITY else (kmh / 3.6).let { it * it / (2 * decel) }
    fun totalM(kmh: Double, reactionS: Double, decel: Double) = reactionM(kmh, reactionS) + brakingM(kmh, decel)

    /** Privzeti pojemki (m/s²). */
    const val NORMAL = 5.0
    const val STRONG = 8.0
}

/** Zaznan dogodek zaviranja (FS-ZAV-02). */
data class BrakeEvent(
    val startKmh: Double,
    val endKmh: Double,
    val durationS: Double,
    val distanceM: Double,
    val avgDecel: Double,
    val peakDecel: Double,
    val fullStop: Boolean,
    /** ocena zavorne poti od začetne hitrosti do 0 pri izmerjenem povprečnem pojemku */
    val projectedStopM: Double,
    val timestampMs: Long,
    val demo: Boolean,
    val trace: List<TracePoint>,
    /** ciljno zaviranje (npr. 50 → 0 km/h); null = samodejno zaznano zaviranje */
    val spec: BrakeSpec? = null,
) {
    /** ciljno zaviranje se je začelo malo pod izbrano hitrostjo – pot in čas sta preračunana nanjo */
    val normalized: Boolean get() = spec != null && startKmh < spec.fromKmh - 0.5
}

/**
 * Pasivno spremljanje zaviranja iz hitrosti OBD (FS-ZAV-02). Aplikacija ne posega v ABS/ESP ali zavore –
 * samo opazuje, kako hitro pada hitrost, in iz tega izračuna povprečni pojemek in pot.
 */
class BrakingMonitor(
    private val demo: Boolean = false,
    private val now: () -> Long = ::currentTimeMillis,
    private val startDecel: Double = 3.0,
    private val endDecel: Double = 1.0,
    private val minStartKmh: Double = 20.0,
    private val minDropKmh: Double = 15.0,
) {
    private var prev: Pair<Double, Double>? = null
    private val event = mutableListOf<Pair<Double, Double>>()
    private var weakSegments = 0
    val active get() = event.isNotEmpty()

    /** Vrne zaključen dogodek, ko se zaviranje konča, sicer null. */
    fun feed(tMs: Double, kmh: Double): BrakeEvent? {
        val p = prev
        prev = tMs to kmh
        if (p == null || tMs <= p.first) return null
        val decel = (p.second - kmh) / 3.6 / ((tMs - p.first) / 1000)

        if (event.isEmpty()) {
            if (p.second >= minStartKmh && decel >= startDecel) {
                event += p; event += tMs to kmh; weakSegments = 0
            }
            return null
        }
        event += tMs to kmh
        weakSegments = if (decel < endDecel) weakSegments + 1 else 0
        return when {
            kmh <= 1.0 -> close(fullStop = true)
            weakSegments >= 2 -> { repeat(2) { event.removeAt(event.lastIndex) }; close(false) }
            else -> null
        }
    }

    private fun close(fullStop: Boolean): BrakeEvent? {
        val pts = event.toList()
        event.clear()
        val v0 = pts.first().second
        val v1 = pts.last().second
        if (v0 - v1 < minDropKmh) return null
        val t0 = pts.first().first
        val dur = (pts.last().first - t0) / 1000
        var dist = 0.0
        for (i in 1 until pts.size) dist += (pts[i - 1].second + pts[i].second) / 2 / 3.6 * (pts[i].first - pts[i - 1].first) / 1000
        val avg = (v0 - v1) / 3.6 / dur
        return BrakeEvent(
            startKmh = v0, endKmh = v1, durationS = dur, distanceM = dist, avgDecel = avg, peakDecel = max(avg, peakOver(pts, 500.0)),
            fullStop = fullStop, projectedStopM = StoppingDistance.brakingM(v0, avg), timestampMs = now(), demo = demo,
            trace = pts.map { TracePoint((it.first - t0) / 1000, it.second) },
        )
    }

    /**
     * Največji pojemek čez okno vsaj [windowMs]: hitrost je v celih km/h, zato bi razlika dveh bližnjih vzorcev
     * (npr. 0,2 s) zaradi zaokroževanja precenila vrh za več kot 1 m/s².
     */
    private fun peakOver(pts: List<Pair<Double, Double>>, windowMs: Double): Double {
        var best = 0.0
        var j = 0
        for (i in pts.indices) {
            if (j < i) j = i
            while (j < pts.lastIndex && pts[j].first - pts[i].first < windowMs) j++
            val dt = pts[j].first - pts[i].first
            if (dt >= windowMs) best = max(best, (pts[i].second - pts[j].second) / 3.6 / (dt / 1000))
        }
        return best
    }
}