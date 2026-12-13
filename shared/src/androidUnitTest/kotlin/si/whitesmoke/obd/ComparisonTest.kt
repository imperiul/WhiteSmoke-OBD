package si.whitesmoke.obd

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import si.whitesmoke.obd.measure.AccelResult
import si.whitesmoke.obd.measure.BrakeEvent
import si.whitesmoke.obd.measure.BrakeSpec
import si.whitesmoke.obd.measure.CompareMetric
import si.whitesmoke.obd.measure.Comparison
import si.whitesmoke.obd.measure.PerfMath
import si.whitesmoke.obd.measure.RunSpec
import si.whitesmoke.obd.measure.TracePoint
import si.whitesmoke.obd.measure.VehicleResults

/** FS-MER-13 primerjava med vozili (izmišljeni rezultati: enakomerno pospeševanje in zaviranje). */
class ComparisonTest {
    /** [rate] km/h na sekundo, vzorec na 0,3 s */
    private fun accel(spec: RunSpec, rate: Double, seconds: Double, ts: Long, demo: Boolean = false): AccelResult {
        val trace = (0..(seconds / 0.3).toInt()).map { TracePoint(it * 0.3, spec.fromKmh + it * 0.3 * rate) }
        return AccelResult(spec, trace.last().tS, trace.last().kmh, PerfMath.distances(trace).last(), trace.last().kmh, null, 3.3, ts, demo, trace)
    }
    private fun brake(spec: BrakeSpec?, from: Double, rate: Double, ts: Long): BrakeEvent {
        val n = (from / rate / 0.25).toInt()
        val trace = (0..n).map { TracePoint(it * 0.25, (from - it * 0.25 * rate).coerceAtLeast(0.0)) }
        return BrakeEvent(from, 0.0, trace.last().tS, PerfMath.distances(trace).last(), rate / 3.6, rate / 3.6, true, 0.0, ts, false, trace, spec)
    }
    private val to160 = RunSpec.custom(0.0, 160.0)

    @Test fun longerRunIsComparedByItsCommonPart() {
        val a = VehicleResults("a", "Avto A", listOf(accel(RunSpec.ZERO_100, 10.0, 10.2, 1)), emptyList())
        val b = VehicleResults("b", "Avto B", listOf(accel(to160, 12.5, 12.9, 2)), emptyList())
        val targets = Comparison.accelTargets(listOf(a, b)).associate { it.first.id to it.second }
        assertEquals(2, targets["0-100"]); assertEquals(1, targets["0-160"])
        val runs = Comparison.accelRuns(listOf(a, b), RunSpec.ZERO_100)
        assertEquals(listOf("b", "a"), runs.map { it.vehicleId })
        assertEquals(8.0, runs[0].timeS, 1e-6); assertEquals("0-160", runs[0].partOf)
        assertEquals(100.0, runs[0].trace.last().kmh, 1e-6)
        assertEquals(100 / 3.6 / 2 * 8, runs[0].distanceM, 0.01)
        assertNull(runs[1].partOf)
    }

    @Test fun intervalCountsFromExactCrossings() {
        val b = VehicleResults("b", "Avto B", listOf(accel(to160, 12.5, 12.9, 2)), emptyList())
        val run = Comparison.accelRuns(listOf(b), RunSpec.R60_120).single()
        assertEquals(60 / 12.5, run.timeS, 1e-6)
        assertEquals(60.0, run.trace.first().kmh, 1e-6); assertEquals(0.0, run.trace.first().tS, 0.0)
        // interval ne more nadomestiti speljevanja z mesta, krajša meritev ne daljše
        val c = VehicleResults("c", "Avto C", listOf(accel(RunSpec.R60_120, 10.0, 6.0, 3)), emptyList())
        assertTrue(Comparison.accelRuns(listOf(c), RunSpec.ZERO_100).isEmpty())
        assertTrue(Comparison.accelRuns(listOf(c), to160).isEmpty())
    }

    @Test fun dipBeforeIntervalStartsAgain() {
        val t = listOf(0.0 to 50.0, 1.0 to 70.0, 2.0 to 50.0, 3.0 to 70.0, 4.0 to 130.0).map { TracePoint(it.first, it.second) }
        val cut = Comparison.cutUp(t, 60.0, 120.0)!!
        assertEquals(3.0 + 50.0 / 60 - 2.5, cut.last().tS, 1e-6)
    }

    @Test fun distanceIsCutFromLongerDistance() {
        val r = accel(RunSpec.QUARTER, 10.0, 17.1, 1)
        val cut = Comparison.cutAtDistance(r.trace, 100.0)!!
        assertEquals(100.0, PerfMath.distances(cut).last(), 0.5)
        assertNull(Comparison.cutAtDistance(r.trace, 5000.0))
    }

