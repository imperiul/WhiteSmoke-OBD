package si.whitesmoke.obd.obd.elm


/** Izid enega ukaza (FS-ELM-03). */
enum class ElmStatus { OK, NO_DATA, UNABLE_TO_CONNECT, STOPPED, UNKNOWN_COMMAND, BUS_ERROR, TIMEOUT, ERROR }

data class ElmReply(
    val command: String,
    val raw: String,
    val lines: List<String>,
    val status: ElmStatus,
    /** čas od pošiljanja do znaka '>' v ms */
    val elapsedMs: Long,
    /** sredina med pošiljanjem in odgovorom (System.nanoTime) – ocena trenutka meritve */
    val sampleTimeNanos: Long,
) {
    val isOk get() = status == ElmStatus.OK
}

/**
 * Razčlenjevalnik odgovorov ELM327, odporen na slabe klone (FS-ELM-03):
 *  - razdrobljeni paketi se zlepijo, dokler ne pride '>' (to dela Elm327Session),
 *  - odstrani odmev ukaza (če ATE0 ni prijel), vrstice SEARCHING..., BUS INIT: ...OK,
 *  - prepozna NO DATA, UNABLE TO CONNECT, STOPPED, ?, CAN/BUS ERROR,
 *  - presledke in glave odstrani pri izvlečenju podatkov (če ATS0/ATH0 ni prijel).
 */
object ElmResponseParser {

    private val noise = listOf("SEARCHING", "BUS INIT", "OK")

    fun parse(command: String, raw: String, elapsedMs: Long, sampleTimeNanos: Long, timedOut: Boolean): ElmReply {
        val cmdNorm = CommandPolicy.normalize(command)
        val all = raw.replace(">", "")
            .split('\r', '\n')
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .map { it.replace(Regex("^BUS INIT:?\\s*\\.*\\s*OK", RegexOption.IGNORE_CASE), "").trim() }
            .filter { it.isNotEmpty() }
            // odmev ukaza (ATE0 na klonu ni prijel)
            .filter { CommandPolicy.normalize(it) != cmdNorm }

        val upper = all.map { it.uppercase() }
        val status = when {
            upper.any { it == "?" } -> ElmStatus.UNKNOWN_COMMAND
            upper.any { it.contains("UNABLE TO CONNECT") } -> ElmStatus.UNABLE_TO_CONNECT
            upper.any { it.contains("NO DATA") } -> ElmStatus.NO_DATA
            upper.any { it.contains("STOPPED") } -> ElmStatus.STOPPED
            upper.any { it.contains("CAN ERROR") || it.contains("BUS ERROR") || it.contains("BUS BUSY") ||
                it.contains("DATA ERROR") || it.contains("FB ERROR") || it.contains("BUFFER FULL") } -> ElmStatus.BUS_ERROR
            upper.any { it == "ERROR" || it.startsWith("ERR") } -> ElmStatus.ERROR
            timedOut && all.isEmpty() -> ElmStatus.TIMEOUT
            else -> ElmStatus.OK
        }
        val dataLines = all.filter { line ->
            val u = line.uppercase()
            noise.none { u.startsWith(it) } || (u == "OK" && (cmdNorm.startsWith("AT") || cmdNorm.startsWith("ST")))
        }
        return ElmReply(command, raw, dataLines, status, elapsedMs, sampleTimeNanos)
    }

    /**
     * Iz odgovora Mode 01 izvleče podatkovne bajte za [pid] (brez "41 PID").
     * Deluje s presledki ali brez, z glavami CAN (7E8 …), 29-bitnimi glavami in več krmilniki (vrne prvega).
     */
    fun extractMode01(lines: List<String>, pid: Int): IntArray? = extractAll(lines, 0x41, pid).firstOrNull()

