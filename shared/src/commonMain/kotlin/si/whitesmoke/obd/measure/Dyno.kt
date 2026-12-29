package si.whitesmoke.obd.measure

import kotlin.math.abs
import kotlin.math.sqrt

/** Navor in moč pri nekih vrtljajih; [kw] = [nm] × [rpm] / 9549,3 iz istega trenutka. */
data class DynoPoint(val timeMs: Double, val rpm: Double, val nm: Double, val kw: Double)

/** Največja moč in navor v tej povezavi ter vrtljaji, pri katerih sta bila dosežena. */
data class EnginePeak(val kw: Double, val kwRpm: Double, val nm: Double, val nmRpm: Double)

/** Najvišje doslej po pasovih vrtljajev: [torque] za črto navora, [power] za črto moči (vrhova v pasu nista nujno pri istih vrtljajih). */
data class DynoHighest(val torque: List<PowerPoint>, val power: List<PowerPoint>)

/** Krivulja enega samega potega v eni prestavi; [fullThrottle] = avto je med potegom javil do konca pritisnjen pedal. */
data class DynoPull(val curve: List<PowerPoint>, val fullThrottle: Boolean) {
    /** Boljši je močnejši poteg in tisti čez širši razpon vrtljajev (poteg v višji prestavi pokaže le konec krivulje). */
    val score: Double get() = curve.maxOf { it.kw } * sqrt(curve.last().rpm - curve.first().rpm)
}

/**
 * Navor in moč iz podatkov vozila (FS-NAV-05, poročilo lastnika 27. 12. 2026, da graf odstopa). Nič se ne oceni iz mase, zračnega upora
 * ali naklona – teh vrednosti avto ne pošilja. Poskrbljeno je le, da so prebrane vrednosti pravilno združene:
 *  - vrtljaji se preračunajo na trenutek, ko je bil prebran navor (med dvema branjema linearno);
 *  - menjava prestave (vrtljaji med branjema padejo) se ne šteje;
 *  - največja vrednost velja šele, ko jo potrdijo sosednja branja (mediana navora treh zaporednih), zato posamezen skok ni rekord;
 *  - krivulja po vrtljajih je en poteg v eni prestavi, ne največje vrednosti različnih voženj pri različnem plinu; v vsakem pasu
 *    vrtljajev je srednja vrednost (mediana);
 *  - dokler takega potega ni, [highest] pove najvišjo potrjeno vrednost v vsakem pasu vrtljajev pri katerem koli plinu.
 */
class DynoRecorder {
    private class Reading(val t: Double, val v: Double)

    private var torque: Reading? = null
    private var used = true
    private var rpm: Reading? = null
    private var pedal: Pair<Double, Boolean?>? = null
    private val points = ArrayDeque<DynoPoint>()
    private val recent = ArrayDeque<DynoPoint>()
    private val segment = mutableListOf<Pair<DynoPoint, Boolean?>>()

    private val bestNm = mutableMapOf<Int, PowerPoint>()
    private val bestKw = mutableMapOf<Int, PowerPoint>()

    /** Najvišji potrjeni navor in moč po pasovih vrtljajev (FS-NAV-06); vsaka točka je dejansko branje, ne ocena in ne krivulja polnega plina. */
    val highest: DynoHighest get() = DynoHighest(bestNm.entries.sortedBy { it.key }.map { it.value }, bestKw.entries.sortedBy { it.key }.map { it.value })

    var peak: EnginePeak? = null
        private set
    var pull: DynoPull? = null
        private set

    fun reset() { torque = null; used = true; rpm = null; pedal = null; points.clear(); recent.clear(); segment.clear(); bestNm.clear(); bestKw.clear(); peak = null; pull = null }

    fun points(fromMs: Double): List<DynoPoint> = points.filter { it.timeMs >= fromMs }

    /** [full]: true = pedal do konca, false = ni do konca, null = iz tega podatka se ne da vedeti */
    fun pedal(tMs: Double, full: Boolean?) { pedal = tMs to full }

