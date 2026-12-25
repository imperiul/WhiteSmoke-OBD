package si.whitesmoke.obd

import kotlin.random.Random
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import si.whitesmoke.obd.data.FuelType
import si.whitesmoke.obd.health.Certainty
import si.whitesmoke.obd.health.FaultReader
import si.whitesmoke.obd.health.HealthAnalyzer
import si.whitesmoke.obd.health.HealthInput
import si.whitesmoke.obd.health.HealthKeys
import si.whitesmoke.obd.health.Insight
import si.whitesmoke.obd.health.Severity
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.obd.DtcResult
import si.whitesmoke.obd.obd.monitor.MonitorResult
import si.whitesmoke.obd.obd.ObdManager
import si.whitesmoke.obd.obd.Sample
import si.whitesmoke.obd.obd.car.CarFamily
import si.whitesmoke.obd.obd.car.CarItem
import si.whitesmoke.obd.sim.DemoCar
import si.whitesmoke.obd.sim.Fault
import si.whitesmoke.obd.sim.SimulatedElm327Transport
import si.whitesmoke.obd.sim.VehicleSimulator

/** FS-HLT-10: skupni vzrok več kod – mehanikovi primeri, lažni alarmi in naključne kombinacije. */
class CausesTest {
    private val D = FuelType.DIESEL
    private val P = FuelType.PETROL

    private fun run(fuel: FuelType, engine: String, other: String = "", make: String? = null, car: Map<CarItem, Double> = emptyMap(),
                    live: Map<Int, Double> = emptyMap(), pending: String = ""): List<Insight> {
        fun l(s: String) = s.split(' ').filter { it.isNotBlank() }
        val values = mapOf(HealthKeys.RPM to 800.0, HealthKeys.SPEED to 0.0) + live
        return HealthAnalyzer.analyze(HealthInput({ values[it] }, { k, _ -> values[k]?.let { v -> List(20) { Sample(it * 1000.0, v) } }.orEmpty() },
            storedCodes = l(engine), pendingCodes = l(pending), otherCodes = l(other), reportedFuel = fuel, make = make, car = car, runningMin = 5.0))
    }
    private fun List<Insight>.root() = firstOrNull { it.primary }

    /** primeri: gorivo | znamka | kode motorja | druge kode | korenski vzrok | kode brez pojasnila */
    private val cases = """
        D|Toyota|P1238|C1201|link-injector|
        D|Toyota|P1238 P0093|C1201 C1203|link-injector|
        D|Toyota|P1238 P0200|C1201|link-injector-circuit|
        D|Toyota|P0301 P0087|C1201|link-injector|
        D|BMW|P0263 P2002|U0401|link-injector|
        D|Ford|P0201 P0204||link-injector-circuit|
        D|VW|P0300 P0087||link-misfire-all|
        D|VW|P0301 P0302 P0303 P0304||link-misfire-all|
        D|Opel|P0087||link-fuel-pressure|
        D|Audi|P0088||link-fuel-pressure|
        D|Audi|P0299 P0045|U0401|link-boost|
        D|Audi|P0101 P0299 P2002||link-maf|
        D|Audi|P0401 P2002||link-egr|
        D|Audi|P0671 P0672 P0673||link-glow|
        D|Audi|P20EE P207F||link-scr|
        P|Honda|P0302 P0420||link-misfire|
        P|Honda|P0300 P0313||link-misfire-all|
        P|Honda|P0087 P0171||link-fuel-pressure|
        P|Honda|P0016 P0341||link-timing|
        P|Honda|P0016 P0011||link-timing|
        P|Honda|P0524 P0011||link-oil|
        P|Honda|P0101 P0171||link-maf|
        P|Honda|P0496 P0171||link-purge|
        P|Honda|P0641 P0122 P0107||link-sensor-supply|
        P|Honda|P0113 P0118 P0123||link-sensor-supply|
        P|Honda|P0135 P0141||link-o2-heaters|
        P|Honda|P2111 P0507||link-throttle|
        P|Honda|P0480 P0217||link-fan|
        P|Honda|P0715 P0730 P0700||link-gearbox|
        P|Honda|P0500|C0035|link-wheel|
        P|Honda||U0100 U0100 U0100|link-network|
        P|Honda|P0302 P0455||link-misfire|P0455
        P|Toyota|P0A80|C1259 C1310|link-hybrid|
        P|Toyota|P0A93|C1259|link-hybrid|
    """.trimIndent().lines()

    @Test fun mechanicsCases() {
        for (line in cases) {
            val (fuel, make, engine, other) = line.split('|')
            val (want, rest) = line.split('|').drop(4)
            val out = run(if (fuel == "D") D else P, engine, other, make)
            val r = out.root()
            assertNotNull("$line → ${out.map { it.id }}", r)
            assertEquals(line, want, r!!.id)
            assertEquals(line, rest, r.unexplained.joinToString(" "))
            assertTrue(line, r.chain.size >= 2 && r.proof.isNotEmpty() && r.advice != null && r.certainty != null)
            assertTrue(line, r.certainty != Certainty.CONFIRMED) // brez meritev ni nikoli »potrjeno«
        }
    }

