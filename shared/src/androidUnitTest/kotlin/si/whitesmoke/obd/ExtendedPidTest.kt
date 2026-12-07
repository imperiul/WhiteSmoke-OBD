package si.whitesmoke.obd

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import si.whitesmoke.obd.obd.elm.Elm327Initializer
import si.whitesmoke.obd.obd.elm.Elm327Session
import si.whitesmoke.obd.obd.elm.ElmResponseParser
import si.whitesmoke.obd.obd.elm.CommandPolicy
import si.whitesmoke.obd.obd.pid.PidCatalog
import si.whitesmoke.obd.obd.pid.PidKeys
import si.whitesmoke.obd.sim.SimulatedElm327Transport

/** FS-PID-05: razširjeni katalog in večvrednostni PID-i (turbo, EGT …) po SAE J1979. */
class ExtendedPidTest {
    private fun v(key: Int, vararg b: Int) = PidCatalog[key]!!.decodeOrNull(b)

    @Test fun multiValueDecodingRespectsSupportBits() {
        // 0x70: A=0b0011 → zahtevani in dejanski polnilni tlak A; B ni prisoten
        val boost = intArrayOf(0x03, 0x1A, 0x00, 0x19, 0x00, 0, 0, 0, 0, 0)
        assertEquals(208.0, v(PidKeys.sub(0x70, 0), *boost)!!, 0.01)   // 6656 / 32
        assertEquals(200.0, v(PidKeys.sub(0x70, 1), *boost)!!, 0.01)
        assertNull(v(PidKeys.sub(0x70, 2), *boost))
        // 0x78: EGT tipalo 1 = (256B+C)/10-40
        assertEquals(710.0, v(PidKeys.sub(0x78, 0), 0x01, 0x1D, 0x4C, 0, 0, 0, 0, 0, 0)!!, 0.01)
        assertNull(v(PidKeys.sub(0x78, 1), 0x01, 0x1D, 0x4C, 0, 0, 0, 0, 0, 0))
        // 0x75: temperatura na vstopu turbine
        assertEquals(810.0, v(PidKeys.sub(0x75, 2), 0x0F, 61, 120, 0x21, 0x34, 0x1A, 0x2C)!!, 0.01)
        // 0x74: vrtljaji turbine ×10
        assertEquals(150000.0, v(PidKeys.sub(0x74, 0), 0x01, 0x3A, 0x98, 0, 0)!!, 0.0)
        // 0x7A: diferenčni tlak DPF je predznačen
        assertEquals(-0.5, v(PidKeys.sub(0x7A, 0), 0x01, 0xFF, 0xCE, 0, 0, 0, 0)!!, 0.001)
        // enovrednostni: temperatura površine kolektorja, prestava
        assertEquals(60.0, v(0x84, 100)!!, 0.0)
        assertEquals(4.0, v(PidKeys.sub(0xA4, 0), 0x03, 0x40, 0x04, 0x1A)!!, 0.0)
    }

    @Test fun everyKeyMapsToAnAllowedReadOnlyCommand() {
        PidCatalog.all.filter { it.isVehiclePid }.forEach {
            assertTrue(it.command, CommandPolicy.isAllowed(it.command))
            assertTrue(it in PidCatalog.forPid(it.pid))
        }
        assertTrue("katalog pokriva ves standard", PidCatalog.all.size > 150)
    }

    @Test fun demoTurboIsReadEndToEnd() = runBlocking {
        val t = SimulatedElm327Transport(latencyMs = 0L..0L)
        t.open()
        val s = Elm327Session(t)
        val info = Elm327Initializer(s).initialize(emptyList())
        assertTrue(0x70 in info.supported && 0x78 in info.supported && 0xA4 in info.supported)
        val r = s.execute("0170", 1000)
        val data = ElmResponseParser.extractMode01(r.lines, 0x70)
        val defs = PidCatalog.forPid(0x70)
        val actual = defs.first { it.key == PidKeys.sub(0x70, 1) }.decodeOrNull(data)
        assertNotNull(actual)
        assertTrue(actual!! in 20.0..200.0)
        assertNull("turbo B ne obstaja", defs.first { it.key == PidKeys.sub(0x70, 3) }.decodeOrNull(data))
        t.close()
    }
}
