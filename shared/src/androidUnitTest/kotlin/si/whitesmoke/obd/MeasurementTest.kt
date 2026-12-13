package si.whitesmoke.obd

import kotlin.math.floor
import kotlin.math.sqrt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import si.whitesmoke.obd.measure.AccelerationTimer
import si.whitesmoke.obd.measure.BrakingMonitor
import si.whitesmoke.obd.measure.RunSpec
import si.whitesmoke.obd.measure.StoppingDistance
import si.whitesmoke.obd.measure.TimerState

/**
 * FS-MER-01 … -04, FS-ZAV-01, -02: znani rezultati pri enakomernem pospešku, vzorčenje kot pri poceni klonu
 * (5 Hz, cele km/h, naključni zamik prvega vzorca).
 */
class MeasurementTest {

    /** Hitrost pri enakomernem pospešku a [m/s²] od t0, zaokrožena navzdol na cele km/h (kot ELM327). */
    private fun feed(timer: AccelerationTimer, a: Double, hz: Double, startMs: Double, idleS: Double = 2.0, maxS: Double = 30.0): TimerState {
        var t = 0.0
        var st: TimerState = TimerState.Idle
        val dt = 1000.0 / hz
        while (t < (idleS + maxS) * 1000) {
            val moving = (t - startMs - idleS * 1000).coerceAtLeast(0.0) / 1000
            val kmh = floor(a * moving * 3.6)
            st = timer.feed(t, kmh)
            if (st is TimerState.Finished || st is TimerState.Aborted) return st
            t += dt
        }
        return st
    }

    @Test fun zeroTo100AtConstantAcceleration() {
        val a = 4.0
        val expected = 100 / 3.6 / a // 6,944 s
        for (offset in listOf(0.0, 37.0, 111.0, 163.0)) {
            val st = feed(AccelerationTimer(RunSpec.ZERO_100), a, 5.0, offset)
            assertTrue("pričakovan rezultat, dobil $st", st is TimerState.Finished)
            val r = (st as TimerState.Finished).result
            assertEquals("0–100 pri zamiku $offset", expected, r.timeS, 0.25)
            assertEquals(100.0, r.endKmh, 0.001)
            // razdalja do 100 km/h: v²/(2a) = 96,45 m
            assertEquals(96.45, r.distanceM, 4.0)
        }
    }

    @Test fun quarterMileTimeAndSpeed() {
        val a = 4.0
        val tExp = sqrt(2 * RunSpec.QUARTER_MILE_M / a) // 14,18 s
        val st = feed(AccelerationTimer(RunSpec.QUARTER), a, 8.0, 50.0)
        val r = (st as TimerState.Finished).result
        assertEquals(tExp, r.timeS, 0.3)
        assertEquals(a * tExp * 3.6, r.endKmh, 3.0)
        assertNotNull(r.split100S)
        assertEquals(6.94, r.split100S!!, 0.25)
    }

    @Test fun rollingInterval80to120() {
        val timer = AccelerationTimer(RunSpec.R80_120)
        var t = 0.0
        var st: TimerState = TimerState.Idle
        // vožnja 70 km/h, nato enakomeren pospešek 2,5 m/s²
        while (t < 30_000 && st !is TimerState.Finished) {
            val kmh = if (t < 3000) 70.0 else floor(70 + 2.5 * 3.6 * (t - 3000) / 1000)
            st = timer.feed(t, kmh); t += 200.0
        }
        val r = (st as TimerState.Finished).result
        assertEquals(40 / 3.6 / 2.5, r.timeS, 0.25) // 4,44 s
    }

    private fun speeds(timer: AccelerationTimer, list: List<Int>, stepMs: Double = 200.0): TimerState {
        var st: TimerState = TimerState.Idle
        list.forEachIndexed { i, v -> st = timer.feed(i * stepMs, v.toDouble()); if (st is TimerState.Finished || st is TimerState.Aborted) return st }
        return st
    }

    /** menjava prestave in zdrs (padec za 10 km/h) ne prekineta meritve – čas teče do cilja */
    @Test fun shortDipDoesNotAbort() {
        val st = speeds(AccelerationTimer(RunSpec.ZERO_100), listOf(0, 0) + (0..60 step 5) + listOf(58, 54, 50, 50, 52) + (55..110 step 5))
        val r = (st as TimerState.Finished).result
        assertEquals(100.0, r.endKmh, 0.001)
        assertEquals(10.0, si.whitesmoke.obd.measure.PerfMath.maxDip(r.trace), 0.01)
    }

