package si.whitesmoke.obd

import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.obd.ObdManager
import si.whitesmoke.obd.obd.body.BodyCatalog
import si.whitesmoke.obd.obd.body.BodyFamily
import si.whitesmoke.obd.obd.body.BodyItem
import si.whitesmoke.obd.obd.elm.ClearPermit
import si.whitesmoke.obd.obd.elm.CommandPolicy
import si.whitesmoke.obd.obd.toyota.ToyotaEcu
import si.whitesmoke.obd.sim.SimulatedElm327Transport
import si.whitesmoke.obd.sim.VehicleSimulator
import si.whitesmoke.obd.ui.components.DevReport

/** FS-NAP: stanje naprav (luči, vrata, klima …). Vsi podatki so izmišljeni. */
class BodyFunctionsTest {

    // ---------------------------------------------------------------------------------------- samo branje

    @Test fun onlyCataloguedReadsOnCataloguedAddresses() {
        for ((header, cmds) in BodyCatalog.allowed) {
            assertTrue("ATSH$header", CommandPolicy.isAllowed("ATSH$header"))
            cmds.forEach {
                assertTrue(it, Regex("^(21[0-9A-F]{2}|22[0-9A-F]{4})$").matches(it)) // le Mode 21 in 22
                assertTrue("$header $it", CommandPolicy.isAllowed(it, null, header))
                assertFalse("ne na privzetem naslovu: $it", CommandPolicy.isAllowed(it))
            }
            assertFalse(CommandPolicy.isAllowed("22F190", null, header))
        }
        // ukaz ene znamke na krmilniku druge
        assertFalse(CommandPolicy.isAllowed("22BC03", null, "726"))
        assertFalse(CommandPolicy.isAllowed("22C150", null, "770"))
    }

    /** aplikacija stanje le bere: vklop luči, odklepanje, seje in zapisovanje ostanejo prepovedani tudi z dovoljenjem */
    @Test fun neverSwitchesAnything() {
        val permit = ClearPermit()
        for (h in BodyCatalog.allowed.keys) {
            listOf("2FBC0103", "2F10A20301", "3000", "30010720", "3101FF00", "2E010100", "3B01", "2701", "1003", "1101", "3E00", "8502", "2800", "0100", "0800").forEach {
                assertFalse("$h $it", CommandPolicy.isAllowed(it, permit, h))
            }
            if (ToyotaEcu.byTx(h) == null) listOf("04", "14FFFFFF", "14FF00").forEach {
                assertFalse("$h $it", CommandPolicy.isAllowed(it, permit, h))
            }
            // branje napak le na naslovih iz ModuleCatalog (odločitev 20. 12. 2026)
            if (ToyotaEcu.byTx(h) == null) listOf("19020D", "03").forEach {
                assertEquals("$h $it", si.whitesmoke.obd.obd.modules.ModuleCatalog.allows(h, it), CommandPolicy.isAllowed(it, permit, h))
            }
        }
    }

    // ------------------------------------------------------------------------------------------- razbiranje

    private fun read(f: BodyFamily, cmd: String, data: String): Map<BodyItem, Double> {
        val b = data.chunked(2).map { it.toInt(16) }.toIntArray()
        return f.commands.first { it.cmd == cmd }.fields.groupBy { it.item }
            .mapNotNull { (i, fs) -> fs.firstNotNullOfOrNull { it.value(b) }?.let { i to it } }.toMap()
    }

    @Test fun decodesStatesOfDifferentMakes() {
        // Peugeot: voznikova vrata in prtljažnik odprta; zaklenjeno = 1, odklenjeno = 3, drugo ni znano
        val doors = read(BodyFamily.STELLANTIS, "22DAFB", "010000000001")
        assertEquals(1.0, doors[BodyItem.DOOR_DRIVER]!!, 0.0); assertEquals(1.0, doors[BodyItem.TRUNK]!!, 0.0); assertEquals(0.0, doors[BodyItem.DOOR_PASSENGER]!!, 0.0)
        assertEquals(1.0, read(BodyFamily.STELLANTIS, "22DAFF", "000100")[BodyItem.LOCKED]!!, 0.0)
        assertEquals(0.0, read(BodyFamily.STELLANTIS, "22DAFF", "000300")[BodyItem.LOCKED]!!, 0.0)
        assertNull(read(BodyFamily.STELLANTIS, "22DAFF", "000700")[BodyItem.LOCKED])
        assertEquals(0.0, read(BodyFamily.STELLANTIS, "22DB51", "01")[BodyItem.BELT_DRIVER]!!, 0.0)
        // Ford: kratek odgovor = le dolge luči; daljši = kratke, dolge, pozicijske
        assertEquals(mapOf(BodyItem.HIGH_BEAM to 1.0), read(BodyFamily.FORD, "227151", "0001"))
        assertEquals(mapOf(BodyItem.LOW_BEAM to 1.0, BodyItem.HIGH_BEAM to 0.0, BodyItem.PARKING_LIGHT to 1.0), read(BodyFamily.FORD, "227151", "010001"))
        assertEquals(1.0, read(BodyFamily.FORD, "22C150", "000800")[BodyItem.DOOR_REAR_RIGHT]!!, 0.0)
        // Toyota
        assertEquals(mapOf(BodyItem.BRAKE_LIGHT to 1.0, BodyItem.PARKING_BRAKE to 0.0), read(BodyFamily.TOYOTA, "211F", "80"))
        assertEquals(22.5, read(BodyFamily.TOYOTA, "2121", "74")[BodyItem.CABIN_TEMP]!!, 0.01)
        assertNull("nesmiselna nastavitev", read(BodyFamily.TOYOTA, "2129", "00")[BodyItem.SET_TEMP])
        // VW: dva možna zapisa temperature, velja smiselni
        assertEquals(21.0, read(BodyFamily.VW, "222613", "00D2")[BodyItem.CABIN_TEMP]!!, 0.01)
        assertEquals(21.0, read(BodyFamily.VW, "222613", "1500")[BodyItem.CABIN_TEMP]!!, 0.01)
        // prekratek odgovor ne sme postati »ugasnjeno«
        assertTrue(read(BodyFamily.HYUNDAI_KIA, "22BC09", "0000").isEmpty())
    }

