package si.whitesmoke.obd

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import si.whitesmoke.obd.obd.elm.ElmResponseParser
import si.whitesmoke.obd.obd.elm.ElmStatus

/** FS-ELM-03: odporno razčlenjevanje odgovorov slabih klonov. */
class ElmResponseParserTest {
    private fun parse(cmd: String, raw: String) = ElmResponseParser.parse(cmd, raw, 50, 0, false)

    @Test fun cleanResponse() {
        val r = parse("010C", "410C1AF8\r\r>")
        assertEquals(ElmStatus.OK, r.status)
        assertArrayEquals(intArrayOf(0x1A, 0xF8), ElmResponseParser.extractMode01(r.lines, 0x0C))
    }

    @Test fun echoSpacesAndSearchingAreIgnored() {
        val r = parse("010C", "010C\rSEARCHING...\r41 0C 1A F8 \r\r>")
        assertEquals(ElmStatus.OK, r.status)
        assertArrayEquals(intArrayOf(0x1A, 0xF8), ElmResponseParser.extractMode01(r.lines, 0x0C))
    }

    @Test fun busInitLineIsIgnored() {
        val r = parse("010D", "BUS INIT: ...OK\r41 0D 32\r\r>")
        assertArrayEquals(intArrayOf(0x32), ElmResponseParser.extractMode01(r.lines, 0x0D))
    }

    @Test fun canHeadersWithAndWithoutSpaces() {
        assertArrayEquals(intArrayOf(0x1A, 0xF8), ElmResponseParser.extractMode01(listOf("7E8 04 41 0C 1A F8"), 0x0C))
        assertArrayEquals(intArrayOf(0x1A, 0xF8), ElmResponseParser.extractMode01(listOf("7E804410C1AF8"), 0x0C))
        assertArrayEquals(intArrayOf(0x55), ElmResponseParser.extractMode01(listOf("18DAF11003410D55"), 0x0D))
    }

    @Test fun multipleEcusReturnAllMasks() {
        val all = ElmResponseParser.extractAll(listOf("41 00 BE 3F A8 13", "41 00 98 18 80 11"), 0x41, 0x00)
        assertEquals(2, all.size)
    }

    @Test fun statusLines() {
        assertEquals(ElmStatus.NO_DATA, parse("0150", "NO DATA\r\r>").status)
        assertEquals(ElmStatus.UNABLE_TO_CONNECT, parse("0100", "SEARCHING...\rUNABLE TO CONNECT\r\r>").status)
        assertEquals(ElmStatus.UNKNOWN_COMMAND, parse("AT@1", "?\r\r>").status)
        assertEquals(ElmStatus.STOPPED, parse("010C", "STOPPED\r\r>").status)
        assertEquals(ElmStatus.BUS_ERROR, parse("010C", "CAN ERROR\r\r>").status)
        assertEquals(ElmStatus.TIMEOUT, ElmResponseParser.parse("010C", "", 1000, 0, true).status)
        assertNull(ElmResponseParser.extractMode01(parse("010C", "NO DATA\r>").lines, 0x0C))
    }

    @Test fun okIsKeptForAtCommands() {
        val r = parse("ATE0", "ATE0\rOK\r\r>")
        assertEquals(ElmStatus.OK, r.status)
        assertEquals(listOf("OK"), r.lines)
    }

    @Test fun multiFrameDtc() {
        val bytes = ElmResponseParser.allBytes(listOf("43 02 01 71 04 20"))
        assertArrayEquals(intArrayOf(0x43, 0x02, 0x01, 0x71, 0x04, 0x20), bytes)
    }
}
