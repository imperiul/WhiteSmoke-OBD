package si.whitesmoke.obd

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import si.whitesmoke.obd.data.FuelType
import si.whitesmoke.obd.data.SpecFromCar
import si.whitesmoke.obd.data.VehicleSpec
import si.whitesmoke.obd.health.HealthAnalyzer
import si.whitesmoke.obd.health.HealthInput
import si.whitesmoke.obd.obd.monitor.MonitorTest
import si.whitesmoke.obd.sim.DemoCar
import si.whitesmoke.obd.sim.Fault
import kotlin.random.Random

/**
 * FS-HLT-08: 1.000 naključnih, a ponovljivih scenarijev (stalno seme). Vsak izbere vozilo, okvaro, trenutek
 * vožnje, kode drugih krmilnikov, dodatne izmišljene kode in podatke, ki jih je vpisal uporabnik – tudi napačne
 * (npr. bencin pri dizlu), saj se to v resnici dogaja.
 */
class RandomScenariosTest {

    private val otherPool = listOf("C1201", "C1203", "C1241", "B1421", "U0121", "U0100", "B1650", "C0035")
    private val extraPool = listOf("P0128", "P0420", "P0171", "P0300", "P0302", "P0562", "P2002", "P0299", "P0101", "P0401", "P0700", "P0A80")

    @Test fun thousandRandomScenarios() {
        val rnd = Random(20261220)
        val benches = mutableMapOf<Pair<DemoCar, Fault>, Bench>()
        val combos = DemoCar.entries.flatMap { c -> Fault.entries.filter { ScenarioChecks.applicable(c, it) }.map { c to it } }
        val problems = mutableListOf<String>()
        var detected = 0
        var expectedTotal = 0
        repeat(1000) { n ->
            val (car, f) = combos[rnd.nextInt(combos.size)]
            val b = benches.getOrPut(car to f) { Bench(car, f).also { it.drive(10.0) } }
            val at = 30_000.0 + rnd.nextDouble() * (b.drivenMs - 30_000.0)
            val other = otherPool.shuffled(rnd).take(rnd.nextInt(3))
            val extra = if (rnd.nextInt(4) == 0) extraPool.shuffled(rnd).take(1 + rnd.nextInt(2)) else emptyList()
            val pending = if (rnd.nextInt(5) == 0) extraPool.shuffled(rnd).take(1) else emptyList()
            val actual = FuelType.ofPid51(car.fuelCode).takeIf { it != FuelType.UNKNOWN } ?: if (car.diesel) FuelType.DIESEL else FuelType.PETROL
            val spec = when (rnd.nextInt(6)) {
                0 -> null
                1 -> VehicleSpec(fuel = actual)
                2 -> VehicleSpec(fuel = actual, turbo = 0x70 in car.pids || car.diesel, displacementL = 1.2 + rnd.nextInt(18) / 10.0, redlineRpm = if (car.diesel) 4_500.0 else 6_500.0)
                3 -> VehicleSpec(fuel = if (car.diesel) FuelType.PETROL else FuelType.DIESEL) // napačen vpis
                4 -> VehicleSpec(fuel = FuelType.HYBRID) // nenatančen vpis
                else -> VehicleSpec(idleRpm = 700.0 + rnd.nextInt(300), source = "manual")
            }
            val tag = "#$n $car/$f t=${(at / 60_000 * 10).toInt() / 10.0}min other=$other extra=$extra pending=$pending spec=${spec?.fuel}"
            val out = try {
                b.analyze(other, at = at, spec = spec, extraStored = extra, pending = pending)
            } catch (e: Throwable) { problems += "$tag: izjema $e"; return@repeat }
            ScenarioChecks.check(tag, car, f, out, problems, extraCodes = extra.isNotEmpty() || pending.isNotEmpty())
            // po 7 minutah mora biti okvara najdena, ne glede na vpis uporabnika
            if (at >= 7 * 60_000 && extra.isEmpty()) {
                val exp = ScenarioChecks.expected(car, f, other).filter { it != "link-old-voltage" || "C1241" in other }
                expectedTotal += exp.size
                val missing = exp - out.map { it.id }.toSet()
                detected += exp.size - missing.size
                if (missing.isNotEmpty()) problems += "$tag: manjka $missing (ima ${out.map { it.id }})"
            }
        }
        val report = "naključnih scenarijev: 1000, pričakovanih ugotovitev: $expectedTotal, najdenih: $detected, težav: ${problems.size}\n" + problems.distinct().joinToString("\n")
        java.io.File("build/random-report.txt").writeText(report)
        assertTrue(report.take(6_000), problems.isEmpty())
    }

