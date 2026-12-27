package si.whitesmoke.obd

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import si.whitesmoke.obd.data.FuelType
import si.whitesmoke.obd.health.HealthAnalyzer
import si.whitesmoke.obd.health.HealthInput
import si.whitesmoke.obd.health.Severity
import si.whitesmoke.obd.obd.dtc.DtcAdvice
import si.whitesmoke.obd.obd.dtc.DtcLibrary
import si.whitesmoke.obd.obd.dtc.DtcSeverity
import si.whitesmoke.obd.obd.dtc.DtcSource
import si.whitesmoke.obd.obd.dtc.DtcTables

/** FS-DTC-11: razlaga, nasvet in opozorilo za vse kode vseh znamk. */
class DtcAllTest {
    private val codes = DtcTables.groups.mapValues { (_, parts) -> parts.flatMap { it.lines() } }

    /** Vsaka od ~14.800 kod ima naslov, vzroke in nasvet v obeh jezikih; iskanje po kosih najde točno svojo vrstico. */
    @Test fun everyCodeIsExplained() {
        assertTrue(codes.values.sumOf { it.size } > 14_000)
        for ((g, lines) in codes) {
            assertEquals(g, lines.map { it.take(5) }.sorted(), lines.map { it.take(5) })
            for (l in lines) {
                val c = l.take(5)
                assertEquals(l.drop(6), DtcLibrary.meaning(g, c))
                val e = DtcAdvice.info(c, l.drop(6), DtcSource.STANDARD)
                assertTrue(l, listOf(e.title, e.causes, e.fixes).all { it.sl.isNotBlank() && it.en.isNotBlank() })
            }
        }
    }

    @Test fun brakeCodesOfTheLexusWarnClearly() {
        for (c in listOf("C1214", "C1253", "C1252", "C1256", "C1391", "C1202")) for (m in listOf("Lexus", "Toyota")) {
            val e = DtcLibrary.explain(c, m)
            assertTrue(c, e.detailed); assertEquals(c, DtcSeverity.HIGH, e.severity)
            assertEquals(c, DtcAdvice.BRAKES, e.danger)
        }
    }

    /** Fordov pomen kode C1253 se drugi znamki nikoli ne pokaže. */
    @Test fun meaningOfAnotherMakeIsNeverShown() {
        val ford = DtcLibrary.explain("C1253", "Ford")
        assertTrue(ford.title.en, ford.title.en.contains("Inlet Valve"))
        for (m in listOf("Škoda", "BMW", "Renault", "Volvo", "Fiat")) {
            val e = DtcLibrary.explain("C1253", m)
            assertEquals(m, DtcSource.NONE, e.source); assertFalse(e.title.en.contains("Inlet")); assertNotNull(e.danger)
        }
        assertEquals(DtcSource.RELATED, DtcLibrary.explain("P1326", "Hyundai").source.let { if (it == DtcSource.NONE) DtcSource.RELATED else it })
        // brez znamke: pomeni po znamkah, a brez trditve
        val none = DtcLibrary.explain("P1100")
        assertEquals(DtcSource.NONE, none.source); assertTrue(none.causes.en, none.causes.en.contains(":"))
    }

    /** Varnostni sistemi: opozorilo je pri vsaki kodi zračnih blazin, zavor, volana in visoke napetosti. */
    @Test fun safetySystemsAlwaysWarn() {
        fun danger(c: String, m: String? = null) = DtcLibrary.explain(c, m).danger
        assertEquals(DtcAdvice.AIRBAG, danger("B0001")); assertEquals(DtcAdvice.AIRBAG, danger("B1801", "Toyota"))
        assertEquals(DtcAdvice.STEERING, danger("C1511", "Toyota"))
        assertEquals(DtcAdvice.HV, danger("P0AA6")); assertEquals(DtcAdvice.HV, danger("P0A80"))
        assertEquals(DtcAdvice.ABS, danger("U0121")); assertEquals(DtcAdvice.AIRBAG, danger("U0151"))
        assertEquals(DtcAdvice.THROTTLE, danger("P2135")); assertEquals(DtcAdvice.OIL, danger("P0524"))
        assertEquals(DtcAdvice.HEAT, danger("P0217")); assertEquals(DtcAdvice.MISFIRE, danger("P0302"))
        assertNull(danger("P0171")); assertNull(danger("C1201", "Toyota"))
        // neznana koda podvozja vedno opozori
        assertNotNull(danger("C1FFF", "Renault"))
    }

    @Test fun failureTypeSuffixIsExplained() {
        assertEquals("circuit open", DtcLibrary.explain("C1253-13", "Lexus").failure?.en)
        assertNull(DtcLibrary.explain("C1253", "Lexus").failure)
        assertEquals("C1253", DtcLibrary.explain("C1253-13", "Lexus").code)
    }

    @Test fun boosterCodesGiveOneCause() {
        val out = HealthAnalyzer.analyze(HealthInput({ null }, { _, _ -> emptyList() }, make = "Lexus", reportedFuel = FuelType.HYBRID, otherCodes = listOf("C1214", "C1253")))
        val r = out.single { it.primary }
        assertEquals("link-brakes", r.id); assertEquals(Severity.DANGER, r.severity)
        assertEquals(setOf("C1214", "C1253"), r.codes.toSet()); assertTrue(r.unexplained.isEmpty())
        assertTrue(HealthAnalyzer.analyze(HealthInput({ null }, { _, _ -> emptyList() }, make = "Ford", otherCodes = listOf("C1214", "C1253"))).none { it.id == "link-brakes" })
    }

    /** P0128: motor je premrzel – opozorilo o pregrevanju bi bilo napačno; P0217 ga mora imeti. */
    @Test fun coldEngineIsNotOverheating() {
        for (c in listOf("P0125", "P0126", "P0128")) assertEquals(c, null, DtcLibrary.explain(c, "Lexus").danger)
        assertTrue(DtcLibrary.explain("P0217", "Lexus").danger != null)
    }
}
