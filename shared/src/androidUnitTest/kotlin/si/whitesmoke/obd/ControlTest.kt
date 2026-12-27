package si.whitesmoke.obd

import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.obd.ObdManager
import si.whitesmoke.obd.obd.control.ControlCatalog
import si.whitesmoke.obd.obd.control.ControlFamily
import si.whitesmoke.obd.obd.control.ControlResult
import si.whitesmoke.obd.obd.elm.ClearPermit
import si.whitesmoke.obd.obd.elm.CommandPolicy
import si.whitesmoke.obd.obd.elm.ControlPermit
import si.whitesmoke.obd.sim.DemoCar
import si.whitesmoke.obd.sim.SimulatedElm327Transport
import si.whitesmoke.obd.sim.VehicleSimulator

/** Upravljanje funkcij vozila (FS-UPR, zahteva lastnika 27. 12. 2026). */
class ControlTest {
    private val vins = mapOf(
        ControlFamily.TOYOTA to "SB1DEMXE0RE000001", ControlFamily.HYUNDAI_KIA to "KNADEMXE0RE000001", ControlFamily.NISSAN to "SJNDEMXE0GE000001",
        ControlFamily.RENAULT to "VF1DEMXE0ME000001", ControlFamily.SMART to "WMEDEMXE0ME000001", ControlFamily.GM to "1G1DEMXE0HE000001",
    )

    /** povezan izmišljen avto, ki stoji */
    private fun car(family: ControlFamily, speed: Int = 0, body: suspend (ObdManager, SimulatedElm327Transport) -> Unit) = runBlocking {
        val sim = SimulatedElm327Transport(VehicleSimulator(car = DemoCar.PETROL), latencyMs = 0L..0L, vin = vins.getValue(family))
        sim.speedOverride = speed
        val obd = ObdManager()
        try {
            obd.connect(sim, demo = true)
            withTimeout(20_000) { while (obd.state.value !is ConnectionState.Connected || obd.vehicle.value == null) delay(20) }
            assertEquals(family, ControlFamily.of(obd.vehicle.value?.make))
            body(obd, sim)
        } finally { obd.disconnect() }
    }

    private fun writes(sim: SimulatedElm327Transport) = sim.sentTo.toList().filter { it.substringAfter(' ').take(2) !in setOf("21", "22", "19", "03", "13") }

    // ------------------------------------------------------------------------------------------------ varovalo

    @Test fun nothingWithoutPermitAndOnlyOnItsOwnAddress() {
        for ((h, cmds) in ControlCatalog.controls) for (c in cmds) {
            assertTrue("$h $c", CommandPolicy.isAllowed(c, ControlPermit(), h))
            assertFalse("$h $c brez dovolilnice", CommandPolicy.isAllowed(c, null, h))
            assertFalse("$h $c z dovolilnico za brisanje", CommandPolicy.isAllowed(c, ClearPermit(), h))
            for (other in listOf(null, "7DF", "DB33F1", "7E0", "7B0", "780", "7D1", "7A5")) assertFalse("$other $c", CommandPolicy.isAllowed(c, ControlPermit(), other))
        }
    }

    @Test fun controlPermitOpensNothingElse() {
        for (h in ControlCatalog.controls.keys + listOf("7E0", "7B0", "780", "7A5", "7D1", "7D5"))
            for (c in listOf("04", "14FFFFFF", "14FF00", "2701", "2702", "1002", "1101", "1103", "3101FF00", "2EF19000", "3400", "3600", "2F0101", "2FB10803", "2FB10B030202 01", "300A", "3B77FF", "2E033CFF"))
                assertFalse("$h $c", CommandPolicy.isAllowed(c, ControlPermit(), h))
        assertFalse(CommandPolicy.isAllowed("04", ControlPermit()))
        assertTrue(CommandPolicy.isAllowed("04", ClearPermit()))
    }

    /** Na seznamu ni relejev vžiga (Hyundai 7A5), zavor, zračnih blazin, motorja in odklepanja krmilnikov. */
    @Test fun catalogTouchesOnlyBodyUnits() {
        assertEquals(setOf("750", "770", "771", "7A0", "745", "74D", "241"), ControlCatalog.controls.keys)
        val shape = Regex("10(03|01|C0|81)|3E|30[0-9A-F]{4,8}|2F[0-9A-F]{6,10}|AE[0-9A-F]{12}|3B[0-9A-F]{4}|2E[0-9A-F]{6}")
        ControlCatalog.controls.values.flatten().forEach { assertTrue(it, shape.matches(it)) }
        ControlCatalog.reads.values.flatten().forEach { assertTrue(it, Regex("21[0-9A-F]{2}|22[0-9A-F]{4}").matches(it)) }
        for (f in ControlFamily.entries) {
            assertEquals(f.actions.size, f.actions.map { it.id }.toSet().size)
            assertTrue(f.models.sl.isNotBlank() && f.models.en.isNotBlank())
            for (a in f.actions) for (r in a.recipes) assertEquals("${f.name} ${a.id}: kar se vklopi za nekaj časa, se mora izklopiti", r.holdMs > 0, r.off.isNotEmpty())
            for (s in f.settings) assertTrue(s.id, s.options.size >= 2 && s.read.drop(2) == s.write.drop(2))
        }
    }

    // ------------------------------------------------------------------------------------------------ dejanja

