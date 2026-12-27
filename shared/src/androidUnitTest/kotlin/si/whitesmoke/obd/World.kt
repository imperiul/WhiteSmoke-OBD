package si.whitesmoke.obd

import si.whitesmoke.obd.obd.car.CarFamily
import si.whitesmoke.obd.obd.elm.CommandPolicy
import si.whitesmoke.obd.obd.modules.DiagModule
import si.whitesmoke.obd.obd.modules.ModuleBus
import si.whitesmoke.obd.obd.modules.ModuleCatalog
import si.whitesmoke.obd.obd.modules.ModuleFamily
import si.whitesmoke.obd.obd.pid.PidKeys
import si.whitesmoke.obd.obd.transport.ChannelTransport
import si.whitesmoke.obd.sim.SimCar
import kotlin.random.Random

/**
 * Neodvisen svet za preizkuse (FS-HLT-09): izmišljena vozila vseh znamk, pogonov in letnikov ter štirje tipi adapterjev.
 * Zapisi odgovorov so narejeni po SAE J1979, ISO 14229 in opisu ELM327, NE s kodo aplikacije – zato preizkus odkrije
 * tudi napake, ki jih demo simulator (piše enako, kot aplikacija bere) ne more.
 */
internal enum class Drive { PETROL, TURBO, DIESEL, LPG, MILD, HYBRID, PHEV, EV }

/** obdobja: protokol, kot ga vrne ATDPN */
internal enum class Era(val year: Int, val code: String) {
    PWM(1998, "1"), VPW(2000, "2"), ISO(2001, "3"), KWP5(2003, "4"), KWP(2005, "5"),
    CAN(2009, "6"), CAN_SLOW(2010, "8"), WIDE(2013, "7"), WIDE_SLOW(2015, "9"), NEW(2019, "6"), LATEST(2025, "6");
    val can get() = code >= "6"
    val wide get() = code == "7" || code == "9"
}

internal enum class Kit { CLONE, CLONE_HEADERS, GENUINE, STN }

/** eden krmilnik OBD: kode po vrstah in odgovori Mode 01 */
internal class Unit7(val tx: String, val rx: String, val stored: List<Int>, val pending: List<Int>, val permanent: List<Int>, val pids: Map<Int, List<Int>>)

/** krmilnik na fizičnem naslovu (UDS) */
internal class Module7(val m: DiagModule, val codes: List<Int>, val noise: List<Int>, val slow: Boolean)

private val vagMakes = setOf("volkswagen", "vw", "audi", "skoda", "škoda", "seat", "cupra", "porsche", "bentley", "lamborghini", "bugatti", "man")

/** Kako mora aplikacija pokazati kodo krmilnika (19020D, tretji bajt 0): skupina VW pod 0x400000 in BMW imata lasten zapis. */
internal fun own(make: String, v: Int): String = when {
    make.lowercase() in vagMakes && v < 0x4000 -> "VAG ${v * 256}"
    make.lowercase() in setOf("bmw", "mini", "rolls-royce") -> "BMW %04X00".format(v)
    else -> dtc(v)
}

internal fun dtc(v: Int) = "PCBU"[v shr 14].toString() + ((v shr 12) and 3) + "%03X".format(v and 0xFFF)

internal class Car7(val make: String, val drive: Drive, val era: Era, val kit: Kit, val seed: Int) {
    val rnd = Random(seed)
    val tag = "$make/$drive/$era/$kit#$seed"
    val family = ModuleFamily.of(make)
    val truth = mutableMapOf<Int, Double>()
    val vin: String? = if (era.year < 2005 && rnd.nextBoolean()) null else "ZZZ" + "DEMXE0" + yearCode(era.year) + "Z000001"
    val petrol get() = drive != Drive.DIESEL && drive != Drive.EV
    val units: List<Unit7>
    val modules: List<Module7>
    val sim = if (era.can) SimCar(CarFamily.of(make), drive == Drive.EV) else null
    var cleared = false
    /** adapter brez filtra odgovorov (ATCRA), izgubljanje okvirov, zavrnjen ukaz 0A namesto molka */
    val noFilter = (kit == Kit.CLONE || kit == Kit.CLONE_HEADERS) && seed % 4 == 1
    val noisy = era.can && seed % 5 == 3
    val refuses = era.can && era.year < 2010 && seed % 2 == 0
    /** Mode 06: nadzornik → preizkusi (TID) po krmilnikih */
    val tests = List(2) { listOf(0x01, 0x21, 0xA2).filter { rnd.nextBoolean() }.associateWith { List(1 + rnd.nextInt(3)) { k -> 0x80 + k + 16 * rnd.nextInt(3) }.distinct() } }

