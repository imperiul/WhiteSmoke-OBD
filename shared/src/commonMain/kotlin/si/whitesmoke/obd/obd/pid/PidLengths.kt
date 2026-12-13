package si.whitesmoke.obd.obd.pid

import si.whitesmoke.obd.obd.elm.ElmResponseParser
import si.whitesmoke.obd.platform.hex

/**
 * Več vrednosti v eni poizvedbi (FS-ELM-08): vozila CAN na »010C0D05« odgovorijo z vsemi tremi hkrati. Uporabi se le
 * pri zmogljivih adapterjih (čip STN, npr. OBDLink MX+). Za razčlenitev mora biti dolžina vsakega PID znana, zato se
 * združujejo samo PID-i iz te tabele (SAE J1979).
 */
object PidBatch {
    /** največ PID-ov v eni poizvedbi (en okvir CAN) */
    const val MAX = 6

    private val lengths: Map<Int, Int> = buildMap {
        put(0x01, 4)
        for (p in listOf(0x04, 0x05, 0x06, 0x07, 0x08, 0x09, 0x0A, 0x0B, 0x0D, 0x0E, 0x0F, 0x11, 0x2C, 0x2D, 0x2E, 0x2F, 0x30,
            0x33, 0x45, 0x46, 0x47, 0x48, 0x49, 0x4A, 0x4B, 0x4C, 0x52, 0x5A, 0x5B, 0x5C, 0x61, 0x62)) put(p, 1)
        for (p in listOf(0x0C, 0x10, 0x1F, 0x21, 0x22, 0x23, 0x31, 0x32, 0x3C, 0x3D, 0x3E, 0x3F, 0x42, 0x43, 0x44, 0x4D, 0x4E,
            0x59, 0x5D, 0x5E, 0x63) + (0x14..0x1B)) put(p, 2)
        for (p in (0x24..0x2B) + (0x34..0x3B) + 0xA6) put(p, 4)
    }

    fun lengthOf(pid: Int): Int? = lengths[pid]

    fun command(pids: List<Int>): String = "01" + pids.joinToString("") { it.hex() }

    /** Razdeli krog branja: zaporedni znani PID-i skupaj, ostali vsak zase. */
    fun group(cycle: List<Int>, max: Int = MAX): List<List<Int>> {
        val (known, single) = cycle.distinct().partition { it in lengths }
        return known.chunked(max) + single.map { listOf(it) }
    }

    /**
     * Strogo razčleni odgovor: 41, nato PID + točno toliko bajtov, kolikor jih ima. null = odgovor ni enoličen (npr.
     * prepleteni okvirji dveh krmilnikov) – tak odgovor se zavrže, vrednosti se preberejo posamično.
     */
    fun parse(lines: List<String>, pids: List<Int>): Map<Int, IntArray>? {
        val multi = lines.any { Regex("^[0-9A-Fa-f]:").containsMatchIn(it.trim()) }
        val answers: List<IntArray> = if (multi) {
            if (lines.count { it.trim().startsWith("0:") } != 1) return null
            val total = lines.firstOrNull { it.trim().length == 3 }?.trim()?.toIntOrNull(16)
            val b = ElmResponseParser.frameBytes(lines)
            listOf(if (total != null && total <= b.size) b.copyOf(total) else b)
        } else lines.map { ElmResponseParser.frameBytes(listOf(it)) }
        val out = mutableMapOf<Int, IntArray>()
        for (b in answers) {
            if (b.isEmpty()) continue
            if (b[0] != 0x41) return null
            var i = 1
            while (i < b.size) {
                val pid = b[i]
                if (pid !in pids) { if (i > 1 && out.isNotEmpty()) break else return null } // polnilo na koncu okvirja
                val n = lengths[pid] ?: return null
                if (i + 1 + n > b.size) return null
                if (pid !in out) out[pid] = b.copyOfRange(i + 1, i + 1 + n)
                i += 1 + n
            }
        }
        return out.takeIf { it.isNotEmpty() }
    }
}
