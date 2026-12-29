package si.whitesmoke.obd

import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import si.whitesmoke.obd.measure.DynoRecorder
import si.whitesmoke.obd.measure.PowerRecord

/** FS-NAV-05: krivulja navora in moči iz umetnih potegov z znano pravo krivuljo (izmišljen motor). */
class DynoTest {
    /** prava krivulja izmišljenega motorja: vrh 200 Nm pri 4000 vrt/min */
    private fun real(rpm: Double) = 200 - 50 * ((rpm - 4_000) / 3_000).let { it * it }
    private fun kw(rpm: Double) = real(rpm) * rpm / 9549.3

    /** Poteg od [from] do [to]; navor in vrtljaji se bereta izmenično s korakom [stepMs], kot pri poceni adapterju. */
    private fun DynoRecorder.drive(t0: Double, from: Double, to: Double, rate: Double, stepMs: Double, share: Double = 1.0, pedal: Boolean? = null, spike: Double? = null): Double {
        var t = t0; var i = 0
        fun rpm(x: Double) = from + rate * (x - t0) / 1000
        while (rpm(t) <= to) {
            if (pedal != null) pedal(t, pedal)
            torque(t, if (spike != null && i == 6) spike else real(rpm(t)) * share)
            t += stepMs; rpm(t, rpm(t)); t += stepMs; i++
        }
        return t
    }

    @Test fun curveMatchesTheEngineEvenWhenReadingsAreNotSimultaneous() {
        val d = DynoRecorder()
        d.drive(0.0, 1_500.0, 6_000.0, 1_000.0, 150.0, pedal = true)
        val p = d.pull!!
        assertTrue(p.fullThrottle && p.curve.size > 12)
        for (c in p.curve) {
            assertEquals(real(c.rpm), c.nm, 2.0); assertEquals(kw(c.rpm), c.kw, 1.5)
            assertEquals(c.nm * c.rpm / 9549.3, c.kw, 1e-9)
        }
        assertEquals(200.0, d.peak!!.nm, 1.0); assertEquals(4_000.0, d.peak!!.nmRpm, 400.0)
        assertTrue("moč ni previsoka", d.peak!!.kw <= kw(6_000.0) + 0.1 && d.peak!!.kw > kw(5_300.0))
    }

    /** Pol plina pri drugih vrtljajih ne sme popačiti krivulje polnega plina. */
    @Test fun partialThrottleDoesNotMixIntoTheCurve() {
        val d = DynoRecorder()
        var t = d.drive(0.0, 1_200.0, 3_000.0, 300.0, 150.0, share = 0.4, pedal = false)
        assertNull("delni plin ni krivulja motorja", d.pull)
        t = d.drive(t + 5_000, 2_500.0, 5_500.0, 900.0, 150.0, pedal = true)
        d.drive(t + 5_000, 1_500.0, 5_900.0, 400.0, 150.0, share = 0.5, pedal = false)
        val p = d.pull!!
        assertTrue(p.fullThrottle && p.curve.first().rpm >= 2_500)
        p.curve.forEach { assertEquals(real(it.rpm), it.nm, 2.0) }
    }

    @Test fun shiftAndSingleSpikeAreNotAPeak() {
        val d = DynoRecorder()
        // dva zaporedna potega z menjavo prestave; ob menjavi in enkrat sredi potega krilmnik pošlje nesmiselno vrednost
        val t = d.drive(0.0, 2_000.0, 6_000.0, 2_000.0, 100.0, spike = 390.0)
        d.torque(t, 350.0); d.rpm(t + 100, 3_900.0)
        d.drive(t + 200, 3_900.0, 6_000.0, 900.0, 100.0)
        assertEquals(200.0, d.peak!!.nm, 1.5)
        assertTrue(d.peak!!.kw <= kw(6_000.0) + 0.1)
        assertTrue(d.points(0.0).all { it.nm.isFinite() && it.kw.isFinite() })
        d.pull!!.curve.forEach { assertTrue("${it.rpm} ${it.nm}", abs(it.nm - real(it.rpm)) < 6) }
        assertFalse("brez podatka o pedalu ni potrjeno", d.pull!!.fullThrottle)
    }

