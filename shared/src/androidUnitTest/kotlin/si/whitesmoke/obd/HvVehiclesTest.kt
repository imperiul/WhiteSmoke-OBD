package si.whitesmoke.obd

import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import si.whitesmoke.obd.data.FuelType
import si.whitesmoke.obd.obd.ObdManager
import si.whitesmoke.obd.obd.elm.CommandPolicy
import si.whitesmoke.obd.obd.ev.CurrentSign
import si.whitesmoke.obd.obd.ev.HvCatalog
import si.whitesmoke.obd.obd.ev.HvChoice
import si.whitesmoke.obd.obd.ev.HvChooser
import si.whitesmoke.obd.obd.ev.HvDecoder
import si.whitesmoke.obd.obd.ev.HvFamily
import si.whitesmoke.obd.obd.toyota.HybridData
import si.whitesmoke.obd.obd.toyota.HybridFlow
import si.whitesmoke.obd.obd.toyota.HybridHealth
import si.whitesmoke.obd.obd.toyota.HybridMode
import si.whitesmoke.obd.obd.toyota.ToyotaEcu
import si.whitesmoke.obd.obd.transport.ChannelTransport
import si.whitesmoke.obd.sim.SimulatedElm327Transport

/** FS-EV: električna in hibridna vozila različnih znamk. Vsi podatki so izmišljeni. */
class HvVehiclesTest {

    // ---------------------------------------------------------------------------------------- samo branje

    @Test fun onlyCataloguedReadsOnCataloguedAddresses() {
        for ((header, cmds) in HvCatalog.allowed) {
            assertTrue("ATSH$header", CommandPolicy.isAllowed("ATSH$header"))
            cmds.forEach { assertTrue("$header $it", CommandPolicy.isAllowed(it, null, header)) }
            // iz kataloga se sme le brati: Mode 21 in 22
            cmds.forEach { assertTrue(it, Regex("^(21[0-9A-F]{2}|22[0-9A-F]{4})$").matches(it)) }
        }
        HvCatalog.generic.commands.forEach { assertTrue(CommandPolicy.isAllowed(it.cmd)) }
        assertFalse(CommandPolicy.isAllowed("220101"))                  // ne na privzetem naslovu
        assertFalse(CommandPolicy.isAllowed("22F190", null, "7E4"))     // ni v katalogu
        assertFalse(CommandPolicy.isAllowed("22B042", null, "7E4"))     // ukaz drugega krmilnika
        listOf("ATSH7F0", "ATSH18DA10F1", "ATCP00", "ATCP1F", "ATFCSH7E0", "ATFCSD300001", "ATFCSM2", "ATSP1", "ATSPA6", "ATCRA7F8").forEach {
            assertFalse(it, CommandPolicy.isAllowed(it))
        }
    }

    @Test fun neverWritesClearsOrControlsEvenWithPermit() {
        val permit = si.whitesmoke.obd.obd.elm.ClearPermit()
        for (h in HvCatalog.allowed.keys) {
            assertNull("naslov se ne sme prekrivati s Toyoto: $h", ToyotaEcu.byTx(h))
            listOf("04", "14FFFFFF", "14FF00", "2E010100", "2701", "1003", "1101", "3101FF00", "2F010103", "3E00", "8502", "2800", "0100", "3B01").forEach {
                assertFalse("$h $it", CommandPolicy.isAllowed(it, permit, h))
            }
            // branje napak le na naslovih iz ModuleCatalog (odločitev 20. 12. 2026)
            listOf("19020D", "03").forEach {
                assertEquals("$h $it", si.whitesmoke.obd.obd.modules.ModuleCatalog.allows(h, it), CommandPolicy.isAllowed(it, permit, h))
            }
        }
    }

    // ------------------------------------------------------------------------------------------- razbiranje

    /** en okvir na ukaz: podatki v šestnajstiškem zapisu za glavo odgovora */
    private fun read(v: si.whitesmoke.obd.obd.ev.HvVariant, vararg data: Pair<String, String>): HybridData {
        var d = HybridData()
        for ((cmd, hex) in data) {
            val c = v.commands.first { it.cmd == cmd }
            val head = (cmd.take(2).toInt(16) + 0x40).toString(16).uppercase() + cmd.drop(2)
            d = HvDecoder.apply(d, v, c, HvDecoder.payload(listOf(head + hex), cmd)!!)
        }
        return d
    }

