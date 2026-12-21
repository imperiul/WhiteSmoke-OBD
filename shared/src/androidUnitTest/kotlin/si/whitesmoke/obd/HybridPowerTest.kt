package si.whitesmoke.obd

import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import si.whitesmoke.obd.measure.ElectricRecord
import si.whitesmoke.obd.measure.HybridPower
import si.whitesmoke.obd.measure.PowerRecord
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.obd.ObdManager
import si.whitesmoke.obd.obd.ev.HvChoice
import si.whitesmoke.obd.obd.ev.HvFamily
import si.whitesmoke.obd.obd.pid.PidKeys
import si.whitesmoke.obd.sim.DemoCar
import si.whitesmoke.obd.sim.SimulatedElm327Transport
import si.whitesmoke.obd.sim.VehicleSimulator

/** FS-NAV-04: elektromotor in skupna moč hibrida – izmišljeni podatki. */
class HybridPowerTest {

    @Test fun combinedIsEnginePlusBatteryOnlyFromFreshPairs() {
        val h = HybridPower()
        h.addEngine(1_000.0, 60.0)
        assertNull("brez baterije ni skupne moči", h.combined())
        h.addBattery(1_600.0, 20.0)
        assertEquals(80.0, h.combined()!!.kw, 1e-9)
        // baterija prebrana 1,5 s po motorju: star podatek se ne prišteje
        h.addBattery(2_500.0, 25.0)
        assertEquals(80.0, h.combined()!!.kw, 1e-9)
        assertEquals(1, h.combinedPoints(0.0).size)
        // polnjenje se odšteje
        h.addEngine(3_000.0, 50.0); h.addBattery(3_100.0, -10.0)
        assertEquals(40.0, h.combinedPoints(0.0).last().kw, 1e-9)
        assertEquals(60.0, h.combined()!!.engineKw, 1e-9)
        assertEquals(20.0, h.combined()!!.batteryKw, 1e-9)
    }

    @Test fun traceKeepsTheSecondsAroundThePeak() {
        val h = HybridPower()
        for (i in 0..60) {
            val t = i * 500.0
            h.addEngine(t, if (i <= 40) i * 2.0 else 10.0)
            h.addBattery(t + 100, 5.0)
        }
        val c = h.combined()!!
        assertEquals(85.0, c.kw, 1e-9)
        assertTrue(c.trace.first().timeMs >= -HybridPower.TRACE_BEFORE_MS && c.trace.last().timeMs in 4_000.0..HybridPower.TRACE_AFTER_MS)
        assertEquals(c.kw, c.trace.maxOf { it.kw }, 1e-9)
    }

    @Test fun brakingAndReverseDoNotCountForTheMotorRecord() {
        val h = HybridPower()
        h.addMotor(0.0, 4_000.0, -150.0)  // rekuperacija
        h.addMotor(700.0, -800.0, -120.0) // vzvratno
        assertNull(h.electric())
        h.addMotor(1_400.0, 3_000.0, 180.0)
        h.addMotor(2_100.0, 6_000.0, 100.0)
        val e = h.electric()!!
        assertEquals(180.0, e.nm!!, 1e-9); assertEquals(3_000.0, e.nmRpm!!, 1e-9)
        assertEquals(6_000 * 100 / 9549.3, e.kw, 1e-9); assertEquals(6_000.0, e.kwRpm!!, 1e-9)
        assertEquals(2, e.curve.size)
        assertEquals(4, h.motorPoints(0.0).size)
    }

    @Test fun withoutMotorTorqueOnlyBatteryPowerIsRecorded() {
        val h = HybridPower()
        h.addBattery(0.0, -30.0)
        assertNull(h.electric())
        h.addBattery(700.0, 42.0)
        val e = h.electric()!!
        assertEquals(42.0, e.kw, 1e-9); assertNull(e.nm); assertFalse(e.fromMotor)
        h.reset(); assertNull(h.electric())
    }

    @Test fun motorOnlyRecordIsKeptAndBestOnesSurvive() {
        fun rec(ts: Long, el: Double) = PowerRecord(ts, 0.0, 0.0, 0.0, 0.0, true, emptyList(), ElectricRecord(el, 5_000.0, el * 2, 2_000.0, emptyList()))
        assertTrue(rec(1, 40.0).worthKeeping); assertFalse(rec(1, 5.0).worthKeeping); assertFalse(rec(1, 40.0).hasEngine)
        var l = listOf(rec(1, 80.0))
        for (t in 2L..60L) l = PowerRecord.merge(l, rec(t, 30.0))
        assertEquals(PowerRecord.MAX_KEPT, l.size)
        assertTrue(l.any { it.startMs == 1L })
    }

