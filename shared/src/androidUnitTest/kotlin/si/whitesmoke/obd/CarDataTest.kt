package si.whitesmoke.obd

import kotlin.math.abs
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import si.whitesmoke.obd.i18n.L
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.obd.ObdManager
import si.whitesmoke.obd.obd.car.CarCatalog
import si.whitesmoke.obd.obd.car.CarChecks
import si.whitesmoke.obd.obd.car.CarData
import si.whitesmoke.obd.obd.car.CarFamily
import si.whitesmoke.obd.obd.car.CarItem
import si.whitesmoke.obd.obd.car.CarSection
import si.whitesmoke.obd.obd.car.Odometer
import si.whitesmoke.obd.obd.elm.CommandPolicy
import si.whitesmoke.obd.sim.DemoCar
import si.whitesmoke.obd.sim.SimCar
import si.whitesmoke.obd.sim.SimulatedElm327Transport

/** Podatki več krmilnikov (FS-KRM): zaprt seznam, zapis vseh znamk, primerjava števcev, celotna pot. */
class CarDataTest {
    @Test fun catalogIsReadOnlyAndBoundToItsHeader() {
        var n = 0
        for (f in CarFamily.entries) {
            assertTrue(f.name, f.commands.isNotEmpty())
            assertEquals(f.name, f.commands.size, f.commands.map { listOf(it.ecu.header, it.ecu.rx, it.ecu.ext, it.cmd) }.distinct().size)
            for (c in f.commands) {
                n++
                val id = "${f.name} ${c.ecu.header} ${c.cmd}"
                assertTrue(id, Regex("21[0-9A-F]{2}|22[0-9A-F]{4}").matches(c.cmd))
                assertTrue(id, Regex("[0-9A-F]{3}|[0-9A-F]{6}").matches(c.ecu.header) && Regex("[0-9A-F]{3}|[0-9A-F]{8}").matches(c.ecu.rx))
                assertTrue(id, CommandPolicy.isAllowed(c.cmd, null, c.ecu.header))
                assertFalse("$id brez naslova", CommandPolicy.isAllowed(c.cmd))
                assertTrue(id, CommandPolicy.isAllowed("ATSH" + c.ecu.header) && CommandPolicy.isAllowed("ATCRA" + c.ecu.rx))
                for (x in c.fields) assertTrue("$id ${x.item}", x.len in 1..32 && x.mul != 0.0 && (!x.little || (x.bit % 8 == 0 && x.len % 8 == 0)))
                for (bad in listOf("2E", "2F", "31", "27", "10", "14", "11", "3B", "30")) assertFalse(CommandPolicy.isAllowed(bad + c.cmd.drop(2), null, c.ecu.header))
            }
        }
        assertTrue("$n", n > 850)
    }

    @Test fun extendedAddressesOnlyFromCatalog() {
        for (c in listOf("ATCEA", "ATCEA2A", "ATCEA29", "ATTA2A", "ATTAF1", "ATFCSD29300000", "ATFCSD300000")) assertTrue(c, CommandPolicy.isAllowed(c))
        for (c in listOf("ATCEAFF", "ATCEA2", "ATTA00", "ATTA", "ATFCSD29310000", "ATFCSDFF300000", "ATFCSD2E1234")) assertFalse(c, CommandPolicy.isAllowed(c))
    }

    /** Vsak zapis vsake znamke: vrednost, zapisana v odgovor, se prebere nazaj v mejah ločljivosti. */
    @Test fun everyFormatRoundTrips() {
        for (f in CarFamily.entries) for (electric in listOf(false, true)) {
            val sim = SimCar(f, electric)
            for (c in f.commands) {
                val b = sim.answer(c.ecu.header, c.ecu.ext, c.cmd) ?.takeIf { it[0] != 0x7F } ?: continue
                val got = c.values(b.drop(c.cmd.length / 2).toIntArray())
                for ((item, v) in got) {
                    if (!sim.has(item)) continue // podatka, ki ga to vozilo nima, simulator pusti na 0
                    val want = sim.values.getValue(item)
                    val x = c.fields.first { it.item == item }
                    val top = ((1L shl (if (x.signed) x.len - 1 else x.len)) - 2) * abs(x.mul)
                    if (abs(want) + abs(x.add) < top * 0.95 && (x.signed || want >= x.add)) assertEquals("${f.name} ${c.ecu.header} ${c.cmd} $item", want, v, abs(x.mul) * 1.01 + 0.02)
                }
            }
        }
    }

    @Test fun implausibleAndEmptyValuesAreHidden() {
        val odo = CarFamily.FORD.commands.first { it.fields.any { f -> f.item == CarItem.ODO && f.len == 24 } }
        assertTrue(odo.values(intArrayOf(0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF)).isEmpty())
        assertTrue(odo.values(intArrayOf(0, 0, 0, 0, 0, 0)).isEmpty())
        val toyota = CarFamily.TOYOTA.commands.first { it.fields.any { f -> f.item == CarItem.ODO_U } }
        assertEquals(100_000.0, toyota.values(intArrayOf(1, 0x01, 0x86, 0xA0))[CarItem.ODO_U]!!, 0.5)
        assertEquals(160_934.4, toyota.values(intArrayOf(2, 0x01, 0x86, 0xA0))[CarItem.ODO_U]!!, 0.5)
        assertNull(toyota.values(intArrayOf(0, 0x01, 0x86, 0xA0))[CarItem.ODO_U])
    }

