package si.whitesmoke.obd

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import si.whitesmoke.obd.obd.elm.ElmResponseParser
import si.whitesmoke.obd.obd.monitor.MonitorTests
import si.whitesmoke.obd.obd.vin.EcuInfo
import si.whitesmoke.obd.sim.SimDiagnostics

/** FS-M06-01 (samopreverjanja Mode 06) in FS-VOZ-08 (podatki o krmilniku Mode 09) – izmišljeni odgovori. */
class MonitorAndEcuTest {

    private fun bytes(vararg b: Int) = b

    @Test fun parsesMisfireRecord() {
        // 46 | MID A4 (valj 3) | TID 0C | UAS 24 (štetje) | vrednost 14 | min 0 | max FFFF
        val t = MonitorTests.parse(bytes(0x46, 0xA4, 0x0C, 0x24, 0x00, 0x0E, 0x00, 0x00, 0xFF, 0xFF))
        assertEquals(1, t.size)
        assertEquals(14.0, t[0].value, 1e-9)
        assertEquals(3, t[0].cylinder)
        assertTrue(t[0].passed)
    }

    @Test fun parsesSeveralRecordsScalingAndLimits() {
        val t = MonitorTests.parse(bytes(
            0x46,
            // lambda sonda: 0x0A = 0,122 mV/bit, 1000 → 122 mV, meje 0–500 → 0–61 mV → zunaj meja
            0x01, 0x01, 0x0A, 0x03, 0xE8, 0x00, 0x00, 0x01, 0xF4,
            // temperatura 0x16: 0,1 °C − 40 → 600 → 20 °C
            0x02, 0x05, 0x16, 0x02, 0x58, 0x00, 0x00, 0x03, 0xE8,
            // predznačena vrednost 0x81: FFFF → −1
            0x03, 0x01, 0x81, 0xFF, 0xFF, 0xFF, 0xF6, 0x00, 0x0A,
        ))
        assertEquals(3, t.size)
        assertEquals(122.0, t[0].value, 1e-6)
        assertEquals("mV", t[0].unit)
        assertFalse(t[0].passed)
        assertEquals(20.0, t[1].value, 1e-6)
        assertEquals("°C", t[1].unit)
        assertEquals(-1.0, t[2].value, 1e-9)
        assertEquals(-10.0, t[2].min, 1e-9)
        assertTrue(t[2].passed)
        assertNull(t[0].cylinder)
    }

    @Test fun supportedMasksFromDemoAdapter() {
        val m00 = SimDiagnostics.answer("0600")!!.toIntArray()
        assertEquals(setOf(0x01, 0x20), MonitorTests.supported(0x00, m00))
        val mA0 = SimDiagnostics.answer("06A0")!!.toIntArray()
        assertEquals(setOf(0xA1, 0xA2, 0xA3, 0xA4, 0xA5), MonitorTests.supported(0xA0, mA0))
        // napačna osnova → nič
        assertTrue(MonitorTests.supported(0x20, m00).isEmpty())
    }

    @Test fun demoHasMisfiresOnCylinderThree() {
        val t = MonitorTests.parse(SimDiagnostics.answer("06A4")!!.toIntArray())
        assertEquals(3, t.first().cylinder)
        assertEquals(14.0, t.first { it.tid == 0x0C }.value, 1e-9)
        assertTrue(MonitorTests.parse(SimDiagnostics.answer("06A2")!!.toIntArray()).all { it.value == 0.0 })
        assertEquals(null, MonitorTests.misfireCylinder(0xA1))
        assertEquals(12, MonitorTests.misfireCylinder(0xAD))
    }

    @Test fun ecuInfoFromMode09() {
        val name = SimDiagnostics.answer("090A")!!.toIntArray()
        assertEquals("ECM-EngineControl", EcuInfo.ecuName(name))
        val cal = SimDiagnostics.answer("0904")!!.toIntArray()
        assertEquals(listOf("DEMO-CAL-0001234"), EcuInfo.ascii(cal, 0x04, 16))
        val cvn = SimDiagnostics.answer("0906")!!.toIntArray()
        assertEquals(listOf("1A2B3C4D"), EcuInfo.cvn(cvn))
        assertTrue(EcuInfo().isEmpty)
    }

    @Test fun frameBytesJoinsMultiFrameReply() {
        // večokvirni odgovor CAN: dolžina, nato »0:«, »1:« …
        val lines = listOf("00B", "0: 49 06 01 1A 2B 3C", "1: 4D 00 00 00 00 00 00")
        val b = ElmResponseParser.frameBytes(lines)
        assertEquals(listOf("1A2B3C4D"), EcuInfo.cvn(b).take(1))
        assertEquals(0x49, b[0])
    }
}
