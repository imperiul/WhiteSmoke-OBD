package si.whitesmoke.obd.measure

import kotlin.math.max
import si.whitesmoke.obd.platform.currentTimeMillis

/**
 * Ciljno zaviranje (FS-ZAV-04, pravilo lastnika 13. 12. 2026): uporabnik izbere npr. 50 → 0 km/h. Zavira lahko šele
 * pri 50 km/h ali več; pot in čas se vedno štejeta od točnega prehoda 50 km/h navzdol, tudi če zavira s 65 km/h.
 * Zaviranje = pojemek ≥ [BrakeTest.START_DECEL], spust plina ne šteje. Primerljivo med vožnjami in vozili.
 */
data class BrakeSpec(val fromKmh: Double, val toKmh: Double) {
    val id: String get() = "${fromKmh.toInt()}-${toKmh.toInt()}"

    companion object {
        val PRESETS = listOf(BrakeSpec(50.0, 0.0), BrakeSpec(80.0, 0.0), BrakeSpec(100.0, 0.0), BrakeSpec(100.0, 50.0))
        fun parse(id: String): BrakeSpec? = id.split('-').takeIf { it.size == 2 }?.let { (a, b) ->
            val f = a.toDoubleOrNull(); val t = b.toDoubleOrNull()
            if (f != null && t != null && f > t) BrakeSpec(f, t) else null
        }
    }
}

/** Zakaj poskus ni štel – meritev ostane pripravljena, ponovni pritisk gumba ni potreben. */
enum class BrakeRetry { RELEASED, TOO_SLOW }

sealed interface BrakeTestState {
    data object Idle : BrakeTestState
    /** pospešujte do začetne hitrosti; [near] = manj kot 10 km/h do nje; [retry] = zakaj prejšnji poskus ni štel */
    data class Approach(val kmh: Double?, val near: Boolean, val retry: BrakeRetry? = null) : BrakeTestState
    /** začetna hitrost je dosežena; [braking] = vozilo že zavira, a je še nad njo – meritev steče ob prehodu */
    data class Ready(val kmh: Double, val braking: Boolean = false) : BrakeTestState
    data class Running(val elapsedS: Double, val kmh: Double, val distanceM: Double) : BrakeTestState
    data class Finished(val event: BrakeEvent) : BrakeTestState
}

/**
 * Pravila:
 *  - pripravljeno je samo, dokler je hitrost enaka začetni ali višja,
 *  - šteje se od točnega prehoda začetne hitrosti (linearno med vzorcema), ne od trenutka, ko voznik pritisne zavoro,
 *  - zaviranje, ki se začne pod začetno hitrostjo, ne šteje; če je bilo blizu nje, aplikacija pove, zakaj,
 *  - popuščanje zavore ([RELEASE_MS] brez pojemka) ne »prekine« meritve: poskus se zavrže, plošča čaka na naslednjega.
 */