    private fun yearCode(y: Int) = "WXY123456789ABCDEFGHJKLMNPRST"[y - 1998]

    /** nekaj kod: nič, ena, dve … do devet (več kot dve = odgovor v več delih) */
    private fun codes(max: Int) = List(listOf(0, 0, 1, 2, 3, 4, 5, 7, 9)[rnd.nextInt(9)].coerceAtMost(max)) { pick() }.distinct()
    private fun pick(): Int = when (rnd.nextInt(5)) { 0 -> 0x0301 + rnd.nextInt(4); 1 -> 0x0420; 2 -> 0x4000 + rnd.nextInt(0x3FF); 3 -> 0xC100 + rnd.nextInt(0x60); else -> 1 + rnd.nextInt(0x2FFF) }

    init {
        val engine = linkedMapOf<Int, List<Int>>()
        fun b(pid: Int, v: List<Int>, value: Double, key: Int = pid) { engine[pid] = v; truth[key] = value }
        fun one(pid: Int, lo: Int, hi: Int, f: (Int) -> Double) { val r = rnd.nextInt(lo, hi + 1); b(pid, listOf(r), f(r)) }
        fun two(pid: Int, lo: Int, hi: Int, f: (Int) -> Double) { val r = rnd.nextInt(lo, hi + 1); b(pid, listOf(r shr 8, r and 255), f(r)) }
        val y = era.year
        val ev = drive == Drive.EV
        val stored = codes(if (era.can) 9 else 8)
        if (!ev) {
            one(0x04, 50, 140) { it * 100 / 255.0 }
            one(0x05, 122, 135) { it - 40.0 }
            two(0x0C, 2800, 9000) { it / 4.0 }
            one(0x0F, 50, 75) { it - 40.0 }
            one(0x11, 30, 200) { it * 100 / 255.0 }
            if (petrol) { one(0x06, 122, 134) { (it - 128) / 1.28 }; one(0x07, 122, 134) { (it - 128) / 1.28 }; one(0x0E, 140, 180) { it / 2.0 - 64 } }
            if (drive == Drive.DIESEL || drive == Drive.TURBO || rnd.nextBoolean()) {
                // novejši turbo motorji sporočijo svoje merilo tlaka (PID 4F)
                val wideRange = y >= 2013 && drive in listOf(Drive.DIESEL, Drive.TURBO) && rnd.nextInt(3) == 0
                if (wideRange) { engine[0x4F] = listOf(0, 0, 0, 0x22); one(0x0B, 80, 150) { it * 340 / 255.0 } } else one(0x0B, 40, 200) { it.toDouble() }
            }
            if (drive == Drive.DIESEL || rnd.nextBoolean()) two(0x10, 300, 9000) { it / 100.0 }
            if (y >= 2001) { two(0x1F, 700, 5000) { it.toDouble() }; two(0x21, 0, 0) { it.toDouble() } }
            if (y >= 2005) { one(0x2F, 60, 240) { it * 100 / 255.0 }; two(0x31, 100, 60000) { it.toDouble() } }
            if (drive == Drive.DIESEL && y >= 2003) two(0x23, 2500, 15000) { it * 10.0 }
            if (y >= 2009) { one(0x49, 38, 200) { it * 100 / 255.0 }; if (petrol) two(0x3C, 4400, 8000) { it / 10.0 - 40 }; if (petrol) two(0x44, 32000, 33500) { it / 32768.0 } }
            if (y >= 2013) { one(0x5C, 125, 145) { it - 40.0 }; two(0x5E, 10, 200) { it / 20.0 }; one(0x62, 130, 200) { it - 125.0 }; two(0x63, 150, 600) { it.toDouble() } }
        }
        // daljši odgovori (na CAN v več okvirih), SAE J1979: bajt A pove, katere vrednosti obstajajo
        fun long(pid: Int, vararg v: Triple<Int, Int, Double>) { // indeks podvrednosti, surova vrednost (16 bitov), prava vrednost
            engine[pid] = listOf((1 shl v.size) - 1) + v.flatMap { listOf(it.second shr 8, it.second and 255) }
            v.forEach { truth[PidKeys.sub(pid, it.first)] = it.third }
        }
        fun raw(lo: Int, hi: Int, i: Int, f: (Int) -> Double) = rnd.nextInt(lo, hi).let { Triple(i, it, f(it)) }
        if (!ev && y >= 2013) long(0x78, raw(2400, 7000, 0) { it / 10.0 - 40 }, raw(2400, 7000, 1) { it / 10.0 - 40 }, raw(2400, 7000, 2) { it / 10.0 - 40 }, raw(2400, 7000, 3) { it / 10.0 - 40 })
        if (y >= 2013 && drive in listOf(Drive.DIESEL, Drive.TURBO)) {
            long(0x70, raw(3200, 7000, 0) { it / 32.0 }, raw(3200, 7000, 1) { it / 32.0 })
            engine[0x70] = engine.getValue(0x70) + List(5) { 0 }
        }
        if (y >= 2013 && drive == Drive.DIESEL) long(0x7A, raw(20, 300, 0) { it / 100.0 }, raw(10000, 12000, 1) { it / 100.0 }, raw(9500, 10500, 2) { it / 100.0 })
        one(0x0D, 0, 180) { it.toDouble() }
        if (y >= 2001) one(0x33, 90, 102) { it.toDouble() }
        if (y >= 2009) { two(0x42, 13600, 14500) { it / 1000.0 }; one(0x46, 30, 75) { it - 40.0 } }
        val fuel = when (drive) { Drive.PETROL, Drive.TURBO, Drive.MILD -> 1; Drive.DIESEL -> 4; Drive.LPG -> 12; Drive.HYBRID, Drive.PHEV -> 17; Drive.EV -> 8 }
        if (y >= 2013 && rnd.nextInt(4) > 0) b(0x51, listOf(fuel), fuel.toDouble())
        if (drive in listOf(Drive.HYBRID, Drive.PHEV, Drive.EV)) one(0x5B, 60, 240) { it * 100 / 255.0 }
        if (y >= 2019) { val km = rnd.nextInt(5_000, 3_000_000); b(0xA6, listOf(km shr 24, (km shr 16) and 255, (km shr 8) and 255, km and 255), km / 10.0) }
        b(0x01, listOf(stored.size or (if (stored.isEmpty()) 0 else 0x80), if (drive == Drive.DIESEL) 0x0F else 0x07, 0x65, 0x00), stored.size.toDouble())
        val pend = codes(5)
        val u = mutableListOf(Unit7(if (era.wide) "DA10F1" else "7E0", if (era.wide) "18DAF110" else "7E8", stored, pend, if (y >= 2010) stored.take(4) else emptyList(), engine))
        // samodejni menjalnik ali drugi krmilnik odgovarja na iste poizvedbe
        val extra = codes(6)
        if (rnd.nextInt(3) == 0) { truth[0x01] = (stored.size + extra.size).toDouble(); u += Unit7(if (era.wide) "DA18F1" else "7E1", if (era.wide) "18DAF118" else "7E9", extra, codes(5), emptyList(),
            buildMap { put(0x01, listOf(extra.size or (if (extra.isEmpty()) 0 else 0x80), 0, 0, 0)); put(0x0D, engine.getValue(0x0D)); engine[0x0C]?.let { put(0x0C, it) } }) }
        units = u
        val known = if (era.can) ModuleCatalog.forFamily(family, era.wide) else emptyList()
        modules = known.filter { it.tx !in u.map(Unit7::tx) }.shuffled(rnd).take(rnd.nextInt(7)).map { m ->
            val c = codes(9)
            // tretjina Fordovih krmilnikov z možnim MS-CAN je le tam
            val bus = if (m.msPossible && !era.wide && rnd.nextInt(3) == 0) m.copy(bus = ModuleBus.MS) else m
            Module7(bus, c, codes(2) - c.toSet(), rnd.nextInt(4) == 0)
        }
    }

