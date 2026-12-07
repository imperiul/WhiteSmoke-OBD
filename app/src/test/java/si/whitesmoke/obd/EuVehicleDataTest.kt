package si.whitesmoke.obd

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import si.whitesmoke.obd.data.FuelType
import si.whitesmoke.obd.data.VehicleSpec
import si.whitesmoke.obd.net.EuVehicleData
import si.whitesmoke.obd.net.RdwVariant

/** FS-VOZ-06: evropski register RDW – zapis znamke, varni nizi in združevanje različic (izmišljeni podatki). */
class EuVehicleDataTest {
    @Test fun makeAndModelNames() {
        assertEquals("SKODA", EuVehicleData.makeName("Škoda"))
        assertEquals("CITROEN", EuVehicleData.makeName("citroën"))
        assertEquals("VOLKSWAGEN", EuVehicleData.makeName("VW"))
        assertEquals("MERCEDES-BENZ", EuVehicleData.makeName("Mercedes"))
        // narekovaji in posebni znaki ne pridejo v poizvedbo
        assertEquals("OCTAVIA OR 11", EuVehicleData.modelName("Octavia' OR '1'='1"))
    }

    @Test fun variantsFromRegister() {
        val variants = EuVehicleData.parseVariants("""[{"cilinderinhoud":"999","aantal_cilinders":"3","n":"300"},
            {"cilinderinhoud":"1598","aantal_cilinders":"4","n":"100"},{"cilinderinhoud":"1798","aantal_cilinders":"4","n":"50"},
            {"aantal_cilinders":"4","n":"1"}]""")
        assertEquals(listOf(RdwVariant(999, 3, 300), RdwVariant(1598, 4, 100), RdwVariant(1798, 4, 50)), variants)
        val samples = mapOf("AA01" to 999, "AA02" to 999, "BB01" to 1598, "CC01" to 1798)
        val fuel = """[{"kenteken":"AA01","brandstof_omschrijving":"Benzine","nettomaximumvermogen":"85.00"},
            {"kenteken":"AA02","brandstof_omschrijving":"Benzine","nettomaximumvermogen":"85.00"},
            {"kenteken":"BB01","brandstof_omschrijving":"Diesel","nettomaximumvermogen":"85.00"},
            {"kenteken":"CC01","brandstof_omschrijving":"Benzine","nettomaximumvermogen":"72.00","klasse_hybride_elektrisch_voertuig":"NOVC-HEV"},
            {"kenteken":"CC01","brandstof_omschrijving":"Elektriciteit","klasse_hybride_elektrisch_voertuig":"NOVC-HEV"}]"""
        val opts = EuVehicleData.buildOptions(variants, samples, fuel).map { it.spec!! }
        assertEquals(3, opts.size)
        val first = opts[0] // najpogostejša: 1,0 L bencin 85 kW → 85 kW/L → turbo (ocena)
        assertEquals(FuelType.PETROL, first.fuel)
        assertEquals(1.0, first.displacementL!!, 0.0)
        assertEquals(3, first.cylinders)
        assertEquals(true, first.turbo)
        assertEquals("rdw", first.source)
        assertEquals(FuelType.DIESEL, opts[1].fuel)
        assertEquals(true, opts[1].turbo)
        assertEquals(FuelType.HYBRID, opts[2].fuel)
        assertEquals(false, opts[2].turbo) // 72 kW / 1,8 L = 40 kW/L → brez turba
    }

    @Test fun engineDataDecidesEstimate() {
        assertFalse(VehicleSpec(fuel = FuelType.DIESEL).hasEngineData)
        assertTrue(VehicleSpec(displacementL = 1.6).hasEngineData)
    }
}