    @Test fun decodesOneFrameMakes() {
        read(HvCatalog.vwMeb, "22028C" to "A0", "221E3B" to "0640", "221E3E" to "00024220", "221E33" to "3C00").let {
            assertEquals(64.6, it.socShown!!, 0.1); assertEquals(400.0, it.hvVoltage!!, 0.01)
            // surovo 148000/100 − 1500 = −20 A; pri MEB negativno pomeni praznjenje → +20 A
            assertEquals(20.0, it.hvCurrent!!, 0.01); assertEquals(8.0, it.powerKw!!, 0.01); assertEquals(3.75, it.cellMax!!, 0.001)
        }
        read(HvCatalog.mgNew, "22B046" to "0200", "22B042" to "0640", "22B043" to "9C68", "22B061" to "251C").let {
            assertEquals(51.2, it.soc!!, 0.01); assertEquals(400.0, it.hvVoltage!!, 0.01); assertEquals(1.0, it.hvCurrent!!, 0.01); assertEquals(95.0, it.soh!!, 0.01)
        }
        read(HvCatalog.stellantis, "22D410" to "7800", "22D815" to "1900", "22D816" to "00013100", "22D86F" to "0E74").let {
            assertEquals(60.0, it.soc!!, 0.01); assertEquals(400.0, it.hvVoltage!!, 0.01); assertEquals(20.0, it.hvCurrent!!, 0.01); assertEquals(3.7, it.cellMin!!, 0.001)
        }
        read(HvCatalog.fordEv, "224801" to "61A8", "22480D" to "8CA0", "2248F9" to "FF38").let {
            assertEquals(50.0, it.soc!!, 0.01); assertEquals(360.0, it.hvVoltage!!, 0.01); assertEquals(-20.0, it.hvCurrent!!, 0.01)
        }
        read(HvCatalog.byd, "220005" to "3D", "220008" to "9001", "220009" to "7C15").let {
            assertEquals(61.0, it.soc!!, 0.01); assertEquals(400.0, it.hvVoltage!!, 0.01); assertEquals(50.0, it.hvCurrent!!, 0.01)
        }
        read(HvCatalog.renaultNew, "229002" to "1770", "229005" to "0FA0", "22925D" to "7D80", "229012" to "03C0").let {
            assertEquals(60.0, it.soc!!, 0.01); assertEquals(400.0, it.hvVoltage!!, 0.01); assertEquals(16.0, it.hvCurrent!!, 0.01); assertEquals(20.0, it.tempAvg!!, 0.01)
        }
    }

    @Test fun nissanLeafFormatDependsOnReplyLength() {
        fun reply(size: Int, soc: Int, at: Int): HybridData {
            val b = IntArray(size); b[18] = 0x90; b[19] = 0x88 // 370,00 V
            b[3] = 0x2C; b[2] = 0x01 // 300/1024 A
            b[at] = soc shr 16; b[at + 1] = (soc shr 8) and 0xFF; b[at + 2] = soc and 0xFF
            return HvDecoder.apply(HybridData(), HvCatalog.leaf, HvCatalog.leaf.commands.first(), b)
        }
        assertEquals(60.0, reply(39, 600_000, 29).soc!!, 0.001)          // do 2017
        assertEquals(60.0, reply(51, 77 * 8190, 31).soc!!, 0.001)        // od 2018
        assertEquals(370.0, reply(39, 600_000, 29).hvVoltage!!, 0.01)
    }

    @Test fun multiFrameReplyIsTrimmedToDeclaredLength() {
        val p = HvDecoder.payload(listOf("00A", "0:6101AABBCCDD", "1:EEFF0011555555"), "2101")!!
        assertEquals(listOf(0xAA, 0xBB, 0xCC, 0xDD, 0xEE, 0xFF, 0x00, 0x11), p.toList())
        assertNull(HvDecoder.payload(listOf("7F2231"), "220101"))
        assertNull(HvDecoder.payload(listOf("6105AA"), "2101"))
    }

    @Test fun sleepingOrNonsenseRepliesAreIgnored() {
        val v = HvCatalog.hyundaiKia
        val d = HvDecoder.apply(HybridData(), v, v.commands.first(), IntArray(59))
        assertEquals(HybridData(), d)
        assertFalse(HvDecoder.confirms(d))
        // hibrid pošlje napetost, temperature in napolnjenost pa same ničle: to niso meritve
        HvDecoder.apply(HybridData(), v, v.commands.first(), IntArray(59).also { it[12] = 0x0A; it[13] = 0x51 }).let {
            assertEquals(264.1, it.hvVoltage!!, 0.01); assertNull(it.soc); assertNull(it.tempMax); assertTrue(it.batteryTemps.isEmpty())
        }
        // napetost 1638,3 V = neveljavno
        assertNull(read(HvCatalog.fordEv, "22480D" to "0000").hvVoltage)
        assertNull(read(HvCatalog.mgNew, "22B042" to "FFFE").hvVoltage)
        val cells = v.commands.first { it.cells != null }.cells!!
        fun block(vararg at: Pair<Int, Int>) = IntArray(36) { 180 }.also { b -> at.forEach { (i, x) -> b[4 + i] = x } }
        assertEquals(32, HvDecoder.cells(cells, block()).size)
        assertEquals(30, HvDecoder.cells(cells, block(30 to 0, 31 to 0)).size) // manj celic v zadnjem sklopu
        assertTrue(HvDecoder.cells(cells, block(5 to 0)).isEmpty())
    }

