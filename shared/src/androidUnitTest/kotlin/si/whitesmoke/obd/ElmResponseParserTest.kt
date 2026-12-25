package si.whitesmoke.obd

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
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

    @Test fun longAnswersAndLookalikeBytes() {
        // PID 70 (polnilni tlak) v dveh okvirih: dejanski tlak sega čez mejo okvirov
        val boost = listOf("00C", "0:417003139A15", "1:C0000000000000")
        assertArrayEquals(intArrayOf(0x03, 0x13, 0x9A, 0x15, 0xC0, 0, 0, 0, 0, 0), ElmResponseParser.extractMode01(boost, 0x70))
        // podatka 14 11 00 z zamikom izgledata kot nov odgovor 41 10
        assertArrayEquals(intArrayOf(0x14, 0x11, 0, 0, 0), ElmResponseParser.extractMode01(listOf("7E8 04 41 10 14 11 00 00 00"), 0x10))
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
        fun codes(vararg l: String) = ElmResponseParser.messages(l.toList(), 0x03, isCan = true).let { si.whitesmoke.obd.obd.pid.DtcDecoder.decode(it.list, true) to it.complete }
        assertEquals(listOf("P0171", "P0420") to true, codes("43 02 01 71 04 20"))
        // tri kode: vrstica z dolžino, dva okvira in polnilni bajti
        assertEquals(listOf("P0171", "P0420", "P0301") to true, codes("008", "0:430301710420", "1:0301AAAAAAAAAA"))
        // drugi okvir se je izgubil
        assertEquals(listOf("P0171", "P0420") to false, codes("008", "0:430301710420"))
        // prepletena krmilnika: zanesljivi so le prvi okviri
        assertEquals(listOf("P0171", "P0420", "P0700", "P0730") to false, codes("008", "008", "0:430301710420", "0:430307000730", "1:07400000000000", "1:03010000000000"))
        // stari protokol z glavo in vsoto
        val old = ElmResponseParser.messages(listOf("48 6B 10 43 01 71 04 20 00 00 43"), 0x03, isCan = false)
        assertEquals(listOf("P0171", "P0420"), si.whitesmoke.obd.obd.pid.DtcDecoder.decode(old.list, false))
    }

    @Test fun answersOfSeveralUnitsAndOddHeaders() {
        fun split(mode: Int, vararg l: String) = ElmResponseParser.messages(l.toList(), mode, isCan = true)
        // krmilnik prosi za čas, nato se del odgovora izgubi: to mora biti vidno
        assertTrue(ElmResponseParser.isCutShort(listOf("7F1978", "00F", "0:5902FF030409", "1:09042000090301")))
        // glave VW (17FE…) niso podatki
        assertArrayEquals(intArrayOf(0x59, 0x02, 0xFF), split(0x19, "17FE0076035902FF00000000").list.single())
        // isti VIN od dveh krmilnikov hkrati
        val vin = split(0x09, "014", "014", "0:49020157564E", "0:49020157564E", "1:5A5A5A314B5A38", "1:5A5A5A314B5A38", "2:57303030303031", "2:57303030303031")
        assertTrue(vin.complete)
        assertEquals("WVNZZZ1KZ8W000001", si.whitesmoke.obd.obd.vin.VinDecoder.parse(vin.list.single()))
        // PID 01: menjalnik brez napak odgovori prvi, motor ima dve in prižgano lučko
        val r = si.whitesmoke.obd.obd.monitor.Readiness
        assertArrayEquals(intArrayOf(0x82, 0x07, 0x65, 0x00), r.merge(listOf(intArrayOf(0, 0, 0, 0), intArrayOf(0x82, 0x07, 0x65, 0x00))))
    }
}