    private suspend fun connect(car: DemoCar, stn: Boolean = false): ObdManager {
        val obd = ObdManager()
        obd.connect(SimulatedElm327Transport(VehicleSimulator(car = car), latencyMs = 0L..0L, stn = stn), demo = true)
        withTimeout(20_000) { while (obd.state.value !is ConnectionState.Connected) delay(20) }
        return obd
    }

    /** V ozadju (na zaslonu je drug senzor) nastaneta motor in elektromotor ter skupna moč. */
    @Test fun hybridRecordsEngineMotorAndTotalInBackground() = runBlocking {
        val obd = connect(DemoCar.MIXED)
        obd.setHybridChoice(HvChoice(HvFamily.TOYOTA, false))
        obd.setDemand("t", setOf(0x05))
        delay(1_500)
        assertNull("brez vklopa se ne bere", obd.electricPeak())
        obd.setHybridDemand("home", true) // začetni zaslon enkrat pokaže hibridni sistem
        withTimeout(10_000) { while (obd.hybrid.value?.responding != true) delay(50) }
        obd.setHybridDemand("home", false)
        obd.setTorqueRecording(true)
        withTimeout(60_000) { while (obd.powerSession()?.combined == null || obd.powerSession()?.electric?.fromMotor != true) delay(100) }
        val r = obd.powerSession()!!
        assertEquals(r.combined!!.engineKw + r.combined!!.batteryKw, r.combined!!.kw, 1e-9)
        val t0 = r.startMs
        delay(1_000)
        assertEquals("ena vožnja = en zapis", t0, obd.powerSession()!!.startMs)
        obd.resetPeaks()
        obd.setTorqueRecording(false)
        obd.disconnect()
    }

    /** Hibrid, ki navora motorja ne pošilja: le elektromotor, brez izmišljene skupne moči. */
    @Test fun hybridWithoutEngineTorqueHasNoTotal() = runBlocking {
        val obd = connect(DemoCar.HYBRID)
        obd.setHybridChoice(HvChoice(HvFamily.TOYOTA, false))
        obd.setDemand("t", setOf(PidKeys.SPEED)) // simulirano vozilo se premika, ko se berejo osnovni podatki
        obd.setTorqueRecording(true) // vozilo podpira PID 5B, zato se bere tudi brez odprtega zaslona
        withTimeout(60_000) { while (obd.powerSession()?.electric?.fromMotor != true) delay(100) }
        val r = obd.powerSession()!!
        assertFalse(r.hasEngine); assertNull(r.combined); assertNotNull(r.electric!!.nm)
        obd.disconnect()
    }

    /** Električno vozilo v zapisu brez navora: na kartici je moč baterije. */
    @Test fun electricCarShowsBatteryPower() = runBlocking {
        val obd = connect(DemoCar.EV)
        obd.setHybridChoice(HvChoice(HvFamily.HYUNDAI_KIA, true))
        obd.setElectricPowerDemand("torque", true)
        withTimeout(60_000) { while (obd.batteryPoints(3_600_000.0).size < 5) delay(100) }
        assertTrue(obd.combinedPoints(3_600_000.0).isEmpty())
        val last = obd.batteryPoints(3_600_000.0).last()
        assertEquals(obd.hybrid.value!!.powerKw!!, last.kw, 15.0)
        obd.disconnect()
    }

    /** Med meritvijo se drugi krmilnik v ozadju ne bere, da hitrost ostane gosta. */
    @Test fun noElectricReadingDuringMeasurement() = runBlocking {
        val obd = connect(DemoCar.MIXED, stn = true)
        obd.setHybridChoice(HvChoice(HvFamily.TOYOTA, false))
        obd.setSpeedPriority(true)
        obd.setDemand("measure", setOf(PidKeys.SPEED))
        obd.setTorqueRecording(true)
        delay(3_000)
        assertTrue(obd.batteryPoints(3_600_000.0).isEmpty())
        obd.disconnect()
    }

    /** Vozilo brez hibridnega sistema zaradi beleženja ne dobi poizvedb na druge krmilnike. */
    @Test fun petrolCarIsNotAskedForHybridData() = runBlocking {
        val obd = connect(DemoCar.PETROL)
        obd.setHybridChoice(HvChoice(HvFamily.TOYOTA, false))
        obd.setDemand("t", setOf(0x05))
        obd.setTorqueRecording(true)
        delay(3_000)
        assertNull(obd.hybrid.value)
        obd.disconnect()
    }
}