    @Test fun brakingFromHigherSpeedCountsFromChosenSpeed() {
        val a = VehicleResults("a", "Avto A", emptyList(), listOf(brake(BrakeSpec(50.0, 0.0), 50.0, 25.0, 1), brake(null, 60.0, 30.0, 9)))
        val b = VehicleResults("b", "Avto B", emptyList(), listOf(brake(BrakeSpec(100.0, 0.0), 100.0, 20.0, 2)))
        assertEquals(2, Comparison.brakeTargets(listOf(a, b)).first { it.first.id == "50-0" }.second)
        val runs = Comparison.brakeRuns(listOf(a, b), BrakeSpec(50.0, 0.0))
        assertEquals(listOf("a", "b"), runs.map { it.vehicleId }) // samodejno zaznano zaviranje ne šteje
        assertEquals(2.5, runs[1].timeS, 1e-6)
        assertEquals(50 / 3.6 / 2 * 2.5, runs[1].distanceM, 0.01)
        val rows = Comparison.brakeRows(runs, BrakeSpec(50.0, 0.0))
        assertEquals(CompareMetric.BRAKE_DISTANCE, rows[0].metric); assertEquals(setOf(0), rows[0].best)
        assertEquals(setOf(0), rows.first { it.metric == CompareMetric.AVG_DECEL }.best)
    }

    /** Vmesne hitrosti: pri enakomernem zaviranju je preostala pot s hitrosti v enaka v² / 2a. */
    @Test fun marksTellWhereSpeedWasReachedAndMetresToStop() {
        val s = BrakeSpec(50.0, 0.0)
        val a = VehicleResults("a", "Avto A", listOf(accel(RunSpec.ZERO_100, 10.0, 10.2, 5)), listOf(brake(s, 50.0, 20.0, 1)))
        val m = Comparison.brakeMarks(Comparison.brakeRuns(listOf(a), s).single(), s)
        assertEquals(listOf(40.0, 30.0, 20.0, 10.0), m.map { it.kmh })
        val decel = 20 / 3.6
        m.forEach {
            assertEquals((it.kmh / 3.6).let { v -> v * v / 2 / decel }, it.remainingM, 0.02)
            assertEquals((50 - it.kmh) / 20, it.timeS, 1e-6)
        }
        val row = Comparison.brakeRows(Comparison.brakeRuns(listOf(a), s), s).first { it.metric == CompareMetric.REMAINING }
        assertEquals(40.0, row.kmh!!, 0.0); assertEquals(m[0], row.marks.single())
        // pospešek: 60 km/h pri 10 km/h na sekundo po 6 s in 50 m
        val up = Comparison.accelMarks(Comparison.accelRuns(listOf(a), RunSpec.ZERO_100).single(), RunSpec.ZERO_100).first { it.kmh == 60.0 }
        assertEquals(6.0, up.timeS, 1e-6); assertEquals(50.0, up.distanceM, 0.02)
        // 100 → 50: oznake samo med začetno in končno hitrostjo
        val h = BrakeSpec(100.0, 50.0)
        val b = VehicleResults("b", "Avto B", emptyList(), listOf(brake(BrakeSpec(100.0, 0.0), 100.0, 20.0, 2)))
        assertEquals(listOf(80.0, 60.0), Comparison.brakeMarks(Comparison.brakeRuns(listOf(b), h).single(), h).map { it.kmh })
    }

    @Test fun bestRunOfEachVehicleIsPreselected() {
        val z = RunSpec.ZERO_100
        val a = VehicleResults("a", "Avto A", listOf(accel(z, 10.0, 10.2, 1), accel(z, 11.2, 9.0, 2), accel(z, 20.0, 5.1, 3, demo = true)), emptyList())
        val b = VehicleResults("b", "Avto B", listOf(accel(z, 9.0, 11.4, 4)), emptyList())
        val runs = Comparison.accelRuns(listOf(a, b), z)
        val best = Comparison.bestPerVehicle(runs, 6)
        assertEquals(listOf(2L, 4L), best.map { it.timestampMs })
        val rows = Comparison.accelRows(best, z)
        assertEquals(listOf(40.0, 60.0, 80.0), rows.filter { it.metric == CompareMetric.SPLIT }.map { it.kmh })
        assertTrue(rows.filter { it.metric.lowerBetter == true }.all { it.best == setOf(0) })
        assertTrue(rows.first { it.metric == CompareMetric.DISTANCE }.best.isEmpty())
        // en sam poskus: ni zmagovalca
        assertTrue(Comparison.accelRows(best.take(1), z).all { it.best.isEmpty() })
    }
}