    @Test fun cruiseAndTooFewReadingsGiveNoCurve() {
        val d = DynoRecorder()
        for (i in 0..300) { d.torque(i * 400.0, 60.0); d.rpm(i * 400.0 + 200, 2_000.0 + i % 3) }
        assertNull(d.pull); assertNotNull(d.peak)
        val slow = DynoRecorder()
        slow.torque(0.0, 150.0); slow.rpm(3_000.0, 2_000.0); slow.torque(6_000.0, 180.0); slow.rpm(9_000.0, 4_000.0)
        assertTrue("predolg razmik med branji ne da točke", slow.points(0.0).isEmpty())
        slow.reset(); assertNull(slow.peak)
    }

    /** Poteg v višji prestavi (ozek razpon) ne izpodrine širše krivulje, čeprav je enako močan. */
    /** FS-NAV-06: brez potega so vidne najvišje potrjene vrednosti; vrh črte je enak zapisanemu rekordu, posamezen skok ne šteje. */
    @Test fun highestReadingsShowBeforeAnyPull() {
        val d = DynoRecorder()
        val t = d.drive(0.0, 1_200.0, 2_000.0, 200.0, 150.0, share = 0.3)
        d.drive(t + 5_000, 1_300.0, 1_900.0, 200.0, 150.0, share = 0.6, spike = 900.0)
        assertNull(d.pull)
        val h = d.highest
        assertTrue(h.torque.size >= 3 && h.torque.zipWithNext().all { (a, b) -> a.rpm < b.rpm })
        // vrhova črt sta natanko zapisana rekorda, pri istih vrtljajih
        h.torque.maxBy { it.nm }.let { assertEquals(d.peak!!.nm, it.nm, 1e-9); assertEquals(d.peak!!.nmRpm, it.rpm, 1e-9) }
        h.power.maxBy { it.kw }.let { assertEquals(d.peak!!.kw, it.kw, 1e-9); assertEquals(d.peak!!.kwRpm, it.rpm, 1e-9) }
        (h.torque + h.power).forEach { assertTrue("nič nad izmerjenim", it.nm <= real(it.rpm) * 0.6 + 2); assertEquals(it.nm * it.rpm / 9549.3, it.kw, 1e-9) }
        d.reset(); assertTrue(d.highest.torque.isEmpty() && d.highest.power.isEmpty())
    }

    @Test fun widerPullIsKept() {
        val d = DynoRecorder()
        val t = d.drive(0.0, 1_500.0, 6_000.0, 1_500.0, 100.0, pedal = true)
        d.drive(t + 300, 4_500.0, 6_010.0, 400.0, 100.0, pedal = true)
        assertTrue(d.pull!!.curve.first().rpm < 2_000)
    }

    @Test fun pedalMeaning() {
        assertEquals(true, DynoRecorder.fullPedal(100.0, null)); assertEquals(false, DynoRecorder.fullPedal(40.0, null))
        assertEquals(true, DynoRecorder.fullPedal(null, 82.0)); assertNull(DynoRecorder.fullPedal(null, 60.0))
    }

    /** Prenapihnjen zapis starejše različice ne prekriva novega. */
    @Test fun olderRecordsDoNotHideCorrectOnes() {
        fun rec(ts: Long, kw: Double, checked: Boolean) = PowerRecord(ts, kw, 4_000.0, 300.0, 2_000.0, true, emptyList(), checked = checked)
        assertEquals(listOf(2L), PowerRecord.trusted(listOf(rec(1, 150.0, false), rec(2, 120.0, true))).map { it.startMs })
        assertEquals(1, PowerRecord.trusted(listOf(rec(1, 150.0, false))).size)
    }
}