    /**
     * Vsi odgovori (več krmilnikov) za Mode/PID. Daljši odgovori (npr. PID 70, 75, 78, 7A) pridejo na CAN v več okvirih in se
     * najprej sestavijo. Začetek »41 PID« se išče le na začetku vrstice ali takoj za glavo – enaka bajta med podatki nista odgovor.
     */
    fun extractAll(lines: List<String>, responseMode: Int, pid: Int): List<IntArray> {
        val multi = lines.mapNotNull(::frame).any { it.index != null }
        val rows = if (multi) messages(lines, responseMode - 0x40, isCan = true).list.map { it.toList() } else lines.mapNotNull { l ->
            val hex = l.uppercase().replace(" ", "")
            // 11-bitna glava ima 3 znake (7E8); ostale glave so celi bajti
            if (hex.isHex()) hexBytes(if (hex.length % 2 == 1) hex.drop(3) else hex) else null
        }
        return rows.mapNotNull { b ->
            val at = (0..HEADER_BYTES).firstOrNull { b.getOrNull(it) == responseMode && b.getOrNull(it + 1) == pid } ?: return@mapNotNull null
            b.drop(at + 2).toIntArray()
        }
    }

    /** najdaljša glava: 4 bajti (29 bitov) in bajt PCI */
    private const val HEADER_BYTES = 5

    /** Ena vrstica odgovora: [index] = zaporedna številka okvira (»1:« ali PCI 2x), [total] = napovedana dolžina. */
    private class Frame(val source: String, val index: Int?, val total: Int?, val data: List<Int>)

    private fun hexBytes(h: String) = h.chunked(2).filter { it.length == 2 }.map { it.toInt(16) }

    private fun frame(raw: String): Frame? {
        val u = raw.trim().uppercase()
        val index = if (u.getOrNull(1) == ':') u[0].digitToIntOrNull(16) else null
        val hex = (if (index != null) u.drop(2) else u).replace(" ", "")
        if (!hex.isHex()) return null
        if (hex.length == 3) return Frame("", null, hex.toInt(16), emptyList())
        if (index != null) return Frame("", index, null, hexBytes(hex))
        // glave so ostale vklopljene (ATH0 na klonu ni prijel): 7E8 … ali 29 bitov (18DAF110, 17FE0076, 142AF1xx …), nato bajt PCI;
        // odgovor brez glave se nikoli ne začne z 1x (storitev je 41 ali več)
        val head = if (hex.length % 2 == 1) 3 else if (hex[0] == '1' && hex.length > 10) 8 else return Frame("", null, null, hexBytes(hex))
        val src = hex.take(head)
        val b = hexBytes(hex.drop(head))
        val pci = b.firstOrNull() ?: return null
        return when {
            pci in 1..7 && b.size > pci -> Frame(src, null, null, b.subList(1, pci + 1))
            pci shr 4 == 1 && b.size > 2 -> Frame(src, 0, ((pci and 0xF) shl 8) or b[1], b.drop(2))
            pci shr 4 == 2 -> Frame(src, pci and 0xF, null, b.drop(1))
            else -> Frame(src, null, null, b)
        }
    }

    /**
     * Bajti večokvirnega odgovora (Mode 06, 09, 19, 21, 22): odstrani predpone »0:«, vrstico z dolžino (3 znaki, npr. »014«),
     * glave in bajte PCI, ostalo zlepi. Pri odgovoru enega krmilnika se sestavi le neprekinjeno zaporedje okvirov do
     * napovedane dolžine: za izgubljenim okvirom bi bili podatki zamaknjeni in bi dali izmišljene vrednosti ali kode,
     * polnilni bajti zadnjega okvira (AA, 55) pa niso podatki.
     */
    fun frameBytes(lines: List<String>): IntArray {
        val frames = lines.mapNotNull(::frame)
        val out = mutableListOf<Int>()
        for (g in frames.groupBy { it.source }.values) {
            val totals = g.mapNotNull { it.total }
            if (totals.size > 1) { g.forEach { out += it.data }; continue } // prepleteni odgovori več krmilnikov
            g.filter { it.index == null }.forEach { out += it.data }
            val whole = mutableListOf<Int>()
            var next = 0
            for (f in g) { val i = f.index ?: continue; if (i != next % 16) break; whole += f.data; next++ }
            out += totals.firstOrNull()?.let { whole.take(it) } ?: whole
        }
        return out.toIntArray()
    }