    private fun o(vararg km: Double) = km.map { Odometer(L("K", "K"), it, 1.0) }

    @Test fun mileageComparison() {
        fun st(vararg km: Double) = CarChecks.mileage(o(*km)).state
        assertEquals(CarChecks.Mileage.NONE, st())
        assertEquals(CarChecks.Mileage.ONE, st(90_000.0))
        assertEquals(CarChecks.Mileage.MATCH, st(90_000.0, 90_040.0, 89_990.0))
        assertEquals(CarChecks.Mileage.MATCH, st(300_000.0, 301_000.0))
        assertEquals(CarChecks.Mileage.DIFFERENT, st(90_000.0, 210_000.0))
        assertEquals(CarChecks.Mileage.UNITS, st(100_000.0, 62_137.0))
        val m = CarChecks.mileage(o(90_000.0, 90_010.0, 210_000.0))
        assertEquals(90_010.0, m.referenceKm!!, 11.0); assertEquals(120_000.0, m.differenceKm, 20.0)
        assertEquals(45.0, CarChecks.averageSpeed(90_000.0, 2_000.0)!!, 0.01); assertNull(CarChecks.averageSpeed(90_000.0, 3.0))
    }

    @Test fun tyreAndMileageWarnings() {
        val p = mapOf(CarItem.TP_FL to 2.4, CarItem.TP_FR to 1.9, CarItem.TP_RL to 2.3, CarItem.TP_RR to 2.3)
        assertEquals(listOf(CarItem.TP_FR), CarChecks.lowTyres(p))
        assertTrue(CarChecks.lowTyres(p + (CarItem.TP_FR to 2.3)).isEmpty())
        val d = CarData(CarFamily.FORD, p, o(90_000.0, 210_000.0))
        assertEquals(listOf("car-mileage", "car-tyres"), CarChecks.insights(d).map { it.id })
        assertTrue(CarChecks.insights(CarData(CarFamily.FORD, mapOf(CarItem.TP_FL to 2.4), o(90_000.0))).isEmpty())
        assertEquals(1, CarChecks.insights(CarData(CarFamily.FORD, odometers = o(90_000.0)), 150_000.0).size)
    }

    @Test fun sectionsPutTheProblemFirst() {
        val ok = mapOf(CarItem.TP_FL to 2.4, CarItem.TP_FR to 2.4, CarItem.TP_RL to 2.3, CarItem.TP_RR to 2.3, CarItem.AUX_SOC to 80.0, CarItem.GEAR_T to 70.0)
        val d = CarData(CarFamily.FORD, ok, o(90_000.0, 90_010.0))
        assertEquals(listOf(CarSection.WHEELS, CarSection.SERVICE, CarSection.GEARBOX, CarSection.AUX), CarSection.ordered(d, d.odometers))
        assertEquals(CarSection.Verdict.OK, CarSection.WHEELS.verdict(d, d.odometers))
        assertEquals(CarSection.Verdict.MATCH, CarSection.SERVICE.verdict(d, d.odometers))
        assertNull("brez meje ni sodbe", CarSection.GEARBOX.verdict(d, d.odometers))
        val bad = d.copy(values = ok + (CarItem.AUX_SOC to 30.0))
        assertEquals(CarSection.AUX, CarSection.ordered(bad, d.odometers).first())
        // vsaka vrsta podatka je v natanko enem sklopu
        for (i in CarItem.entries) assertEquals(i.name, 1, CarSection.entries.count { i.group in it.groups })
    }

    // -------------------------------------------------------------------------------------------- celotna pot
    private suspend fun connected(t: SimulatedElm327Transport, f: CarFamily): ObdManager {
        val obd = ObdManager()
        obd.connect(t, demo = true)
        withTimeout(20_000) { while (obd.state.value !is ConnectionState.Connected) delay(20) }
        obd.setCarFamily(f)
        return obd
    }

    private fun run(car: DemoCar, f: CarFamily, setup: (SimulatedElm327Transport) -> Unit = {}, block: suspend (ObdManager, SimulatedElm327Transport) -> Unit) = runBlocking {
        val t = SimulatedElm327Transport(latencyMs = 0L..0L, car = car)
        setup(t)
        val obd = connected(t, f)
        try { block(obd, t) } finally { obd.disconnect() }
    }

