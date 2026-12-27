package si.whitesmoke.obd.measure

import kotlin.math.abs

/**
 * Primerjava meritev med vozili (FS-MER-13, zahteva lastnika 13. 12. 2026). Vozili je mogoče primerjati tudi, če nista
 * opravili iste meritve: iz daljše vožnje (npr. 0–160 ali 0–402 m) se izreže skupni del (0–100 km/h). Izrez šteje enako
 * kot samostojna meritev – od točnega prehoda začetne do točnega prehoda končne hitrosti.
 */
data class CompareRun(
    val vehicleId: String,
    val vehicle: String,
    val timestampMs: Long,
    val demo: Boolean,
    val timeS: Double,
    val distanceM: Double,
    val endKmh: Double,
    /** povprečni in največji pospešek oziroma pojemek (m/s², vedno pozitiven) */
    val avgMs2: Double,
    val peakMs2: Double,
    val trace: List<TracePoint>,
    /** oznaka daljše meritve, iz katere je izrezan (null = samostojna meritev) */
    val partOf: String? = null,
) {
    val key get() = "$vehicleId/$timestampMs"
}

/** [lowerBetter]: null = količina ni ne boljša ne slabša. */
enum class CompareMetric(val unit: String, val decimals: Int, val lowerBetter: Boolean?) {
    TIME("s", 2, true), SPLIT("s", 2, true), BRAKE_DISTANCE("m", 1, true), REMAINING("m", 1, true), DISTANCE("m", 0, null),
    END_SPEED("km/h", 1, false), AVG_ACCEL("m/s²", 1, false), PEAK_ACCEL("m/s²", 1, false),
    AVG_DECEL("m/s²", 1, false), PEAK_DECEL("m/s²", 1, false),
}

/** Vmesna hitrost v poskusu: kdaj in po koliko metrih je dosežena ter koliko metrov je še do konca (pri zaviranju do ustavitve). */
data class SpeedMark(val kmh: Double, val timeS: Double, val distanceM: Double, val remainingM: Double)

/**
 * Vrstica številk: ista količina za vse izbrane poskuse; [best] so mesta najboljših (prazno, če ni kaj primerjati).
 * Pri vmesnih hitrostih ([kmh]) so v [marks] še vsi podatki o prehodu.
 */
data class CompareRow(val metric: CompareMetric, val kmh: Double?, val values: List<Double?>, val best: Set<Int>, val marks: List<SpeedMark?> = emptyList())

/** Rezultati enega vozila. */
data class VehicleResults(val id: String, val name: String, val accel: List<AccelResult>, val brakes: List<BrakeEvent>)

object Comparison {

    // ------------------------------------------------------------------------------------ ponudba meritev
    /** Meritve, za katere obstaja rezultat, s številom vozil; prednastavitve tudi, če jih da izrez vsaj [min] vozil. */
    fun accelTargets(all: List<VehicleResults>, min: Int = 2): List<Pair<RunSpec, Int>> {
        val stored = all.flatMap { v -> v.accel.map { it.spec } }.distinctBy { it.id }
        val ids = stored.map { it.id }.toSet()
        return (RunSpec.PRESETS + stored.filter { s -> RunSpec.PRESETS.none { it.id == s.id } }.sortedBy { it.id })
            .map { t -> t to all.count { v -> v.accel.any { accelPart(v, it, t) != null } } }
            .filter { (t, n) -> n >= min || t.id in ids }
    }

    fun brakeTargets(all: List<VehicleResults>, min: Int = 2): List<Pair<BrakeSpec, Int>> {
        val stored = all.flatMap { v -> v.brakes.mapNotNull { it.spec } }.distinct()
        return (BrakeSpec.PRESETS + (stored - BrakeSpec.PRESETS.toSet()).sortedBy { it.fromKmh })
            .map { t -> t to all.count { v -> v.brakes.any { brakePart(v, it, t) != null } } }
            .filter { (t, n) -> n >= min || t in stored }
    }

    // ------------------------------------------------------------------------------------ poskusi
    /** Vsi poskusi za izbrano meritev, najhitrejši prvi. */
    fun accelRuns(all: List<VehicleResults>, target: RunSpec): List<CompareRun> =
        all.flatMap { v -> v.accel.mapNotNull { accelPart(v, it, target) } }.sortedBy { it.timeS }

    /** Vsa ciljna zaviranja za izbrano meritev, najkrajša pot prva. */
    fun brakeRuns(all: List<VehicleResults>, target: BrakeSpec): List<CompareRun> =
        all.flatMap { v -> v.brakes.mapNotNull { brakePart(v, it, target) } }.sortedBy { it.distanceM }

