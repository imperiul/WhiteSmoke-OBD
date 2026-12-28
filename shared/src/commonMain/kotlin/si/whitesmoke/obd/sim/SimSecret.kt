package si.whitesmoke.obd.sim

/**
 * Izmišljen krmilnik z neobjavljenimi podatki (FS-ISK, za preizkuse in demo): 22 2A00 = stikala (bit 6 = okno odprto), 2A01 = števec,
 * ki teče sam, 2A02 = besedilo z delom VIN, 2A03 = zaklenjeno, 2A04 = stalna vrednost. [auto] = okno se samo odpre in zapre v ritmu primerjave.
 */
class SimSecret(val unit: String = "7E0", private val auto: Boolean = false) {
    var windowOpen = false
    /** krmilnik utihne (izključen kontakt) */
    var silent = false
    /** na neznano ne odgovori nič namesto »ne poznam« */
    var ignoresUnknown = false
    val asked = mutableListOf<String>()
    /** na več identifikatorjev hkrati pove, kar pozna (sicer jih zavrne kot napačno dolžino) */
    var groups = true
    var groupsAsked = 0
    private var counter = 0
    private var reads = 0

    fun answer(h: String, cmd: String): List<Int>? {
        if (h == unit && cmd.startsWith("22") && cmd.length in setOf(10, 14)) {
            groupsAsked++
            val ids = cmd.drop(2).chunked(4)
            asked += ids.map { "22$it" }
            if (silent) return null
            if (!groups) return listOf(0x7F, 0x22, 0x13)
            val known = ids.mapNotNull { reply("22$it") }.filter { it[0] == 0x62 }.flatMap { it.drop(1) }
            return if (known.isNotEmpty()) listOf(0x62) + known else if (ignoresUnknown) null else listOf(0x7F, 0x22, 0x31)
        }
        if (h != unit || !(cmd.startsWith("21") && cmd.length == 4 || cmd.startsWith("22") && cmd.length == 6)) return null
        asked += cmd
        return if (silent) null else reply(cmd)
    }

    private fun reply(cmd: String): List<Int>? {
        if (cmd.startsWith("21")) return listOf(0x7F, 0x21, 0x11)
        val id = cmd.drop(2).toInt(16)
        fun ok(vararg b: Int) = listOf(0x62, id shr 8, id and 0xFF) + b.toList()
        return when (id) {
            0x2A00 -> { reads++; val open = if (auto) reads == 5 else windowOpen; ok(0x11, if (open) 0x43 else 0x03, 0x00) }
            0x2A01 -> { counter++; ok(counter shr 8 and 0xFF, counter and 0xFF) }
            0x2A02 -> listOf(0x62, 0x2A, 0x02) + "WBA00000".map { it.code }
            0x2A03 -> listOf(0x7F, 0x22, 0x33)
            0x2A04 -> ok(0x55)
            else -> if (ignoresUnknown) null else listOf(0x7F, 0x22, 0x31)
        }
    }
}
