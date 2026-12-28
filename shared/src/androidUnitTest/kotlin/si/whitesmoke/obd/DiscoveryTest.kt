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
import si.whitesmoke.obd.obd.elm.Elm327Session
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
        for (c in listOf("222A00", "220000", "2101", "22DD01", "222A002A01", "222A002A012A04")) {
            assertTrue(c, CommandPolicy.isAllowed(c, p, "7E0"))
            assertTrue(c, CommandPolicy.isAllowed(c, p, "6F1", "40"))
            assertFalse("$c brez dovolilnice", CommandPolicy.isAllowed("22AB99", null, "7E0"))
            for ((h, e) in listOf("7E1" to null, "6F1" to null, "6F1" to "01", "7E0" to "40", null to null)) assertFalse("$h/$e $c", CommandPolicy.isAllowed(c, p, h, e))
        }
        for (c in listOf("04", "14FFFFFF", "2E2A0000", "2F2A0003", "31012A00", "3E", "1003", "2701", "2A00", "23000000", "3400", "0801", "222A002A0", "222A002A01F190", "222A00F8022A01", "222A002A012A022A03", "22F190", "22F18C", "22F802", "2190", "2181", "ATWS"))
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
        val (units, named) = DiscoveryStore.read(text, Discovery.candidates("BMW", false)).let { it.units to it.named }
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

    /** Zahteva lastnika 28. 12. 2026: motor, klima ipd. se iščejo tudi med vožnjo; primerjava počaka. */
    @Test fun searchesWhileDrivingAndStopsWhenTheUnitGoesSilent() = car(latency = 1) { obd, sim, secret ->
        obd.findUnits(); obd.done()
        sim.speedOverride = 40; delay(2_500)
        obd.startDiscovery(setOf("7E0"), true)
        withTimeout(30_000) { while (secret.asked.size < 300) delay(20) }
        assertFalse(obd.discovery.value.paused)
        val t = obd.values.value[0x0D]!!.timeMs; delay(6_000)
        assertTrue("hitrost se med iskanjem bere naprej", obd.values.value[0x0D]!!.timeMs > t)
        secret.silent = true
        obd.done()
        assertEquals(DiscoveryStop.SILENT, obd.discovery.value.stopped)
        assertNotNull("nadaljuje se samo", obd.discovery.value.pending)
        secret.silent = false
        obd.discoverySnapshot(CompareStage.BASE, setOf("7E0"))
        if (obd.unit.found.isNotEmpty()) withTimeout(20_000) { while (!obd.discovery.value.paused) delay(20) }
        obd.stopDiscovery()
        assertNull("uporabnik je iskanje končal", obd.discovery.value.pending)
    }

    /** Zavore, volan, asistenca in neznani krmilniki med vožnjo počakajo, dokler uporabnik tega izrecno ne dovoli. */
    @Test fun brakesWaitUntilTheCarStops() = car(latency = 1) { obd, sim, _ ->
        val all = Discovery.candidates("Toyota", false)
        for (tx in listOf("7B0", "7A1")) all.filter { it.tx == tx }.forEach { assertTrue(it.address, Discovery.standingOnly(it)) }
        assertFalse(Discovery.standingOnly(all.first { it.tx == "7D2" }))
        for (m in makes) assertTrue("$m", Discovery.candidates(m, false).any { !Discovery.standingOnly(it) })
        val brake = Discovery.candidates("BMW", false).first { Discovery.standingOnly(it) && it.ecu.ext == null || it.kind.name == "BRAKES" }
        obd.setDiscovery("b", "BMW", "M\tBMW\nU\t${brake.address}\t0\t0\t\t\t\t")
        sim.speedOverride = 40; delay(2_500)
        obd.startDiscovery(setOf(brake.address), true)
        withTimeout(20_000) { while (!obd.discovery.value.paused) delay(20) }
        val n = obd.discovery.value.done; delay(600)
        assertEquals(n, obd.discovery.value.done)
        obd.setDiscoveryWhileDriving(true)
        withTimeout(20_000) { while (obd.discovery.value.paused) delay(20) }
    }

    /** Med vožnjo se poiščejo vsi krmilniki razen zavor in podobnih; ti počakajo na postanek. */
    @Test fun findsControlUnitsWhileDriving() = car { obd, sim, _ ->
        sim.speedOverride = 40; delay(2_500)
        sim.sentTo.clear()
        obd.findUnits()
        withTimeout(30_000) { while (!obd.discovery.value.paused) delay(20) }
        val d = obd.discovery.value
        assertTrue("${d.done}/${d.total}", d.done in 1 until d.total && d.units.any { it.key == "7E0" })
        assertTrue(d.units.none { Discovery.standingOnly(it.module) })
        sim.speedOverride = 0
        obd.done()
        assertTrue(obd.discovery.value.unitsSearched)
    }

    /** Ugasnjen avto: iskanje se ob naslednji povezavi nadaljuje samo, kjer je ostalo. */
    @Test fun continuesByItselfOnTheNextDrive() = car(latency = 1) { obd, _, secret ->
        obd.findUnits(); obd.done()
        obd.startDiscovery(setOf("7E0"), false)
        withTimeout(50_000) { while (obd.unit.quick.size < 20) delay(5) }
        obd.disconnect()
        assertEquals(DiscoveryStop.LOST, obd.discovery.value.stopped)
        val text = obd.discoveryText(obd.discovery.value)
        assertTrue(text, text.startsWith("M\tBMW\nP\t0\t7E0"))
        val seen = DiscoveryStore.read(text, Discovery.candidates("BMW", false)).units.first { it.key == "7E0" }.quick
        assertTrue(seen.size >= 20)

        val sim = SimulatedElm327Transport(VehicleSimulator(car = DemoCar.PETROL), latencyMs = 0L..0L, vin = vin, stn = true)
        val next = SimSecret(); sim.secret = next
        val app = ObdManager()
        try {
            app.connect(sim, demo = true)
            withTimeout(20_000) { while (app.state.value !is ConnectionState.Connected) delay(20) }
            assertFalse(app.discovery.value.running)
            app.setDiscovery("a", "BMW", text)
            withTimeout(30_000) { while (app.discovery.value.pending != null || app.discovery.value.running) delay(20) }
            assertTrue(app.unit.quickDone && "222A00" in app.unit.found)
            val twice = next.asked.filter { it.startsWith("22") && it.substring(2, 4).toInt(16) in seen && it != "220100" && it.substring(2, 4) != "2A" }
            assertTrue("že opravljeno se ne ponovi: ${twice.take(5)}", twice.isEmpty())
        } finally { app.disconnect() }
        assertTrue(secret.asked.isNotEmpty())
    }

    /** Najdeno v enem avtu se v drugem avtu iste skupine znamk preveri takoj; ime je označeno kot prevzeto. */
    @Test fun findingsAreReusedInOtherCarsOfTheSameGroup() = car { obd, _, secret ->
        val text = "M\tMini\nU\t7E0\t0\t1\t\t222A00,222A04,225555\t\t\nN\t7E0\t222A00\t1\t3\t67\tOkno\nN\t7E0\t225555\t0\t0\t1\tDrugo"
        obd.setDiscovery("b", "BMW", null, listOf(null to text, "Toyota" to text.replace("Mini", "Toyota").replace("222A04", "222A09")))
        assertEquals(3, obd.discovery.value.fromOthers)
        secret.asked.clear()
        obd.findUnits(); obd.done()
        assertEquals(setOf("222A00", "222A04"), obd.unit.found.keys)
        assertTrue("le namigi, ne celo iskanje: ${secret.asked.size}", secret.asked.size < 20)
        assertFalse(obd.unit.quickDone)
        val n = obd.discovery.value.named.single()
        assertTrue(n.name == "Okno" && n.learned)
        // prevzeto ime se ne širi naprej, potrjeno pa ne nosi več oznake; odstranjeno se ne vrne
        val m = Discovery.candidates("BMW", false)
        assertTrue(DiscoveryStore.learn("BMW", listOf(null to obd.discoveryText(obd.discovery.value)), m).named.isEmpty())
        obd.nameDiscovery(n.change, "Okno voznika"); assertFalse(obd.discovery.value.named.single().learned)
        obd.nameDiscovery(n.change, "")
        val again = DiscoveryStore.read(obd.discoveryText(obd.discovery.value), m)
        assertEquals(setOf(n.change.key), again.dropped)
        assertFalse(DiscoveryStore.fits(text, "Toyota")); assertTrue(DiscoveryStore.fits(text, "BMW") && DiscoveryStore.fits(null, "BMW"))
    }

    /** Odgovor na združeno vprašanje sme izpustiti neznane, zaostal tuj odgovor pa se še vedno zavrže. */
    @Test fun groupedReplyBelongsToItsQuestion() {
        val e = Elm327Session.expectedHeader("222A092A0A2A00")!!
        for (ok in listOf("62 2A 00 11", "622A0911", "7F 22 31", "NO DATA")) assertTrue(ok, Elm327Session.belongsTo(ok, e))
        for (no in listOf("62 2B 00 11", "41 0C 0F A0")) assertFalse(no, Elm327Session.belongsTo(no, e))
    }

    /** Več vprašanj hkrati: le, če krmilnik dokazano pravilno odgovori; najdeno je v obeh primerih enako. */
    @Test fun groupedQuestionsFindTheSame() {
        for (ok in listOf(true, false)) car(SimSecret().apply { groups = ok }) { obd, _, secret ->
            obd.quick()
            assertEquals("$ok", setOf("222A00", "222A01", "222A02", "222A04"), obd.unit.found.keys)
            assertEquals("$ok", setOf("222A03"), obd.unit.locked)
            if (ok) assertTrue("${secret.groupsAsked}", secret.groupsAsked > 100) else assertTrue("${secret.groupsAsked}", secret.groupsAsked <= 1)
        }
    }

    /** Krmilnik, ki na neznano molči, se vseeno pregleda. */
    @Test fun unitThatIgnoresUnknownIdsIsStillSearched() = car(SimSecret().apply { ignoresUnknown = true }) { obd, _, secret ->
        obd.findUnits(); obd.done()
        assertTrue(obd.discovery.value.unitsSearched && !obd.discovery.value.running)
        assertTrue(secret.asked.none { Discovery.isPrivate(it) })
    }

    @Test fun damagedStorageIsIgnored() {
        val m = Discovery.candidates("BMW", false)
        assertEquals(0, DiscoveryStore.read(null, m).units.size)
        for (t in listOf("", "U", "U\t7E0", "N\t7E0\tx", "U\t999\t0\t0\t\t222A00\t\t", "\t\t\t")) assertEquals(t, 0, DiscoveryStore.read(t, m).let { it.units.size + it.named.size })
        val u = DiscoveryStore.read("U\t7E0\t0\t1\t2AF1ZZ\t222A00,22F190,2E0000,2190\t\t", m).units.single()
        assertEquals(setOf("222A00"), u.found.keys); assertEquals(setOf(0x2A), u.pages)
    }
}