    /** Vsako dejanje vsake znamke: ukaz pride do pravega krmilnika, preizkusni način in naprave se zaprejo. */
    @Test fun everyActionOfEveryMakeWorks() {
        for (f in ControlFamily.entries) car(f) { obd, sim ->
            for (a in f.actions) {
                sim.control.done.clear()
                assertEquals("${f.name} ${a.id}", ControlResult.Accepted, obd.runAction(f, a))
                val r = a.recipes.first()
                assertEquals("${f.name} ${a.id}", r.on + r.off, sim.control.done.toList())
                if (r.close != null) assertTrue(sim.control.open.isEmpty())
            }
            // po dejanju se običajno branje nadaljuje na privzetem naslovu
            assertTrue(obd.readCodes() !is si.whitesmoke.obd.obd.DtcResult.Failed)
        }
    }

    @Test fun movingOrUnknownSpeedSendsNothing() {
        for ((speed, expected) in listOf(1 to ControlResult.Moving, 90 to ControlResult.Moving, -1 to ControlResult.SpeedUnknown)) car(ControlFamily.SMART, speed) { obd, sim ->
            for (a in ControlFamily.SMART.actions) assertEquals(expected, obd.runAction(ControlFamily.SMART, a))
            assertEquals(expected, obd.writeSetting(ControlFamily.SMART, ControlFamily.SMART.settings.first(), 0x80) { throw AssertionError("ne sme brati") })
            assertTrue(writes(sim).toString(), writes(sim).isEmpty())
        }
    }

    /** Isti naslov 745 imajo Nissan, Renault in smart, a z drugačnim pomenom: znamka iz VIN mora ustrezati. */
    @Test fun wrongMakeSendsNothing() = car(ControlFamily.SMART) { obd, sim ->
        for (f in ControlFamily.entries - ControlFamily.SMART) for (a in f.actions) assertEquals(ControlResult.WrongMake, obd.runAction(f, a))
        assertEquals(ControlResult.WrongMake, obd.runAction(ControlFamily.SMART, ControlFamily.RENAULT.actions.first()))
        assertTrue(writes(sim).isEmpty())
    }

    @Test fun silentAndRefusingUnitsAreReportedHonestly() {
        car(ControlFamily.HYUNDAI_KIA) { obd, sim ->
            sim.control.silent = true
            assertEquals(ControlResult.Silent, obd.runAction(ControlFamily.HYUNDAI_KIA, ControlFamily.HYUNDAI_KIA.actions.first()))
            assertTrue(writes(sim).toString(), writes(sim).all { it.endsWith(" 1003") }) // brez odprtega načina ukaz ne gre
        }
        car(ControlFamily.NISSAN) { obd, sim ->
            sim.control.refuse = 0x22
            assertEquals(ControlResult.Refused("22"), obd.runAction(ControlFamily.NISSAN, ControlFamily.NISSAN.actions.first()))
        }
        car(ControlFamily.TOYOTA) { obd, sim ->
            sim.control.silent = true // brez preizkusnega načina: ukaz je šel, potrditve ni
            assertEquals(ControlResult.Unconfirmed, obd.runAction(ControlFamily.TOYOTA, ControlFamily.TOYOTA.actions.first()))
        }
    }

    /** Če uporabnik zapre zaslon, medtem ko luč sveti, se luč vseeno ugasne in način zapre. */
    @Test fun cancelledActionIsSwitchedOff() = car(ControlFamily.HYUNDAI_KIA) { obd, sim ->
        val left = ControlFamily.HYUNDAI_KIA.actions.first { it.id == "left" }
        kotlinx.coroutines.coroutineScope {
            val job = launch { obd.runAction(ControlFamily.HYUNDAI_KIA, left) }
            withTimeout(5_000) { while ("2FBC1503" !in sim.control.done) delay(10) }
            job.cancel(); job.join()
        }
        assertEquals(listOf("2FBC1503", "2FBC1500"), sim.control.done.toList())
        assertTrue(sim.control.open.isEmpty())
    }

    // ------------------------------------------------------------------------------------------------ nastavitve

    @Test fun settingIsReadWrittenVerifiedAndRestorable() = car(ControlFamily.SMART) { obd, sim ->
        for (s in ControlFamily.SMART.settings) {
            val old = obd.readSetting(s)!!
            val new = s.options.keys.first { it != old }
            var before: Int? = null
            assertEquals(ControlResult.Accepted, obd.writeSetting(ControlFamily.SMART, s, new) { before = it; assertEquals("shrani se pred zapisom", old, sim.control.values[s.id]) })
            assertEquals(old, before)
            assertEquals(new, obd.readSetting(s))
            assertEquals(ControlResult.Accepted, obd.writeSetting(ControlFamily.SMART, s, old) {})
            assertEquals(old, sim.control.values[s.id])
            assertTrue(sim.control.open.isEmpty())
        }
    }

    @Test fun unknownCurrentValueIsNeverOverwritten() = car(ControlFamily.SMART) { obd, sim ->
        val s = ControlFamily.SMART.settings.first()
        sim.control.values[s.id] = 0x42
        assertNull(obd.readSetting(s))
        assertEquals(ControlResult.Unreadable, obd.writeSetting(ControlFamily.SMART, s, 0x80) { throw AssertionError("ni znana") })
        assertEquals(0x42, sim.control.values[s.id])
        assertTrue(obd.writeSetting(ControlFamily.SMART, s, 0x55) {} is ControlResult.Failed)
        assertTrue(writes(sim).none { it.contains(" 3B") })
    }

    @Test fun writeThatDidNotTakeIsNotReportedAsDone() = car(ControlFamily.SMART) { obd, sim ->
        sim.control.ignoreWrites = true
        assertEquals(ControlResult.Unconfirmed, obd.writeSetting(ControlFamily.SMART, ControlFamily.SMART.settings.first(), 0x80) {})
    }
}