    /** Ali večokvirnemu odgovoru manjka del (izgubljen okvir, poln medpomnilnik adapterja). */
    fun isCutShort(lines: List<String>): Boolean = messages(lines, 0, isCan = true).cut

    /**
     * Odgovor, razdeljen po krmilnikih: vsako sporočilo se začne z bajtom storitve ([messages]). [mixed] = večokvirni
     * odgovori več krmilnikov so se prepletli in brez glav ni znano, čigav je kateri del; [single] = koliko krmilnikov je odgovorilo v enem okviru,
     * [cut] = del se je izgubil.
     */
    class Messages(val list: List<IntArray>, val mixed: Int, val single: Int, val cut: Boolean, val refused: Boolean) {
        val complete: Boolean get() = mixed == 0 && !cut
    }

    /**
     * Razdeli odgovor na ukaz načina [mode] (npr. 0x03) na sporočila posameznih krmilnikov (FS-ELM-11). Na starejših protokolih
     * ([isCan] = false) je vsaka vrstica svoje sporočilo, z glavo (3 ali 4 bajti) in vsoto, če glave niso izklopljene.
     * Pri prepletenih odgovorih so v [Messages.list] le prvi deli, ki so zanesljivi.
     */
    fun messages(lines: List<String>, mode: Int, isCan: Boolean): Messages {
        val service = mode + 0x40
        val all = mutableListOf<List<Int>>()
        var mixed = 0
        var single = 0
        var cut = false
        if (!isCan) {
            for (l in lines) {
                val h = l.uppercase().replace(" ", "")
                if (!h.isHex()) continue
                val b = hexBytes(h)
                val at = listOf(0, 3, 4).firstOrNull { b.getOrNull(it) == service || (b.getOrNull(it) == 0x7F && b.getOrNull(it + 1) == mode) } ?: continue
                all += if (at == 0) b else b.subList(at, b.size - 1)
            }
        } else for (g in lines.mapNotNull(::frame).groupBy { it.source }.values) {
            g.filter { it.index == null && it.total == null }.forEach { all += it.data; if (it.data.firstOrNull() == service) single++ }
            val totals = g.mapNotNull { it.total }
            val rest = g.filter { it.index != null }
            if (rest.isEmpty()) { if (totals.isNotEmpty()) cut = true; continue }
            if (totals.size > 1 || rest.count { it.index == 0 && it.total == null } > 1) {
                val first = rest.filter { it.index == 0 }
                // več krmilnikov je poslalo povsem enak odgovor (npr. isti VIN): vsak okvir prispe tolikokrat, kolikor jih je
                val same = rest.groupBy { it.index }
                if (totals.distinct().size == 1 && totals[0] <= 6 + 7 * 15 && same.values.all { f -> f.size == totals.size && f.all { it.data == f[0].data } } &&
                    same.keys.filterNotNull().sorted() == (0 until same.size).toList() && same.values.sumOf { it[0].data.size } >= totals[0]) {
                    all += same.entries.sortedBy { it.key }.flatMap { it.value[0].data }.take(totals[0])
                    continue
                }
                // isti krmilnik (z glavami) več sporočil ne preplete; brez glav je znan le prvi okvir vsakega
                mixed += maxOf(totals.size, first.size)
                all += first.map { it.data }
                continue
            }
            val total = totals.firstOrNull()
            val whole = mutableListOf<Int>()
            var next = 0
            for (f in rest) { if (f.index != next % 16) break; whole += f.data; next++ }
            if (total != null && whole.size < total) cut = true
            all += total?.let { whole.take(it) } ?: whole
        }
        return Messages(
            all.filter { it.firstOrNull() == service }.map { it.toIntArray() }, mixed, single, cut,
            refused = all.any { it.size >= 2 && it[0] == 0x7F && it[1] == mode },
        )
    }

    private fun String.isHex() = isNotEmpty() && all { it in '0'..'9' || it in 'A'..'F' }
}
