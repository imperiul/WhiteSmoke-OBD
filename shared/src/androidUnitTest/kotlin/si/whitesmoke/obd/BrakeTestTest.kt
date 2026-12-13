package si.whitesmoke.obd

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import si.whitesmoke.obd.measure.BrakeRetry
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
        while (st !is BrakeTestState.Finished && t < 120) {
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

    /** spust plina in rahlo prilagajanje hitrosti ne sprožita meritve (prej se je začela že pri 49 km/h) */
    @Test fun coastingDoesNotStart() {
        val b = BrakeTest(BrakeSpec(50.0, 0.0), now = { 0L })
        var t = 0.0
        for (v in listOf(45, 50, 52, 52, 51, 51, 50, 50, 49, 49, 48, 48, 49, 50, 51)) { b.feed(t, v.toDouble()); t += 200
            assertTrue("pri $v: ${b.state}", b.state !is BrakeTestState.Running) }
        assertTrue(b.state is BrakeTestState.Ready)
    }

    /** zaviranje se začne malo pod izbrano hitrostjo: šteje in se preračuna na 50 km/h */
    @Test fun slightlyTooSlowIsNormalized() {
        val st = drive(BrakeTest(BrakeSpec(50.0, 0.0), now = { 0L }), 47.0, 8.0)
        val e = (st as BrakeTestState.Finished).event
        assertTrue(e.normalized)
        assertEquals(12.1, e.distanceM, 1.5)
        assertEquals(47.0, e.startKmh, 0.01)
    }

    /** popuščena zavora: brez napake, plošča čaka na nov poskus, ki nato uspe */
    @Test fun releaseKeepsArmed() {
        val b = BrakeTest(BrakeSpec(50.0, 0.0), now = { 0L })
        var t = 0.0
        for (v in listOf(52, 52, 52, 46, 40, 36, 36, 36, 37, 37, 38, 38, 39, 40)) { b.feed(t, v.toDouble()); t += 200 }
        assertEquals(BrakeRetry.RELEASED, (b.state as BrakeTestState.Approach).retry)
        var st = b.state
        for (v in listOf(45, 50, 53, 53, 53, 47, 41, 35, 29, 23, 17, 11, 5, 0)) { st = b.feed(t, v.toDouble()); t += 200 }
        assertTrue("$st", st is BrakeTestState.Finished)
    }

    /** počasen klon (2 vzorca na sekundo) še vedno zazna zaviranje */
    @Test fun worksAtTwoHertz() {
        val b = BrakeTest(BrakeSpec(80.0, 0.0), now = { 0L })
        var t = 0.0; var st = b.state
        for (v in listOf(60, 70, 80, 84, 84, 84, 73, 60, 48, 35, 22, 10, 0)) { st = b.feed(t, v.toDouble()); t += 500 }
        val e = (st as BrakeTestState.Finished).event
        assertEquals((80 / 3.6) * (80 / 3.6) / (2 * 7.0), e.distanceM, 6.0)
    }

    @Test fun specIdRoundTrip() {
        BrakeSpec.PRESETS.forEach { assertEquals(it, BrakeSpec.parse(it.id)) }
        assertEquals(null, BrakeSpec.parse("0-50"))
    }
}
