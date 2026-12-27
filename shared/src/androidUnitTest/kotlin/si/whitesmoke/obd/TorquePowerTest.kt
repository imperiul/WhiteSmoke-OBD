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
        val sim = VehicleSimulator(car = DemoCar.PETROL)
        obd.connect(SimulatedElm327Transport(sim, latencyMs = 0L..0L), demo = true)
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
        // krivulja za rekorde: bencinski demo pošilja trenje, poteg s polnim plinom da krivuljo
        sim.startLaunch()
        withTimeout(40_000) { while (obd.dynoPull()?.fullThrottle != true) delay(50) }
        obd.setDemand("t", emptySet()); delay(500)
        val r = obd.powerSession()!!
        assertTrue(r.net)
        assertTrue(r.checked && r.fullThrottle)
        assertTrue("vrh vožnje ni nižji od krivulje: $r", r.nm >= r.curve.maxOf { it.nm } - 3 && r.kw >= r.curve.maxOf { it.kw } - 3)
        r.curve.forEach { assertEquals(it.nm * it.rpm / 9549.3, it.kw, 1e-6) }
        obd.resetPeaks()
        assertNull(obd.peak.value)
        assertNull(obd.powerSession())
        obd.disconnect()
    }

    /** FS-NAV-03: rekord nastaja, ko je na zaslonu nekaj drugega; brez vklopa v ozadju se navor ne bere. */
    @Test fun recordRunsInBackgroundWhileAnotherSensorIsShown() = runBlocking {
        val obd = ObdManager()
        val sim = VehicleSimulator(car = DemoCar.FORD_DIESEL)
        obd.connect(SimulatedElm327Transport(sim, latencyMs = 0L..0L), demo = true)
        withTimeout(20_000) { while (obd.state.value !is ConnectionState.Connected) delay(20) }
        obd.setDemand("t", setOf(0x05))
        delay(1_500)
        assertNull(obd.powerSession())
        obd.setTorqueRecording(true)
        sim.startLaunch()
        withTimeout(40_000) { while ((obd.powerSession()?.curve?.size ?: 0) < 3) delay(50) }
        val p = obd.dynoPoints(3_600_000.0).last()
        assertEquals(p.nm * p.rpm / 9549.3, p.kw, 1e-6)
        // prikazani senzor se bere naprej
        val t = obd.values.value.getValue(0x05).timeMs
        withTimeout(5_000) { while (obd.values.value.getValue(0x05).timeMs == t) delay(20) }
        obd.disconnect()
    }

    /** Med meritvijo osnovni adapter bere samo hitrost – beleženje navora ne sme pokvariti natančnosti. */
    @Test fun basicAdapterDoesNotReadTorqueDuringMeasurement() = runBlocking {
        val obd = ObdManager()
        obd.connect(SimulatedElm327Transport(VehicleSimulator(car = DemoCar.FORD_DIESEL), latencyMs = 0L..0L), demo = true)
        withTimeout(20_000) { while (obd.state.value !is ConnectionState.Connected) delay(20) }
        obd.setSpeedPriority(true)
        obd.setDemand("measure", setOf(PidKeys.SPEED))
        obd.setTorqueRecording(true)
        withTimeout(10_000) { while (obd.values.value[PidKeys.SPEED] == null) delay(20) }
        delay(2_000)
        assertNull(obd.values.value[PidKeys.ACTUAL_TORQUE])
        obd.disconnect()
    }

    /** Zmogljiv adapter navor med meritvijo prebere v isti poizvedbi kot hitrost, zato meritev ostane gosta. */
    @Test fun capableAdapterRecordsTorqueDuringMeasurement() = runBlocking {
        val obd = ObdManager()
        obd.connect(SimulatedElm327Transport(VehicleSimulator(car = DemoCar.FORD_DIESEL), latencyMs = 5L..5L, stn = true), demo = true)
        withTimeout(20_000) { while (obd.state.value !is ConnectionState.Connected) delay(20) }
        obd.setSpeedPriority(true)
        obd.setDemand("measure", setOf(PidKeys.SPEED))
        obd.setTorqueRecording(true)
        withTimeout(20_000) { while (obd.dynoPoints(3_600_000.0).size < 10) delay(20) }
        val speed = obd.values.value.getValue(PidKeys.SPEED).timeMs
        val torque = obd.values.value.getValue(PidKeys.ACTUAL_TORQUE).timeMs
        assertTrue("hitrost in navor nista iz istega kroga", kotlin.math.abs(speed - torque) < 300)
        obd.disconnect()
    }

    @Test fun withoutFrictionTheRecordIsMarkedGross() = runBlocking {
        val obd = ObdManager()
        obd.connect(SimulatedElm327Transport(VehicleSimulator(car = DemoCar.FORD_DIESEL), latencyMs = 0L..0L), demo = true)
        withTimeout(20_000) { while (obd.state.value !is ConnectionState.Connected) delay(20) }
        assertFalse(PidKeys.FRICTION_TORQUE in obd.supported.value)
        obd.setDemand("t", setOf(PidKeys.ENGINE_POWER))
        withTimeout(30_000) { while (obd.powerSession() == null) delay(50) }
        assertFalse(obd.powerSession()!!.net)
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