    @Test fun currentSignIsCorrectedFromVoltage() {
        // pravilni predznak: več toka → nižja napetost
        val ok = CurrentSign(); repeat(20) { ok.add(if (it % 2 == 0) 400.0 else 390.0, if (it % 2 == 0) 0.0 else 100.0) }
        assertFalse(ok.inverted)
        val wrong = CurrentSign(); repeat(20) { wrong.add(if (it % 2 == 0) 400.0 else 390.0, if (it % 2 == 0) 0.0 else -100.0) }
        assertTrue(wrong.inverted)
        // majhna nihanja ne odločajo
        val noise = CurrentSign(); repeat(50) { noise.add(400.0 + it % 2, (it % 3).toDouble()) }
        assertFalse(noise.inverted)
    }

    // ---------------------------------------------------------------------------------------- izbira znamke

    @Test fun choosesMakeAndDrive() {
        fun c(make: String?, fuel: FuelType, set: String? = null, toy: Boolean = false, soc: Boolean = false) = HvChooser.choose(make, fuel, set, toy, false, soc)
        assertEquals(HvChoice(HvFamily.HYUNDAI_KIA, true), c("Kia", FuelType.ELECTRIC))
        assertEquals(HvChoice(HvFamily.VW, true), c("Škoda", FuelType.ELECTRIC))
        assertEquals(HvChoice(HvFamily.STELLANTIS, true), c("Citroën", FuelType.ELECTRIC))
        assertEquals(HvChoice(HvFamily.MERCEDES, true), c("Mercedes-Benz", FuelType.ELECTRIC))
        assertEquals(HvChoice(HvFamily.FORD, false), c("FORD", FuelType.HYBRID))
        assertEquals(HvChoice(HvFamily.TOYOTA, false), c("Lexus", FuelType.UNKNOWN))
        assertEquals(HvChoice(HvFamily.TOYOTA, false), c(null, FuelType.HYBRID, toy = true))
        assertEquals(HvChoice(HvFamily.OTHER, true), c("Tesla", FuelType.ELECTRIC))
        assertEquals(HvChoice(HvFamily.OTHER, true), c("Toyota", FuelType.ELECTRIC)) // bZ4X: drugačen zapis kot hibrid
        assertEquals(HvChoice(HvFamily.OTHER, false), c(null, FuelType.HYBRID))
        assertEquals(HvChoice(HvFamily.VOLVO, true), c("Polestar", FuelType.UNKNOWN, soc = true))
        assertEquals(HvChoice(HvFamily.BYD, true, manual = true), c("Kia", FuelType.ELECTRIC, set = "BYD"))
        assertNull(c("Kia", FuelType.ELECTRIC, set = HvChooser.OFF))
        assertNull(c("Volkswagen", FuelType.DIESEL)); assertNull(c("Volkswagen", FuelType.PETROL)); assertNull(c("Kia", FuelType.UNKNOWN))
        // vsaka znamka konča s standardnimi PID-i, ki delujejo povsod
        HvFamily.entries.filter { it != HvFamily.TOYOTA }.forEach { f -> listOf(true, false).forEach { assertEquals(HvCatalog.generic, f.variants(it).last()) } }
    }

    @Test fun electricFlowAndHealth() {
        fun d(kw: Double, soh: Double? = null, soc: Double = 60.0) = HybridData(soc = soc, hvVoltage = 400.0, hvCurrent = kw * 2.5, soh = soh)
        assertEquals(HybridMode.EV, HybridFlow.electric(d(20.0), 50.0))
        assertEquals(HybridMode.REGEN, HybridFlow.electric(d(-20.0), 50.0))
        assertEquals(HybridMode.CHARGING, HybridFlow.electric(d(-20.0), 0.0))
        assertEquals(HybridMode.STOPPED, HybridFlow.electric(d(0.5), 0.0))
        fun level(soh: Double) = HybridHealth.assess(d(0.0, soh), true).first().level
        assertEquals(HybridHealth.Level.OK, level(92.0)); assertEquals(HybridHealth.Level.INFO, level(78.0)); assertEquals(HybridHealth.Level.WARN, level(65.0))
        // 60 % je pri obeh v redu, 95 % pri električnem le nasvet, hibridna razlaga okna 40–80 % se tam ne pokaže
        assertTrue(HybridHealth.assess(d(0.0, soc = 60.0), true).isEmpty())
        assertTrue(HybridHealth.assess(d(0.0, soc = 95.0), true).single().text.en.contains("LFP"))
    }

