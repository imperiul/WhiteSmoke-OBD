package si.whitesmoke.obd

import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.obd.ObdManager
import si.whitesmoke.obd.obd.elm.ClearPermit
import si.whitesmoke.obd.obd.elm.CommandPolicy
import si.whitesmoke.obd.obd.modules.ModuleBus
import si.whitesmoke.obd.obd.modules.ModuleCatalog
import si.whitesmoke.obd.obd.modules.ModuleFamily
import si.whitesmoke.obd.obd.toyota.BatteryTest
import si.whitesmoke.obd.obd.toyota.ToyotaEcu
import si.whitesmoke.obd.sim.DemoCar
import si.whitesmoke.obd.sim.SimulatedElm327Transport
import si.whitesmoke.obd.sim.VehicleSimulator
import kotlin.random.Random

/** FS-MOD-01 (napake vseh krmilnikov, MS-CAN) in FS-TOY-10 (test baterije) – izmišljeni podatki. */
class ModulesAndBatteryTestTest {

    private suspend fun connected(obd: ObdManager) =
        withTimeout(20_000) { while (obd.state.value !is ConnectionState.Connected) delay(20) }

    private fun sim(car: DemoCar, stn: Boolean = false) =
        SimulatedElm327Transport(VehicleSimulator(car = car), latencyMs = 0L..0L, stn = stn)

    // ---------------------------------------------------------------------------------------- varovalo

    @Test fun moduleAddressesAllowOnlyReadingCodes() {
        val permit = ClearPermit()
        // na Toyotinih naslovih s clearAllowed velja lasten seznam (ToyotaEcu)
        for (h in ModuleCatalog.headers - ToyotaEcu.entries.map { it.tx }.toSet()) {
            assertTrue(CommandPolicy.isAllowed("ATSH$h"))
            assertTrue("$h 19020D", CommandPolicy.isAllowed("19020D", null, h))
            for (c in listOf("14FFFFFF", "14FF00", "2E F1 90 00", "3101FF00", "1003", "2701", "1101", "2F0001", "0400")) {
                assertFalse("$h $c", CommandPolicy.isAllowed(c, permit, h))
            }
        }
        assertTrue(CommandPolicy.isAllowed("03", null, "7E1"))
        assertFalse(CommandPolicy.isAllowed("03", null, "713"))
        assertFalse(CommandPolicy.isAllowed("04", ClearPermit(), "7E1"))
        assertFalse(CommandPolicy.isAllowed("ATSH123"))
    }

    @Test fun onlyMsCanPresetIsAllowed() {
        assertTrue(CommandPolicy.isAllowed("STP53"))
        assertTrue(CommandPolicy.isAllowed("STP 53"))
        for (c in listOf("STP33", "STP61", "STPO", "STPC", "STSLCS", "STCSWM2", "STPBR500000", "STFAC", "STSBR115200")) {
            assertFalse(c, CommandPolicy.isAllowed(c))
        }
    }

    @Test fun familyFromMake() {
        assertEquals(ModuleFamily.VAG, ModuleFamily.of("Škoda"))
        assertEquals(ModuleFamily.FORD_MAZDA, ModuleFamily.of("Mazda"))
        assertEquals(ModuleFamily.HYUNDAI_KIA, ModuleFamily.of("KIA"))
        assertEquals(ModuleFamily.RENAULT, ModuleFamily.of("Dacia"))
        assertEquals(ModuleFamily.PSA, ModuleFamily.of("Peugeot"))
        assertNull(ModuleFamily.of("Lada"))
        assertEquals(8, ModuleCatalog.forFamily(null).size)
    }

    // ---------------------------------------------------------------------------------------- branje

    @Test fun volkswagenUnitsWithCheapClone() = runBlocking {
        val obd = ObdManager()
        try {
            obd.connect(sim(DemoCar.PETROL), demo = true); connected(obd)
            val scan = obd.readModuleCodes("Volkswagen")!!
            val byTx = scan.results.mapKeys { it.key.tx }
            assertEquals(listOf("C0035"), byTx["713"]!!.codes)
            assertTrue(byTx["7E1"]!!.codes.isEmpty())
            assertFalse("odgovor 7F 19 11 se ne prikaže", "746" in byTx)
            assertFalse("krmilnik brez odgovora se ne prikaže", "712" in byTx)
            assertFalse(scan.msUnreachable)
            // po branju se standardne poizvedbe nadaljujejo na privzetem naslovu
            obd.setDemand("t", setOf(0x0C))
            withTimeout(10_000) { while (obd.values.value[0x0C] == null) delay(20) }
        } finally { obd.disconnect() }
    }