    /** Nov navor; vrne točko, če so vrtljaji iz iste poizvedbe že znani. */
    fun torque(tMs: Double, nm: Double): DynoPoint? {
        torque = Reading(tMs, nm); used = false
        val r = rpm ?: return null
        return if (abs(r.t - tMs) <= SAME_MS) add(tMs, r.v, nm) else null
    }

    /** Novi vrtljaji; vrne točko za prej prebrani navor, če ga objameta dve dovolj bližnji branji vrtljajev. */
    fun rpm(tMs: Double, v: Double): DynoPoint? {
        val before = rpm
        rpm = Reading(tMs, v)
        val q = torque ?: return null
        val shift = before != null && tMs - before.t <= GAP_MS && v < before.v * SHIFT_DROP
        if (shift) { segment.clear(); recent.clear() }
        if (used) return null
        if (abs(tMs - q.t) <= SAME_MS) { if (shift) { used = true; return null }; return add(q.t, v, q.v) }
        if (before == null || q.t < before.t || q.t > tMs || tMs - before.t > GAP_MS) return null
        if (shift) { used = true; return null }
        return add(q.t, before.v + (v - before.v) * (q.t - before.t) / (tMs - before.t), q.v)
    }

    private fun add(t: Double, r: Double, nm: Double): DynoPoint? {
        used = true
        if (!r.isFinite() || !nm.isFinite() || r < 0) return null
        val p = DynoPoint(t, r, nm, nm * r / KW)
        points.addLast(p)
        while (points.size > MAX_POINTS || points.first().timeMs < t - WINDOW_MS) points.removeFirst()
        if (r > MIN_RPM) { confirm(p); extend(p) }
        return p
    }

    private fun confirm(p: DynoPoint) {
        recent.addLast(p)
        while (recent.size > 3 || recent.first().timeMs < p.timeMs - CONFIRM_MS) recent.removeFirst()
        if (recent.size < 3) return
        // navor zadnje točke velja največ toliko, kolikor ga potrdita sosednji branji; vrtljaji ostanejo njeni
        val nm = minOf(p.nm, median(recent.map { it.nm }))
        val k = p.copy(nm = nm, kw = nm * p.rpm / KW); val n = k
        raise(k.kw, n.nm, k.rpm, n.rpm)
        val bin = (p.rpm / PowerRecord.BIN_RPM).toInt()
        val b = PowerPoint(p.rpm, nm, k.kw)
        if (nm > 0 && nm > (bestNm[bin]?.nm ?: 0.0)) bestNm[bin] = b
        if (nm > 0 && b.kw > (bestKw[bin]?.kw ?: 0.0)) bestKw[bin] = b
    }

    private fun raise(kw: Double, nm: Double, kwRpm: Double, nmRpm: Double) {
        val old = peak
        if (old == null || kw > old.kw || nm > old.nm) peak = EnginePeak(
            maxOf(kw, old?.kw ?: kw), if (old == null || kw > old.kw) kwRpm else old.kwRpm,
            maxOf(nm, old?.nm ?: nm), if (old == null || nm > old.nm) nmRpm else old.nmRpm,
        )
    }

    private fun extend(p: DynoPoint) {
        val last = segment.lastOrNull()?.first
        val top = segment.maxOfOrNull { it.first.nm } ?: 0.0
        // spuščen plin, padec vrtljajev ali luknja v branju konča poteg
        if (last != null && (p.timeMs - last.timeMs > GAP_MS || p.rpm < last.rpm - 60 || p.nm <= 0 || p.nm < top * LIFT)) segment.clear()
        if (p.nm <= 0) return
        segment += p to pedal?.takeIf { p.timeMs - it.first < GAP_MS }?.second
        if (segment.size > MAX_SEGMENT) segment.removeAt(0)
        val new = pullOf(segment) ?: return
        val old = pull
        val better = old == null || (if (new.fullThrottle != old.fullThrottle) new.fullThrottle else new.score >= old.score)
        if (better) {
            pull = new
            // vrh krivulje (že brez posameznih skokov) ne more biti višji od zapisane največje vrednosti
            val k = new.curve.maxBy { it.kw }; val n = new.curve.maxBy { it.nm }
            raise(k.kw, n.nm, k.rpm, n.rpm)
        }
    }