    fun codes(sel: (Unit7) -> List<Int>) = units.flatMap(sel).map(::dtc).toSet()
}

/** Adapter, ki hrani svoje nastavitve kot pravi ELM327, in vozilo za njim. */
internal class Elm7(private val car: Car7) : ChannelTransport() {
    override val label = "world"
    private val kit = car.kit
    private val home = car.era.code
    private var sp = home; private var sh: String? = null; private var cra: String? = null; private var cea: String? = null
    private var cp = "18"; private var fc = ""; private var fcMode = "0"
    private var echo = true; private var spaces = true
    private var headers = kit == Kit.CLONE_HEADERS
    private val pad = listOf(0x00, 0x55, 0xAA)[car.seed % 3]
    private val waited = mutableSetOf<String>()
    private var searched = false
    val violations = mutableListOf<String>()
    var clears = 0
    var requests = 0

    override suspend fun open() {}
    override fun close() = closeInbound()

    override suspend fun write(bytes: ByteArray) {
        val raw = bytes.decodeToString().trim()
        val out = (if (echo) raw + "\r" else "") + answer(raw.uppercase().replace(" ", "")).joinToString("\r") + "\r\r>"
        val b = out.encodeToByteArray()
        val cut = car.rnd.nextInt(1, b.size)
        kotlinx.coroutines.delay(8) // najhitrejši pravi adapterji potrebujejo vsaj toliko
        inbound.trySend(b.copyOfRange(0, cut)); inbound.trySend(b.copyOfRange(cut, b.size))
    }

