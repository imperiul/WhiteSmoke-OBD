package si.whitesmoke.obd

import org.junit.Assert.assertTrue
import org.junit.Test
import si.whitesmoke.obd.data.FuelType
import si.whitesmoke.obd.health.Insight
import si.whitesmoke.obd.health.Severity
import si.whitesmoke.obd.obd.dtc.DtcLibrary
import si.whitesmoke.obd.sim.DemoCar
import si.whitesmoke.obd.sim.Fault

/**
 * FS-HLT-08: več sto izmišljenih scenarijev – vsako demo vozilo (13 znamk in pogonov) × zdravo ali ena od 7 okvar
 * × trajanje vožnje × kode drugih krmilnikov. Vsak scenarij se analizira med vožnjo vsakih 30 s; preveri se, da
 * aplikacija ne poroča nesmislov (napačna vrsta motorja, lažni alarmi, prazna ali napačno prevedena besedila) in
 * da po dovolj dolgi vožnji najde okvaro, ki jo vozilo dejansko ima.
 */
class ScenarioMatrixTest {

    private val otherSets = listOf(emptyList(), listOf("C1201"), listOf("C1241"))
    private val checkpoints = listOf(1.5, 3.0, 7.0)

    @Test fun hundredsOfScenarios() {
        val problems = mutableListOf<String>()
        var scenarios = 0
        var analyses = 0
        for (car in DemoCar.entries) for (f in Fault.entries) {
            if (!ScenarioChecks.applicable(car, f)) continue
            val b = Bench(car, f)
            var driven = 0.0
            for (cp in checkpoints) {
                // vmesne analize vsakih 30 s: brez napak, brez lažnih alarmov
                while (driven < cp - 1e-9) {
                    b.drive(0.5); driven += 0.5
                    for (other in otherSets) {
                        val out = try { b.analyze(other) } catch (e: Throwable) { problems += "$car/$f/$other @${driven}min: izjema $e"; continue }
                        analyses++
                        ScenarioChecks.check("$car/$f/${other.joinToString()}@${driven}min", car, f, out, problems)
                    }
                }
                for (other in otherSets) {
                    scenarios++
                    if (cp < 7.0) continue
                    val ids = b.analyze(other).map { it.id }
                    val missing = ScenarioChecks.expected(car, f, other) - ids.toSet()
                    if (missing.isNotEmpty()) problems += "$car/$f/${other.joinToString()}: po ${cp} min manjka $missing (ima $ids)"
                }
            }
        }
        val report = "scenarijev: $scenarios, analiz: $analyses, težav: ${problems.size}\n" + problems.distinct().joinToString("\n")
        java.io.File("build/scenario-report.txt").writeText(report)
        println(report.take(20_000))
        assertTrue("scenarijev naj bo vsaj 500, je $scenarios", scenarios >= 500)
        assertTrue(report.take(6_000), problems.isEmpty())
    }

    /** razlage kod za vse znamke: nikoli prazne ali napačne, znamkam lastne kode le pri pravi znamki */
    @Test fun codeExplanationsForManyMakes() {
        val makes = listOf(null, "Toyota", "Lexus", "Volkswagen", "Peugeot", "Ford", "Hyundai", "Kia", "Renault", "BMW", "Suzuki", "Mitsubishi", "Dacia", "Opel")
        val rnd = kotlin.random.Random(2026)
        val codes = buildList {
            listOf("P0301", "P0171", "P0420", "P0128", "P0299", "P2002", "P0562", "C1201", "C1203", "C1241", "B1421", "U0121", "P0A80", "P0671").forEach(::add)
            repeat(600) { add("PCBU"[rnd.nextInt(4)] + (rnd.nextInt(0x4000)).toString(16).uppercase().padStart(4, '0')) }
        }
        val problems = mutableListOf<String>()
        for (c in codes) for (m in makes) for (d in listOf(false, true)) {
            val e = try { DtcLibrary.explain(c, m, d) } catch (t: Throwable) { problems += "$c/$m: $t"; continue }
            if (e.title.sl.isBlank() || e.title.en.isBlank() || e.causes.en.isBlank() || e.fixes.en.isBlank()) problems += "$c/$m: prazno"
            if ((c == "C1201" || c == "B1421") && e.detailed != (m == "Toyota" || m == "Lexus")) problems += "$c/$m: znamka"
            if (c == "P0301" && d && "coil" in e.causes.en) problems += "$c/$m: tuljava pri dizlu"
        }
        assertTrue(problems.take(30).joinToString("\n"), problems.isEmpty())
    }

    @Test fun fuelIsKnownEvenWithoutPid51() {
        val b = Bench(DemoCar.FORD_DIESEL, Fault.INJECTOR)
        b.drive(3.0)
        assertTrue("link-injector" in b.analyze().map { it.id })
        assertTrue(FuelType.ofPid51(DemoCar.FORD_DIESEL.fuelCode) == FuelType.UNKNOWN)
    }
}
