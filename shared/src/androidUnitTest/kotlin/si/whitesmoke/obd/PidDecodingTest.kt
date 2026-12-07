package si.whitesmoke.obd

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import si.whitesmoke.obd.obd.pid.DtcDecoder
import si.whitesmoke.obd.obd.pid.PidCatalog
import si.whitesmoke.obd.obd.pid.SupportedPids
import si.whitesmoke.obd.obd.pid.Zone

/** FS-PID-01 … -04: formule po SAE J1979, bitne maske, napake. */
class PidDecodingTest {
    private fun v(pid: Int, vararg b: Int) = PidCatalog[pid]!!.decodeOrNull(b)!!

    @Test fun formulas() {
        assertEquals(1726.0, v(0x0C, 0x1A, 0xF8), 0.01)     // vrtljaji (256A+B)/4
        assertEquals(50.0, v(0x0D, 0x32), 0.0)               // hitrost A
        assertEquals(90.0, v(0x05, 130), 0.0)                // hladilna A-40
        assertEquals(100.0, v(0x04, 255), 0.01)              // obremenitev A*100/255
        assertEquals(0.0, v(0x06, 128), 0.01)                // korekcija (A-128)*100/128
        assertEquals(-100.0, v(0x07, 0), 0.01)
        assertEquals(5.12, v(0x10, 0x02, 0x00), 0.001)        // MAF (256A+B)/100
        assertEquals(14.1, v(0x42, 0x37, 0x14), 0.001)        // napetost krmilnika /1000
        assertEquals(1.0, v(0x44, 0x80, 0x00), 0.001)         // lambda
        assertEquals(410.0, v(0x3C, 0x11, 0x94), 0.01)        // katalizator (256A+B)/10-40
        assertEquals(87654.3, v(0xA6, 0x00, 0x0D, 0x5F, 0xFF), 0.01)
        assertEquals(2.0, v(0x01, 0x82, 0x07, 0xE5, 0x00), 0.0) // MIL bit se ne šteje
        assertEquals(560.0, v(0x7C, 0x01, 0x17, 0x70), 0.01)   // DPF: bajta B,C
    }

    @Test fun tooShortDataIsRejected() {
        assertNull(PidCatalog[0x0C]!!.decodeOrNull(intArrayOf(0x1A)))
        assertNull(PidCatalog[0x0C]!!.decodeOrNull(null))
    }

    @Test fun zones() {
        val c = PidCatalog[0x05]!!
        assertEquals(Zone.COLD, c.zoneOf(30.0))
        assertEquals(Zone.NORMAL, c.zoneOf(92.0))
        assertEquals(Zone.ELEVATED, c.zoneOf(108.0))
        assertEquals(Zone.HIGH, c.zoneOf(118.0))
    }

    @Test fun catalogIsComplete() {
        PidCatalog.all.forEach {
            assertTrue(it.name.sl.isNotBlank() && it.name.en.isNotBlank())
            assertTrue("opis ${it.name.sl}", it.description.sl.length > 30 && it.description.en.isNotBlank())
            assertTrue(it.max > it.min)
        }
        assertEquals(PidCatalog.all.size, PidCatalog.all.map { it.key }.toSet().size)
    }

    @Test fun supportedMask() {
        // primer iz SAE: BE 1F A8 13
        val s = SupportedPids.decode(0x00, intArrayOf(0xBE, 0x1F, 0xA8, 0x13))
        assertEquals(setOf(0x01, 0x03, 0x04, 0x05, 0x06, 0x07, 0x0C, 0x0D, 0x0E, 0x0F, 0x10, 0x11, 0x13, 0x15, 0x1C, 0x1F, 0x20), s)
        assertTrue(SupportedPids.hasNext(0x00, s))
    }

    @Test fun dtcCanAndLegacy() {
        assertEquals(listOf("P0171", "P0420"), DtcDecoder.decode(intArrayOf(0x43, 0x02, 0x01, 0x71, 0x04, 0x20), isCan = true))
        assertEquals(listOf("P0133", "C0123", "B1234"), DtcDecoder.decode(intArrayOf(0x43, 0x01, 0x33, 0x41, 0x23, 0x92, 0x34), isCan = false))
        assertEquals(emptyList<String>(), DtcDecoder.decode(intArrayOf(0x43, 0x00), isCan = true))
        assertEquals("U0100", DtcDecoder.code(0xC1, 0x00))
    }
}