    private fun answer(c: String): List<String> {
        if (c.startsWith("AT") || c.startsWith("ST")) return listOf(setting(c))
        requests++
        // neodvisna varnostna meja: karkoli drugega bi lahko spremenilo vozilo
        if (!Regex("0[1-3679A].*|04|13|19020D|2[12].*").matches(c)) violations += "nedovoljen ukaz $c"
        if (c == "04") clears++
        if (c == "04" && sh != null) violations += "04 na $sh"
        val msgs = if (sh == null) functional(c) else physical(c)
        if (msgs.isEmpty()) return (if (!searched && c == "0100") listOf("SEARCHING...", "UNABLE TO CONNECT") else listOf("NO DATA"))
        val pre = if (!searched) { searched = true; listOf(if (car.era.can) "SEARCHING..." else "BUS INIT: ...OK") } else emptyList()
        return pre + if (car.era.can) can(msgs, c) else legacy(msgs)
    }

    private fun setting(c: String): String {
        val basic = kit == Kit.CLONE || kit == Kit.CLONE_HEADERS
        when {
            c == "ATZ" -> { sp = home; sh = null; cra = null; cea = null; cp = "18"; fc = ""; fcMode = "0"; echo = true; spaces = true; return "\r\rELM327 v" + if (basic) "1.5" else "2.2" }
            c == "ATI" -> return "ELM327 v1.5"
            c == "ATE0" -> { if (kit != Kit.CLONE) echo = false; return "OK" }
            c == "ATS0" -> { if (!basic) spaces = false; return "OK" }
            c == "ATH0" -> { if (kit != Kit.CLONE_HEADERS) headers = false; return "OK" }
            c == "ATDPN" -> return "A$home"
            c == "ATRV" -> return "14.2V"
            c == "STI" -> return if (kit == Kit.STN) "STN2255 v5.6.19" else "?"
            c == "STDI" -> return if (kit == Kit.STN) "OBDLink MX+ r3.1" else "?"
            c == "STP53" -> { if (kit != Kit.STN) return "?"; sp = "MS"; return "OK" }
            c.startsWith("ST") -> return "?"
            c == "ATSP0" -> { sp = home; return "OK" }
            c.startsWith("ATSP") -> { sp = c.drop(4); return "OK" }
            c.startsWith("ATSH") -> { sh = c.drop(4).takeIf { it != "7DF" && it != "DB33F1" }; return "OK" }
            c == "ATAR" -> { cra = null; return "OK" }
            c.startsWith("ATCRA") -> { if (car.noFilter) return "?"; cra = c.drop(5); return "OK" }
            c.startsWith("ATCEA") -> { if (basic) return "?"; cea = c.drop(5).ifEmpty { null }; return "OK" }
            !basic && c.startsWith("ATFCSH") -> { fc = c.drop(6); return if (fc.length == 3 || fc.length == 8) "OK" else "?" }
            !basic && c.startsWith("ATFCSM") -> { fcMode = c.drop(6); return "OK" }
            c.startsWith("ATCP") -> { cp = c.drop(4); return "OK" }
            basic && (c.startsWith("ATTA") || c.startsWith("ATFC") || c.startsWith("ATAT") || c.startsWith("ATST")) -> return "?"
            else -> return "OK"
        }
    }

    private fun functional(c: String): List<Pair<String, List<Int>>> {
        if (sp != home) { violations += "navadna poizvedba $c na vodilu $sp namesto $home"; return emptyList() }
        if (cea != null || (cra != null && c !in listOf("03", "07", "0A", "0902", "0904", "0906", "090A") && !c.startsWith("06") && !c.startsWith("02"))) violations += "navadna poizvedba $c s filtrom $cra/$cea"
        val r = (if (car.seed % 2 == 0) car.units else car.units.reversed()).filter { cra == null || cra == it.rx }.mapNotNull { u -> reply(u, c)?.let { u.rx to it } }
        val limit = if (c.length % 2 == 1) c.last().digitToInt(16) else 99
        return r.take(limit)
    }

