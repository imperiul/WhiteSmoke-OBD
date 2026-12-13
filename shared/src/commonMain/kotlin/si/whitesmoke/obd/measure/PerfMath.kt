package si.whitesmoke.obd.measure

import kotlin.math.ceil

/**
 * Izračuni za prikaz meritev pospeška (FS-MER-11, -12, zahteva lastnika 7. 12. 2026): vmesni časi in različne vrste
 * grafov iz shranjene sledi (čas, hitrost). Brez Androida – preverja PerfMathTest.
 */
object PerfMath {

    /** Vmesni čas: od začetka meritve do [kmh]. */
    data class Split(val kmh: Double, val timeS: Double)

    /**
     * Vmesni časi na vsakih 20 km/h nad začetno hitrostjo (npr. pri 0–160: 0–60, 0–80, 0–100, 0–120, 0–140;
     * pri 60–160: 60–80, 60–100 …). Končna hitrost meritve ni vmesni čas (to je rezultat). Interpolirano med vzorcema.
     */
    fun splits(trace: List<TracePoint>, fromKmh: Double, toKmh: Double?, step: Double = 20.0): List<Split> {
        if (trace.size < 2) return emptyList()
        val top = trace.maxOf { it.kmh }
        val first = maxOf(ceil((fromKmh + 1e-9) / step) * step, if (fromKmh <= 0) 60.0 else 0.0)
        val out = mutableListOf<Split>()
        var mark = first
        while (mark <= top + 1e-9) {
            if (toKmh != null && mark >= toKmh - 1e-9) break
            crossing(trace, mark)?.let { out += Split(mark, it) }
            mark += step
        }
        return out
    }

    /** Prvi čas, ko sled doseže [kmh] (linearna interpolacija). */
    fun crossing(trace: List<TracePoint>, kmh: Double): Double? {
        for (i in 1 until trace.size) {
            val a = trace[i - 1]; val b = trace[i]
            if (a.kmh < kmh && b.kmh >= kmh) return a.tS + (kmh - a.kmh) / (b.kmh - a.kmh) * (b.tS - a.tS)
            if (i == 1 && a.kmh >= kmh) return a.tS
        }
        return null
    }

    /** Največji vmesni padec hitrosti (km/h) pod dotlej doseženi vrh – menjava prestave, zdrs, zatišje. */
    fun maxDip(trace: List<TracePoint>): Double {
        var top = 0.0; var dip = 0.0
        for (p in trace) { if (p.kmh > top) top = p.kmh; dip = maxOf(dip, top - p.kmh) }
        return dip
    }

    /** Prevožena razdalja (m) ob vsakem vzorcu – trapezno pravilo. */
    fun distances(trace: List<TracePoint>): List<Double> {
        var d = 0.0
        return trace.mapIndexed { i, p ->
            if (i > 0) { val a = trace[i - 1]; d += (a.kmh + p.kmh) / 2 / 3.6 * (p.tS - a.tS) }
            d
        }
    }

    /** Pospešek v g (zglajen čez ~0,5 s, ker so hitrosti cela števila km/h). */
    fun accelG(trace: List<TracePoint>, windowS: Double = 0.5): List<Pair<Double, Double>> {
        if (trace.size < 2) return emptyList()
        return trace.indices.mapNotNull { i ->
            val p = trace[i]
            val a = trace.lastOrNull { it.tS <= p.tS - windowS / 2 } ?: trace.first()
            val b = trace.firstOrNull { it.tS >= p.tS + windowS / 2 } ?: trace.last()
            if (b.tS - a.tS < 1e-3) null else p.tS to ((b.kmh - a.kmh) / 3.6 / (b.tS - a.tS) / 9.81).coerceIn(-2.0, 2.0)
        }
    }
}

/** Vrsta grafa pri meritvah (izbere uporabnik, FS-MER-11). */
enum class PerfChartType { SPEED_TIME, SPEED_AREA, SPEED_DISTANCE, ACCEL_TIME, DISTANCE_TIME;

    /** Točke (x, y) za izbrano vrsto grafa. */
    fun points(trace: List<TracePoint>): List<Pair<Double, Double>> = when (this) {
        SPEED_TIME, SPEED_AREA -> trace.map { it.tS to it.kmh }
        SPEED_DISTANCE -> PerfMath.distances(trace).zip(trace) { d, p -> d to p.kmh }
        ACCEL_TIME -> PerfMath.accelG(trace)
        DISTANCE_TIME -> trace.zip(PerfMath.distances(trace)) { p, d -> p.tS to d }
    }

    val xIsDistance get() = this == SPEED_DISTANCE
    val yUnit get() = when (this) { ACCEL_TIME -> "g"; DISTANCE_TIME -> "m"; else -> "km/h" }
    val yDecimals get() = if (this == ACCEL_TIME) 2 else 0
}
