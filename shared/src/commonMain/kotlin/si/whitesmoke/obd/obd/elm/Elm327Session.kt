package si.whitesmoke.obd.obd.elm


import kotlin.concurrent.Volatile
import si.whitesmoke.obd.platform.hex
import si.whitesmoke.obd.platform.latin1
import si.whitesmoke.obd.platform.nanoTime

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import si.whitesmoke.obd.obd.transport.ObdTransport

/**
 * Strogo zaporedna vrsta ukazov (FS-ELM-02): naslednji ukaz gre šele, ko pride '>' ali poteče čas.
 * Mutex zagotavlja, da nikoli ne pošljemo dveh ukazov hkrati, tudi če jih zahteva več delov aplikacije.
 *
 * Usklajevanje (FS-ELM-07, preizkus v vozilu 7. 12. 2026): če odgovor pride šele po izteku časa, bi ga sicer prebrali
 * kot odgovor NASLEDNJEGA ukaza – od tam naprej bi bil vsak odgovor zamaknjen za enega in nobena vrednost se ne bi
 * več osvežila. Zato:
 *  1. po izteku časa pred naslednjim ukazom počakamo na zapoznel '>' in ta odgovor zavržemo,
 *  2. odgovor na poizvedbo vozila (Mode 01/03/07/09/0A) mora vsebovati pričakovano glavo (npr. 41 0C za 010C);
 *     tuj (zaostal) odgovor se zavrže in čakamo naprej na pravega.
 */
class Elm327Session(
    private val transport: ObdTransport,
    val stats: LinkStats = LinkStats(),
    private val log: (String) -> Unit = {},
) {
    private val mutex = Mutex()

    /** koliko poslanih ukazov še ni dobilo '>' (iztekel čas) */
    private var missingPrompts = 0

    /** število zavrženih zaostalih odgovorov (diagnostika) */
    @Volatile var resyncCount = 0L
        private set

    suspend fun execute(command: String, timeoutMs: Long, permit: ClearPermit? = null): ElmReply = mutex.withLock {
        CommandPolicy.requireAllowed(command, permit)
        if (missingPrompts > 0) absorbLatePrompts()
        // zavrzi zaostale bajte prejšnjega odgovora
        // (omejeno, da adapter, ki neprestano pošilja, ne zaklene vrste)
        var drained = 0
        while (drained < MAX_DRAIN_CHUNKS && transport.readChunk(0) != null) drained++

        val expected = expectedHeader(command)
        val start = nanoTime()
        transport.write((command + "\r").encodeToByteArray())
        val sb = StringBuilder()
        val deadline = start + timeoutMs * 1_000_000
        var timedOut = false
        var segment: String? = null
        while (segment == null) {
            val remainingMs = (deadline - nanoTime()) / 1_000_000
            if (remainingMs <= 0) { timedOut = true; break }
            val chunk = transport.readChunk(remainingMs) ?: run { timedOut = true; null } ?: break
            sb.append(chunk.latin1())
            if (sb.length > MAX_REPLY_CHARS) {
                // nesmiselno dolg odgovor (pokvarjen ali tuj adapter) – zavrzi, ne kopiči v pomnilniku
                log("$command: odgovor daljši od $MAX_REPLY_CHARS znakov – zavržen")
                sb.clear()
                timedOut = true
                break
            }
            while (true) {
                val p = sb.indexOf(">")
                if (p < 0) break
                val seg = sb.substring(0, p)
                sb.deleteRange(0, p + 1)
                if (expected != null && !belongsTo(seg, expected)) {
                    resyncCount++
                    log("$command: zavržen zaostal odgovor »${seg.trim().replace(Regex("\\s+"), " ").take(40)}«")
                    continue
                }
                segment = seg
                break
            }
        }
        if (timedOut) missingPrompts++
        val end = nanoTime()
        val reply = ElmResponseParser.parse(
            command, segment ?: sb.toString(), (end - start) / 1_000_000, start + (end - start) / 2, timedOut,
        )
        stats.record(reply)
        log("$command → ${reply.lines.joinToString(" | ").ifEmpty { reply.status.name }} (${reply.elapsedMs} ms)")
        reply
    }

    /** Po izteku časa: počakaj na zapoznele '>' (največ [LATE_PROMPT_WAIT_MS]) in jih zavrzi. */
    private suspend fun absorbLatePrompts() {
        val deadline = nanoTime() + LATE_PROMPT_WAIT_MS * 1_000_000
        while (missingPrompts > 0) {
            val remainingMs = (deadline - nanoTime()) / 1_000_000
            if (remainingMs <= 0) break
            val chunk = transport.readChunk(remainingMs) ?: break
            missingPrompts -= chunk.latin1().count { it == '>' }
        }
        missingPrompts = 0
    }

    companion object {
        const val LATE_PROMPT_WAIT_MS = 1_500L

        /** Največja dolžina enega odgovora adapterja (najdaljši pravi odgovori so nekaj sto znakov). */
        const val MAX_REPLY_CHARS = 16_384

        /** Največ kosov, zavrženih pred ukazom (zaostali bajti). */
        const val MAX_DRAIN_CHUNKS = 256

        /**
         * Pričakovana glava odgovora: 010C → "410C", 0902 → "4902", 03 → "43". Za AT ukaze null (brez preverjanja).
         */
        fun expectedHeader(command: String): String? {
            val c = CommandPolicy.normalize(command)
            if (c.startsWith("AT") || c.length < 2) return null
            val mode = c.substring(0, 2).toIntOrNull(16) ?: return null
            val head = (mode + 0x40).hex()
            return when (mode) {
                0x01, 0x02, 0x09 -> if (c.length >= 4) head + c.substring(2, 4) else head
                else -> head
            }
        }

        /** Ali odgovor (do '>') spada k ukazu: vsebuje pričakovano glavo ali je sporočilo stanja (NO DATA, ?, …). */
        fun belongsTo(segment: String, expected: String): Boolean {
            val u = segment.uppercase()
            val hex = u.replace(Regex("[^0-9A-F]"), "")
            if (hex.contains(expected)) return true
            // zavrnitev krmilnika (7F + mode + razlog), npr. 7F 04 22 = pogoji niso izpolnjeni
            val mode = expected.take(2).toIntOrNull(16)?.minus(0x40)
            if (mode != null && mode >= 0 && hex.contains("7F" + mode.hex())) return true
            return STATUS_WORDS.any { u.contains(it) } || u.lines().any { it.trim() == "?" }
        }

        private val STATUS_WORDS = listOf(
            "NO DATA", "UNABLE TO CONNECT", "STOPPED", "ERROR", "BUS BUSY", "BUFFER FULL", "CAN ERROR",
        )
    }
}