    private fun reply(u: Unit7, c: String): List<Int>? {
        fun list(mode: Int, l: List<Int>) = (if (car.era.can) listOf(mode, l.size) else listOf(mode)) + l.flatMap { listOf(it shr 8, it and 255) }
        val none = car.cleared
        return when {
            c == "03" -> list(0x43, if (none) emptyList() else u.stored)
            c == "07" -> list(0x47, if (none) emptyList() else u.pending)
            c == "0A" -> if (car.era.year >= 2010) list(0x4A, u.permanent) else if (car.refuses) listOf(0x7F, 0x0A, 0x11) else null
            c == "04" -> { car.cleared = true; listOf(0x44) }
            c == "0902" -> if (u !== car.units[0] && car.seed % 5 > 0) null else car.vin?.let { v -> listOf(0x49, 2, 1) + v.map { it.code } }
            c == "0904" && car.era.can -> listOf(0x49, 4, 1) + (if (u === car.units[0]) "ENGINE-CAL-0001" else "GEARBX-CAL-0002").map { it.code } + 0
            c.startsWith("06") -> {
                val t = if (!car.era.can) emptyMap() else car.tests[if (u === car.units[0]) 0 else 1]
                val mid = c.drop(2).toInt(16)
                if (t.isEmpty()) null else if (mid % 32 == 0) maskOf(t.keys, mid)?.let { listOf(0x46, mid) + it }
                else t[mid]?.let { l -> listOf(0x46) + l.flatMap { tid -> listOf(mid, tid, 0x24, 0, tid, 0, 0, 1, 0) } }
            }
            c.startsWith("02") -> if (u !== car.units[0] || none || u.stored.isEmpty()) null else {
                val p = c.substring(2, 4).toInt(16)
                val d = if (p % 32 == 0) maskOf(u.pids.keys - 0x01 + 0x02, p) else if (p == 2) listOf(u.stored[0] shr 8, u.stored[0] and 255) else u.pids[p]
                d?.let { listOf(0x42, p, 0) + it }
            }
            c.startsWith("01") -> {
                val pids = c.drop(2).chunked(2).filter { it.length == 2 }.map { it.toInt(16) }
                if (pids.size > 1 && !car.era.can) return null
                val body = pids.flatMap { p -> (if (p % 32 == 0) mask(u, p) else u.pids[p])?.let { listOf(p) + it }.orEmpty() }
                if (body.isEmpty()) null else listOf(0x41) + body
            }
            else -> null
        }
    }

    private fun mask(u: Unit7, base: Int) = maskOf(u.pids.keys, base)

    private fun maskOf(keys: Set<Int>, base: Int): List<Int>? {
        if (base != 0 && keys.none { it > base }) return null
        var m = 0L
        for (i in 1..32) if (base + i in keys || (i == 32 && keys.any { it > base + 32 })) m = m or (1L shl (32 - i))
        return listOf(24, 16, 8, 0).map { ((m shr it) and 255).toInt() }
    }

    private fun physical(c: String): List<Pair<String, List<Int>>> {
        val h = sh!!
        val wide = h.length == 6
        val slow = home == "8" || home == "9"
        if (sp != "MS" && sp != (if (wide) (if (slow) "9" else "7") else if (slow) "8" else "6")) { violations += "$c na $h: vodilo $sp (vozilo $home)"; return emptyList() }
        car.units.firstOrNull { it.tx == h }?.takeIf { sp != "MS" && cea == null }?.let { u ->
            val r = when {
                c == "19020D" -> null
                c.startsWith("2") -> listOf(0x7F, c.take(2).toInt(16), 0x11)
                else -> reply(u, c)
            }
            // podatki motorja (Mode 21/22) – po katalogu znamke
            val s = if (c.startsWith("2")) car.sim?.answer(h, null, c) else null
            return listOfNotNull((s ?: r)?.let { u.rx to it })
        }
        val m = car.modules.firstOrNull { it.m.tx == h && it.m.ecu.ext == cea && (cra == null || cra == it.m.rx) && (it.m.bus == ModuleBus.MS) == (sp == "MS") }
        if (c == "19020D") {
            if (m == null) return emptyList()
            val all = m.codes.flatMap { listOf(it shr 8, it and 255, 0, 0x09) } + m.noise.flatMap { listOf(it shr 8, it and 255, 0, 0x50) }
            val first = if (m.slow) listOf(m.m.rx to listOf(0x7F, 0x19, 0x78)) else emptyList()
            return first + (m.m.rx to listOf(0x59, 2, 0xFF) + all)
        }
        if (sp == "MS" && m == null) return emptyList()
        return listOfNotNull(car.sim?.answer(h, cea, c)?.let { (m?.m?.rx ?: cra ?: if (wide) "18DAF1" + h.substring(2, 4) else "%03X".format(h.toInt(16) + 8)) to it })
    }