class BrakeTest(
    val spec: BrakeSpec,
    private val demo: Boolean = false,
    private val now: () -> Long = ::currentTimeMillis,
) {
    var state: BrakeTestState = BrakeTestState.Approach(null, false)
        private set

    /** vzorci zadnjih sekund (čas ms, km/h) – iz njih se poišče začetek zaviranja */
    private val recent = ArrayDeque<Pair<Double, Double>>()
    private val pts = mutableListOf<Pair<Double, Double>>()
    private var distance = 0.0
    /** zaviranje je že zaznano; do konca zadošča blažji pojemek, da stanje ne preskakuje */
    private var braking = false
    private var retry: BrakeRetry? = null
    private var weakSince: Double? = null

    fun feed(tMs: Double, kmh: Double): BrakeTestState {
        if (recent.isNotEmpty() && tMs <= recent.last().first) return state
        recent.addLast(tMs to kmh)
        while (recent.size > 2 && recent.first().first < tMs - 5_000) recent.removeFirst()
        when (state) {
            is BrakeTestState.Approach, is BrakeTestState.Ready -> wait(tMs, kmh)
            is BrakeTestState.Running -> run(tMs, kmh)
            else -> Unit
        }
        return state
    }

    private fun wait(tMs: Double, kmh: Double) {
        val reached = kmh >= spec.fromKmh
        if (reached) retry = null
        val onset = brakingOnset(tMs, kmh)
        braking = onset != null
        if (onset != null && !reached) {
            val startKmh = recent[onset].second
            if (startKmh >= spec.fromKmh) { start(onset); return }
            // običajno ustavljanje pri nizki hitrosti ni ponesrečen poskus
            if (startKmh >= spec.fromKmh - NEAR_KMH) retry = BrakeRetry.TOO_SLOW
        }
        state = if (reached) BrakeTestState.Ready(kmh, braking)
        else BrakeTestState.Approach(kmh, kmh >= spec.fromKmh - NEAR_KMH, retry)
    }

    /** Indeks vzorca, pri katerem se je začelo zaviranje, ali null. Pojemek se meri čez vsaj [WINDOW_MS]. */
    private fun brakingOnset(tMs: Double, kmh: Double): Int? {
        var k = recent.indexOfLast { tMs - it.first >= WINDOW_MS }
        if (k < 0 || decel(recent[k], tMs to kmh) < (if (braking) HOLD_DECEL else START_DECEL)) return null
        // nazaj do začetka; okno namesto sosednjih vzorcev, ker hitri adapterji cele km/h večkrat ponovijo
        while (k > 0) {
            val p = recent[k - 1]
            val q = recent.first { it.first - p.first >= WINDOW_MS }
            if (p.second < recent[k].second || decel(p, q) < HOLD_DECEL) break
            k--
        }
        // vzorci enakomerne vožnje pred začetkom zaviranja ne štejejo v zavorno pot
        while (k < recent.lastIndex - 1 && decel(recent[k], recent[k + 1]) < HOLD_DECEL) k++
        return k
    }

    /** Začetek meritve: točen prehod začetne hitrosti med zadnjim vzorcem nad njo in prvim pod njo. */
    private fun start(onset: Int) {
        val from = recent.drop(onset)
        val above = from.indexOfLast { it.second >= spec.fromKmh }
        distance = 0.0; weakSince = null
        pts.clear()
        pts += interp(from[above], from[above + 1], spec.fromKmh) to spec.fromKmh
        advance(from.drop(above + 1))
    }

    private fun advance(list: List<Pair<Double, Double>>) {
        state = BrakeTestState.Running(0.0, pts.last().second, 0.0)
        for (p in list) if (state is BrakeTestState.Running) run(p.first, p.second)
    }

    private fun run(tMs: Double, kmh: Double) {
        val a = pts.last()
        if (tMs <= a.first) return
        val stopAt = if (spec.toKmh <= 0.0) 0.5 else spec.toKmh
        if (kmh <= stopAt) {
            // konec: pri cilju > 0 linearno do točnega prehoda, pri 0 do prvega vzorca v mirovanju
            val end = if (spec.toKmh > 0) interp(a, tMs to kmh, spec.toKmh) to spec.toKmh else tMs to 0.0
            distance += seg(a, end)
            pts += end
            finish()
            return
        }
        distance += seg(a, tMs to kmh)
        pts += tMs to kmh
        val ref = pts.lastOrNull { tMs - it.first >= WINDOW_MS } ?: pts.first()
        // zadnji km/h pred ustavitvijo (speljevanje avtomatika, mehko zaviranje) imajo več časa
        val limit = if (kmh < 10) RELEASE_MS * 2 else RELEASE_MS
        val since = if (decel(ref, tMs to kmh) < HOLD_DECEL) weakSince ?: tMs else null
        weakSince = since
        if (since != null && tMs - since >= limit) {
            retry = BrakeRetry.RELEASED
            recent.clear(); recent.addLast(tMs to kmh); braking = false
            wait(tMs, kmh)
            return
        }
        state = BrakeTestState.Running((tMs - pts.first().first) / 1000, kmh, distance)
    }

    private fun finish() {
        val t0 = pts.first().first
        val v0 = pts.first().second
        val dur = (pts.last().first - t0) / 1000
        val avg = if (dur > 0) (v0 - pts.last().second) / 3.6 / dur else 0.0
        var peak = 0.0
        for (i in pts.indices) for (j in i + 1 until pts.size) {
            val dt = (pts[j].first - pts[i].first) / 1000
            if (dt >= 0.5) { peak = max(peak, (pts[i].second - pts[j].second) / 3.6 / dt); break }
        }
        state = BrakeTestState.Finished(BrakeEvent(
            startKmh = v0, endKmh = pts.last().second, durationS = dur, distanceM = distance,
            avgDecel = avg, peakDecel = max(avg, peak), fullStop = spec.toKmh <= 0.0,
            projectedStopM = StoppingDistance.brakingM(spec.fromKmh, avg), timestampMs = now(), demo = demo,
            trace = pts.map { TracePoint((it.first - t0) / 1000, it.second) }, spec = spec,
        ))
    }

    companion object {
        /** m/s²: od tu naprej gre za zaviranje (motorno zaviranje in zračni upor sta pod ~1,5) */
        const val START_DECEL = 2.5
        const val HOLD_DECEL = 1.0
        const val RELEASE_MS = 1_200.0
        const val WINDOW_MS = 350.0
        /** »skoraj«: toliko pod začetno hitrostjo se plošča obarva oranžno */
        const val NEAR_KMH = 10.0

        private fun decel(a: Pair<Double, Double>, b: Pair<Double, Double>) =
            (a.second - b.second) / 3.6 / ((b.first - a.first) / 1000)

        private fun interp(a: Pair<Double, Double>, b: Pair<Double, Double>, v: Double): Double =
            if (b.second == a.second) b.first else a.first + (v - a.second) / (b.second - a.second) * (b.first - a.first)

        private fun seg(a: Pair<Double, Double>, b: Pair<Double, Double>) = (a.second + b.second) / 2 / 3.6 * (b.first - a.first) / 1000
    }
}