    /** lastnikov primer: ena šoba pokvarjena, gorijo lučke motorja, VSC, ABS */
    @Test fun oneBadInjectorExplainsAllLights() {
        val out = run(D, "P1238 P0093", "C1201", "Toyota", live = mapOf(HealthKeys.RAIL to 11_000.0))
        val r = out.root()!!
        assertEquals(Certainty.CONFIRMED, r.certainty)
        assertTrue(r.title.en, r.title.en.contains("leak"))
        assertTrue(r.proof.any { it.en.contains("110 bar") })
        assertTrue(r.chain.last().en.contains("brakes are not the cause"))
        assertEquals(setOf("P1238", "P0093", "C1201"), r.codes.toSet())
        assertEquals(Severity.INFO, out.first { it.id == "link-chassis" }.severity)
        assertTrue(out.first() === r)
    }

    @Test fun cylinderFromMeasurementsWhenCodeDoesNotName() {
        val m = mapOf(CarItem.MIS_1 to 0.0, CarItem.MIS_2 to 1.0, CarItem.MIS_3 to 240.0, CarItem.MIS_4 to 0.0)
        assertTrue(run(P, "P0300", car = m).root()!!.title.en.contains("cylinder 3"))
        val c = mapOf(CarItem.INJ_1 to 0.1, CarItem.INJ_2 to 3.4, CarItem.INJ_3 to -0.2, CarItem.INJ_4 to 0.0)
        assertTrue(run(D, "P1238", make = "Toyota", car = c).root()!!.title.en.contains("cylinder 2"))
        // enakomerni popravki ne obtožijo nobene šobe
        val even = mapOf(CarItem.INJ_1 to 0.5, CarItem.INJ_2 to -0.6, CarItem.INJ_3 to 0.4, CarItem.INJ_4 to -0.4)
        assertFalse(run(D, "P1238", make = "Toyota", car = even).root()!!.title.en.contains("cylinder"))
        // popravki brez kode niso napaka
        assertTrue(run(D, "", car = c).none { it.severity >= Severity.WARN })
    }

    @Test fun noFalseAlarms() {
        assertNull(run(D, "P1238", make = "Ford").root()) // pri drugih znamkah P1238 pomeni kaj drugega
        assertNull(run(P, "", "C1201", "Toyota").root())
        assertNull(run(P, "P0113").root())
        assertNull(run(P, "P0113 P0118").root())
        assertNull(run(P, "P0101").root())
        assertNull(run(P, "", "U0100").root())
        assertNull(run(P, "P0135").root())
        assertTrue(run(P, "").none { it.id.startsWith("link") || it.id.startsWith("cause") })
        assertTrue(run(D, "", live = mapOf(HealthKeys.RAIL to 11_000.0)).none { it.id.startsWith("link") }) // nizek tlak brez kode ni sklep
        assertTrue(run(P, "P0113 P0455").any { it.id == "cause-none" })
        assertTrue(run(FuelType.ELECTRIC, "P0301 P0524").none { it.id == "link-misfire" || it.id == "link-oil" })
        assertTrue(run(D, "P1238").any { it.id == "cause-make" })
        // koda zavor druge znamke ni posledica motorja
        assertEquals(listOf("C1201"), run(P, "P0302", "C1201", "Ford").root()!!.unexplained)
    }

