package si.whitesmoke.obd

import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import si.whitesmoke.obd.data.Coffee
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.obd.ObdManager
import si.whitesmoke.obd.obd.body.BodyFamily
import si.whitesmoke.obd.obd.car.CarFamily
import si.whitesmoke.obd.obd.elm.CommandPolicy
import si.whitesmoke.obd.obd.elm.ElmResponseParser
import si.whitesmoke.obd.obd.modules.ModuleCatalog
import si.whitesmoke.obd.obd.modules.ModuleFamily
import si.whitesmoke.obd.obd.modules.ModuleKind
import si.whitesmoke.obd.obd.toyota.ToyotaEcu
import si.whitesmoke.obd.obd.toyota.ToyotaHybridDecoder
import si.whitesmoke.obd.sim.DemoCar
import si.whitesmoke.obd.sim.SimulatedElm327Transport
import si.whitesmoke.obd.sim.VehicleSimulator

/** FS-MOD-01, -04, -05: krmilniki vseh znamk, podatki z MS-CAN, razširjeno iskanje; FS-KAV-03 (izmišljeni podatki). */
class AllUnitsTest {

    private suspend fun connected(obd: ObdManager) =
        withTimeout(20_000) { while (obd.state.value !is ConnectionState.Connected) delay(20) }

    private fun sim(car: DemoCar, stn: Boolean = false) =
        SimulatedElm327Transport(VehicleSimulator(car = car), latencyMs = 0L..0L, stn = stn)

    @Test fun everyMakeWithDataAlsoHasFaultCodes() {
        for (f in CarFamily.entries) for (m in f.makes) {
            val mod = ModuleFamily.of(m)
            assertTrue(m, mod != null)
            val list = ModuleCatalog.forFamily(mod).map { it.tx to it.ecu.ext }.toSet() + ToyotaEcu.entries.map { it.tx to null }
            for (c in f.commands) assertTrue("$m ${c.ecu.header}", (c.ecu.header to c.ecu.ext) in list)
        }
        for (f in BodyFamily.entries) for (m in f.makes) assertTrue(m, ModuleFamily.of(m) != null)
    }

    @Test fun unitListIsConsistentAndReadOnly() {
        for (f in ModuleFamily.entries) for (wide in listOf(false, true)) {
            val l = ModuleCatalog.forFamily(f, wide)
            assertEquals(f.name, l.size, l.map { it.address }.toSet().size)
            for (m in l) {
                for (c in listOfNotNull("ATSH${m.tx}", "ATCRA${m.rx}", m.ecu.priority?.let { "ATCP$it" }, m.ecu.ext?.let { "ATCEA$it" }, m.ecu.tester?.let { "ATTA$it" },
                    "ATFCSH${m.ecu.flowId}".takeIf { m.ecu.confirm }, "ATFCSD${m.ecu.ext.orEmpty()}300000".takeIf { m.ecu.confirm })) assertTrue("${f.name} $c", CommandPolicy.isAllowed(c))
                assertTrue(CommandPolicy.isAllowed("19020D", null, m.tx))
                for (c in listOf("14FFFFFF", "1902FF", "1003", "2EF190", "310101", "3E00", "1101")) assertFalse("${m.tx} $c", CommandPolicy.isAllowed(c, null, m.tx))
                // brez potrjenega imena je prikazan naslov
                if (m.kind == ModuleKind.UNKNOWN) assertTrue(m.label.en.endsWith(m.address))
            }
        }
        assertFalse(CommandPolicy.isAllowed("03", null, "DA28F1"))
        assertTrue(CommandPolicy.isAllowed("03", null, "DA10F1"))
    }

    /** kode motorja diagnoza bere posebej, zato mora naslov motorja pri vsaki znamki ostati »Motor« */
    @Test fun standardUnitsKeepTheirNames() {
        for (f in ModuleFamily.entries + null) {
            val l = ModuleCatalog.forFamily(f).associateBy { it.tx }
            assertEquals("$f", ModuleKind.ENGINE, l.getValue("7E0").kind)
            assertEquals("$f", ModuleKind.GEARBOX, l.getValue("7E1").kind)
            assertTrue("$f", ModuleCatalog.obdTx.filter { it.length == 3 }.all { l.getValue(it).kind != ModuleKind.UNKNOWN })
            val w = ModuleCatalog.forFamily(f, wide = true).associateBy { it.tx }
            assertEquals("$f", ModuleKind.ENGINE, w.getValue("DA10F1").kind)
            assertEquals("$f", ModuleKind.GEARBOX, w.getValue("DA18F1").kind)
        }
    }

    @Test fun widerSearchStaysInDiagnosticRange() {
        for (f in ModuleFamily.entries + null) {
            val a = ModuleCatalog.others(f, false); val b = ModuleCatalog.others(f, true)
            assertTrue(a.all { it.tx.length == 3 && it.tx.startsWith("7") && it.kind == ModuleKind.UNKNOWN })
            assertTrue(b.all { it.tx.startsWith("DA") && it.tx.endsWith("F1") })
            assertTrue(a.size in 30..110)
            assertTrue(a.none { m -> m.tx in ModuleCatalog.forFamily(f).map { it.tx } })
        }
    }

    @Test fun paddingBytesAreNotFaultCodes() {
        // 11 podatkovnih bajtov (2 kodi) + polnilo AA do konca okvira
        val b = ElmResponseParser.frameBytes(listOf("00B", "0: 59 02 FF C0 35 00", "1: 09 91 17 00 09 AA AA", "2: AA AA AA AA AA AA AA"))
        assertEquals(listOf("U0035", "B1117"), ToyotaHybridDecoder.udsCodes(b))
        // dva krmilnika hkrati: dolžina ene ne sme odrezati druge
        assertArrayEquals(intArrayOf(0x41, 0x0D, 0x10), ElmResponseParser.frameBytes(listOf("41 0D 10")))
    }

