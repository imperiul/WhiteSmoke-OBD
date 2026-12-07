package si.whitesmoke.obd

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import si.whitesmoke.obd.measure.BrakeAbort
import si.whitesmoke.obd.measure.BrakeSpec
import si.whitesmoke.obd.measure.BrakeTest
import si.whitesmoke.obd.measure.BrakeTestState
import kotlin.math.roundToInt

/** FS-ZAV-04: ciljno zaviranje – barvna stanja in izmerjena pot (izmišljeni podatki). */
class BrakeTestTest {

    /** pospešek do [top] km/h, 2 s vožnje, nato zaviranje z [a] m/s²; 5 Hz, cele km/h kot pri ELM327 */
    private fun drive(test: BrakeTest, top: Double, a: Double, onState: (BrakeTestState) -> Unit = {}): BrakeTestState {
        var t = 0.0; var v = 0.0; var st: BrakeTestState = test.state
        while (v < top) { st = test.feed(t * 1000, v.roundToInt().toDouble()); onState(st); v += 2.0; t += 0.2 }
        repeat(10) { st = test.feed(t * 1000, top); onState(st); t += 0.2 }
        var vb = top
        while (st !is BrakeTestState.Finished && st !is BrakeTestState.Aborted && t < 120) {
            vb = maxOf(0.0, vb - a * 3.6 * 0.2)
            st = test.feed(t * 1000, vb.roundToInt().toDouble()); onState(st); t += 0.2
        }
        return st
    }

    @Test fun fiftyToZeroGoesThroughColours() {
        val seen = mutableListOf<String>()
        val st = drive(BrakeTest(BrakeSpec(50.0, 0.0), now = { 0L }), 55.0, 8.0) { seen += it::class.simpleName!! + if (it is BrakeTestState.Approach && it.near) "Near" else "" }
        assertTrue(seen.contains("Approach")); assertTrue(seen.contains("ApproachNear")); assertTrue(seen.contains("Ready")); assertTrue(seen.contains("Running"))
        val e = (st as BrakeTestState.Finished).event
        // teoretično (50/3,6)² / (2·8) = 12,1 m
        assertEquals(12.1, e.distanceM, 1.2)
        assertEquals(8.0, e.avgDecel, 1.0)
        assertEquals("50-0", e.spec!!.id)
        assertTrue(e.fullStop)
    }

    @Test fun hundredToFiftyStopsAtTarget() {
        val st = drive(BrakeTest(BrakeSpec(100.0, 50.0), now = { 0L }), 104.0, 8.0)
        val e = (st as BrakeTestState.Finished).event
        // ((100/3,6)² − (50/3,6)²) / (2·8) = 36,2 m
        assertEquals(36.2, e.distanceM, 2.0)
        assertEquals(50.0, e.endKmh, 0.01)
    }

    @Test fun speedRisingAborts() {
        val b = BrakeTest(BrakeSpec(50.0, 0.0), now = { 0L })
        b.feed(0.0, 52.0); b.feed(200.0, 49.0); b.feed(400.0, 47.0)
        assertTrue(b.state is BrakeTestState.Running)
        assertEquals(BrakeTestState.Aborted(BrakeAbort.SPEED_ROSE), b.feed(600.0, 60.0))
    }

    @Test fun specIdRoundTrip() {
        BrakeSpec.PRESETS.forEach { assertEquals(it, BrakeSpec.parse(it.id)) }
        assertEquals(null, BrakeSpec.parse("0-50"))
    }
}