    /** 20.000 naključnih kombinacij: vsaka koda je pojasnjena ali izrecno nepojasnjena, vzrok je največ en, besedila so čista. */
    @Test fun randomCombinations() {
        val pool = cases.flatMap { it.split('|')[2].split(' ') }.filter { it.isNotBlank() } + listOf("P0442", "P0455", "P0128", "P0562", "P0340", "P0523", "P2200", "P0174", "P0430", "P2463", "P0284", "P0700", "P0563", "P1251")
        val others = listOf("C1201", "C1203", "U0100", "U0101", "U0121", "U0401", "C0035", "B1421", "C1241", "C1259", "U0100-00")
        val rnd = Random(20261225)
        repeat(20_000) {
            val e = List(rnd.nextInt(6)) { pool.random(rnd) }.distinct(); val o = List(rnd.nextInt(5)) { others.random(rnd) }
            val fuel = FuelType.entries.random(rnd); val make = listOf("Toyota", "Lexus", "Ford", null).random(rnd)
            val live = mutableMapOf<Int, Double>()
            if (rnd.nextBoolean()) live[HealthKeys.RAIL] = rnd.nextDouble(0.0, 200_000.0)
            if (rnd.nextBoolean()) { live[HealthKeys.RAIL_TARGET] = rnd.nextDouble(0.0, 200_000.0); live[HealthKeys.RAIL_ACTUAL] = rnd.nextDouble(0.0, 200_000.0) }
            if (rnd.nextBoolean()) live[HealthKeys.COOLANT] = rnd.nextDouble(-40.0, 130.0)
            val car = CarItem.CYLINDERS.filter { rnd.nextInt(3) == 0 }.associateWith { rnd.nextDouble(it.limits.start, it.limits.endInclusive) }
            val id = "$fuel $make $e $o"
            val out = run(fuel, e.joinToString(" "), o.joinToString(" "), make, car, live)
            assertTrue(id, out.count { it.primary } <= 1)
            assertEquals(id, out.size, out.map { it.id }.distinct().size)
            val all = (e + o.map { it.substringBefore('-') }).toSet()
            out.filter { it.id.startsWith("link") }.forEach { assertTrue("$id ${it.id} ${it.codes}", all.containsAll(it.codes)) }
            out.firstOrNull { it.primary }?.let { r ->
                assertEquals(id, all, (r.codes + r.unexplained).toSet()); assertTrue(id, r.codes.none { it in r.unexplained })
                assertNotNull(id, r.certainty)
            }
            for (i in out) for (t in listOfNotNull(i.title, i.text, i.advice, i.missing) + i.chain + i.proof) {
                assertTrue("$id: ${t.en}", t.en.isNotBlank() && t.sl.isNotBlank() && listOf("NaN", "null", "  ", "..", " .", "()").none { b -> b in t.en || b in t.sl })
                assertFalse("$id: ${t.en}", t.en.any { it in "čšžČŠŽ" })
            }
        }
    }

    /** Zapis popravkov šob po znamkah, kot je javno potrjen (OBDb). */
    @Test fun injectorCorrectionsDecode() {
        fun v(f: CarFamily, cmd: String, item: CarItem, data: IntArray) = f.commands.first { it.cmd == cmd && it.fields.any { x -> x.item == item } }.values(data)[item]
        assertEquals(1.0, v(CarFamily.HYUNDAI_KIA, "22E007", CarItem.INF_1, IntArray(40).also { it[26] = 0x00; it[27] = 0x80 })!!, 0.001)
        assertEquals(1.0, v(CarFamily.GM, "22162F", CarItem.INJ_1, intArrayOf(0x80, 0x40))!!, 0.001)
        assertEquals(-1.0, v(CarFamily.FORD, "22098B", CarItem.INJ_2, intArrayOf(0x00, 0xFE, 0x0C, 0x00))!!, 0.001)
    }

    /** Od povezave z adapterjem do sklepa: motor, ABS, razmere ob napaki in samopreverjanja z enim gumbom. */
    @Test fun avensisFromAdapterToRootCause() = runBlocking {
        for (fault in listOf(Fault.INJECTOR, Fault.INJECTOR_LEAK)) {
            val obd = ObdManager()
            try {
                obd.connect(SimulatedElm327Transport(VehicleSimulator(car = DemoCar.AVENSIS, fault = fault), latencyMs = 0L..0L), demo = true)
                withTimeout(20_000) { while (obd.state.value !is ConnectionState.Connected) delay(20) }
                FaultReader.all(obd, "Toyota", toyota = true)
                val codes = (obd.dtc.value as DtcResult.Codes)
                val other = obd.ecuCodes.value.values.filterIsInstance<si.whitesmoke.obd.obd.EcuDtc.Codes>().flatMap { it.codes }
                assertTrue("$other", "C1201" in other)
                obd.setDemand("test", setOf(HealthKeys.RPM, HealthKeys.SPEED, HealthKeys.RAIL))
                withTimeout(20_000) { while (obd.history(HealthKeys.RAIL, 60_000.0).size < 6) delay(50) }
                val out = HealthAnalyzer.analyze(HealthInput({ obd.values.value[it]?.value }, { k, w -> obd.history(k, w) }, storedCodes = codes.codes, otherCodes = other,
                    reportedFuel = D, make = "Toyota", monitor = (obd.monitor.value as? MonitorResult.Tests)?.tests.orEmpty(), freeze = obd.freezeFrame.value, runningMin = 5.0))
                val r = out.root()!!
                assertEquals("link-injector", r.id)
                assertEquals("$fault $codes", listOf("B1421"), r.unexplained) // demo: tipalo sonca klime nima zveze z motorjem
                assertTrue(r.proof.any { it.en.contains("fuel rail pressure") })
                assertEquals(fault == Fault.INJECTOR_LEAK, r.title.en.contains("leak"))
                assertTrue(r.chain.last().en.contains("VSC"))
                println("$fault: ${r.title.en} | ${r.certainty} | ${r.proof.joinToString(" ") { it.en }}")
            } finally { obd.disconnect() }
        }
    }
}
