package si.whitesmoke.obd.obd.raw

import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.log10
import si.whitesmoke.obd.i18n.L
import si.whitesmoke.obd.obd.ev.HvDecoder
import si.whitesmoke.obd.obd.ev.HvEcu
import si.whitesmoke.obd.platform.concurrentMap

/**
 * Vsi javno znani podatki krmilnikov vseh znamk (FS-VSE-01, zahteva lastnika 27. 12. 2026: »dodaj v zbirko VSE, kar obstaja«).
 * SAMO BRANJE (Mode 21 / 22) z zaprtega seznama [RawTables]. Tu so tudi zapisi, ki niso potrjeni na pravem avtu ali se med modeli
 * razlikujejo – zato je pri vsakem to označeno, vrednosti pa se ne uporabljajo za opozorila in ocene.
 */
enum class RawFamily(val label: String, val makes: List<String>) {
    TOYOTA("Toyota / Lexus", listOf("toyota", "lexus", "scion", "daihatsu")),
    VAG("Volkswagen / Audi / Škoda / SEAT / Porsche", listOf("volkswagen", "vw", "audi", "skoda", "seat", "cupra", "porsche", "bentley", "lamborghini")),
    RENAULT("Renault / Dacia", listOf("renault", "dacia", "alpine")),
    STELLANTIS("Peugeot / Citroën / Opel / Fiat / Jeep", listOf("peugeot", "citroen", "ds", "opel", "vauxhall", "fiat", "abarth", "alfa romeo", "lancia", "maserati", "ferrari", "jeep", "chrysler", "dodge", "ram")),
    FORD("Ford / Lincoln", listOf("ford", "lincoln")),
    HK("Hyundai / Kia / Genesis", listOf("hyundai", "kia", "genesis")),
    BMW("BMW / MINI", listOf("bmw", "mini", "rolls-royce")),
    MERCEDES("Mercedes-Benz", listOf("mercedes-benz", "mercedes")),
    SMART("smart", listOf("smart")),
    NISSAN("Nissan / Infiniti", listOf("nissan", "infiniti", "datsun")),
    MAZDA("Mazda", listOf("mazda")),
    HONDA("Honda / Acura", listOf("honda", "acura")),
    VOLVO("Volvo / Polestar / Lotus", listOf("volvo", "polestar", "lotus", "zeekr")),
    JLR("Jaguar / Land Rover", listOf("jaguar", "land rover", "tata")),
    MITSUBISHI("Mitsubishi", listOf("mitsubishi")),
    SUBARU("Subaru", listOf("subaru")),
    SUZUKI("Suzuki", listOf("suzuki", "maruti")),
    GM("Chevrolet / Cadillac / Buick / GMC", listOf("chevrolet", "cadillac", "buick", "gmc", "pontiac", "holden", "saab")),
    MG("MG / Maxus", listOf("mg", "saic", "maxus")),
    HAVAL("Haval / GWM", listOf("haval", "gwm", "great wall")),
    BYD("BYD", listOf("byd")),
    GAC("GAC", listOf("gac")),
    AIWAYS("Aiways", listOf("aiways")),
    CHANGAN("Changan", listOf("changan")),
    FISKER("Fisker", listOf("fisker")),
    ;

    /** Razbere se šele ob prvi uporabi in le za to znamko. */
    val commands: List<RawCommand> by lazy { RawCatalog.parse(RawTables.data[name].orEmpty() + RawExtra.parts(name)).groupBy { it.ecuKey }.values.flatten() }

    companion object {
        fun of(make: String?): RawFamily? {
            val m = make?.lowercase()?.trim()?.replace('š', 's')?.replace('ë', 'e')?.ifEmpty { null } ?: return null
            return entries.firstOrNull { m in it.makes } ?: entries.firstOrNull { f -> f.makes.any { it.length > 3 && m.startsWith(it) } }
        }
    }
}

