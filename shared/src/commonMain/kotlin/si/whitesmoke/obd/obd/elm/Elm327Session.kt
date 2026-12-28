package si.whitesmoke.obd.obd.elm

import kotlin.concurrent.Volatile
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import si.whitesmoke.obd.i18n.tr
import si.whitesmoke.obd.obd.transport.ObdTransport
import si.whitesmoke.obd.platform.hex
import si.whitesmoke.obd.platform.latin1
import si.whitesmoke.obd.platform.nanoTime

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

    /** zadnji poslani ukaz še ni dobil '>' (iztekel čas ali prekinjeno čakanje) */
    private var awaitingPrompt = false

    /**
     * Trenutno izbrani krmilnik (ATSH): null = privzeto (7DF). Če adapter ukaza ATSH ne potrdi z OK, je naslov
     * neznan ([UNKNOWN_HEADER]) in CommandPolicy dovoli le še nastavitve vmesnika, dokler se ne vrne na 7DF ali ATZ.
     */
    @Volatile var header: String? = null
        private set

    /** Razširjeni naslov (ATCEA), ki loči krmilnike na istem naslovu; nepotrjen je neznan. */
    @Volatile private var ext: String? = null

    /** število zavrženih zaostalih odgovorov (diagnostika) */
    @Volatile var resyncCount = 0L
        private set

    suspend fun execute(command: String, timeoutMs: Long, permit: WritePermit? = null): ElmReply = mutex.withLock {
        CommandPolicy.requireAllowed(command, permit, header, ext)
        if (awaitingPrompt) absorbLatePrompt()
        // zavrzi zaostale bajte prejšnjega odgovora
        // (omejeno, da adapter, ki neprestano pošilja, ne zaklene vrste)
        var drained = 0
        while (drained < MAX_DRAIN_CHUNKS && transport.readChunk(0) != null) drained++

        val expected = expectedHeader(command)
        val start = nanoTime()
        awaitingPrompt = true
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
                log(tr("$command: odgovor daljši od $MAX_REPLY_CHARS znakov – zavržen", "$command: reply longer than $MAX_REPLY_CHARS characters – discarded"))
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
                    log("$command: " + tr("zavržen zaostal odgovor", "late reply discarded") + " »${seg.trim().replace(Regex("\\s+"), " ").take(40)}«")
                    continue
                }
                segment = seg
                awaitingPrompt = false
                break
            }
        }
        val end = nanoTime()
        val reply = ElmResponseParser.parse(
            command, segment ?: sb.toString(), (end - start) / 1_000_000, start + (end - start) / 2, timedOut,
        )
        trackHeader(command, reply)
        stats.record(reply)
        log("$command → ${reply.lines.joinToString(" | ").ifEmpty { reply.status.name }} (${reply.elapsedMs} ms)")
        reply
    }

    private fun trackHeader(command: String, reply: ElmReply) {
        val c = CommandPolicy.normalize(command)
        when {
            c == "ATZ" -> { header = null; ext = null } // ponastavitev vrne privzeti naslov
            c.startsWith("ATSH") -> {
                val h = c.removePrefix("ATSH")
                val ok = reply.status == ElmStatus.OK && reply.lines.any { it.trim().equals("OK", true) }
                header = if (!ok) UNKNOWN_HEADER else if (h == CommandPolicy.DEFAULT_HEADER || h == CommandPolicy.DEFAULT_HEADER_29) null else h
            }
            c.startsWith("ATCEA") -> ext = if (reply.lines.any { it.trim().equals("OK", true) }) c.removePrefix("ATCEA").ifEmpty { null } else if (reply.status == ElmStatus.UNKNOWN_COMMAND) null else UNKNOWN_HEADER
            // nepotrjena prednost 29-bitnega naslova: naslov bi bil drug, kot mislimo
            c.startsWith("ATCP") -> if (reply.status != ElmStatus.OK || reply.lines.none { it.trim().equals("OK", true) }) header = UNKNOWN_HEADER
        }
    }

    /** Po izteku časa: počakaj na zapozneli '>' (največ [LATE_PROMPT_WAIT_MS]) in odgovor zavrzi. */
    private suspend fun absorbLatePrompt() {
        val deadline = nanoTime() + LATE_PROMPT_WAIT_MS * 1_000_000
        while (true) {
            val remainingMs = (deadline - nanoTime()) / 1_000_000
            if (remainingMs <= 0) break
            val chunk = transport.readChunk(remainingMs) ?: break
            if ('>' in chunk.latin1()) break
        }
        awaitingPrompt = false
    }

    companion object {
        const val LATE_PROMPT_WAIT_MS = 1_500L

        /** naslov ni znan (ATSH ni bil potrjen) – dovoljene so le nastavitve vmesnika */
        const val UNKNOWN_HEADER = "?"

        /** Največja dolžina enega odgovora adapterja (najdaljši pravi odgovori so nekaj sto znakov). */
        const val MAX_REPLY_CHARS = 16_384

        /** Največ kosov, zavrženih pred ukazom (zaostali bajti). */
        const val MAX_DRAIN_CHUNKS = 256

        /**
         * Pričakovana glava odgovora: 010C → "410C", 0902 → "4902", 03 → "43". Za AT ukaze null (brez preverjanja).
         */
        fun expectedHeader(command: String): String? {
            val c = CommandPolicy.payload(CommandPolicy.normalize(command))
            if (c.startsWith("AT") || c.startsWith("ST") || c.length < 2) return null
            val mode = c.substring(0, 2).toIntOrNull(16) ?: return null
            val head = (mode + 0x40).hex()
            return when (mode) {
                0x01, 0x02, 0x09, 0x19, 0x21 -> if (c.length >= 4) head + c.substring(2, 4) else head
                0x22 -> if (c.length >= 6) head + c.substring(2) else head
                else -> head
            }
        }

        /** Ali odgovor (do '>') spada k ukazu: vsebuje pričakovano glavo ali je sporočilo stanja (NO DATA, ?, …). */
        fun belongsTo(segment: String, expected: String): Boolean {
            val u = segment.uppercase()
            val hex = u.replace(Regex("[^0-9A-F]"), "")
            if (hex.contains(expected)) return true
            // več identifikatorjev v eni poizvedbi (62 + prvi + drugi …): krmilnik sme izpustiti tiste, ki jih ne pozna
            if (expected.startsWith("62") && expected.length > 6 && expected.drop(2).chunked(4).any { hex.contains("62$it") }) return true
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