    /** Privzeta izbira: najboljši poskus vsakega vozila ([runs] so že urejeni). Prava meritev ima prednost pred demo. */
    fun bestPerVehicle(runs: List<CompareRun>, max: Int): List<CompareRun> {
        val best = runs.sortedBy { it.demo }.distinctBy { it.vehicleId }.map { it.key }.toSet()
        return runs.filter { it.key in best }.take(max)
    }

    private fun accelPart(v: VehicleResults, r: AccelResult, t: RunSpec): CompareRun? {
        fun run(time: Double, dist: Double, end: Double, trace: List<TracePoint>, partOf: String?): CompareRun {
            val avg = if (time > 0) (end - t.fromKmh) / 3.6 / time else 0.0
            return CompareRun(v.id, v.name, r.timestampMs, r.demo, time, dist, end, avg, maxOf(avg, peakOf(trace)), trace, partOf)
        }
        if (r.spec.id == t.id) return run(r.timeS, r.distanceM, r.endKmh, r.trace, null)
        val cut = when {
            t.distanceM != null -> if (r.spec.standingStart) cutAtDistance(r.trace, t.distanceM) else null
            t.toKmh != null && t.fromKmh >= r.spec.fromKmh -> cutUp(r.trace, t.fromKmh, t.toKmh)
            else -> null
        } ?: return null
        return run(cut.last().tS, PerfMath.distances(cut).last(), cut.last().kmh, cut, r.spec.id)
    }

    private fun brakePart(v: VehicleResults, e: BrakeEvent, t: BrakeSpec): CompareRun? {
        val s = e.spec ?: return null // samodejno zaznana zaviranja niso primerljiva
        if (s == t) return CompareRun(v.id, v.name, e.timestampMs, e.demo, e.durationS, e.distanceM, e.endKmh, e.avgDecel, e.peakDecel, e.trace)
        if (t.fromKmh > s.fromKmh || t.toKmh < s.toKmh) return null
        val cut = cutDown(e.trace, t.fromKmh, t.toKmh) ?: return null
        val end = cut.last()
        val avg = (t.fromKmh - end.kmh) / 3.6 / end.tS
        return CompareRun(v.id, v.name, e.timestampMs, e.demo, end.tS, PerfMath.distances(cut).last(), end.kmh, avg, maxOf(avg, peakOf(cut)), cut, s.id)
    }

    /** Največji pospešek ali pojemek (m/s²). */
    private fun peakOf(trace: List<TracePoint>) = (PerfMath.accelG(trace).maxOfOrNull { abs(it.second) } ?: 0.0) * 9.81

    // ------------------------------------------------------------------------------------ izrezi
    private fun lerp(a: TracePoint, b: TracePoint, kmh: Double) = TracePoint(a.tS + (kmh - a.kmh) / (b.kmh - a.kmh) * (b.tS - a.tS), kmh)

    private fun rebase(pts: List<TracePoint>): List<TracePoint>? {
        val t0 = pts.first().tS
        return pts.map { it.copy(tS = it.tS - t0) }.takeIf { it.size >= 2 && it.last().tS > 0 }
    }

    /** Od zadnjega prehoda [from] navzgor do prvega prehoda [to]. */
    internal fun cutUp(trace: List<TracePoint>, from: Double, to: Double): List<TracePoint>? {
        val iTo = (1..trace.lastIndex).firstOrNull { trace[it - 1].kmh < to && trace[it].kmh >= to } ?: return null
        val end = lerp(trace[iTo - 1], trace[iTo], to)
        if (from <= 0.0) return rebase(trace.take(iTo) + end)
        val iFrom = (iTo downTo 1).firstOrNull { trace[it - 1].kmh < from && trace[it].kmh >= from }
        val start = when {
            iFrom != null -> lerp(trace[iFrom - 1], trace[iFrom], from)
            trace.first().kmh <= from + 0.5 -> trace.first()
            else -> return null
        }
        return rebase(listOf(start) + trace.take(iTo).filter { it.tS > start.tS } + end)
    }

    /** Od zadnjega prehoda [from] navzdol do prvega prehoda [to]; 0 pomeni ustavitev (vzorec ≤ 0,5 km/h). */
    internal fun cutDown(trace: List<TracePoint>, from: Double, to: Double): List<TracePoint>? {
        val stop = maxOf(to, 0.5)
        val iTo = (1..trace.lastIndex).firstOrNull { trace[it - 1].kmh > stop && trace[it].kmh <= stop } ?: return null
        val end = if (to <= 0.0) trace[iTo] else lerp(trace[iTo - 1], trace[iTo], to)
        val iFrom = (iTo downTo 1).firstOrNull { trace[it - 1].kmh > from && trace[it].kmh <= from }
        val start = when {
            iFrom != null -> lerp(trace[iFrom - 1], trace[iFrom], from)
            abs(trace.first().kmh - from) <= 0.5 -> trace.first()
            else -> return null
        }
        return rebase(listOf(start) + trace.take(iTo).filter { it.tS > start.tS } + end)
    }

