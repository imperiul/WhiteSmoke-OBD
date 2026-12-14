package si.whitesmoke.obd

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import si.whitesmoke.obd.data.Recorder
import si.whitesmoke.obd.data.FuelType
import si.whitesmoke.obd.health.BatteryMonitor
import si.whitesmoke.obd.measure.TripComputer
import si.whitesmoke.obd.obd.monitor.Readiness
import si.whitesmoke.obd.obd.pid.PidKeys

/** FS-AKU-01, FS-POT-01, FS-RDY-01, FS-SNE-01 (izmišljeni podatki). */
class BatteryTripReadinessTest {

    @Test fun batteryRestCrankAndCharging() {
        val m = BatteryMonitor()
        var t = 0.0
        repeat(5) { m.feed(t, 12.55, 0.0); t += 500 }
        assertEquals(BatteryMonitor.Rest.GOOD, m.state.rest)
        // zaganjanje: padec na 10,2 V
        m.feed(t, 10.2, 200.0); t += 300
        m.feed(t, 11.8, 850.0); t += 300
        repeat(20) { m.feed(t, 14.1, 850.0); t += 500 }
        val s = m.state
        assertEquals(10.2, s.crankMinV!!, 0.01)
        assertEquals(BatteryMonitor.Crank.OK, s.crank)
        assertTrue(s.engineRunning)
        assertEquals(14.1, s.chargingV!!, 0.01)
        assertEquals(BatteryMonitor.Charging.OK, s.charging)
        assertEquals(12.55, s.restingV!!, 0.01)
    }

    @Test fun chargingClassification() {
        assertEquals(BatteryMonitor.Charging.LOW, BatteryMonitor.chargingOf(12.3))
        assertEquals(BatteryMonitor.Charging.SMART_LOW, BatteryMonitor.chargingOf(13.0))
        assertEquals(BatteryMonitor.Charging.HIGH, BatteryMonitor.chargingOf(15.4))
        assertEquals(100, BatteryMonitor.socOf(12.8)); assertEquals(0, BatteryMonitor.socOf(11.5))
        assertEquals(BatteryMonitor.Crank.BAD, BatteryMonitor.crankOf(9.2))
    }

    @Test fun tripDistanceAndConsumption() {
        val trip = TripComputer(petrolEstimate = true)
        // 10 minut s 60 km/h in 6 L/h → 10 km, 1 L, 10 L/100 km
        var t = 0.0
        repeat(601) { trip.feed(t, 60.0, 6.0, null); t += 1000 }
        val s = trip.state
        assertEquals(10.0, s.distanceKm, 0.01)
        assertEquals(1.0, s.fuelL!!, 0.01)
        assertEquals(10.0, s.avgL100!!, 0.05)
        assertEquals(10.0, s.instantL100!!, 0.01)
        assertEquals(60.0, s.avgKmh!!, 0.5)
        assertFalse(s.fuelEstimated)
    }

    @Test fun tripMafEstimateOnlyForPetrol() {
        // 10 g/s MAF → 10·3600 / 14,7 / 745 ≈ 3,29 L/h
        assertEquals(3.29, TripComputer(true).lph(null, 10.0)!!.first, 0.01)
        assertNull(TripComputer(false).lph(null, 10.0))
    }

    @Test fun consumptionEstimateNeedsKnownPetrol() {
        assertFalse("dizel po krmilniku", TripComputer.canEstimate(null, null, true))
        assertFalse("dizel kljub napačnemu profilu", TripComputer.canEstimate(FuelType.PETROL, 4, null))
        assertFalse("nič ni znano", TripComputer.canEstimate(null, null, null))
        assertFalse(TripComputer.canEstimate(FuelType.ELECTRIC, null, false))
        assertTrue(TripComputer.canEstimate(FuelType.UNKNOWN, 1, false)); assertTrue(TripComputer.canEstimate(null, null, false))
    }

    @Test fun fuelTypeFromEcu() {
        assertEquals(FuelType.GAS, FuelType.ofPid51(13)); assertEquals(FuelType.DIESEL, FuelType.ofPid51(23))
        assertEquals(FuelType.HYBRID, FuelType.ofPid51(17)); assertEquals(FuelType.ELECTRIC, FuelType.ofPid51(8)); assertEquals(FuelType.UNKNOWN, FuelType.ofPid51(0))
    }

    @Test fun hybridConverterChargingIsNotRest() {
        val m = BatteryMonitor()
        val s = m.feed(0.0, 14.1, 0.0)
        assertEquals(BatteryMonitor.Charging.CONVERTER, s.charging); assertNull(s.restingV); assertNull(s.socPercent)
    }

    @Test fun readinessDecode() {
        // bencin; neprekinjeni dokončani; katalizator, EVAP, lambda, grelci, EGR podprti; EVAP nedokončan
        val r = Readiness.decode(intArrayOf(0x82, 0x07, 0xE5, 0x04))!!
        assertTrue(r.mil); assertEquals(2, r.dtcCount); assertFalse(r.diesel)
        assertEquals(8, r.monitors.size)
        assertEquals(1, r.incomplete)
        assertFalse(r.monitors.first { it.name.en.startsWith("Evaporative") }.complete)
        // dizel: filter delcev podprt in nedokončan
        val d = Readiness.decode(intArrayOf(0x00, 0x0F, 0x40, 0x40))!!
        assertTrue(d.diesel); assertNotNull(d.monitors.firstOrNull { it.name.en.contains("Particulate") && !it.complete })
    }

    @Test fun csvRow() {
        assertEquals("time_s,code,sensor,value,unit", Recorder.header())
        assertEquals("1.50,010C,Engine speed,850.000,RPM", Recorder.row(1.5, PidKeys.RPM, 850.0))
    }
}