    private fun hex(l: List<Int>) = l.joinToString(if (spaces) " " else "") { "%02X".format(it) }

    /** stari protokoli: sporočila do 7 bajtov, brez števila napak in brez oznak okvirov */
    private fun legacy(msgs: List<Pair<String, List<Int>>>): List<String> = msgs.flatMap { (rx, b) ->
        val src = if (rx.endsWith("9")) 0x18 else 0x10
        val parts = when (b[0]) {
            0x43, 0x47 -> b.drop(1).chunked(6).ifEmpty { listOf(emptyList()) }.map { listOf(b[0]) + it + List(6 - it.size) { 0 } }
            0x49 -> (List(3) { 0 } + b.drop(3)).chunked(4).mapIndexed { i, p -> listOf(0x49, 2, i + 1) + p }
            else -> listOf(b)
        }
        parts.map { p -> hex(if (headers) listOf(0x48, 0x6B, src) + p + 0x3C else p) }
    }

    /** CAN: do 7 bajtov ena vrstica, sicer dolžina in oštevilčeni okviri; odgovori več krmilnikov se prepletejo */
    private fun can(msgs: List<Pair<String, List<Int>>>, c: String): List<String> {
        val sep = if (spaces) " " else ""
        val rows = msgs.map { (rx, b) ->
            val head = if (rx.length == 8 && spaces) rx.chunked(2).joinToString(" ") else rx
            if (b.size <= 7) listOf(if (headers) head + sep + hex(listOf(b.size) + b + List(7 - b.size) { pad }) else hex(b))
            else {
                val f = listOf(b.take(6)) + b.drop(6).chunked(7).map { it + List(7 - it.size) { pad } }
                if (headers) f.mapIndexed { i, d -> head + sep + hex((if (i == 0) listOf(0x10 or (b.size shr 8), b.size and 255) else listOf(0x20 or (i % 16))) + d) }
                else listOf("%03X".format(b.size)) + f.mapIndexed { i, d -> "%X:".format(i % 16) + sep + hex(d) }
            }
        }
        // »en odgovor« (0170 1) pomeni en okvir, ne enega krmilnika
        if (c.length % 2 == 1) return rows.flatMap { it.take(if (headers || it.size == 1) 1 else 2) }
        // brez potrditve (ATFCSH) krmilnik z neobičajnim naslovom pošlje le prvi okvir
        val h = sh
        val confirmed = h != null && fcMode == "1" && fc == (if (h.length == 6) cp + h else h)
        if (h != null && !confirmed && msgs.any { (rx, _) -> if (h.length == 6) rx != "18DAF1" + h.substring(2, 4) else rx.toInt(16) != h.toInt(16) + 8 }) return rows.flatMap { it.take(if (headers || it.size == 1) 1 else 2) }
        // izgubljen okvir (motnje, poln medpomnilnik)
        if (car.noisy && !c.startsWith("01") && c != "04" && rows.any { it.size > 1 } && car.rnd.nextInt(3) == 0) {
            val r = rows.filter { it.size > 1 }.random(car.rnd)
            val k = car.rnd.nextInt(if (headers) 1 else 2, r.size.coerceAtLeast(3))
            return rows.flatMap { x -> if (x === r) x.filterIndexed { i, _ -> i != k } else x }
        }
        // 7F .. 78 pride pred pravim odgovorom istega krmilnika
        if (msgs.size == 2 && msgs[0].first == msgs[1].first) return rows.flatten()
        val out = mutableListOf<String>()
        // prva okvira po vrsti, nadaljevanja pa v poljubnem prepletu, kot na pravem vodilu
        val left = rows.map { it.toMutableList() }
        repeat(2) { left.forEach { r -> if (r.isNotEmpty() && (it == 0 || (!headers && r.first().startsWith("0:")))) out += r.removeAt(0) } }
        while (left.any { it.isNotEmpty() }) out += left.filter { it.isNotEmpty() }.random(car.rnd).removeAt(0)
        return out
    }
}
