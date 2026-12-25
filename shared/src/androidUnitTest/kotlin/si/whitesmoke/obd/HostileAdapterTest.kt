package si.whitesmoke.obd

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import si.whitesmoke.obd.obd.EcuBus
import si.whitesmoke.obd.obd.elm.Elm327Session
import si.whitesmoke.obd.obd.elm.ElmInfo
import si.whitesmoke.obd.obd.elm.ElmResponseParser
import si.whitesmoke.obd.obd.ev.HvDecoder
import si.whitesmoke.obd.obd.modules.DiagModule
import si.whitesmoke.obd.obd.modules.ModuleBus
import si.whitesmoke.obd.obd.modules.ModuleCatalog
import si.whitesmoke.obd.obd.modules.ModuleFamily
import si.whitesmoke.obd.obd.toyota.ToyotaHybridDecoder
import si.whitesmoke.obd.obd.transport.ChannelTransport
import kotlin.random.Random

/**
 * Pregled QA (25. 12. 2026): adapter, ki naključno zavrača nastavitve, in vodilo, ki izgublja okvire. Adapter tu hrani
 * vse svoje nastavitve kot pravi ELM327, zato preizkus vidi, ali bi šla poizvedba na napačen naslov ali vodilo.
 */
class HostileAdapterTest {

    /** Nastavitve, kot jih hrani pravi ELM327 / STN; vsaka poizvedba vozila zapiše, v kakšnem stanju je bila poslana. */
    private class RefElm(private val home: String, private val refuse: Double, seed: Int, private val stn: Boolean = true) : ChannelTransport() {
        override val label = "ref"
        private val rnd = Random(seed)
        var sp = home; var sh = "def"; var cra: String? = null; var cea: String? = null; var cp = "18"; var fc = false
        /** pravi ELM327 zadnji ATSP shrani in ga ATZ ne pobriše */
        private var saved = home
        data class Sent(val cmd: String, val sp: String, val sh: String, val cra: String?, val cea: String?, val cp: String, val fc: Boolean)
        val sent = mutableListOf<Sent>()

        override suspend fun open() {}
        override fun close() = closeInbound()

        override suspend fun write(bytes: ByteArray) {
            val c = bytes.decodeToString().trim()
            val setting = c.startsWith("AT") || c.startsWith("ST")
            val refused = setting && c != "ATZ" && rnd.nextDouble() < refuse
            val reply = when {
                refused -> "?"
                c == "ATZ" -> { sp = saved; sh = "def"; cra = null; cea = null; cp = "18"; fc = false; "ELM327 v1.5" }
                setting -> { apply(c); "OK" }
                else -> { sent += Sent(c, sp, sh, cra, cea, cp, fc); if (c == "19020D") "5902FF" else "410C1234" }
            }
            inbound.trySend((reply + "\r\r>").encodeToByteArray())
        }

        private fun apply(c: String) {
            when {
                c == "STP53" -> sp = "MS"
                c == "ATSP0" -> { sp = home; saved = home }
                c.startsWith("ATSP") -> { sp = c.removePrefix("ATSP"); saved = sp }
                c.startsWith("ATSH") -> sh = c.removePrefix("ATSH").let { if (it == "7DF" || it == "DB33F1") "def" else it }
                c == "ATAR" -> cra = null
                c.startsWith("ATCRA") -> cra = c.removePrefix("ATCRA")
                c.startsWith("ATCEA") -> cea = c.removePrefix("ATCEA").ifEmpty { null }
                c.startsWith("ATCP") -> cp = c.removePrefix("ATCP")
                c == "ATFCSM1" -> fc = true
                c == "ATFCSM0" -> fc = false
            }
        }
    }

    private fun info(code: String) = ElmInfo("ELM327", code, "", true, setOf(0x0C), emptyList(), stnChip = "STN2255")

