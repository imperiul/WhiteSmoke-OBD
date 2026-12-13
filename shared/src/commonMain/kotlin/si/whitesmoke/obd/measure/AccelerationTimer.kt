package si.whitesmoke.obd.measure

import si.whitesmoke.obd.platform.currentTimeMillis

import kotlin.math.max
import kotlin.math.sqrt

/** Kaj merimo (FS-MER-01 … -03). [fromKmh] = 0 pomeni speljevanje z mesta. */
data class RunSpec(
    val id: String,
    val fromKmh: Double,
    val toKmh: Double?,
    val distanceM: Double? = null,
) {
    val standingStart get() = fromKmh <= 0.0

    companion object {
        const val QUARTER_MILE_M = 402.336
        val ZERO_100 = RunSpec("0-100", 0.0, 100.0)
        val QUARTER = RunSpec("0-402m", 0.0, null, QUARTER_MILE_M)
        val ZERO_60 = RunSpec("0-60", 0.0, 60.0)
        val R60_120 = RunSpec("60-120", 60.0, 120.0)
        val R80_120 = RunSpec("80-120", 80.0, 120.0)
        val PRESETS = listOf(ZERO_100, QUARTER, ZERO_60, R60_120, R80_120)
        fun custom(from: Double, to: Double) = RunSpec("${from.toInt()}-${to.toInt()}", from, to)
    }
}

data class TracePoint(val tS: Double, val kmh: Double)

data class AccelResult(
    val spec: RunSpec,
    val timeS: Double,
    val endKmh: Double,
    val distanceM: Double,
    val maxKmh: Double,
    /** 0–100 km/h znotraj poskusa 0–402 m (če je bil dosežen) */
    val split100S: Double?,
    val sampleHz: Double,
    val timestampMs: Long,
    val demo: Boolean,
    val trace: List<TracePoint>,
)

sealed interface TimerState {
    data object Idle : TimerState
    /** Pri speljevanju z mesta je treba najprej ustaviti vozilo; pri intervalu pa biti pod začetno hitrostjo. */
    data object NeedsSetup : TimerState
    data object Armed : TimerState
    data class Running(val elapsedS: Double, val kmh: Double, val distanceM: Double) : TimerState
    data class Finished(val result: AccelResult) : TimerState
    data class Aborted(val reason: AbortReason) : TimerState
}

enum class AbortReason { SPEED_DROPPED, TIMEOUT, STOPPED, NO_DATA }

/**
 * Merilnik pospeška iz zaporedja (čas, hitrost) – FS-MER-01 … -04. Brez Androida, zato ga preverjajo enotni preizkusi.
 *
 * Natančnost: ELM327 vrne hitrost kot celo število km/h, kloni pa le 3–10-krat na sekundo. Zato:
 *  - vsak vzorec ima svoj časovni žig (sredina med pošiljanjem in odgovorom),
 *  - prehod mejne hitrosti se linearno interpolira med sosednjima vzorcema,
 *  - trenutek speljevanja se oceni z ekstrapolacijo prvih dveh vzorcev v gibanju nazaj do 0 km/h,
 *  - razdalja je integral hitrosti po času (trapezno pravilo), prehod razdalje se reši znotraj odseka
 *    ob predpostavki enakomernega pospeška.
 *
 * Strpnost (zahteva lastnika 12. 12. 2026): menjava prestave, zdrs koles, poseg ESP ali zatišje ne prekinejo meritve –
 * čas teče naprej. Konča jo šele ustavitev ali padec za več kot [MAX_DIP_KMH], ki traja [DIP_HOLD_MS]. Posamezen
 * nemogoč vzorec (poceni kloni občasno vrnejo 0 ali tujo vrednost) se zavrže, če ga naslednji ne potrdi.
 */
