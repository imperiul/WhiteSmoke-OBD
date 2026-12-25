package si.whitesmoke.obd

import kotlinx.coroutines.runBlocking
import si.whitesmoke.obd.obd.elm.CommandPolicy
import si.whitesmoke.obd.obd.elm.Elm327Initializer
import si.whitesmoke.obd.obd.elm.Elm327Session
import si.whitesmoke.obd.obd.elm.ElmResponseParser
import si.whitesmoke.obd.obd.elm.ReadOnlyViolation
import si.whitesmoke.obd.obd.pid.DtcDecoder
import si.whitesmoke.obd.obd.pid.PidCatalog
import si.whitesmoke.obd.platform.formatNumber
import si.whitesmoke.obd.platform.hex
import si.whitesmoke.obd.sim.SimulatedElm327Transport
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Skupna koda na iPhonu (iOS simulator na GitHub Actions): ista pot kot SimulatedAdapterTest na Androidu –
 * navidezni poceni klon, inicializacija, branje senzorjev in napak, varovalo samo-branja.
 */
class SharedOnIosTest {

    @Test fun formattingMatchesJava() {
        assertEquals("0A", 10.hex())
        assertEquals("00C", 12.hex(3))
        assertEquals("1.234,6", formatNumber(1234.56, 1, grouping = '.', point = ','))
        assertEquals("12,345", formatNumber(12345.0, 0, grouping = ','))
        assertEquals("-0", formatNumber(-0.2, 0))
    }

    @Test fun readOnlyPolicy() {
        assertTrue(CommandPolicy.isAllowed("010C"))
        assertFalse(CommandPolicy.isAllowed("04"))
        assertFalse(CommandPolicy.isAllowed("2E F1 90"))
    }

    @Test fun simulatedCloneEndToEnd() = runBlocking {
        val t = SimulatedElm327Transport(latencyMs = 0L..0L, stubbornFormatting = true)
        t.open()
        val s = Elm327Session(t)
        val info = Elm327Initializer(s).initialize(listOf("ATAT1", "AT@1"))
        assertEquals("ELM327 v2.1", info.version)
        assertTrue(info.isCan)

        val rpm = PidCatalog[0x0C]!!.decodeOrNull(ElmResponseParser.extractMode01(s.execute("010C", 1000).lines, 0x0C))
        assertNotNull(rpm)
        assertTrue(rpm in 600.0..7000.0)

        val dtc = s.execute("03", 1000)
        assertEquals(listOf("P0171", "P0420"), DtcDecoder.decode(ElmResponseParser.messages(dtc.lines, 0x03, info.isCan).list, info.isCan))

        assertFailsWith<ReadOnlyViolation> { s.execute("04", 1000) }
        t.close()
    }
}