    @Test fun recognisesMakes() {
        assertEquals(BodyFamily.VW, BodyFamily.of("Škoda")); assertEquals(BodyFamily.STELLANTIS, BodyFamily.of("Citroën"))
        assertEquals(BodyFamily.TOYOTA, BodyFamily.of("Lexus")); assertEquals(BodyFamily.JLR, BodyFamily.of("Land Rover"))
        assertNull(BodyFamily.of("BMW")); assertNull(BodyFamily.of(null)); assertNull(BodyFamily.of(""))
        // vsaka znamka ima ukaze; teh dveh stanj (po znanih podatkih) ne pošilja nobena
        BodyFamily.entries.forEach { assertTrue(it.name, it.items.isNotEmpty()) }
        assertFalse(BodyFamily.entries.any { BodyItem.MIRROR_HEAT in it.items || BodyItem.WINDSCREEN_HEAT in it.items })
    }

    // -------------------------------------------------------------------------------------------- celotna pot

    private suspend fun connected(t: SimulatedElm327Transport, f: BodyFamily): ObdManager {
        val obd = ObdManager()
        obd.connect(t, demo = true)
        withTimeout(20_000) { while (obd.state.value !is ConnectionState.Connected) delay(20) }
        obd.setBodyFamily(f)
        return obd
    }

    @Test fun demoEndToEndWithBlinkingIndicator() = runBlocking {
        val t = SimulatedElm327Transport(latencyMs = 0L..0L)
        t.body.hasWheelHeat = false
        val obd = connected(t, BodyFamily.HYUNDAI_KIA)
        try {
            // po povezavi en preizkusni krog (da se zaslon ponudi le, če vozilo kaj pošlje), nato brez zaslona nič
            withTimeout(20_000) { while (obd.body.value == null) delay(20) }
            assertTrue(obd.body.value!!.values.isNotEmpty())
            delay(1_500)
            assertEquals("brez odprtega zaslona se ne bere", 1, obd.body.value!!.rounds)
            obd.setBodyDemand(true)
            withTimeout(20_000) { while (obd.body.value?.values?.get(BodyItem.LEFT_SIGNAL) != 1.0) delay(20) }
            // smernik utripa, prikaz pa mora ostati miren
            repeat(20) { assertEquals(1.0, obd.body.value!!.values[BodyItem.LEFT_SIGNAL]!!, 0.0); delay(50) }
            withTimeout(20_000) { while (obd.body.value!!.rounds < 5) delay(20) }
            val v = obd.body.value!!.values
            assertEquals(1.0, v[BodyItem.LOW_BEAM]!!, 0.0); assertEquals(0.0, v[BodyItem.HIGH_BEAM]!!, 0.0); assertEquals(0.0, v[BodyItem.RIGHT_SIGNAL]!!, 0.0)
            assertEquals(21.5, v[BodyItem.CABIN_TEMP]!!, 0.01)
            assertNull("krmilnika ni – brez vrednosti, ne »izklopljeno«", v[BodyItem.WHEEL_HEAT])
            t.body.lowBeam = false; t.body.trunkOpen = true
            withTimeout(10_000) { while (obd.body.value!!.values[BodyItem.TRUNK] != 1.0 || obd.body.value!!.values[BodyItem.LOW_BEAM] != 0.0) delay(20) }
            // standardno branje ob tem deluje (naslov se vrne)
            assertTrue(obd.readCodes() is si.whitesmoke.obd.obd.DtcResult.Codes)
            val report = obd.captureBody()
            assertTrue(report, "770 22BC09: " in report && "7A0 22B00C: NO_DATA" in report)
            assertFalse(VehicleSimulator.DEMO_VIN in report)
        } finally { obd.disconnect() }
    }

    @Test fun silentVehicleIsReportedAndCanBeRetried() = runBlocking {
        val obd = connected(SimulatedElm327Transport(latencyMs = 0L..0L), BodyFamily.VOLVO)
        try {
            obd.setBodyDemand(true)
            withTimeout(60_000) { while (obd.body.value?.silent != true) delay(50) }
            assertTrue(obd.body.value!!.values.isEmpty())
            obd.resetBody()
            assertNull(obd.body.value)
            obd.setBodyFamily(BodyFamily.HYUNDAI_KIA)
            withTimeout(20_000) { while (obd.body.value?.values.isNullOrEmpty()) delay(20) }
        } finally { obd.disconnect() }
    }

    @Test fun reportLinkCarriesNoVehicleData() {
        val u = DevReport.url("Vehicle functions report", "2.1.3")
        assertTrue(u, u.startsWith("https://github.com/imperiul/WhiteSmoke-OBD/issues/new?title=Vehicle%20functions%20report&body=App%20version%3A%202.1.3%0A"))
        assertFalse(u.contains(' '))
    }
}