    // ---------------------------------------------------------------------------------- povezava od začetka do konca

    @Test fun demoElectricCarEndToEnd() = runBlocking {
        val obd = ObdManager()
        try {
            obd.setHybridChoice(HvChoice(HvFamily.HYUNDAI_KIA, true))
            obd.connect(SimulatedElm327Transport(latencyMs = 0L..0L), demo = true)
            obd.setHybridDemand("test", true)
            val d = withTimeout(20_000) { while ((obd.hybrid.value?.cells?.size ?: 0) < 96 || obd.hybrid.value?.soh == null) delay(50); obd.hybrid.value!! }
            assertTrue(d.responding); assertEquals("HK-E", d.variant)
            assertTrue(d.hvVoltage!! in 300.0..420.0); assertEquals(94.6, d.soh!!, 0.01); assertEquals(4, d.batteryTemps.size)
            assertTrue(obd.captureHv().contains("7E4 220101: 03E"))
        } finally { obd.disconnect() }
    }

    /** izmišljen avto: odgovori po naslovu in ukazu; zapisuje vse, kar mu pride */
    private class FakeCar(private val protocol: String, private val replies: Map<String, String>) : ChannelTransport() {
        val log = mutableListOf<String>()
        private var header = ""; private var cp = "18"
        override val label = "fake"
        override suspend fun open() {}
        override fun close() {}
        override suspend fun write(bytes: ByteArray) {
            val c = bytes.decodeToString().trim()
            synchronized(log) { log += c }
            val r = when {
                c == "ATZ" -> "ELM327 v1.5"
                c.startsWith("ATSH") -> { header = c.drop(4); "OK" }
                c.startsWith("ATCP") -> { cp = c.drop(4); "OK" }
                c == "ATDPN" -> "A$protocol"
                c.startsWith("AT") -> "OK"
                c.startsWith("ST") -> "?"
                c == "0100" -> "410000080001"; c == "0120" -> "412000000001"; c == "0140" -> "414000000020"
                else -> replies["$header $c"] ?: replies["$cp$header $c"] ?: "NO DATA"
            }
            inbound.trySend("$r\r\r>".encodeToByteArray())
        }
    }

    /** VW MEB: standardno 11-bitno vodilo, baterija na 29-bitnih naslovih – nastavitve adapterja se morajo vrniti */
    @Test fun switchesToExtendedAddressingAndBack() = runBlocking {
        val car = FakeCar("6", mapOf("17FC007B 22028C" to "62028CA0", "17FC007B 221E3B" to "621E3B0640", "17FC007B 221E3E" to "621E3E00024220"))
        val obd = ObdManager()
        try {
            obd.setHybridChoice(HvChoice(HvFamily.VW, true))
            obd.connect(car)
            obd.setHybridDemand("test", true)
            val d = withTimeout(20_000) { while (obd.hybrid.value?.powerKw == null) delay(50); obd.hybrid.value!! }
            assertEquals("VW-MEB", d.variant); assertEquals(8.0, d.powerKw!!, 0.01)
            val l = synchronized(car.log) { car.log.toList() }
            val i = l.indexOf("ATSP7")
            assertEquals(listOf("ATSP7", "ATCP17", "ATSHFC007B", "ATCRA17FE007B", "ATFCSH17FC007B", "ATFCSD300000", "ATFCSM1", "22028C"), l.subList(i, i + 8))
            val end = l.drop(i).indexOf("ATSH7DF") + i
            assertEquals(listOf("ATCP18", "ATSP6", "ATAR", "ATFCSM0", "ATSH7DF"), l.subList(end - 4, end + 1))
        } finally { obd.disconnect() }
    }

    /** neznan zapis: znamka ne odgovori, standardni PID 5B pa da vsaj napolnjenost */
    @Test fun fallsBackToStandardPidsAndReportsSilence() = runBlocking {
        suspend fun run(vararg r: Pair<String, String>): HybridData {
            val obd = ObdManager()
            try {
                obd.setHybridChoice(HvChoice(HvFamily.FORD, true))
                obd.connect(FakeCar("6", mapOf(*r)))
                obd.setHybridDemand("test", true)
                return withTimeout(20_000) { while (obd.hybrid.value == null) delay(50); obd.hybrid.value!! }
            } finally { obd.disconnect() }
        }
        run(" 015B" to "415B80", "7DF 015B" to "415B80").let { assertEquals("STD", it.variant); assertEquals(50.2, it.soc!!, 0.1) }
        run().let { assertTrue(it.silent); assertNull(it.variant) }
    }
}