    @Test fun fordEndToEnd() = run(DemoCar.FORD_DIESEL, CarFamily.FORD, { it.carData.odometers["7E0"] = 190_000.0 }) { obd, _ ->
        withTimeout(30_000) { while (obd.car.value == null) delay(20) }
        val light = obd.car.value!!
        assertTrue(light.odometers.size >= 2)
        assertNull("brez zaslona se bere le najnujnejše", light.values[CarItem.GEAR_T])
        obd.setCarDemand(true)
        withTimeout(60_000) { while (obd.car.value!!.searching || obd.car.value!!.values.size <= light.values.size) delay(20) }
        val d = obd.car.value!!
        assertTrue("${d.values.size}", d.values.size > 20)
        assertEquals(CarChecks.Mileage.DIFFERENT, CarChecks.mileage(d.odometers).state)
        assertTrue(obd.readCodes() is si.whitesmoke.obd.obd.DtcResult.Codes)
        assertTrue("ODO" !in obd.captureCar().lines().first())
    }

    /** Prva stran: izve, kaj avto ima, bere pa le prikazano; zastarele vrednosti izginejo iz [CarData.values], ne iz [CarData.seen]. */
    @Test fun homeReadsOnlyWhatIsShown() = run(DemoCar.FORD_DIESEL, CarFamily.FORD) { obd, _ ->
        obd.setCarFocus("picture", setOf(CarItem.WS_FL))
        withTimeout(60_000) { while (obd.car.value?.values?.containsKey(CarItem.WS_FL) != true) delay(20) }
        withTimeout(60_000) { while (CarItem.GEAR_T !in obd.car.value!!.seen && CarItem.OIL_T !in obd.car.value!!.seen) delay(20) }
        assertTrue(CarSection.WHEELS.present(obd.car.value!!, emptyList()))
        assertTrue(obd.readCodes() is si.whitesmoke.obd.obd.DtcResult.Codes)
    }

    /** Vsaka znamka: zaslon se napolni, standardno branje po tem še deluje (naslov in razširjeni naslov sta izklopljena). */
    @Test fun everyFamilyReadsEndToEnd() {
        for (f in CarFamily.entries) runBlocking {
            val t = SimulatedElm327Transport(latencyMs = 0L..0L, car = DemoCar.PETROL, carFamily = f)
            val obd = connected(t, f)
            try {
                obd.setCarDemand(true)
                withTimeout(60_000) { while (obd.car.value.let { it == null || it.searching }) delay(20) }
                val d = obd.car.value!!
                assertTrue(f.name, d.silent == false && (d.values.isNotEmpty() || d.odometers.isNotEmpty()))
                if (f.commands.any { c -> c.fields.any { it.item == CarItem.TP_FL } && c.ecu.ext != null }) assertNotNull("${f.name} razširjeni naslov", d.values[CarItem.TP_FL])
                assertTrue(f.name, obd.readCodes() is si.whitesmoke.obd.obd.DtcResult.Codes)
            } finally { obd.disconnect() }
        }
    }

    /** Poceni klon, ki ATCEA ne pozna: krmilnikom z razširjenim naslovom se ne pošlje nič, ostalo dela. */
    @Test fun cloneWithoutExtendedAddressing() = runBlocking {
        val t = SimulatedElm327Transport(latencyMs = 0L..0L, car = DemoCar.HYBRID, carFamily = CarFamily.TOYOTA)
        t.extendedSupported = false
        val obd = connected(t, CarFamily.TOYOTA)
        try {
            obd.setCarDemand(true)
            withTimeout(60_000) { while (obd.car.value.let { it == null || it.searching }) delay(20) }
            assertTrue(obd.car.value!!.odometers.isNotEmpty())
            assertTrue("750 brez ATCEA", t.sentTo.none { it.startsWith("750") })
            assertTrue(obd.readCodes() is si.whitesmoke.obd.obd.DtcResult.Codes)
        } finally { obd.disconnect() }
    }

    @Test fun carWithoutThisDataStaysSilentWithoutScreen() = runBlocking {
        val t = SimulatedElm327Transport(latencyMs = 0L..0L, car = DemoCar.PETROL, carFamily = CarFamily.SUZUKI)
        val obd = connected(t, CarFamily.VOLVO)
        try {
            withTimeout(60_000) { while (obd.car.value == null) delay(20) }
            assertTrue(obd.car.value!!.values.isEmpty() && obd.car.value!!.odometers.isEmpty())
            obd.setCarDemand(true)
            withTimeout(120_000) { while (obd.car.value?.silent != true) delay(20) }
        } finally { obd.disconnect() }
    }

    @Test fun makesAreRecognised() {
        for ((m, f) in listOf("Škoda" to CarFamily.VAG, "Citroën" to CarFamily.PSA, "Opel" to CarFamily.PSA, "Lexus" to CarFamily.TOYOTA, "Dacia" to CarFamily.RENAULT, "MINI" to CarFamily.BMW, "Land Rover" to CarFamily.JLR, "Mercedes-Benz" to CarFamily.MERCEDES))
            assertEquals(m, f, CarFamily.of(m))
        assertNull(CarFamily.of("Tesla")); assertNull(CarFamily.of(null))
        assertEquals("High-voltage battery", CarCatalog.name(CarFamily.TOYOTA, CarFamily.TOYOTA.commands.first { it.ecu.header == "747" }.ecu).en)
    }
}
