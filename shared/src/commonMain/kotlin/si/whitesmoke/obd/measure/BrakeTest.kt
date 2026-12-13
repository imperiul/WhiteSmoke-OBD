package si.whitesmoke.obd.measure

import si.whitesmoke.obd.platform.currentTimeMillis

import kotlin.math.max

/**
 * Ciljno zaviranje (FS-ZAV-04, predelano 12. 12. 2026 – prejšnje je bilo preobčutljivo): uporabnik izbere npr.
 * 50 → 0 km/h in pospeši približno do začetne hitrosti. Meritev se začne šele, ko vozilo res zavira (pojemek ≥
 * [BrakeTest.START_DECEL]), ne že ob spustu plina. Primerljivo med vožnjami in vozili (rekordi: čim krajša pot).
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
    /** začetna hitrost je dosežena – zavirajte, ko je varno */
    data class Ready(val kmh: Double) : BrakeTestState
    data class Running(val elapsedS: Double, val kmh: Double, val distanceM: Double) : BrakeTestState
    data class Finished(val event: BrakeEvent) : BrakeTestState
}

/**
 * Pravila:
 *  - pripravljeno je že od (začetna hitrost − [tolerance]) naprej in ostane pripravljeno [READY_HOLD_MS] po spustu plina,
 *  - začetek = zadnji vzorec pred močnim pojemkom; če je bila hitrost višja od začetne, se šteje od prehoda začetne,
 *  - če je voznik začel malo prepočasi (npr. 47 namesto 50 km/h), se pot preračuna na izbrano hitrost (v²) in to pove,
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
    private var readyUntil = Double.NEGATIVE_INFINITY
    private var retry: BrakeRetry? = null
    private var weakSince: Double? = null

    /** koliko pod izbrano hitrostjo se zaviranje še šteje (10 %, vsaj 5 km/h) */
    val tolerance: Double get() = max(5.0, spec.fromKmh * 0.1)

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
        if (kmh >= spec.fromKmh - tolerance) { readyUntil = tMs + READY_HOLD_MS; retry = null }
        val onset = brakingOnset(tMs, kmh)
        if (onset != null && tMs <= readyUntil) {
            if (recent[onset].second >= spec.fromKmh - tolerance) { start(onset); return }
            retry = BrakeRetry.TOO_SLOW
        }
        state = if (kmh >= spec.fromKmh - tolerance) BrakeTestState.Ready(kmh)
        else BrakeTestState.Approach(kmh, kmh >= spec.fromKmh - tolerance - 10, retry)
    }

    /** Indeks vzorca, pri katerem se je začelo močno zaviranje, ali null. Pojemek se meri čez vsaj 0,35 s. */
    private fun brakingOnset(tMs: Double, kmh: Double): Int? {
        val i = recent.indexOfLast { tMs - it.first >= 350 }
        if (i < 0 || decel(recent[i], tMs to kmh) < START_DECEL) return null
        var k = i
        while (k > 0 && decel(recent[k - 1], recent[k]) >= HOLD_DECEL) k--
        // obratno: vzorci enakomerne vožnje pred začetkom zaviranja ne štejejo v zavorno pot
        while (k < recent.lastIndex - 1 && decel(recent[k], recent[k + 1]) < HOLD_DECEL) k++
        return k
    }

    private fun start(onset: Int) {
        val from = recent.subList(onset, recent.size).toList()
        pts.clear(); distance = 0.0; weakSince = null
        val over = from.indexOfLast { it.second >= spec.fromKmh }
        if (over >= 0 && over < from.lastIndex) {
            // zaviranje z višje hitrosti: šteje se od točnega prehoda začetne hitrosti
            pts += interp(from[over], from[over + 1], spec.fromKmh) to spec.fromKmh
            advance(from.drop(over + 1))
        } else if (over >= 0) {
            // še vedno nad začetno hitrostjo – počakaj na prehod
            state = BrakeTestState.Ready(from.last().second)
        } else {
            pts += from.first()
            advance(from.drop(1))
        }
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
        val ref = pts.lastOrNull { tMs - it.first >= 350 } ?: pts.first()
        // zadnji km/h pred ustavitvijo (speljevanje avtomatika, mehko zaviranje) imajo več časa
        val limit = if (kmh < 10) RELEASE_MS * 2 else RELEASE_MS
        val since = if (decel(ref, tMs to kmh) < HOLD_DECEL) weakSince ?: tMs else null
        weakSince = since
        if (since != null && tMs - since >= limit) {
            retry = BrakeRetry.RELEASED
            readyUntil = Double.NEGATIVE_INFINITY
            recent.clear(); recent.addLast(tMs to kmh)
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
        // enak pojemek, druga začetna hitrost: pot raste s kvadratom hitrosti, čas linearno
        val end = spec.toKmh
        val k = if (v0 < spec.fromKmh) (spec.fromKmh * spec.fromKmh - end * end) / (v0 * v0 - end * end) else 1.0
        val kt = if (v0 < spec.fromKmh) (spec.fromKmh - end) / (v0 - end) else 1.0
        state = BrakeTestState.Finished(BrakeEvent(
            startKmh = v0, endKmh = pts.last().second, durationS = dur * kt, distanceM = distance * k,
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
        const val READY_HOLD_MS = 8_000.0

        private fun decel(a: Pair<Double, Double>, b: Pair<Double, Double>) =
            (a.second - b.second) / 3.6 / ((b.first - a.first) / 1000)

        private fun interp(a: Pair<Double, Double>, b: Pair<Double, Double>, v: Double): Double =
            if (b.second == a.second) b.first else a.first + (v - a.second) / (b.second - a.second) * (b.first - a.first)

        private fun seg(a: Pair<Double, Double>, b: Pair<Double, Double>) = (a.second + b.second) / 2 / 3.6 * (b.first - a.first) / 1000
    }
}
