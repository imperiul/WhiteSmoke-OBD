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
import si.whitesmoke.obd.measure.TripComputer
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.obd.ObdManager
import si.whitesmoke.obd.obd.pid.PidCatalog
import si.whitesmoke.obd.obd.pid.PidKeys
import si.whitesmoke.obd.sim.DemoCar
import si.whitesmoke.obd.sim.SimulatedElm327Transport
import si.whitesmoke.obd.sim.VehicleSimulator

/** FS-NAV-01 (navor in moč), nespremenljivi podatki brez grafa, FS-POT-02 (vožnja brez motorja) – izmišljeni podatki. */
class TorquePowerTest {

    @Test fun derivedShownOnlyWhenCarSendsTorque() {
        val full = setOf(0x0C, 0x62, 0x63)
        assertTrue(PidCatalog.displayable(full).any { it.key == PidKeys.ENGINE_POWER })
        assertTrue(PidCatalog.displayable(full).any { it.key == PidKeys.ENGINE_TORQUE })
        // brez referenčnega navora ni izračuna (nobenih izmišljenih številk)
        assertFalse(PidCatalog.displayable(setOf(0x0C, 0x62)).any { PidKeys.isDerived(it.key) })
        // moč zahteva še vrtljaje
        assertFalse(PidCatalog.displayable(setOf(0x62, 0x63)).any { it.key == PidKeys.ENGINE_POWER })
        assertFalse(PidCatalog.available(PidKeys.ENGINE_POWER, full, setOf(0x63)))
    }

    @Test fun staticValuesHaveNoChart() {
        assertTrue(PidKeys.isStatic(0x51))
        assertTrue(PidKeys.isStatic(0x63))
        assertTrue(PidKeys.isStatic(PidKeys.sub(0x64, 1)))
        assertFalse(PidKeys.isStatic(0x62))
        assertFalse(PidKeys.isStatic(PidKeys.ENGINE_POWER))
    }

    @Test fun demoPetrolTorqueAndPowerFollowTheFormula() = runBlocking {
        val obd = ObdManager()
        obd.connect(SimulatedElm327Transport(VehicleSimulator(car = DemoCar.PETROL), latencyMs = 0L..0L), demo = true)
        withTimeout(20_000) { while (obd.state.value !is ConnectionState.Connected) delay(20) }
        obd.setDemand("t", setOf(PidKeys.ENGINE_POWER, PidKeys.ENGINE_TORQUE))
        withTimeout(30_000) { while (obd.dynoPoints(3_600_000.0).size < 10) delay(50) }
        val v = obd.values.value
        val ref = v.getValue(0x63).value
        assertEquals(250.0, ref, 0.5)
        val p = obd.dynoPoints(3_600_000.0).last()
        assertEquals(p.nm * p.rpm / 9549.3, p.kw, 1e-6)
        assertTrue("navor v razumnih mejah: ${p.nm}", p.nm in -60.0..260.0)
        assertNotNull(obd.peak.value)
        // referenčni navor se prebere le enkrat
        val t0 = v.getValue(0x63).timeMs
        delay(1_500)
        assertEquals(t0, obd.values.value.getValue(0x63).timeMs, 0.0)
        obd.resetPeaks()
        assertNull(obd.peak.value)
        obd.disconnect()
    }

    @Test fun evShareCountsOnlyMovingWithEngineOff() {
        val t = TripComputer(petrolEstimate = false)
        var ms = 0.0
        repeat(40) { t.feed(ms, 30.0, null, null, rpm = 0.0); ms += 1000 }   // 40 s električno
        repeat(40) { t.feed(ms, 30.0, null, null, rpm = 1500.0); ms += 1000 } // 40 s z motorjem
        repeat(20) { t.feed(ms, 0.0, null, null, rpm = 0.0); ms += 1000 }    // stoji – ne šteje
        val s = t.state
        assertEquals(50.0, s.evSharePct!!, 2.0)
        assertEquals(40.0 * 30 / 3600, s.evKm, 0.02)
        // brez vrtljajev ni deleža
        val n = TripComputer(false)
        repeat(60) { n.feed(it * 1000.0, 50.0, null, null) }
        assertNull(n.state.evSharePct)
    }
}