    @Test fun refusedSettingsNeverMisdirectRequests() = runBlocking {
        val all: List<DiagModule> = ModuleFamily.entries.flatMap { it.modules } +
            ModuleFamily.FORD_MAZDA.modules.filter { it.msPossible }.map { it.copy(bus = ModuleBus.MS) }
        var checked = 0
        for (code in listOf("6", "7", "8", "9")) for (seed in 1..4) {
            val t = RefElm(code, 0.12, seed * 31 + code.toInt())
            val bus = EcuBus(Elm327Session(t), info(code)) {}
            for (m in all) {
                val before = t.sent.size
                runCatching { bus.withModule(m) { it.execute(ModuleCatalog.READ_UDS, 1_000) } }
                for (s in t.sent.drop(before)) {
                    val what = "${m.address} ${m.bus} na $code: $s"
                    assertEquals(what, m.tx, s.sh)
                    assertEquals(what, m.ecu.ext, s.cea)
                    if (m.ecu.priority != null) assertEquals(what, m.ecu.priority, s.cp)
                    else if (m.ecu.extended) assertEquals(what, "18", s.cp)
                    assertEquals(what, when {
                        m.bus == ModuleBus.MS -> "MS"
                        m.ecu.extended -> if (code == "8" || code == "9") "9" else "7"
                        else -> if (code == "8" || code == "9") "8" else "6"
                    }, s.sp)
                    checked++
                }
                // navadna poizvedba takoj zatem mora iti na privzeti naslov glavnega vodila, brez ostankov nastavitev
                val n = t.sent.size
                runCatching { bus.exec("010C", 1_000) }
                for (s in t.sent.drop(n)) assertEquals("po ${m.address} ${m.bus} na $code", RefElm.Sent("010C", code, "def", null, null, "18", false), s)
            }
        }
        assertTrue("$checked", checked > 1_000)
    }

    @Test fun lostFrameNeverInventsCodesOrNumbers() {
        val data = listOf(0x59, 0x02, 0xFF) + (1..9).flatMap { listOf(0x40 + it, it, 0x00, 0x09) }
        val real = ToyotaHybridDecoder.udsCodes(data.toIntArray())!!.toSet()
        fun frames(b: List<Int>) = listOf(b.size.toString(16).uppercase().padStart(3, '0')) +
            (listOf(b.take(6)) + b.drop(6).chunked(7).map { c -> c + List(7 - c.size) { 0xAA } }).mapIndexed { i, c -> "%X:".format(i % 16) + c.joinToString("") { "%02X".format(it) } }
        val full = frames(data)
        assertEquals(real, ToyotaHybridDecoder.udsCodes(ElmResponseParser.frameBytes(full))!!.toSet())
        for (lost in 2 until full.size) {
            val got = ToyotaHybridDecoder.udsCodes(ElmResponseParser.frameBytes(full.filterIndexed { i, _ -> i != lost })).orEmpty()
            assertTrue("izgubljen okvir $lost: $got", real.containsAll(got))
        }
        // krmilnik najprej prosi za čas (7F 19 78), nato pošlje odgovor s polnilom
        val late = ToyotaHybridDecoder.udsCodes(ElmResponseParser.frameBytes(listOf("7F1978") + full))!!
        assertEquals(real, late.toSet())
        // podatki: okvir 1 manjka – vrednosti za njim ne smejo biti prikazane na napačnem mestu
        val v = listOf(0x62, 0xF1, 0x23) + (1..20).toList()
        val p = HvDecoder.payload(frames(v).filterIndexed { i, _ -> i != 2 }, "22F123")
        if (p != null) assertTrue(p.toList().toString(), p.toList() == (1..20).toList().take(p.size))
        assertNull(HvDecoder.payload(listOf("7F2231"), "22F123"))
    }

    @Test fun repeatedHeadersInAnswerAreNotData() {
        // klon, ki ATH0 ne upošteva: glava 7E8 in bajti PCI so v odgovoru
        val lines = listOf("7E8 10 0B 59 02 FF C0 35 00", "7E8 21 09 91 17 00 09 AA AA")
        assertEquals(listOf("U0035", "B1117"), ToyotaHybridDecoder.udsCodes(ElmResponseParser.frameBytes(lines)))
        assertEquals(emptyList<String>(), ToyotaHybridDecoder.udsCodes(ElmResponseParser.frameBytes(listOf("7E8 03 59 02 FF AA AA AA AA"))))
    }

    @Test fun onlyRequestedStatusIsAFault() {
        // stanje 0x50 = »test še ni opravljen« ni napaka; 0x09 = potrjena, 0x04 = čakajoča
        assertEquals(listOf("P0101", "P0103"), ToyotaHybridDecoder.udsCodes(intArrayOf(0x59, 2, 0xFF, 1, 1, 0, 9, 1, 2, 0, 0x50, 1, 3, 0, 4)))
    }
}