class AccelerationTimer(
    private val spec: RunSpec,
    private val demo: Boolean = false,
    private val now: () -> Long = ::currentTimeMillis,
    private val maxDurationS: Double = 120.0,
) {
    var state: TimerState = TimerState.NeedsSetup
        private set

    private var last: TracePointMs? = null
    private var lastZeroMs: Double? = null
    private var firstMoving: TracePointMs? = null
    private var t0: Double? = null
    private val samples = mutableListOf<TracePointMs>()
    private var distance = 0.0
    private var maxKmh = 0.0
    private var split100: Double? = null
    private var sampleCount = 0

    /** od kdaj je hitrost precej pod doseženim vrhom; null = ni */
    private var dipSince: Double? = null
    /** sumljiv skok, ki čaka na potrditev z naslednjim vzorcem */
    private var suspect: TracePointMs? = null

    private data class TracePointMs(val tMs: Double, val kmh: Double)

    fun feed(tMs: Double, kmh: Double): TimerState {
        val p = TracePointMs(tMs, kmh)
        when (state) {
            TimerState.NeedsSetup, TimerState.Armed -> arm(p)
            is TimerState.Running -> run(p)
            else -> Unit
        }
        last = p
        return state
    }

    private fun arm(p: TracePointMs) {
        if (spec.standingStart) {
            if (p.kmh <= 0.5) {
                lastZeroMs = p.tMs; firstMoving = null; state = TimerState.Armed; return
            }
            if (state != TimerState.Armed) return
            val fm = firstMoving
            if (fm == null) { firstMoving = p; return }
            // drugi vzorec v gibanju → ocena trenutka speljevanja
            val aKmhPerMs = (p.kmh - fm.kmh) / (p.tMs - fm.tMs)
            val z = lastZeroMs ?: fm.tMs
            val start = if (aKmhPerMs > 0) (fm.tMs - fm.kmh / aKmhPerMs).coerceIn(z, fm.tMs) else z
            t0 = start
            samples.clear()
            samples += TracePointMs(start, 0.0)
            samples += fm
            distance = segmentDistance(samples[0], fm)
            maxKmh = fm.kmh
            sampleCount = 2
            state = TimerState.Running((fm.tMs - start) / 1000, fm.kmh, distance)
            run(p)
        } else {
            val prev = last
            if (p.kmh < spec.fromKmh) { state = TimerState.Armed; return }
            if (state == TimerState.Armed && prev != null && prev.kmh < spec.fromKmh) {
                val start = interpTime(prev, p, spec.fromKmh)
                t0 = start
                val sp = TracePointMs(start, spec.fromKmh)
                samples.clear(); samples += sp
                distance = 0.0; maxKmh = spec.fromKmh; sampleCount = 1
                state = TimerState.Running(0.0, spec.fromKmh, 0.0)
                run(p)
            }
        }
    }

    /** Ali je sprememba fizikalno nemogoča (več kot ~2 g, pri celih km/h in kratkem razmiku z rezervo). */
    private fun implausible(a: TracePointMs, p: TracePointMs): Boolean {
        val dv = kotlin.math.abs(p.kmh - a.kmh) - 2
        return dv > 0 && dv / 3.6 / ((p.tMs - a.tMs) / 1000) > 20.0
    }

    private fun run(p: TracePointMs) {
        val start = t0 ?: return
        val a = samples.last()
        if (p.tMs <= a.tMs) return
        if (implausible(a, p)) {
            val s = suspect
            // prvi nemogoč vzorec počaka; če naslednji kaže isto, je res (npr. izguba oprijema ali vrzel v podatkih)
            if (s == null || kotlin.math.abs(s.kmh - p.kmh) > 10) { suspect = p; return }
        }
        suspect = null
        sampleCount++
        val segD = segmentDistance(a, p)

        // split 0–100 pri 1/4 milje
        if (spec.distanceM != null && split100 == null && a.kmh < 100 && p.kmh >= 100) {
            split100 = (interpTime(a, p, 100.0) - start) / 1000
        }
        // cilj: hitrost
        spec.toKmh?.let { target ->
            if (a.kmh < target && p.kmh >= target) {
                val tc = interpTime(a, p, target)
                samples += TracePointMs(tc, target)
                distance += segmentDistance(a, TracePointMs(tc, target))
                finish(tc, target)
                return
            }
        }
        // cilj: razdalja
        spec.distanceM?.let { target ->
            if (distance < target && distance + segD >= target) {
                val va = a.kmh / 3.6
                val dt = (p.tMs - a.tMs) / 1000
                val k = (p.kmh - a.kmh) / 3.6 / dt
                val rem = target - distance
                val tau = if (kotlin.math.abs(k) < 1e-9) rem / max(va, 1e-6)
                else (-va + sqrt(max(0.0, va * va + 2 * k * rem))) / k
                val tc = a.tMs + tau * 1000
                val vEnd = (va + k * tau) * 3.6
                distance = target
                samples += TracePointMs(tc, vEnd)
                finish(tc, vEnd)
                return
            }
        }

        distance += segD
        samples += p
        maxKmh = max(maxKmh, p.kmh)
        val elapsed = (p.tMs - start) / 1000
        val low = p.kmh < maxKmh - MAX_DIP_KMH || (!spec.standingStart && p.kmh < spec.fromKmh - MAX_DIP_KMH)
        val since = if (low) dipSince ?: p.tMs else null
        dipSince = since
        state = when {
            elapsed > maxDurationS -> TimerState.Aborted(AbortReason.TIMEOUT)
            p.kmh <= 0.5 -> TimerState.Aborted(AbortReason.STOPPED)
            since != null && p.tMs - since >= DIP_HOLD_MS -> TimerState.Aborted(AbortReason.SPEED_DROPPED)
            else -> TimerState.Running(elapsed, p.kmh, distance)
        }
    }

    private fun finish(tc: Double, vEnd: Double) {
        val start = t0!!
        val duration = (tc - start) / 1000
        maxKmh = max(maxKmh, vEnd)
        state = TimerState.Finished(
            AccelResult(
                spec = spec,
                timeS = duration,
                endKmh = vEnd,
                distanceM = distance,
                maxKmh = maxKmh,
                split100S = split100,
                sampleHz = if (duration > 0) (sampleCount - 1) / duration else 0.0,
                timestampMs = now(),
                demo = demo,
                trace = samples.map { TracePoint((it.tMs - start) / 1000, it.kmh) },
            ),
        )
    }

    companion object {
        /** večji in dalj časa trajajoč padec pomeni, da je voznik poskus opustil */
        const val MAX_DIP_KMH = 20.0
        const val DIP_HOLD_MS = 3_000.0

        /** Čas, ko linearno med a in b dosežemo hitrost v. */
        private fun interpTime(a: TracePointMs, b: TracePointMs, v: Double): Double =
            if (b.kmh == a.kmh) b.tMs else a.tMs + (v - a.kmh) / (b.kmh - a.kmh) * (b.tMs - a.tMs)

        /** Trapezna razdalja v metrih. */
        private fun segmentDistance(a: TracePointMs, b: TracePointMs) = (a.kmh + b.kmh) / 2 / 3.6 * (b.tMs - a.tMs) / 1000
    }
}

/** Poljubna razdalja z mesta (npr. 0–201 m), FS-MER-07. */
fun RunSpec.Companion.customDistance(m: Double) = RunSpec("0-${m.toInt()}m", 0.0, null, m)

/** Spec iz shranjenega id (npr. »0-100«, »50-120«, »0-402m«, »0-201m«). */
fun RunSpec.Companion.parse(id: String): RunSpec? {
    PRESETS.firstOrNull { it.id == id }?.let { return it }
    if (id.startsWith("0-") && id.endsWith("m")) return id.removePrefix("0-").removeSuffix("m").toDoubleOrNull()?.takeIf { it > 0 }?.let { customDistance(it) }
    val p = id.split('-'); if (p.size != 2) return null
    val f = p[0].toDoubleOrNull(); val t = p[1].toDoubleOrNull()
    return if (f != null && t != null && t > f) custom(f, t) else null
}
