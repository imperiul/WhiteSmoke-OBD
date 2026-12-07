package si.whitesmoke.obd

import si.whitesmoke.obd.data.fromJson
import si.whitesmoke.obd.data.toJson
import si.whitesmoke.obd.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import si.whitesmoke.obd.data.FuelType
import si.whitesmoke.obd.data.VehicleSpec
import si.whitesmoke.obd.net.VehicleLookup

/** FS-VOZ-05: razčlenitev odgovorov NHTSA vPIC (izmišljeni odgovori, brez omrežja) in hramba podatkov vozila. */
class VehicleLookupTest {
    @Test fun parsesVinValues() {
        val json = """{"Count":1,"Results":[{"Make":"MERCEDES-BENZ","Model":"Demo","ModelYear":"2019",
            "FuelTypePrimary":"Diesel","FuelTypeSecondary":"","ElectrificationLevel":"","DisplacementL":"2.0",
            "EngineCylinders":"4","Turbo":"Yes","EngineHP":"","EngineKW":"110","OtherEngineInfo":""}]}"""
        val r = VehicleLookup.parseVinValues(json)!!
        assertEquals("Mercedes-Benz", r.make)
        assertEquals(2019, r.year)
        assertEquals("Demo", r.spec.model)
        assertEquals(FuelType.DIESEL, r.spec.fuel)
        assertEquals(true, r.spec.turbo)
        assertEquals(2.0, r.spec.displacementL!!, 0.0)
        assertEquals(110.0, r.spec.powerKw!!, 0.0)
    }

    @Test fun emptyAnswerAndModels() {
        assertNull(VehicleLookup.parseVinValues("""{"Count":1,"Results":[{"Make":"","Model":"","ModelYear":""}]}"""))
        val models = VehicleLookup.parseModels("""{"Count":2,"Results":[{"Model_Name":"Zeta"},{"Model_Name":"Alfa"},{"Model_Name":"Zeta"}]}""")
        assertEquals(listOf("Alfa", "Zeta"), models)
    }

    /** EPA: meni z enim vnosom (predmet) ali več (tabela) in podrobnosti motorja (izmišljeni podatki). */
    @Test fun parsesEpaMenusAndVehicle() {
        assertEquals(listOf("A, 4 cyl, 1.5 L, Turbo" to "101"),
            VehicleLookup.parseMenu("""{"menuItem":{"text":"A, 4 cyl, 1.5 L, Turbo","value":"101"}}"""))
        assertEquals(2, VehicleLookup.parseMenu("""{"menuItem":[{"text":"A","value":"1"},{"text":"B","value":"2"}]}""").size)
        assertEquals(0, VehicleLookup.parseMenu("""{}""").size)
        val r = VehicleLookup.parseEpaVehicle("""{"make":"Demo","baseModel":"Alfa","year":"2018","displ":"1.5",
            "cylinders":"4","fuelType1":"Regular Gasoline","atvType":"","tCharger":"T","sCharger":""}""")!!
        assertEquals(FuelType.PETROL, r.spec.fuel)
        assertEquals(true, r.spec.turbo)
        assertEquals(1.5, r.spec.displacementL!!, 0.0)
        assertEquals(4, r.spec.cylinders)
        val d = VehicleLookup.parseEpaVehicle("""{"displ":"2.0","cylinders":"4","fuelType1":"Diesel","atvType":"Diesel","tCharger":null}""")!!
        assertEquals(FuelType.DIESEL, d.spec.fuel)
        assertEquals(false, d.spec.turbo)
    }

    @Test fun specSurvivesStorage() {
        val s = VehicleSpec(model = "Demo", fuel = FuelType.HYBRID, turbo = false, displacementL = 1.8, cylinders = 4,
            powerKw = 90.0, idleRpm = 850.0, redlineRpm = 5500.0, maxBoostBar = null, source = "manual")
        assertEquals(s, VehicleSpec.fromJson(JSONObject(s.toJson().toString())))
    }
}