/** Ena vrednost v odgovoru. [confirmed] = zapis je v zbirki potrjen; [varies] = pri različnih modelih se računa drugače. */
class RawSignal(
    val bit: Int, val len: Int, private val mul: Double, private val add: Double, private val unitText: String,
    private val signed: Boolean, private val little: Boolean, val confirmed: Boolean, val varies: Boolean,
    private val lo: Double?, private val hi: Double?, private val map: Map<Long, String>?, val label: String,
) {
    /** enota ni znana: številka je le surova vrednost */
    val unitUnknown: Boolean get() = unitText == "?" && map == null
    val unit: String get() = if (unitText == "?" || unitText.startsWith("#")) "" else unitText

    /** decimalke za prikaz */
    val places: Int get() = decimals
    private val decimals = if (mul >= 1) 0 else ceil(-log10(abs(mul)) - 1e-6).toInt().coerceIn(1, 3)

    /** Prebrana vrednost; null = v odgovoru je ni, je označena kot »ni podatka« ali je zunaj območja, ki ga ta zapis pozna. */
    fun read(b: IntArray): Reading? {
        var d = b
        if (little) {
            val from = bit / 8; val n = len / 8
            if (bit % 8 != 0 || len % 8 != 0 || from + n > b.size) return null
            d = b.copyOf().also { for (k in 0 until n) it[from + k] = b[from + n - 1 - k] }
        }
        val r = HvDecoder.raw(d, bit, len, signed) ?: return null
        map?.get(r)?.let { return Reading.Word(L(it, it)) }
        if (unitText.startsWith("#")) return unitText.drop(1).split('|').let { w -> Reading.Word(WORDS.getValue(if (r == 0L) w[0] else w[1])) }
        if (len >= 16 && !signed && r == (1L shl len) - 1) return null
        val v = r * mul + add
        if ((lo != null && v < lo) || (hi != null && v > hi)) return null
        return Reading.Number(v, decimals)
    }

    sealed interface Reading {
        data class Number(val value: Double, val decimals: Int) : Reading
        data class Word(val text: L) : Reading
    }

    private companion object {
        val WORDS = mapOf("on" to L("vklopljeno", "on"), "off" to L("izklopljeno", "off"), "yes" to L("da", "yes"), "no" to L("ne", "no"))
    }
}

class RawCommand(val ecu: HvEcu, val ecuKey: String, val cmd: String, val signals: List<RawSignal>) {
    val key: String = "$ecuKey $cmd"
    val confirmed: Boolean get() = signals.any { it.confirmed }
}

object RawCatalog {
    private fun meanings(s: String) = s.split('|').associate { it.substringBefore('=').toLong() to it.substringAfter('=') }
    private val maps by lazy { RawTables.maps.map(::meanings) }

    private fun ecu(line: String): HvEcu {
        val a = line.removePrefix("=").removeSuffix("*").split('/')
        return HvEcu(a[0], a[1], a[2].ifEmpty { null }, line.endsWith("*"), a[3].ifEmpty { null }, a[4].ifEmpty { null })
    }

    internal fun parse(parts: List<String>): List<RawCommand> {
        val out = ArrayList<RawCommand>()
        for (p in parts) {
            var ecu: HvEcu? = null; var key = ""
            for (line in p.lineSequence()) {
                if (line.startsWith("=")) { ecu = ecu(line); key = line.drop(1); continue }
                val f = line.split(';')
                val signals = f.drop(1).map { signal(it, f[0]) }.filter { standardOk(f[0], it) }
                if (signals.isNotEmpty()) out += RawCommand(ecu ?: continue, key, f[0], signals)
            }
        }
        return out
    }