    private fun scan(car: DemoCar, make: String, codes: Map<String, List<Pair<Int, Int>>>, stn: Boolean = false, wider: Boolean = false) = runBlocking {
        val obd = ObdManager()
        try {
            val t = sim(car, stn); t.moduleCodes.putAll(codes)
            obd.connect(t, demo = true); connected(obd)
            var s = obd.readModuleCodes(make)!!
            if (wider) s = obd.readModuleCodes(make, wider = true)!!
            // po branju se standardne poizvedbe nadaljujejo
            obd.setDemand("t", setOf(0x0C))
            withTimeout(10_000) { while (obd.values.value[0x0C] == null) delay(20) }
            s
        } finally { obd.disconnect() }
    }

    @Test fun peugeotFiatHondaAndBmwUnits() {
        val fault = listOf(0x40 to 0x35)
        val psa = scan(DemoCar.DIESEL, "Peugeot", mapOf("6AD" to fault, "752" to emptyList()))
        assertEquals(listOf("C0035"), psa.results.entries.single { it.key.kind == ModuleKind.BRAKES }.value.codes)
        assertTrue(psa.results.keys.any { it.kind == ModuleKind.BODY })
        val fiat = scan(DemoCar.DIESEL, "Fiat", mapOf("747" to fault, "DA60F1" to emptyList()))
        assertEquals(setOf("747", "DA60F1"), fiat.results.keys.map { it.tx }.toSet() - "7E0")
        val honda = scan(DemoCar.PETROL, "Honda", mapOf("DA53F1" to fault, "DAB0F1" to emptyList()))
        assertEquals(listOf("C0035"), honda.results.entries.single { it.key.kind == ModuleKind.AIRBAG }.value.codes)
        val bmw = scan(DemoCar.DIESEL, "BMW", mapOf("6F1/29" to fault, "6F1/60" to emptyList()))
        assertEquals(listOf("BMW 403500"), bmw.results.entries.single { it.key.kind == ModuleKind.BRAKES }.value.codes)
        assertTrue(bmw.results.keys.any { it.kind == ModuleKind.CLUSTER })
    }

    /** Motor VW na 19020D pošlje notranjo številko; standardna koda mora biti kljub temu na seznamu (Mode 03). */
    @Test fun volkswagenEngineShowsStandardCodeToo() {
        val s = scan(DemoCar.PETROL, "Volkswagen", emptyMap())
        val c = s.results.entries.single { it.key.tx == "7E0" }.value.codes
        assertTrue("$c", c.isNotEmpty() && c.any { it.startsWith("P") } && c.any { it.startsWith("VAG ") })
    }

    @Test fun widerSearchAddsUnitsByAddress() {
        val s = scan(DemoCar.PETROL, "Volkswagen", mapOf("7A1" to listOf(0x91 to 0x17)), wider = true)
        val extra = s.results.entries.single { it.key.tx == "7A1" }
        assertEquals("Control unit 7A1", extra.key.label.en)
        assertEquals(listOf("B1117"), extra.value.codes)
        assertTrue("prej najdeni krmilniki ostanejo", s.results.keys.any { it.tx == "713" })
        assertTrue(s.wider && s.done)
    }

    private fun fordData(stn: Boolean) = runBlocking {
        val obd = ObdManager()
        val t = sim(DemoCar.FORD_DIESEL, stn); t.msOnly += "720"; t.carData.odometers["720"] = 123_456.0
        try {
            obd.setCarFamily(CarFamily.FORD); obd.setCarDemand(true)
            obd.connect(t, demo = true); connected(obd)
            withTimeout(60_000) { while (obd.car.value?.let { !it.searching && it.values.isNotEmpty() } != true) delay(50) }
            obd.setDemand("t", setOf(0x0C))
            withTimeout(10_000) { while (obd.values.value[0x0C] == null) delay(20) }
            obd.car.value!!.odometers.any { it.source.en == "Instrument cluster" && it.km > 123_000 } to obd.log.value.joinToString("\n")
        } finally { obd.disconnect() }
    }

    @Test fun dataFromMsCanWithCapableAdapter() = assertTrue(fordData(true).first)

    @Test fun cloneNeverTriesMsCanForData() {
        val (found, log) = fordData(false)
        assertFalse(found)
        assertFalse(log.contains("STP53"))
    }

    @Test fun coffeeCardHidesOnlyAfterClick() {
        val day = 24L * 3600 * 1000; val now = 1_000 * day
        assertTrue(Coffee.cardVisible(now, 0))
        assertFalse(Coffee.cardVisible(now, now - 10 * day))
        assertTrue(Coffee.cardVisible(now, now - 121 * day))
        assertNull(ModuleFamily.of(null))
    }

    /** Pregled QA: povezava se prekine sredi branja – izid ne sme trditi, da se ostali krmilniki niso odzvali. */
    @Test fun lostConnectionDuringScanIsReported() = runBlocking {
        val obd = ObdManager()
        val t = sim(DemoCar.FORD_DIESEL)
        obd.connect(t)
        connected(obd)
        var asked = 0
        val r = obd.readModuleCodes("Ford") { if (++asked == 4) t.close() }!!
        assertTrue(r.interrupted)
        assertTrue("$asked", asked < r.asked)
        obd.disconnect()

        val whole = ObdManager()
        whole.connect(sim(DemoCar.FORD_DIESEL))
        connected(whole)
        assertFalse(whole.readModuleCodes("Ford")!!.interrupted)
        whole.disconnect()
    }
}
