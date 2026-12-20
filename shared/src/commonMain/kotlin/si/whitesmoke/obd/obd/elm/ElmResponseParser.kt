package si.whitesmoke.obd.obd.elm

import si.whitesmoke.obd.platform.hex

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

    /** Vsi odgovori (več krmilnikov) za Mode/PID. */
    fun extractAll(lines: List<String>, responseMode: Int, pid: Int): List<IntArray> {
        val modeHex = responseMode.hex()
        val pidHex = pid.hex()
        val out = mutableListOf<IntArray>()
        for (rawLine in lines) {
            // večokvirni CAN odgovor ima predpono "0:", "1:" – odstrani jo
            val line = rawLine.uppercase().replace(Regex("^[0-9A-F]:\\s*"), "")
            val tokens = line.split(' ').filter { it.isNotEmpty() }
            val bytes: IntArray? = if (tokens.size > 1 && tokens.all { it.length == 2 && it.isHex() }) {
                val idx = indexOfPair(tokens, modeHex, pidHex)
                if (idx >= 0) tokens.drop(idx + 2).map { it.toInt(16) }.toIntArray() else null
            } else {
                val hex = line.replace(" ", "")
                if (!hex.isHex()) null else {
                    val target = modeHex + pidHex
                    // najprej na sodem mestu (brez glav), nato kjer koli (11-bitna glava ima 3 znake)
                    var idx = -1
                    var from = 0
                    while (true) {
                        val i = hex.indexOf(target, from)
                        if (i < 0) break
                        if (i % 2 == 0) { idx = i; break }
                        if (idx < 0) idx = i
                        from = i + 1
                    }
                    if (idx < 0) null else hex.substring(idx + 4).chunked(2).filter { it.length == 2 }
                        .map { it.toInt(16) }.toIntArray()
                }
            }
            if (bytes != null) out += bytes
        }
        return out
    }

    /**
     * Bajti večokvirnega odgovora (Mode 06, Mode 09): odstrani predpone »0:«, vrstico z dolžino (3 znaki, npr. »014«)
     * in 11-bitno glavo (liho število znakov), ostalo zlepi.
     */
    fun frameBytes(lines: List<String>): IntArray {
        val out = mutableListOf<Int>()
        for (raw in lines) {
            var hex = raw.uppercase().replace(Regex("^[0-9A-F]:\\s*"), "").replace(" ", "")
            if (hex.isEmpty() || !hex.isHex() || hex.length == 3) continue
            if (hex.length % 2 == 1) hex = hex.substring(3)
            out += hex.chunked(2).filter { it.length == 2 }.map { it.toInt(16) }
        }
        return out.toIntArray()
    }

    /** Zlepi vse vrstice v en niz bajtov (za Mode 03 in podobno). */
    fun allBytes(lines: List<String>): IntArray {
        val hex = lines.joinToString("") { it.uppercase().replace(Regex("^[0-9A-F]:\\s*"), "").replace(" ", "") }
        if (!hex.isHex()) return IntArray(0)
        return hex.chunked(2).filter { it.length == 2 }.map { it.toInt(16) }.toIntArray()
    }

    private fun indexOfPair(tokens: List<String>, a: String, b: String): Int {
        for (i in 0 until tokens.size - 1) if (tokens[i] == a && tokens[i + 1] == b) return i
        return -1
    }

    private fun String.isHex() = isNotEmpty() && all { it in '0'..'9' || it in 'A'..'F' }
}
