package si.whitesmoke.obd

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import si.whitesmoke.obd.data.AiSpecParser
import si.whitesmoke.obd.data.FuelType

/** FS-VOZ-09: branje prilepljenega odgovora AI (izmišljeni odgovori). */
class AiSpecParserTest {

    @Test fun strictSlovenianFormat() {
        val p = AiSpecParser.parse("""
            Znamka: Volkswagen
            Model: Golf
            Letnik: 2015
            Gorivo: dizel
            Prostornina (cm3): 1968
            Valji: 4
            Moč (kW): 110
            Turbo: da
            Prosti tek (vrt/min): 800–850
            Rdeče polje (vrt/min): 5000
            Največji nadtlak polnjenja (bar): 1,3
        """.trimIndent())
        assertEquals("Volkswagen", p.make); assertEquals("Golf", p.model); assertEquals(2015, p.year)
        assertEquals(FuelType.DIESEL, p.fuel); assertEquals(2.0, p.displacementL!!, 0.01); assertEquals(4, p.cylinders)
        assertEquals(110.0, p.powerKw!!, 0.1); assertEquals(true, p.turbo); assertEquals(825.0, p.idleRpm!!, 0.1)
        assertEquals(5000.0, p.redlineRpm!!, 0.1); assertEquals(1.3, p.maxBoostBar!!, 0.001)
    }

    @Test fun markdownEnglishWithUnits() {
        val p = AiSpecParser.parse("""
            **Make:** Ford
            **Power:** 184 hp
            **Displacement (cc):** 1.596 cc
            **Max boost pressure (bar):** 20 psi
            **Turbo:** no
        """.trimIndent())
        assertEquals("Ford", p.make)
        assertEquals(137.0, p.powerKw!!, 1.0)
        assertEquals(1.6, p.displacementL!!, 0.01)
        assertEquals(1.38, p.maxBoostBar!!, 0.01)
        assertEquals(false, p.turbo)
    }

    @Test fun freeText() {
        val p = AiSpecParser.parse("Najpogostejša različica je 2.0 TDI s 110 kW (150 KM), 1968 cm3, turbodizel.")
        assertEquals(FuelType.DIESEL, p.fuel); assertEquals(110.0, p.powerKw!!, 0.1)
        assertEquals(2.0, p.displacementL!!, 0.01); assertEquals(true, p.turbo)
    }

    @Test fun oneLineAnswer() {
        val p = AiSpecParser.parse("Znamka: Škoda Model: Octavia Moč (kW): 110 Valji: 4")
        assertEquals("Škoda", p.make); assertEquals("Octavia", p.model); assertEquals(110.0, p.powerKw!!, 0.1); assertEquals(4, p.cylinders)
    }

    @Test fun nonsenseGivesNothing() {
        assertTrue(AiSpecParser.parse("Žal ne vem.").isEmpty)
        // nesmiselne vrednosti se zavržejo
        assertEquals(null, AiSpecParser.parse("Moč (kW): 5000").powerKw)
    }

    @Test fun promptHasNoVinAndAllKeys() {
        val q = AiSpecParser.prompt("Škoda", "Octavia", "2018", FuelType.PETROL, sl = true)
        assertTrue(q.contains("Škoda Octavia 2018")); assertTrue(q.contains("Moč (kW):")); assertTrue(!q.contains("VIN"))
    }
}