    @Test fun singleGlitchIsIgnored() {
        val f = si.whitesmoke.obd.measure.SpeedFilter()
        val raw = listOf(0, 0) + (5..50 step 5) + listOf(0) + (60..110 step 5)
        assertEquals(listOf(0), raw.filterIndexed { i, v -> !f.accept(i * 200.0, v.toDouble()) })
    }

    /** skok, ki ga naslednji vzorec potrdi, je resničen */
    @Test fun confirmedJumpIsAccepted() {
        val f = si.whitesmoke.obd.measure.SpeedFilter()
        assertEquals(listOf(true, false, true, true), listOf(60, 0, 0, 0).mapIndexed { i, v -> f.accept(i * 200.0, v.toDouble()) })
    }

    /** interval: zapeljal je čez 60, spet upočasnil in šele nato zares pospešil – šteje zadnji prehod 60 km/h */
    @Test fun intervalCountsFromLastCrossing() {
        val st = speeds(AccelerationTimer(RunSpec.R60_120), listOf(50, 55, 59, 62, 62, 61, 59, 58, 58) + (62..126 step 4))
        val r = (st as TimerState.Finished).result
        // 4 km/h na vzorec (0,2 s) → 60 km/h v 3,0 s
        assertEquals(3.0, r.timeS, 0.05)
        assertEquals(60.0, r.trace.first().kmh, 0.01)
    }

    @Test fun intervalDoesNotStartBelowOrAboveStartSpeed() {
        val timer = AccelerationTimer(RunSpec.R60_120)
        assertEquals(TimerState.NeedsSetup, timer.feed(0.0, 70.0))
        assertEquals(TimerState.NeedsSetup, timer.feed(200.0, 75.0))
        assertEquals(TimerState.Armed, timer.feed(400.0, 55.0))
        assertEquals(TimerState.Armed, timer.feed(600.0, 59.0))
    }

    /** enakomerna vožnja tik nad začetno hitrostjo ni poskus: voznik naj znova začne pod njo */
    @Test fun cruisingIsNotARun() {
        assertEquals(TimerState.NeedsSetup, speeds(AccelerationTimer(RunSpec.R60_120), listOf(55, 59) + List(40) { 62 }))
        // plazenje po parkirišču ni speljevanje
        assertEquals(TimerState.NeedsSetup, speeds(AccelerationTimer(RunSpec.ZERO_100), listOf(0, 0, 2, 4) + List(40) { 5 }))
    }

    @Test fun abandonedRunEnds() {
        val down = (60 downTo 30 step 3).toList()
        val st = speeds(AccelerationTimer(RunSpec.ZERO_100), listOf(0, 0) + (5..60 step 5) + down + List(20) { 30 })
        assertTrue("$st", st is TimerState.Aborted)
    }

    @Test fun requiresStandstillBeforeLaunch() {
        val timer = AccelerationTimer(RunSpec.ZERO_100)
        assertEquals(TimerState.NeedsSetup, timer.feed(0.0, 30.0))
        assertEquals(TimerState.Armed, timer.feed(200.0, 0.0))
    }

    @Test fun stoppingDistanceFormula() {
        assertEquals(27.78, StoppingDistance.reactionM(100.0, 1.0), 0.01)
        assertEquals(48.23, StoppingDistance.brakingM(100.0, 8.0), 0.01)
        assertEquals(19.29, StoppingDistance.brakingM(50.0, 5.0), 0.01)
    }

    @Test fun passiveBrakingDetection() {
        val m = BrakingMonitor(now = { 0L })
        var t = 0.0
        // vožnja 100 km/h, nato zaviranje 8 m/s² do ustavitve, vzorci po 200 ms, cele km/h
        repeat(10) { m.feed(t, 100.0); t += 200 }
        var ev = null as si.whitesmoke.obd.measure.BrakeEvent?
        var v = 100.0
        while (ev == null && t < 60_000) {
            v = (v - 8 * 3.6 * 0.2).coerceAtLeast(0.0)
            ev = m.feed(t, floor(v)); t += 200
        }
        assertNotNull(ev)
        val e = ev!!
        assertTrue(e.fullStop)
        assertEquals(8.0, e.avgDecel, 0.8)
        assertEquals(48.2, e.projectedStopM, 6.0)
        assertEquals(48.2, e.distanceM, 6.0)
    }

    @Test fun gentleSlowdownIsNotBraking() {
        val m = BrakingMonitor(now = { 0L })
        var t = 0.0; var v = 100.0
        while (v > 30) { assertEquals(null, m.feed(t, floor(v))); v -= 1.0 * 3.6 * 0.2; t += 200 }
    }
}
