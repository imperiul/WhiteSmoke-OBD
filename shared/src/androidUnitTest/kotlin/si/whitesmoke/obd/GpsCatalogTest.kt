package si.whitesmoke.obd

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import si.whitesmoke.obd.obd.pid.PidCatalog
import si.whitesmoke.obd.obd.pid.PidKeys
import si.whitesmoke.obd.obd.pid.TypicalRanges

/** FS-GPS-01, FS-PID-06: GPS ni ukaz vozilu; običajne meje za orientacijo. */
class GpsCatalogTest {
    @Test fun gpsKeysAreLocalAndAlwaysDisplayable() {
        val gps = PidCatalog.all.filter { PidKeys.isGps(it.key) }
        assertEquals(6, gps.size)
        gps.forEach { assertFalse(it.isVehiclePid); assertTrue(PidCatalog.forPid(it.pid).isEmpty()) }
        assertTrue(PidCatalog.displayable(emptySet()).map { it.key }.containsAll(gps.map { it.key }))
    }

    @Test fun typicalRanges() {
        assertEquals(85.0..105.0, TypicalRanges.of(PidCatalog[PidKeys.COOLANT]!!))
        assertEquals(0.0..10.0, TypicalRanges.of(PidCatalog[PidKeys.GPS_ACC]!!))
        assertEquals(null, TypicalRanges.of(PidCatalog[PidKeys.GPS_LAT]!!))
    }
}