    @Test fun fordMsCanNeedsCapableAdapter() = runBlocking {
        val obd = ObdManager()
        try {
            obd.connect(sim(DemoCar.FORD_DIESEL), demo = true); connected(obd)
            val scan = obd.readModuleCodes("Ford")!!
            assertTrue(scan.msUnreachable)
            assertTrue(scan.results.keys.none { it.bus == ModuleBus.MS })
            assertEquals(listOf("U0100"), scan.results.entries.first { it.key.tx == "760" }.value.codes)
            assertFalse("klon ne dobi STP53", obd.log.value.any { it.contains("STP53") && it.contains("OK") })
        } finally { obd.disconnect() }
    }

    @Test fun fordMsCanWithObdLink() = runBlocking {
        val obd = ObdManager()
        try {
            obd.connect(sim(DemoCar.FORD_DIESEL, stn = true), demo = true); connected(obd)
            val scan = obd.readModuleCodes("Ford")!!
            assertFalse(obd.log.value.takeLast(60).joinToString("\n"), scan.msUnreachable)
            val ms = scan.results.filterKeys { it.bus == ModuleBus.MS }.mapKeys { it.key.tx }
            assertEquals(setOf("720", "726", "733"), ms.keys)
            assertEquals(listOf("B1117"), ms["726"]!!.codes)
            obd.setDemand("t", setOf(0x0C))
            withTimeout(10_000) { while (obd.values.value[0x0C] == null) delay(20) }
        } finally { obd.disconnect() }
    }

    // ---------------------------------------------------------------------------------- test baterije

    /** 10 blokov z upornostjo 3 mΩ, blok [weak] z [weakMilliOhm]; tok od −60 do +80 A */
    private fun synthetic(t: BatteryTest, weak: Int, weakMilliOhm: Double, n: Int = 60, seed: Int = 1) {
        val r = Random(seed)
        repeat(n) {
            val a = -60 + r.nextDouble() * 140
            val v = (0 until 10).map { j -> 15.0 - a * (if (j == weak) weakMilliOhm else 3.0) / 1000 + (r.nextDouble() - 0.5) * 0.004 }
            t.add(a, a + (r.nextDouble() - 0.5) * 2, v)
        }
    }

    @Test fun weakBlockIsFound() {
        val t = BatteryTest()
        synthetic(t, weak = 6, weakMilliOhm = 5.4)
        val res = t.result()!!
        assertEquals(6, res.weakest)
        assertEquals(BatteryTest.Grade.WEAK, res.grade)
        assertEquals(3.0, res.medianMilliOhm, 0.3)
        assertEquals(BatteryTest.Grade.WEAK, res.units[6].grade)
        assertTrue(res.units.filter { it.index != 6 }.all { it.grade == BatteryTest.Grade.GOOD })
    }

    @Test fun evenBatteryIsGood() {
        val t = BatteryTest()
        synthetic(t, weak = 0, weakMilliOhm = 3.0)
        assertEquals(BatteryTest.Grade.GOOD, t.result()!!.grade)
    }

    @Test fun noResultWithoutEnoughDifferentCurrents() {
        val t = BatteryTest()
        repeat(100) { val a = 10.0 + it % 5; t.add(a, a, List(10) { 15.0 - a * 0.003 }) }
        assertNull(t.result())
        assertTrue(t.progress < 1.0)
    }

    @Test fun samplesWithChangingCurrentAreRejected() {
        val t = BatteryTest()
        assertFalse(t.add(0.0, 30.0, List(10) { 15.0 }))
        assertEquals(1, t.rejected)
        assertTrue(t.add(10.0, 12.0, List(10) { 15.0 }))
        assertFalse("drugačno število blokov", t.add(10.0, 10.0, List(8) { 15.0 }))
    }

    @Test fun testCollectsBlockVoltagesInDemo() = runBlocking {
        val t = SimulatedElm327Transport(latencyMs = 0L..0L)
        t.toyota.nimh = true
        val obd = ObdManager()
        try {
            obd.connect(t, demo = true); connected(obd)
            obd.setHybridDemand("test", true)
            withTimeout(30_000) { while (obd.hybrid.value?.blocks.isNullOrEmpty()) delay(50) }
            obd.startBatteryTest()
            val s = withTimeout(30_000) { while ((obd.batteryTest.value?.samples ?: 0) < 5) delay(50); obd.batteryTest.value!! }
            assertTrue(s.running); assertTrue(s.blocks); assertEquals(10, s.units)
            obd.stopBatteryTest()
            assertNotNull(obd.batteryTest.value)
            assertFalse(obd.batteryTest.value!!.running)
        } finally { obd.disconnect() }
    }
}
