package si.whitesmoke.obd

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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

    /** popravki po pregledu izračunov 14. 12. 2026 (primerjava s tabelo SAE J1979) */
    @Test fun auditedSupportBitsAndSigns() {
        // turbo B: bita 3 in 4 (2 in 5 sta stanje krmiljenja)
        val b = intArrayOf(0x18, 0, 0, 0, 0, 0x1A, 0x00, 0x19, 0x00, 0)
        assertEquals(208.0, v(PidKeys.sub(0x70, 2), *b)!!, 0.01); assertEquals(200.0, v(PidKeys.sub(0x70, 3), *b)!!, 0.01)
        assertNull(v(PidKeys.sub(0x70, 2), *intArrayOf(0x07, 0, 0, 0, 0, 0x1A, 0x00, 0x19, 0x00, 0)))
        // prestava in prestavno razmerje imata vsak svoj bit
        assertNull(v(PidKeys.sub(0xA4, 0), 0x02, 0x40, 0x04, 0x1A)); assertEquals(1.05, v(PidKeys.sub(0xA4, 1), 0x02, 0x40, 0x04, 0x1A)!!, 0.001)
        // tlak hlapov je predznačen
        assertEquals(-1.0, v(0x54, 0xFF, 0xFF)!!, 0.0); assertEquals(256.0, v(0x54, 0x01, 0x00)!!, 0.0)
        // hladen senzor NOx nima rezultata
        assertEquals(100.0, v(PidKeys.sub(0x83, 0), 0x01, 0x00, 0x64, 0, 0)!!, 0.0); assertNull(v(PidKeys.sub(0x83, 0), 0x11, 0x00, 0x64, 0, 0))
        // … a se zaradi tega ne skrije; tipalo, ki ga ni, pa se
        assertTrue(PidCatalog[PidKeys.sub(0x83, 0)]!!.isWaiting(intArrayOf(0x11, 0x00, 0x64, 0, 0))); assertFalse(PidCatalog[PidKeys.sub(0x83, 1)]!!.isWaiting(intArrayOf(0x21, 0x00, 0x64, 0, 0)))
        assertNull(v(0x87, 0x00, 0x10, 0x00, 0, 0)); assertEquals(128.0, v(0x87, 0x01, 0x10, 0x00, 0, 0)!!, 0.01)
    }

    /** poljubni (tudi prekratki) odgovori nikoli ne sprožijo napake in ne dajo neskončne vrednosti */
    @Test fun randomAnswersNeverBreakDecoding() {
        val rnd = kotlin.random.Random(7)
        repeat(300) {
            val data = IntArray(rnd.nextInt(0, 14)) { rnd.nextInt(256) }
            PidCatalog.all.filter { it.isVehiclePid }.forEach { d -> d.decodeOrNull(data)?.let { v -> assertTrue(d.name.en, v.isFinite()) }; d.isWaiting(data) }
        }
    }

    @Test fun everyKeyMapsToAnAllowedReadOnlyCommand() {
        PidCatalog.all.filter { it.isVehiclePid }.forEach {
            assertTrue(it.command, CommandPolicy.isAllowed(it.command))
            // izračunane vrednosti (navor, moč) se ne dekodirajo iz odgovora – izračuna jih ObdManager
            if (si.whitesmoke.obd.obd.pid.PidKeys.isDerived(it.key)) assertTrue(it !in PidCatalog.forPid(it.pid))
            else assertTrue(it in PidCatalog.forPid(it.pid))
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