    /**
     * 22F4xx vrne isto kot standardni PID xx. Pri teh PID prvi bajt pove le, katera tipala obstajajo; zapis v zbirki, ki ga šteje v
     * meritev, je napačen (VW: izpuh 344,6 °C ob izmerjenih 116 °C). Prave vrednosti so že med senzorji.
     */
    private val supportByte = (0x65..0x83) - 0x7F - 0x80 + (0x85..0x8C) + 0x8F + 0x98 + 0x99 + 0x9A + 0x9B + 0x9F
    private fun standardOk(cmd: String, s: RawSignal): Boolean =
        !(cmd.length == 6 && cmd.startsWith("22F4") && cmd.drop(4).toInt(16) in supportByte && s.bit < 8)

    private fun signal(s: String, cmd: String): RawSignal {
        val t = s.split(':', limit = 10)
        // PID 05 je po standardu hladilna tekočina; zbirka ga imenuje »glava motorja«
        val label = if (cmd == "22F405") "Engine coolant temperature" else t[9]
        val flags = t[5]
        return RawSignal(t[0].toInt(), t[1].toInt(), t[2].ifEmpty { "1" }.toDouble(), t[3].ifEmpty { "0" }.toDouble(), if (t[4].isEmpty()) "" else t[4].toIntOrNull()?.let { RawTables.units[it] } ?: t[4],
            's' in flags, 'l' in flags, 'c' in flags, 'v' in flags, t[6].toDoubleOrNull(), t[7].toDoubleOrNull(), t[8].toIntOrNull()?.let { maps[it] } ?: t[8].takeIf { it.isNotEmpty() }?.let(::meanings), label)
    }

    // --- zaprt seznam za CommandPolicy: prebere se le naslov in ukaz, brez razbiranja vrednosti ---
    /** Kje v besedilu zbirke so ukazi enega krmilnika. */
    private class Block(val text: String, val from: Int, val to: Int)
    private class Index(val blocks: Map<String, List<Block>>, val ecus: List<HvEcu>)

    // v pomnilniku ostanejo le mesta v besedilu; ukazi se razberejo šele za krmilnik, ki ga avto res ima
    private val index by lazy {
        val blocks = HashMap<String, MutableList<Block>>(); val ecus = LinkedHashMap<String, HvEcu>()
        for (p in RawTables.data.values.flatten() + RawExtra.data.values) {
            var at = if (p.startsWith("=")) 0 else p.indexOf("\n=") + 1
            while (at < p.length && p[at] == '=') {
                val eol = p.indexOf('\n', at).let { if (it < 0) p.length else it }
                val next = p.indexOf("\n=", eol).let { if (it < 0) p.length else it + 1 }
                val line = p.substring(at, eol)
                blocks.getOrPut(ecus.getOrPut(line) { ecu(line) }.header) { ArrayList(1) } += Block(p, minOf(eol + 1, p.length), next)
                at = next
            }
        }
        Index(blocks, ecus.values.toList())
    }
    private val known = concurrentMap<String, Set<String>>()
    private fun commandsOf(header: String): Set<String>? = index.blocks[header]?.let { blocks ->
        known.getOrPut(header) {
            blocks.flatMapTo(HashSet()) { b -> b.text.substring(b.from, b.to).lineSequence().filter { it.isNotEmpty() }.map { it.substringBefore(';') } }
        }
    }
    fun allows(header: String, command: String): Boolean = commandsOf(header)?.contains(command) == true
    val headers: Set<String> get() = index.blocks.keys
    /** ves seznam (za preizkuse) */
    val allowed: Map<String, Set<String>> get() = headers.associateWith { commandsOf(it)!! }
    val receive: Set<String> by lazy { index.ecus.map { it.rx }.toSet() }
    val flowHeaders: Set<String> by lazy { index.ecus.filter { it.confirm }.map { it.flowId }.toSet() }
    val priorities: Set<String> by lazy { index.ecus.mapNotNull { it.priority }.toSet() }
    val extended: Set<String> by lazy { index.ecus.mapNotNull { it.ext }.toSet() }
    val testers: Set<String> by lazy { index.ecus.mapNotNull { it.tester }.toSet() }
}
