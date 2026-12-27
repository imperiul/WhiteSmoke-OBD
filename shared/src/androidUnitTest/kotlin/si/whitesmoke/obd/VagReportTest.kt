package si.whitesmoke.obd

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import si.whitesmoke.obd.obd.dtc.CodeStyle
import si.whitesmoke.obd.obd.dtc.DtcLibrary
import si.whitesmoke.obd.obd.dtc.DtcSeverity
import si.whitesmoke.obd.obd.dtc.DtcSource
import si.whitesmoke.obd.obd.modules.ModuleFamily
import si.whitesmoke.obd.obd.pid.PidCatalog
import si.whitesmoke.obd.obd.pid.PidKeys
import si.whitesmoke.obd.obd.raw.RawFamily
import si.whitesmoke.obd.obd.toyota.ToyotaHybridDecoder

/** Poročilo lastnika z VW 2016 dizel (27. 12. 2026): kode krmilnikov so bile razložene napačno, nekatere vrednosti niso bile meritve. */
class VagReportTest {
    private fun codes(style: CodeStyle, vararg raw: Int) =
        ToyotaHybridDecoder.udsCodes(intArrayOf(0x59, 2, 0xFF) + raw.flatMap { listOf(it shr 16, (it shr 8) and 0xFF, it and 0xFF, 0x09) }, style)!!

    @Test fun internalNumbersAreNotTurnedIntoStandardCodes() {
        assertEquals(listOf("VAG 8208", "VAG 8216", "VAG 8217", "VAG 8338"), codes(CodeStyle.VAG, 0x002010, 0x002018, 0x002019, 0x002092))
        assertEquals(listOf("VAG 25811", "VAG 27175"), codes(CodeStyle.VAG, 0x0064D3, 0x006A27))
        // javni izpisi VCDS: 19206 = P0401 v motorju, 198664 = C1034 29 v lučeh – standardno branje bi dalo izmišljeno kodo
        assertEquals(listOf("VAG 19206", "VAG 198664"), codes(CodeStyle.VAG, 19206, 198664))
        for (c in listOf("VAG 8208", "VAG 25811", "BMW 480A12")) {
            val i = DtcLibrary.explain(c, "Volkswagen", true)
            assertEquals(DtcSource.INTERNAL, i.source); assertEquals(DtcSeverity.MEDIUM, i.severity); assertNull(i.danger); assertNull(i.failure)
            assertTrue(i.title.en, i.title.en.contains(c.substringAfter(' ')) && !i.title.en.contains("amshaft"))
        }
    }

    /** Javni izpisi VCDS: številka in koda se pri B in U ujemata s standardnim zapisom. */
    @Test fun bodyAndNetworkCodesStayStandard() {
        assertEquals(listOf("B10AE-29", "B10AE-12", "U1111", "U1113", "U1011"), codes(CodeStyle.VAG, 9481769, 9481746, 13701376, 13701392, 13701504, 13701888, 13635840))
    }

    @Test fun valuesBelowCRangeAreInternal() {
        assertEquals(listOf("VAG 4194303", "C0000", "C10A0-11"), codes(CodeStyle.VAG, 0x3FFFFF, 0x400000, 0x50A011))
    }

    @Test fun otherMakesAreUnchangedAndBmwIsHex() {
        assertEquals(listOf("P0020-10", "C1214-62"), codes(CodeStyle.SAE, 0x002010, 0x521462))
        assertEquals(listOf("BMW 480A12", "BMW 002010"), codes(CodeStyle.BMW, 0x480A12, 0x002010))
        for (f in ModuleFamily.entries) assertEquals(when (f) { ModuleFamily.VAG -> CodeStyle.VAG; ModuleFamily.BMW -> CodeStyle.BMW; else -> CodeStyle.SAE }, CodeStyle.of(f))
    }

    @Test fun confirmedMeaningsOfTheReport() {
        fun t(c: String, make: String = "Volkswagen") = DtcLibrary.explain(c, make, true)
        assertTrue(t("P190E").title.en.contains("supply voltage")); assertEquals(DtcSource.MAKE, t("P190E").source)
        assertTrue(t("B10AE-29").title.en.contains("high pressure sensor")); assertEquals("signal invalid", t("B10AE-29").failure!!.en)
        assertTrue(t("U1111").title.en.contains("missing messages"))
        assertEquals(DtcSource.UNCONFIRMED, t("P177B", "Audi").source)
        // pomen skupine VW se ne sme pokazati pri drugi znamki
        assertFalse(t("P190E", "Toyota").title.en.contains("charge air"))
    }

    @Test fun noDataIsNotAMeasurement() {
        fun v(key: Int, vararg d: Int) = PidCatalog[key]!!.decodeOrNull(d)
        assertNull("NOx 65535 ppm", v(PidKeys.sub(0x83, 0), 0x01, 0xFF, 0xFF, 0, 0))
        assertTrue("tipalo se še segreva", PidCatalog[PidKeys.sub(0x83, 0)]!!.isWaiting(intArrayOf(0x01, 0xFF, 0xFF, 0, 0)))
        assertEquals(300.0, v(PidKeys.sub(0x83, 0), 0x01, 0x01, 0x2C, 0, 0)!!, 0.0)
        assertNull("razpon 0 = običajni", v(PidKeys.sub(0x4F, 1), 32, 0, 0, 0)); assertNull(v(PidKeys.sub(0x4F, 3), 32, 0, 0, 0))
    }

    /** 22F478 = 0F 06 …: prvi bajt pove, katera tipala obstajajo; »344,6 °C« je bil ta bajt. */
    @Test fun supportByteIsNotReadAsAValue() {
        for (f in RawFamily.entries) for (c in f.commands) if (c.cmd in setOf("22F478", "22F48B", "22F46B", "22F467", "22F469"))
            assertTrue("${f.name} ${c.cmd}", c.signals.all { it.bit >= 8 })
        assertTrue(RawFamily.VAG.commands.any { it.cmd == "22F40C" })
    }
}
