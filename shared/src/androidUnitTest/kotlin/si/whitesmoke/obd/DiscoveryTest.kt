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
import si.whitesmoke.obd.obd.discover.CompareStage
import si.whitesmoke.obd.obd.discover.Discovery
import si.whitesmoke.obd.obd.discover.DiscoveryStop
import si.whitesmoke.obd.obd.discover.DiscoveryStore
import si.whitesmoke.obd.obd.elm.CommandPolicy
import si.whitesmoke.obd.obd.elm.DiscoveryPermit
import si.whitesmoke.obd.sim.DemoCar
import si.whitesmoke.obd.sim.SimSecret
import si.whitesmoke.obd.sim.SimulatedElm327Transport
import si.whitesmoke.obd.sim.VehicleSimulator

/** Iskanje neobjavljenih podatkov (FS-ISK, odločitev lastnika 27. 12. 2026) na izmišljenem krmilniku. */
class DiscoveryTest {
    private val vin = "WBADEMXE0HE000001"
    private val makes = listOf("Toyota", "Lexus", "BMW", "Mini", "Volkswagen", "Škoda", "Hyundai", "Kia", "Ford", "Mazda", "Renault", "Nissan", "Peugeot", "Opel", "Mercedes-Benz", "Volvo", "Honda", "Fiat", "Tesla", null)

    private fun car(secret: SimSecret = SimSecret(), latency: Long = 0, stn: Boolean = true, body: suspend (ObdManager, SimulatedElm327Transport, SimSecret) -> Unit) = runBlocking {
        val sim = SimulatedElm327Transport(VehicleSimulator(car = DemoCar.PETROL), latencyMs = latency..latency, vin = vin, stn = stn)
        sim.speedOverride = 0; sim.secret = secret
        val obd = ObdManager()
        try {
            obd.connect(sim, demo = true)
            withTimeout(20_000) { while (obd.state.value !is ConnectionState.Connected || obd.vehicle.value == null) delay(20) }
            obd.setDiscovery("a", obd.vehicle.value?.make, null)
            body(obd, sim, secret)
        } finally { obd.disconnect() }
    }

    private suspend fun ObdManager.done() = withTimeout(50_000) { while (discovery.value.running) delay(10) }
    private suspend fun ObdManager.quick() { findUnits(); done(); startDiscovery(setOf("7E0"), false); done() }
    private val ObdManager.unit get() = discovery.value.units.first { it.key == "7E0" }

    // ------------------------------------------------------------------------------------------------ varovalo

    @Test fun permitOnlyReadsAndOnlyOnListedUnits() {
        val p = DiscoveryPermit(setOf("7E0", "6F1/40"))
        for (c in listOf("222A00", "220000", "2101", "22DD01")) {
            assertTrue(c, CommandPolicy.isAllowed(c, p, "7E0"))
            assertTrue(c, CommandPolicy.isAllowed(c, p, "6F1", "40"))
            assertFalse("$c brez dovolilnice", CommandPolicy.isAllowed("22AB99", null, "7E0"))
            for ((h, e) in listOf("7E1" to null, "6F1" to null, "6F1" to "01", "7E0" to "40", null to null)) assertFalse("$h/$e $c", CommandPolicy.isAllowed(c, p, h, e))
        }
        for (c in listOf("04", "14FFFFFF", "2E2A0000", "2F2A0003", "31012A00", "3E", "1003", "2701", "2A00", "23000000", "3400", "0801", "222A002A01", "22F190", "22F18C", "22F802", "2190", "2181", "ATWS"))
            assertFalse(c, CommandPolicy.isAllowed(c, p, "7E0"))
    }

    @Test fun airbagsAndBroadcastAreNeverAsked() {
        for (m in makes) for (wide in listOf(false, true)) {
            val l = Discovery.candidates(m, wide)
            assertTrue("$m", l.isNotEmpty())
            assertTrue("$m", l.none { it.kind.name == "AIRBAG" || it.tx == "7DF" || it.tx == "DB33F1" })
        }
        assertTrue(Discovery.candidates("BMW", false).none { it.address == "6F1/01" })
        assertTrue(Discovery.candidates("Toyota", false).none { it.address == "780" })
        assertTrue(Discovery.PAGES.none { it == 0xF1 || it == 0xF8 } && Discovery.OLD_IDS.none { Discovery.isPrivate(it) })
    }

    // ------------------------------------------------------------------------------------------------ iskanje

    @Test fun quickSearchFindsThePageAndHidesTextAndIdentity() = car { obd, _, secret ->
        obd.quick()
        val u = obd.unit
        assertEquals(setOf("222A00", "222A01", "222A02", "222A04"), u.found.keys)
        assertEquals(setOf("222A03"), u.locked)
        assertNull("besedilo z delom VIN ostane skrito", u.found.getValue("222A02")!!.bytes)
        assertTrue(u.quickDone && !u.fullDone && 0x2A in u.pages)
        assertTrue("zasebnega se ne vpraša", secret.asked.none { Discovery.isPrivate(it) })
        assertTrue("hitro iskanje je kratko: ${secret.asked.size}", secret.asked.size < 5_000)
        val report = obd.discoveryReport()
        assertTrue(report, "222A00" in report && "222A02:text" in report && "WBA0" !in report && vin !in report && vin.takeLast(6) !in report)
    }

