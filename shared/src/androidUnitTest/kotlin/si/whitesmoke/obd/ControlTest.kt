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
import si.whitesmoke.obd.obd.control.ControlGroup
import si.whitesmoke.obd.obd.control.ControlResult
import si.whitesmoke.obd.obd.control.ControlRunner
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
        ControlFamily.RENAULT to "VF1DEMXE0ME000001", ControlFamily.SMART to "WMEDEMXE0ME000001", ControlFamily.GM to "1G1DEMXE0HE000001", ControlFamily.VAG to "WVWDEMXE0HE000001", ControlFamily.BMW to "WBADEMXE0HE000001",
    )

    /** povezan izmišljen avto, ki stoji */
    private fun car(family: ControlFamily, speed: Int = 0, stn: Boolean = true, body: suspend (ObdManager, SimulatedElm327Transport) -> Unit) = runBlocking {
        val sim = SimulatedElm327Transport(VehicleSimulator(car = DemoCar.PETROL), latencyMs = 0L..0L, vin = vins.getValue(family), stn = stn)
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
        for ((key, cmds) in ControlCatalog.controls) for (c in cmds) {
            val h = key.substringBefore('/'); val ext = key.substringAfter('/', "").ifEmpty { null }
            assertTrue("$key $c", CommandPolicy.isAllowed(c, ControlPermit(), h, ext))
            assertFalse("$key $c brez dovolilnice", CommandPolicy.isAllowed(c, null, h, ext))
            assertFalse("$key $c z dovolilnico za brisanje", CommandPolicy.isAllowed(c, ClearPermit(), h, ext))
            // isti naslov ATSH, drug krmilnik (motor 12, zavore 29, blazine 01) ali neznan razširjeni naslov
            for (e in listOf("12", "29", "01", "30", "?", if (ext == null) "40" else null)) assertFalse("$h/$e $c", CommandPolicy.isAllowed(c, ControlPermit(), h, e))
            for (other in listOf(null, "7DF", "DB33F1", "7E0", "7B0", "780", "7D1", "7A5")) assertFalse("$other $c", CommandPolicy.isAllowed(c, ControlPermit(), other))
        }
    }

    @Test fun controlPermitOpensNothingElse() {
        for (key in ControlCatalog.controls.keys + listOf("7E0", "7B0", "780", "7A5", "7D1", "7D5"))
            for (c in listOf("04", "14FFFFFF", "14FF00", "2701", "2702", "1002", "1101", "1103", "3101FF00", "2EF19000", "3400", "3600", "2F0101", "2FB10803", "2FB10B030202 01", "300A", "3B77FF", "2E033CFF",
                "2FBC0A03", "2FBC1303", "2FBC1803", "2FB03803", "3101F030", "2EDA880002", "2ED542000400FF", "3101A17F4065", "STPXD:3101A17F4065", "STCFCPA7E0,7E8"))
                assertFalse("$key $c", CommandPolicy.isAllowed(c, ControlPermit(), key.substringBefore('/'), key.substringAfter('/', "").ifEmpty { null }))
        assertFalse(CommandPolicy.isAllowed("04", ControlPermit()))
        assertTrue(CommandPolicy.isAllowed("04", ClearPermit()))
    }

    /** Na seznamu ni relejev vžiga (Hyundai 7A5), zavor, zračnih blazin, motorja in odklepanja krmilnikov. */
    @Test fun catalogTouchesOnlyBodyUnits() {
        assertEquals(setOf("750/40", "770", "771", "7A0", "745", "74D", "241", "7A3", "736", "6F1/00", "6F1/40", "6F1/56", "6F1/72", "6F1/78", "6F1/60", "6F1/63", "7C6"), ControlCatalog.controls.keys)
        val shape = Regex("10(03|01|C0|81)|3E|30[0-9A-F]{4,8}|2F[0-9A-F]{6,10}|3101(A17F|A178|A17A|A186|AC57)[0-9A-F]{2,8}|3101(A880|A11A|A002)|310[12](0F04|A104)|3101(A000|A00B|A048|A03C|A006)[0-9A-F]{2,4}|2E(D57C|D090|D5C1|D5C2|D5C9|D0A3|D298|D324|D542|D35D|D35F|D363|D074|D737|D72A|D970|D30A|DA88)[0-9A-F]{2,8}|AE[0-9A-F]{12}|3B[0-9A-F]{4}|2E[0-9A-F]{6}")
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
        ControlRunner.holdFactor = 0.01
        try { for (f in ControlFamily.entries) car(f) { obd, sim ->
            for (a in f.actions) {
                sim.control.done.clear()
                assertEquals("${f.name} ${a.id}", ControlResult.Accepted, obd.runAction(f, a))
                val r = a.recipes.first()
                assertEquals("${f.name} ${a.id}", r.on + r.off, sim.control.done.toList())
                if (r.close != null) assertTrue(sim.control.open.isEmpty())
            }
            // po dejanju se običajno branje nadaljuje na privzetem naslovu
            assertTrue(obd.readCodes() !is si.whitesmoke.obd.obd.DtcResult.Failed)
        } } finally { ControlRunner.holdFactor = 1.0 }
    }

    // ------------------------------------------------------------------------------------------------ BMW (FS-UPR-08)

    private val bmw = ControlFamily.BMW
    private fun action(id: String) = bmw.actions.first { it.id == id }

    /** Starejši BMW: na 40 je krmilnik ključev, ki prepoznave ne potrdi, zato gre ukaz le na 00 v starejšem zapisu. */
    @Test fun olderBmwGetsOnlyItsOwnCommand() {
        ControlRunner.holdFactor = 0.01
        try { car(bmw) { obd, sim ->
            sim.control.missing += "40"
            assertEquals(ControlResult.Accepted, obd.runAction(bmw, action("lock")))
            assertEquals(ControlResult.Accepted, obd.runAction(bmw, action("windows_open")))
            assertEquals(ControlResult.Accepted, obd.runAction(bmw, action("hazard")))
            assertEquals(listOf("2EDA880001", "3101A17840010032", "3101A17840000000", "2ED5420008001E"), sim.control.done.toList())
            assertEquals(ControlResult.Silent, obd.runAction(bmw, action("windows_vent")))
            assertEquals(4, sim.control.done.size)
        } } finally { ControlRunner.holdFactor = 1.0 }
    }

    /** Brez potrjene prepoznave krmilnika se ne pošlje noben ukaz. */
    @Test fun unknownBmwUnitGetsNothing() = car(bmw) { obd, sim ->
        sim.control.missing += listOf("40", "00", "56", "72", "78", "60", "63")
        for (a in bmw.actions) assertEquals(a.id, ControlResult.Silent, obd.runAction(bmw, a))
        assertTrue(writes(sim).toString(), writes(sim).isEmpty())
    }

    /** Kar krmilnik ne pozna (NRC 31), se poskusi v drugem zapisu; če ga pozna in zavrne, se ne poskuša več. */
    @Test fun unknownCommandFallsBackButRefusalDoesNot() {
        car(bmw) { obd, sim ->
            sim.control.unknown += "3101A186A16402"
            assertEquals(ControlResult.Accepted, obd.runAction(bmw, action("roof_close")))
            assertEquals(listOf("3101A17A0164"), sim.control.done.toList())
        }
        car(bmw) { obd, sim ->
            sim.control.refuse = 0x22
            assertEquals(ControlResult.Refused("22"), obd.runAction(bmw, action("roof_close")))
            assertTrue(writes(sim).toString(), writes(sim).none { "A17A" in it })
        }
    }

    /** Poceni adapter: kratki ukazi (novejša okna) delujejo, dolgi (luči) se ne pošljejo. */
    @Test fun cheapAdapterSendsOnlyShortCommands() = car(bmw, stn = false) { obd, sim ->
        assertEquals(ControlResult.Accepted, obd.runAction(bmw, action("windows_close")))
        assertEquals(ControlResult.NeedsAdapter, obd.runAction(bmw, action("hazard")))
        assertEquals(listOf("3101A17F4000"), sim.control.done.toList())
    }

    @Test fun sessionIsOpenedOnlyWhenNeededAndClosedAgain() = car(bmw) { obd, sim ->
        assertEquals(ControlResult.Accepted, obd.runAction(bmw, action("lock")))
        assertTrue(writes(sim).none { it.endsWith(" 1003") })
        sim.control.session = true
        assertEquals(ControlResult.Accepted, obd.runAction(bmw, action("lock")))
        assertEquals(1, writes(sim).count { it.endsWith(" 1003") })
        assertTrue(sim.control.open.isEmpty())
    }

    /** Okno se ustavi, tudi če uporabnik med odpiranjem zapre zaslon. */
    @Test fun cancelledWindowIsStopped() = car(bmw) { obd, sim ->
        sim.control.missing += "40"
        kotlinx.coroutines.coroutineScope {
            val job = launch { obd.runAction(bmw, action("driver_close")) }
            withTimeout(5_000) { while (sim.control.done.isEmpty()) delay(10) }
            job.cancel(); job.join()
        }
        assertEquals(listOf("3101A17811020032", "3101A17811000000"), sim.control.done.toList())
    }

    /** Kar se premika, ima opozorilo; zapiranje opozori na stisnjenje, grelnik na ogljikov monoksid. */
    @Test fun movingPartsCarryWarnings() {
        for (a in bmw.actions.filter { it.id.endsWith("_close") }) assertTrue(a.id, "STISNJENJA" in a.note!!.sl && "CRUSH" in a.note!!.en)
        assertTrue("monoxide" in action("parking_heater_on").note!!.en)
        for (f in ControlFamily.entries) for (a in f.actions) if (a.group == ControlGroup.SEATS || "wipe" in a.id) assertTrue(a.id, a.note != null)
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

    // ------------------------------------------------------------------------------------------------ kodirni zapis (FS-UPR-07)

    private val vag = ControlFamily.VAG
    private fun coding(id: String) = vag.codings.first { it.id == id }

    /** izmišljen VW z ugasnjenim motorjem; [stn] = adapter, ki zna poslati dolga sporočila */
    private fun vw(stn: Boolean = true, body: suspend (ObdManager, SimulatedElm327Transport) -> Unit) = runBlocking {
        val sim = SimulatedElm327Transport(VehicleSimulator(car = DemoCar.PETROL), latencyMs = 0L..0L, vin = vins.getValue(vag), stn = stn)
        sim.speedOverride = 0; sim.engineOff = true; sim.voltsOverride = 12.4
        val obd = ObdManager()
        try {
            obd.connect(sim, demo = true)
            withTimeout(20_000) { while (obd.state.value !is ConnectionState.Connected || obd.vehicle.value == null) delay(20) }
            body(obd, sim)
        } finally { obd.disconnect() }
    }

    @Test fun codingChangesExactlyOneBitAndCanBeRestored() = vw { obd, sim ->
        val known = obd.readCodings(vag)
        assertEquals(setOf("vw_sweep", "vw_lap", "vw_refuel", "vw_fan", "vw_am"), known.keys)
        for (id in known.keys) {
            val c = coding(id); val u = sim.control.units.getValue(c.ecu.header); val old = u.record.copyOf()
            val new = c.options.keys.first { it != known.getValue(id) }
            var before: Int? = null
            assertEquals(id, ControlResult.Accepted, obd.writeCoding(vag, c, new) { before = it; assertTrue(old.contentEquals(u.record)) })
            assertEquals(known[id], before)
            assertEquals(1, old.indices.sumOf { (old[it] xor u.record[it]).countOneBits() })
            assertEquals(new, obd.readCodings(vag)[id])
            assertEquals(ControlResult.Accepted, obd.writeCoding(vag, c, known.getValue(id)) {})
            assertTrue(old.contentEquals(u.record))
            assertTrue(sim.control.open.isEmpty())
        }
        assertTrue(obd.readCodes() !is si.whitesmoke.obd.obd.DtcResult.Failed)
    }

    @Test fun codingIsNotSentWhenConditionsAreNotMet() {
        val c = coding("vw_lap")
        fun check(expected: ControlResult, stn: Boolean = true, setup: (SimulatedElm327Transport) -> Unit) = vw(stn) { obd, sim ->
            setup(sim)
            val old = sim.control.units.getValue("714").record.copyOf()
            assertEquals(expected, obd.writeCoding(vag, c, 8) {})
            assertTrue(sim.control.done.isEmpty() && old.contentEquals(sim.control.units.getValue("714").record))
            assertTrue(sim.control.open.isEmpty())
        }
        check(ControlResult.NeedsAdapter, stn = false) {}
        check(ControlResult.NeedsAdapter) { it.longMessages = false }
        check(ControlResult.EngineRunning) { it.engineOff = false }
        check(ControlResult.LowVoltage) { it.voltsOverride = 11.6 }
        check(ControlResult.Moving) { it.speedOverride = 3 }
        check(ControlResult.Locked) { it.control.refuse = 0x33 }
        check(ControlResult.Refused("22")) { it.control.refuse = 0x22 }
        check(ControlResult.Unreadable) { it.control.units.getValue("714").part = "5H0920000X" } // Golf 8: zapisa ne poznamo
        check(ControlResult.Unreadable) { it.control.units.getValue("714").record = intArrayOf(0) } // prekratek zapis
    }

    /** Začetna slika: le znane vrednosti; neznane trenutne slike aplikacija ne ponudi in ne prepiše. */
    @Test fun startScreenChangesOnlyBetweenKnownPictures() = vw { obd, sim ->
        val u = sim.control.units.getValue("773"); u.part = "5JA035871D"
        val c = coding("skoda_start"); val old = u.record.copyOf()
        assertEquals(1, obd.readCodings(vag)["skoda_start"])
        assertEquals(ControlResult.Accepted, obd.writeCoding(vag, c, 7) {})
        assertEquals(listOf(18), old.indices.filter { old[it] != u.record[it] })
        assertEquals(ControlResult.Failed("value"), obd.writeCoding(vag, c, 5) {})
        u.record[18] = 0x42
        assertNull(obd.readCodings(vag)["skoda_start"])
        assertEquals(ControlResult.Unreadable, obd.writeCoding(vag, c, 7) {})
        assertEquals(0x42, u.record[18])
    }

    /** Zaslon in plošča: preizkusna slika in samopreizkus se vedno končata, vse gre tudi s poceni adapterjem. */
    @Test fun displayTestsEndAndNeedNoSpecialAdapter() {
        ControlRunner.holdFactor = 0.01
        try { car(bmw, stn = false) { obd, sim ->
            for (a in bmw.actions.filter { it.group == ControlGroup.SCREENS }) assertEquals(a.id, ControlResult.Accepted, obd.runAction(bmw, a))
            val d = sim.control.done.toList()
            assertEquals(3, d.count { it.startsWith("2ED5C10") }); assertEquals(4, d.count { it == "2ED5C901" })
            assertEquals(listOf("31010F04", "31020F04"), d.take(2))
        } } finally { ControlRunner.holdFactor = 1.0 }
    }

    @Test fun codingThatDidNotTakeIsNotReportedAsDone() = vw { obd, sim ->
        sim.control.ignoreWrites = true
        assertEquals(ControlResult.Unconfirmed, obd.writeCoding(vag, coding("vw_lap"), 8) {})
    }

    @Test fun codingPermitAllowsOnlyOneKnownBit() {
        val old = IntArray(16) { 0x10 }; val shop = intArrayOf(0, 1, 2, 3, 4, 5)
        val p = si.whitesmoke.obd.obd.elm.CodingPermit("714", old, shop)
        fun hex(a: IntArray) = "2E0600" + a.joinToString("") { it.toString(16).uppercase().padStart(2, '0') }
        fun with(vararg c: Pair<Int, Int>) = old.copyOf().also { a -> c.forEach { (i, v) -> a[i] = v } }
        val good = hex(with(1 to 0x18))
        for (g in listOf(good, "STPX d:$good", "1003", "1001", "2EF198000102030405", "2EF199261227", "STCFCPA714,77E")) assertTrue(g, CommandPolicy.isAllowed(g, p, "714"))
        for (b in listOf(hex(with(0 to 0x11)), hex(with(1 to 0x18, 2 to 0x11)), hex(with(1 to 0x30)), hex(with(1 to 0x18, 10 to 0x00)), hex(IntArray(15) { 0x10 }), good + "00",
            "2EF198000102030406", "2EF1990A0101", "2701", "2703", "1002", "1101", "14FFFFFF", "04", "31010203", "2E0601FF", "STPX d:2701")) assertFalse(b, CommandPolicy.isAllowed(b, p, "714"))
        for (h in listOf(null, "746", "713", "715", "712", "7E0")) assertFalse("$h", CommandPolicy.isAllowed(good, p, h))
        for (q in listOf(null, ControlPermit(), ClearPermit())) for (c in listOf(good, "STPX d:$good", "1003", "STCFCPA714,77E")) assertFalse(c, CommandPolicy.isAllowed(c, q, "714"))
    }

    /** Nikoli zavor (713), blazin (715), volana (712), motorja (7E0); pogon in varnost niso na seznamu. */
    @Test fun codingCatalogTouchesOnlyClusterClimateAndBody() {
        assertEquals(setOf("714", "746", "70E", "773"), si.whitesmoke.obd.obd.control.CodingCatalog.reads.keys)
        assertEquals(vag.codings.size, vag.codings.map { it.id }.toSet().size)
        for (c in vag.codings) {
            // en bit; izjemi sta zvok zaklepanja (trije biti skupaj) in začetna slika (en bajt s seznamom znanih vrednosti)
            assertEquals(c.id, mapOf("vw_beep" to 3, "skoda_start" to 8)[c.id] ?: 1, c.mask.countOneBits())
            if (c.id != "skoda_start") assertEquals(setOf(0, c.mask), c.options.keys)
            assertTrue(c.id, c.options.keys.all { it and c.mask == it })
            for (newer in listOf("5H0920000", "5E3920000", "10A920000", "5H0907044", "5H0937000", "5H0035000", "5NA035000")) assertFalse("${c.id} $newer", c.parts.matches(newer))
        }
    }
}
