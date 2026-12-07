package si.whitesmoke.obd

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import si.whitesmoke.obd.data.FuelType
import si.whitesmoke.obd.data.VehicleSpec
import si.whitesmoke.obd.obd.pid.PidCatalog
import si.whitesmoke.obd.obd.pid.PidKeys
import si.whitesmoke.obd.obd.pid.RangeStatus
import si.whitesmoke.obd.obd.pid.TypicalRanges

/** FS-VOZ-04, FS-PID-07: običajne meje, prilagojene podatkom vozila (izmišljena vozila). */
class VehicleRangesTest {
    private val rpm = PidCatalog[PidKeys.RPM]!!
    private val coolant = PidCatalog[PidKeys.COOLANT]!!
    private val map = PidCatalog[0x0B]!!

    @Test fun withoutDataGeneralRangesStay() {
        assertEquals(TypicalRanges.of(rpm), TypicalRanges.of(rpm, null))
        assertEquals(TypicalRanges.of(rpm), TypicalRanges.of(rpm, VehicleSpec()))
        assertFalse(TypicalRanges.isAdapted(rpm, VehicleSpec()))
    }

    @Test fun dieselPetrolAndHybridDiffer() {
        val diesel = VehicleSpec(fuel = FuelType.DIESEL, displacementL = 2.0)
        val petrol = VehicleSpec(fuel = FuelType.PETROL, displacementL = 1.4, turbo = false, redlineRpm = 7000.0)
        val hybrid = VehicleSpec(fuel = FuelType.HYBRID)
        assertEquals(650.0..2500.0, TypicalRanges.of(rpm, diesel, 2015))
        assertEquals(600.0..3850.0, TypicalRanges.of(rpm, petrol, 2012))
        assertEquals(0.0, TypicalRanges.of(rpm, hybrid)!!.start, 0.0)
        assertEquals(80.0..100.0, TypicalRanges.of(coolant, diesel))
        assertEquals(40.0..100.0, TypicalRanges.of(coolant, hybrid))
        // sesalni kolektor: bencin brez turba ima podtlak, dizel s turbom nadtlak
        assertEquals(25.0..103.0, TypicalRanges.of(map, petrol))
        assertEquals(95.0..231.0, TypicalRanges.of(map, diesel, 2015))
        assertTrue(TypicalRanges.isAdapted(rpm, diesel))
    }

    @Test fun ownValuesAndTurboOverride() {
        val own = VehicleSpec(fuel = FuelType.PETROL, idleRpm = 900.0, redlineRpm = 6000.0, turbo = true, maxBoostBar = 1.5)
        assertEquals(750.0..3300.0, TypicalRanges.of(rpm, own))
        assertEquals(25.0..251.0, TypicalRanges.of(map, own))
        val boost = PidCatalog[PidKeys.sub(0x70, 1)]!!
        assertNull("brez turba ni meje za tlak turba", TypicalRanges.of(boost, VehicleSpec(fuel = FuelType.PETROL, turbo = false)))
    }

    @Test fun statusBelowInAbove() {
        val r = 80.0..100.0
        assertEquals(RangeStatus.BELOW, TypicalRanges.status(60.0, r))
        assertEquals(RangeStatus.IN, TypicalRanges.status(90.0, r))
        assertEquals(RangeStatus.ABOVE, TypicalRanges.status(112.0, r))
    }
}