    /** Od speljevanja do razdalje [m] (znotraj odseka linearno). */
    internal fun cutAtDistance(trace: List<TracePoint>, m: Double): List<TracePoint>? {
        val d = PerfMath.distances(trace)
        val i = d.indexOfFirst { it >= m }
        if (i < 1) return null
        val a = trace[i - 1]; val b = trace[i]; val f = (m - d[i - 1]) / (d[i] - d[i - 1])
        return rebase(trace.take(i) + TracePoint(a.tS + f * (b.tS - a.tS), a.kmh + f * (b.kmh - a.kmh)))
    }

    // ------------------------------------------------------------------------------------ številke
    fun accelRows(runs: List<CompareRun>, target: RunSpec): List<CompareRow> {
        val marks = runs.map { accelMarks(it, target) }
        return buildList {
            add(row(CompareMetric.TIME, null, runs.map { it.timeS }))
            marks.flatten().map { it.kmh }.distinct().sorted().forEach { k ->
                val m = marks.map { l -> l.firstOrNull { it.kmh == k } }
                add(row(CompareMetric.SPLIT, k, m.map { it?.timeS }, m))
            }
            if (target.distanceM != null) add(row(CompareMetric.END_SPEED, null, runs.map { it.endKmh }))
            else add(row(CompareMetric.DISTANCE, null, runs.map { it.distanceM }))
            add(row(CompareMetric.AVG_ACCEL, null, runs.map { it.avgMs2 }))
            add(row(CompareMetric.PEAK_ACCEL, null, runs.map { it.peakMs2 }))
        }
    }

    fun brakeRows(runs: List<CompareRun>, target: BrakeSpec): List<CompareRow> {
        val marks = runs.map { brakeMarks(it, target) }
        return buildList {
            add(row(CompareMetric.BRAKE_DISTANCE, null, runs.map { it.distanceM }))
            marks.flatten().map { it.kmh }.distinct().sortedDescending().forEach { k ->
                val m = marks.map { l -> l.firstOrNull { it.kmh == k } }
                add(row(CompareMetric.REMAINING, k, m.map { it?.remainingM }, m))
            }
            add(row(CompareMetric.TIME, null, runs.map { it.timeS }))
            add(row(CompareMetric.AVG_DECEL, null, runs.map { it.avgMs2 }))
            add(row(CompareMetric.PEAK_DECEL, null, runs.map { it.peakMs2 }))
        }
    }

    // ------------------------------------------------------------------------------------ vmesne hitrosti
    /** Vsakih 20 km/h med začetno in končno hitrostjo; pri speljevanju od 40 km/h (prej je ocena speljevanja pregroba). */
    fun accelMarks(run: CompareRun, target: RunSpec): List<SpeedMark> {
        val top = target.toKmh ?: (run.endKmh + 0.01)
        return marksAt(run.trace, generateSequence(20.0) { it + 20 }.takeWhile { it < top - 1 }.filter { it > target.fromKmh + 1 && it >= 40 }.toList())
    }

    /** Vsakih 10 km/h (nad 60 km/h začetne hitrosti vsakih 20) med začetno in končno hitrostjo. */
    fun brakeMarks(run: CompareRun, target: BrakeSpec): List<SpeedMark> {
        val step = if (target.fromKmh > 60) 20.0 else 10.0
        return marksAt(run.trace, generateSequence(step) { it + step }.takeWhile { it < target.fromKmh - 1 }.filter { it > target.toKmh + 1 }.toList().asReversed())
    }

    /** Prvi prehod vsake hitrosti (navzgor ali navzdol), linearno med vzorcema. */
    private fun marksAt(trace: List<TracePoint>, speeds: List<Double>): List<SpeedMark> {
        if (trace.size < 2) return emptyList()
        val d = PerfMath.distances(trace)
        return speeds.mapNotNull { k ->
            val i = (1..trace.lastIndex).firstOrNull { (trace[it - 1].kmh - k) * (trace[it].kmh - k) <= 0 && trace[it - 1].kmh != trace[it].kmh } ?: return@mapNotNull null
            val a = trace[i - 1]; val p = lerp(a, trace[i], k)
            val dist = d[i - 1] + (a.kmh + k) / 2 / 3.6 * (p.tS - a.tS)
            SpeedMark(k, p.tS, dist, d.last() - dist)
        }
    }

    private fun row(m: CompareMetric, kmh: Double?, values: List<Double?>, marks: List<SpeedMark?> = emptyList()): CompareRow {
        val known = values.filterNotNull()
        val top = when (m.lowerBetter) { null -> null; true -> known.minOrNull(); false -> known.maxOrNull() }
        val best = if (top == null || known.size < 2) emptySet()
            else values.indices.filter { i -> values[i]?.let { abs(it - top) < 1e-9 } == true }.toSet()
        return CompareRow(m, kmh, values, best, marks)
    }
}
