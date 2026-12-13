package si.whitesmoke.obd

import kotlin.math.roundToInt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import si.whitesmoke.obd.measure.BrakeRetry
import si.whitesmoke.obd.measure.BrakeSpec
import si.whitesmoke.obd.measure.BrakeTest
import si.whitesmoke.obd.measure.BrakeTestState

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

    /** pod začetno hitrostjo nikoli »zavirajte zdaj« in nikoli meritev (lastnik, 13. 12. 2026: pri 45–47 km/h je že pisalo) */
    @Test fun belowStartSpeedNeverReady() {
        val b = BrakeTest(BrakeSpec(50.0, 0.0), now = { 0L })
        var t = 0.0
        for (v in listOf(0, 20, 40, 45, 47, 49, 49, 49, 43, 37, 31, 25, 19, 13, 7, 1, 0)) {
            val st = b.feed(t, v.toDouble()); t += 200
            assertTrue("pri $v: $st", st is BrakeTestState.Approach)
        }
        assertEquals(BrakeRetry.TOO_SLOW, (b.state as BrakeTestState.Approach).retry)
    }

    @Test fun readyExactlyAtStartSpeedAndGoneBelow() {
        val b = BrakeTest(BrakeSpec(50.0, 0.0), now = { 0L })
        assertTrue(b.feed(0.0, 49.0) is BrakeTestState.Approach)
        assertTrue(b.feed(200.0, 50.0) is BrakeTestState.Ready)
        assertTrue(b.feed(400.0, 65.0) is BrakeTestState.Ready)
        assertTrue(b.feed(2400.0, 49.0) is BrakeTestState.Approach)
    }

    /** zaviranje s 65 km/h: do 50 km/h se še ne šteje, nato od točno 50 do 0 */
    @Test fun brakingFromHigherSpeedCountsFromStartSpeed() {
        for (hz in listOf(2.0, 5.0, 10.0, 20.0)) for (a in listOf(4.0, 8.0)) {
            val b = BrakeTest(BrakeSpec(50.0, 0.0), now = { 0L })
            var t = 0.0; var st = b.state; var early = false
            while (st !is BrakeTestState.Finished && t < 30) {
                val v = maxOf(0.0, 65 - maxOf(0.0, t - 3) * a * 3.6).roundToInt()
                st = b.feed(t * 1000, v.toDouble()); t += 1 / hz
                if (st is BrakeTestState.Ready && st.braking) early = true
                if (v >= 50) assertTrue("$hz Hz pri $v: $st", st is BrakeTestState.Ready)
                if (st is BrakeTestState.Running) assertTrue(st.kmh < 50)
            }
            val e = (st as BrakeTestState.Finished).event
            assertEquals(50.0, e.startKmh, 0.01)
            assertEquals("$hz Hz, $a m/s²", (50 / 3.6) * (50 / 3.6) / (2 * a), e.distanceM, if (hz < 5) 2.5 else 1.0)
            if (hz >= 5) assertTrue("plošča pove, da že zavira", early)
        }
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
