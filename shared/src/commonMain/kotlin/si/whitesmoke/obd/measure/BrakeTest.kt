package si.whitesmoke.obd.measure

import si.whitesmoke.obd.platform.currentTimeMillis

import kotlin.math.max

/**
 * Ciljno zaviranje (FS-ZAV-04, zahteva lastnika 7. 12. 2026): uporabnik izbere npr. 50 → 0 km/h. Ko vozilo doseže
 * začetno hitrost, se zaslon obarva (»Zavirajte zdaj«); meritev teče od trenutka, ko hitrost pade pod začetno, do
 * končne hitrosti. Primerljivo med vožnjami in vozili (rekordi: čim krajša pot).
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

sealed interface BrakeTestState {
    data object Idle : BrakeTestState
    /** pospešujte do začetne hitrosti; [near] = manj kot 5 km/h do nje */
    data class Approach(val kmh: Double?, val near: Boolean) : BrakeTestState
    /** začetna hitrost je dosežena – zavirajte, ko je varno */
    data class Ready(val kmh: Double) : BrakeTestState
    data class Running(val elapsedS: Double, val kmh: Double, val distanceM: Double) : BrakeTestState
    data class Finished(val event: BrakeEvent) : BrakeTestState
    data class Aborted(val reason: BrakeAbort) : BrakeTestState
}

enum class BrakeAbort { SPEED_ROSE, TIMEOUT }

class BrakeTest(
    val spec: BrakeSpec,
    private val demo: Boolean = false,
    private val now: () -> Long = ::currentTimeMillis,
    private val maxDurationS: Double = 30.0,
) {
    var state: BrakeTestState = BrakeTestState.Approach(null, false)
        private set

    private var last: Pair<Double, Double>? = null
    private var reached = false
    private val pts = mutableListOf<Pair<Double, Double>>()
    private var distance = 0.0

    fun feed(tMs: Double, kmh: Double): BrakeTestState {
        val prev = last
        last = tMs to kmh
        when (state) {
            is BrakeTestState.Approach, is BrakeTestState.Ready -> wait(prev, tMs, kmh)
            is BrakeTestState.Running -> run(tMs, kmh)
            else -> Unit
        }
        return state
    }

    private fun wait(prev: Pair<Double, Double>?, tMs: Double, kmh: Double) {
        if (kmh >= spec.fromKmh) { reached = true; state = BrakeTestState.Ready(kmh); return }
        if (reached && prev != null && prev.second >= spec.fromKmh && tMs > prev.first) {
            // prehod začetne hitrosti navzdol – začetek meritve
            val tc = interp(prev, tMs to kmh, spec.fromKmh)
            pts.clear(); pts += tc to spec.fromKmh
            distance = 0.0
            state = BrakeTestState.Running(0.0, spec.fromKmh, 0.0)
            run(tMs, kmh)
            return
        }
        reached = false
        state = BrakeTestState.Approach(kmh, kmh >= spec.fromKmh - 5)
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
        val elapsed = (tMs - pts.first().first) / 1000
        state = when {
            kmh > spec.fromKmh + 5 -> BrakeTestState.Aborted(BrakeAbort.SPEED_ROSE)
            elapsed > maxDurationS -> BrakeTestState.Aborted(BrakeAbort.TIMEOUT)
            else -> BrakeTestState.Running(elapsed, kmh, distance)
        }
    }

    private fun finish() {
        val t0 = pts.first().first
        val dur = (pts.last().first - t0) / 1000
        val avg = if (dur > 0) (spec.fromKmh - pts.last().second) / 3.6 / dur else 0.0
        var peak = 0.0
        for (i in pts.indices) for (j in i + 1 until pts.size) {
            val dt = (pts[j].first - pts[i].first) / 1000
            if (dt >= 0.5) { peak = max(peak, (pts[i].second - pts[j].second) / 3.6 / dt); break }
        }
        state = BrakeTestState.Finished(BrakeEvent(
            startKmh = spec.fromKmh, endKmh = pts.last().second, durationS = dur, distanceM = distance,
            avgDecel = avg, peakDecel = max(avg, peak), fullStop = spec.toKmh <= 0.0,
            projectedStopM = StoppingDistance.brakingM(spec.fromKmh, avg), timestampMs = now(), demo = demo,
            trace = pts.map { TracePoint((it.first - t0) / 1000, it.second) }, spec = spec,
        ))
    }

    private companion object {
        fun interp(a: Pair<Double, Double>, b: Pair<Double, Double>, v: Double): Double =
            if (b.second == a.second) b.first else a.first + (v - a.second) / (b.second - a.second) * (b.first - a.first)

        fun seg(a: Pair<Double, Double>, b: Pair<Double, Double>) = (a.second + b.second) / 2 / 3.6 * (b.first - a.first) / 1000
    }
}
