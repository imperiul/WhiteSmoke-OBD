package si.whitesmoke.obd

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import si.whitesmoke.obd.obd.elm.Elm327Initializer
import si.whitesmoke.obd.obd.elm.Elm327Session
import si.whitesmoke.obd.obd.elm.ElmResponseParser
import si.whitesmoke.obd.obd.elm.ReadOnlyViolation
import si.whitesmoke.obd.obd.pid.DtcDecoder
import si.whitesmoke.obd.obd.pid.PidCatalog
import si.whitesmoke.obd.sim.SimulatedElm327Transport

/** FS-DEM-02, FS-ELM-02 … -04: celotna pot čez navidezni poceni klon (odmev, presledki, "?", SEARCHING...). */
class SimulatedAdapterTest {

    @Test fun initializeDiscoverAndRead() = runBlocking {
        val t = SimulatedElm327Transport(latencyMs = 0L..0L, stubbornFormatting = true)
        t.open()
        val s = Elm327Session(t)
        val info = Elm327Initializer(s).initialize(listOf("ATAT1", "AT@1"))
        assertEquals("ELM327 v2.1", info.version)
        assertTrue(info.isCan)
        assertTrue("ATAT1 preskočen", "ATAT1" in info.skippedCommands)
        assertEquals(t.vehicle.supported.filter { it % 0x20 != 0 }.toSet(), info.supported)

        val rpm = s.execute("010C", 1000)
        val v = PidCatalog[0x0C]!!.decodeOrNull(ElmResponseParser.extractMode01(rpm.lines, 0x0C))
        assertNotNull(v)
        assertTrue(v!! in 600.0..7000.0)

        val odo = s.execute("01A6", 1000)
        assertEquals(87654.3, PidCatalog[0xA6]!!.decodeOrNull(ElmResponseParser.extractMode01(odo.lines, 0xA6))!!, 1.0)

        val dtc = s.execute("03", 1000)
        assertEquals(listOf("P0171", "P0420"), DtcDecoder.decode(ElmResponseParser.messages(dtc.lines, 0x03, info.isCan).list, info.isCan))
        // FS-DTC-05: čakajoče (07) in trajne (0A) napake – samo branje
        assertEquals(listOf("P0128"), DtcDecoder.decode(ElmResponseParser.messages(s.execute("07", 1000).lines, 0x07, info.isCan).list, info.isCan))
        assertEquals(listOf("P0420"), DtcDecoder.decode(ElmResponseParser.messages(s.execute("0A", 1000).lines, 0x0A, info.isCan).list, info.isCan))

        assertTrue(s.stats.snapshot().ok > 5)
        t.close()
    }

    @Test fun clearCodesIsRejectedBeforeReachingAdapter() = runBlocking {
        val t = SimulatedElm327Transport(latencyMs = 0L..0L)
        val s = Elm327Session(t)
        try {
            s.execute("04", 1000)
            fail("04 ne sme nikoli do adapterja")
        } catch (_: ReadOnlyViolation) {
        }
        assertEquals(0, s.stats.snapshot().ok + s.stats.snapshot().failed)
    }
}
