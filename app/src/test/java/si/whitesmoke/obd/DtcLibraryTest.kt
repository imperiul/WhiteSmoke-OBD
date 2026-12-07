package si.whitesmoke.obd

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import si.whitesmoke.obd.obd.dtc.DtcLibrary
import si.whitesmoke.obd.obd.dtc.DtcSeverity
import si.whitesmoke.obd.obd.pid.DtcDecoder

/** FS-DTC-02/03: vgrajene razlage napak in iskalni niz za brskalnik. */
class DtcLibraryTest {
    @Test fun detailedPatternAndGenericExplanations() {
        val lean = DtcLibrary.explain("P0171")
        assertTrue(lean.detailed)
        assertTrue(lean.causes.sl.isNotBlank() && lean.fixes.en.isNotBlank())

        val misfire = DtcLibrary.explain("p0303")
        assertEquals("P0303", misfire.code)
        assertTrue(misfire.detailed)
        assertTrue(misfire.title.sl, misfire.title.sl.contains("valju 3"))
        assertEquals(DtcSeverity.HIGH, DtcLibrary.explain("P0300").severity)

        val mfr = DtcLibrary.explain("P1234")
        assertFalse(mfr.detailed)
        assertTrue(mfr.title.en.contains("Manufacturer"))
        assertFalse(DtcLibrary.explain("P0999").title.sl.isBlank())
    }

    /** FS-DTC-05: čakajoče (47) in trajne (4A) kode, CAN in starejši protokol; tuj odgovor se ne zamenja. */
    @Test fun pendingAndPermanentCodesDecode() {
        val can = intArrayOf(0x47, 0x02, 0x01, 0x28, 0x03, 0x01)
        assertEquals(listOf("P0128", "P0301"), DtcDecoder.decode(can, isCan = true, responseByte = 0x47))
        val old = intArrayOf(0x4A, 0x04, 0x20, 0x00, 0x00, 0x00, 0x00)
        assertEquals(listOf("P0420"), DtcDecoder.decode(old, isCan = false, responseByte = 0x4A))
        assertTrue(DtcDecoder.decode(can, isCan = true, responseByte = 0x4A).isEmpty())
    }

    @Test fun searchQueryContainsCodeAndMake() {
        val q = DtcLibrary.searchQuery("P0420", "Škoda", slovenian = true)
        assertTrue(q.contains("P0420") && q.contains("Škoda") && q.contains("rešitev"))
        assertFalse(DtcLibrary.searchQuery("P0420", null, slovenian = false).contains("null"))
    }
}