    @Test fun comparisonFindsTheWindowAndIgnoresTheCounter() = car { obd, _, secret ->
        obd.quick()
        obd.discoverySnapshot(CompareStage.BASE, setOf("7E0")); obd.done()
        assertEquals(CompareStage.BASE, obd.discovery.value.stage)
        secret.windowOpen = true
        obd.discoverySnapshot(CompareStage.CHANGED, setOf("7E0")); obd.done()
        val c = obd.discovery.value.changes.single()
        assertEquals("222A00", c.cmd); assertEquals(1, c.byte); assertEquals(0x40, c.mask); assertNull(c.returned)
        secret.windowOpen = false
        obd.discoverySnapshot(CompareStage.BACK, setOf("7E0")); obd.done()
        assertEquals(true, obd.discovery.value.changes.single().returned)

        // poimenovani podatek kaže trenutno stanje in preživi shranjevanje
        obd.nameDiscovery(obd.discovery.value.changes.single(), "Okno\tvoznika")
        obd.setDiscoveryLive(true); secret.windowOpen = true
        val key = c.key
        withTimeout(20_000) { while (obd.discovery.value.live[key]?.and(c.mask) != c.b and c.mask) delay(20) }
        val text = DiscoveryStore.write(obd.discovery.value)
        assertFalse("vrednosti in VIN se ne shranijo", "WBA0" in text)
        val (units, named) = DiscoveryStore.read(text, Discovery.candidates("BMW", false))
        assertEquals("Okno voznika", named.single().name)
        assertEquals(obd.unit.found.keys, units.first { it.key == "7E0" }.found.keys)
        assertTrue(units.first { it.key == "7E0" }.quickDone)
        assertNull(units.first { it.key == "7E0" }.found.getValue("222A02")!!.bytes)
        obd.nameDiscovery(c, ""); assertTrue(obd.discovery.value.named.isEmpty())
    }

    @Test fun fullSearchCanBeStoppedAndContinued() = car(latency = 1) { obd, _, secret ->
        obd.findUnits(); obd.done()
        obd.startDiscovery(setOf("7E0"), true)
        withTimeout(50_000) { while (obd.unit.pages.size < 1) delay(5) }
        obd.stopDiscovery()
        assertEquals(DiscoveryStop.USER, obd.discovery.value.stopped)
        val pages = obd.unit.pages; delay(200); val before = secret.asked.size
        obd.startDiscovery(setOf("7E0"), true)
        withTimeout(50_000) { while (obd.unit.pages.size < pages.size + 1) delay(5) }
        obd.stopDiscovery()
        val again = secret.asked.toList().drop(before + 5).filter { it.length == 6 && it.substring(2, 4).toInt(16) in pages }
        assertTrue("pregledane strani se ne ponovijo: ${again.take(5)}", again.isEmpty())
    }

    @Test fun waitsWhileDrivingAndStopsWhenTheUnitGoesSilent() = car(latency = 1) { obd, sim, secret ->
        obd.findUnits(); obd.done()
        sim.speedOverride = 40; delay(1_500)
        obd.startDiscovery(setOf("7E0"), true)
        withTimeout(20_000) { while (!obd.discovery.value.paused) delay(20) }
        val n = secret.asked.size; delay(400)
        assertEquals("med vožnjo se ne išče", n, secret.asked.size)
        sim.speedOverride = 0
        withTimeout(20_000) { while (obd.discovery.value.paused || secret.asked.size < n + 50) delay(20) }
        secret.silent = true
        obd.done()
        assertNotNull(obd.discovery.value.stopped)
    }

    /** Krmilnik, ki na neznano molči, se vseeno pregleda. */
    @Test fun unitThatIgnoresUnknownIdsIsStillSearched() = car(SimSecret().apply { ignoresUnknown = true }) { obd, _, secret ->
        obd.findUnits(); obd.done()
        assertTrue(obd.discovery.value.unitsSearched && !obd.discovery.value.running)
        assertTrue(secret.asked.none { Discovery.isPrivate(it) })
    }

    @Test fun damagedStorageIsIgnored() {
        val m = Discovery.candidates("BMW", false)
        assertEquals(0, DiscoveryStore.read(null, m).first.size)
        for (t in listOf("", "U", "U\t7E0", "N\t7E0\tx", "U\t999\t0\t0\t\t222A00\t\t", "\t\t\t")) assertEquals(t, 0, DiscoveryStore.read(t, m).let { it.first.size + it.second.size })
        val u = DiscoveryStore.read("U\t7E0\t0\t1\t2AF1ZZ\t222A00,22F190,2E0000,2190\t\t", m).first.single()
        assertEquals(setOf("222A00"), u.found.keys); assertEquals(setOf(0x2A), u.pages)
    }
}