    companion object {
        private const val KW = 9549.3
        const val MIN_RPM = 500.0
        private const val SAME_MS = 60.0
        /** največ toliko časa med branjema, da je premica med njima še smiselna */
        const val GAP_MS = 2_000.0
        private const val CONFIRM_MS = 4_000.0
        private const val SHIFT_DROP = 0.93
        private const val LIFT = 0.55
        private const val MAX_SEGMENT = 400
        private const val MAX_POINTS = 6_000
        private const val WINDOW_MS = 3_600_000.0
        const val MIN_SPAN_RPM = 1_000.0
        private const val MIN_PULL_MS = 1_500.0

        internal fun pullOf(segment: List<Pair<DynoPoint, Boolean?>>): DynoPull? {
            if (segment.size < 5) return null
            val top = segment.maxOf { it.first.nm }
            // enakomerna vožnja in začetek pritiska na plin pred potegom ne sodita v krivuljo
            var from = 0
            while (from < segment.lastIndex) {
                val a = segment[from].first; val b = segment[from + 1].first
                val rate = (b.rpm - a.rpm) / ((b.timeMs - a.timeMs) / 1000)
                if (rate < 50 || a.nm < top * 0.6 || segment[from].second == false) from++ else break
            }
            var s = segment.drop(from)
            if (s.size < 5) return null
            // kratek skok vrtljajev (zdrs, prestavljanje navzdol): precej hitrejši od ostalega potega
            val rates = s.zipWithNext { (a, _), (b, _) -> (b.rpm - a.rpm) / ((b.timeMs - a.timeMs) / 1000) }
            val normal = median(rates)
            s = s.filterIndexed { i, _ -> i == 0 || rates[i - 1] <= maxOf(1_500.0, normal * 3) }
            if (s.size < 5 || s.last().first.timeMs - s.first().first.timeMs < MIN_PULL_MS || s.last().first.rpm - s.first().first.rpm < MIN_SPAN_RPM) return null
            // avto pove, da pedal ni bil do konca: to ni zmogljivost motorja
            if (s.count { it.second == false } > s.size / 5) return null
            val raw = s.map { it.first }
            val smooth = raw.mapIndexed { i, p ->
                val m = median(raw.subList((i - 1).coerceIn(0, raw.size - 3), (i - 1).coerceIn(0, raw.size - 3) + 3).map { it.nm })
                p.copy(nm = if (i == 0 || i == raw.lastIndex) minOf(p.nm, m) else m)
            }
            val curve = smooth.groupBy { (it.rpm / PowerRecord.BIN_RPM).toInt() }.entries.sortedBy { it.key }.map { (_, l) ->
                val nm = median(l.map { it.nm }); val r = median(l.map { it.rpm })
                PowerPoint(r, nm, nm * r / KW)
            }
            return if (curve.size < 3) null else DynoPull(curve, s.count { it.second == true } >= s.size * 4 / 5)
        }

        internal fun median(v: List<Double>): Double = v.sorted().let { if (it.size % 2 == 1) it[it.size / 2] else (it[it.size / 2 - 1] + it[it.size / 2]) / 2 }

        /**
         * Ali je pedal do konca. PID 5A je merjen od naučene spuščene lege. PID 49 je surov položaj senzorja, ki pri mnogih avtih tudi
         * do konca pritisnjen ne pokaže 100 % – pod 75 % se zato ne ve.
         */
        fun fullPedal(relative: Double?, raw: Double?): Boolean? = when { relative != null -> relative >= 85; raw != null && raw >= 75 -> true; else -> null }
    }
}