    @Test fun wrongFuelEntryDoesNotFoolTheDiagnosis() {
        val b = Bench(DemoCar.FORD_DIESEL, Fault.INJECTOR).also { it.drive(4.0) }
        val ids = b.analyze(spec = VehicleSpec(fuel = FuelType.PETROL)).map { it.id }
        assertTrue("vozilo sporoča dizel – vpis bencina ne sme prevladati: $ids", "link-injector" in ids)
        assertEquals(FuelType.HYBRID, FuelType.resolve(FuelType.HYBRID, FuelType.PETROL))
        assertEquals(FuelType.DIESEL, FuelType.resolve(FuelType.PETROL, FuelType.DIESEL))
        assertEquals(FuelType.ELECTRIC, FuelType.resolve(FuelType.PETROL, FuelType.ELECTRIC))
        assertEquals(FuelType.GAS, FuelType.resolve(FuelType.GAS, FuelType.PETROL))
    }

    @Test fun vehicleDataIsFilledFromTheCar() {
        // dizel brez PID 51: gorivo iz PID 01, turbo iz senzorjev, valji iz samopreverjanj
        val mon = (1..4).map { MonitorTest(0xA1 + it, 0x0B, 0x24, 0.0, 0.0, 65535.0, "") }
        val f = SpecFromCar.Facts(fuelCode = null, diesel = true, supported = DemoCar.FORD_DIESEL.pids, monitor = mon)
        val s = SpecFromCar.merge(null, f)!!
        assertEquals(FuelType.DIESEL, s.fuel); assertEquals(true, s.turbo); assertEquals(4, s.cylinders); assertEquals("car", s.source)
        // bencinar brez senzorjev turba: turbo ostane neznan (ne »brez turba«), dokler ni izmerjen nadtlak
        val na = SpecFromCar.Facts(fuelCode = 1, supported = DemoCar.MILD_HYBRID.pids)
        assertNull(SpecFromCar.merge(null, na)!!.turbo)
        assertEquals(true, SpecFromCar.merge(null, na.copy(maxBoostKpa = 45.0))!!.turbo)
        // vpis uporabnika se nikoli ne prepiše
        val mine = VehicleSpec(fuel = FuelType.GAS, turbo = false, cylinders = 3, source = "manual")
        assertNull(SpecFromCar.merge(mine, f.copy(fuelCode = 1)))
        // EV: brez turba, gorivo električno
        val ev = SpecFromCar.merge(null, SpecFromCar.Facts(fuelCode = 8, supported = DemoCar.EV.pids))!!
        assertEquals(FuelType.ELECTRIC, ev.fuel); assertNull(ev.turbo)
        // nič novega → null (ni nepotrebnega shranjevanja)
        assertNull(SpecFromCar.merge(s, f))
        assertNull(SpecFromCar.merge(null, SpecFromCar.Facts()))
    }

    @Test fun autoFilledDataGivesTheSameDiagnosis() {
        // s podatki, razbranimi iz vozila, mora analiza najti isto okvaro kot brez njih
        for (car in listOf(DemoCar.DIESEL, DemoCar.PETROL, DemoCar.FORD_DIESEL, DemoCar.LPG, DemoCar.HYUNDAI_HYBRID)) {
            val f = if (car.diesel) Fault.BOOST_LEAK else Fault.THERMOSTAT
            if (!ScenarioChecks.applicable(car, f)) continue
            val b = Bench(car, f).also { it.drive(7.0) }
            val spec = SpecFromCar.merge(null, SpecFromCar.Facts(car.fuelCode, car.diesel, car.pids))
            val with = b.analyze(spec = spec).map { it.id }.toSet()
            val without = b.analyze().map { it.id }.toSet()
            assertTrue("$car: $with / $without", ScenarioChecks.expected(car, f, emptyList()).all { it in with && it in without })
        }
        HealthAnalyzer.analyze(HealthInput(value = { null }, history = { _, _ -> emptyList() })) // brez podatkov ne pade
    }
}
