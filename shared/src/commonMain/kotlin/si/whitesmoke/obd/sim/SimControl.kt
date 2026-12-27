package si.whitesmoke.obd.sim

import si.whitesmoke.obd.obd.control.ControlFamily

/**
 * Izmišljen krmilnik karoserije, ki pozna ukaze znamke [family] (FS-UPR, za demo in preizkuse). Ukaze sprejme le v odprtem
 * preizkusnem načinu, nastavitve si zapomni.
 */
class SimControl(private val family: ControlFamily?) {
    private val recipes = family?.actions.orEmpty().flatMap { it.recipes }
    /** odprti preizkusni načini: naslov → ukaz, ki ga je odprl */
    val open = mutableMapOf<String, String>()
    /** izvedeni ukazi brez odpiranja in zapiranja */
    val done = mutableListOf<String>()
    val values = family?.settings.orEmpty().associate { it.id to it.options.keys.first() }.toMutableMap()
    /** NRC, s katerim krmilnik zavrne vsak ukaz, ali null */
    var refuse: Int? = null
    /** zapis potrdi, vrednosti pa ne spremeni */
    var ignoreWrites = false
    var silent = false
    /** ukazi, ki jih ta krmilnik ne pozna (NRC 31) */
    val unknown = mutableSetOf<String>()
    /** krmilnik brez [si.whitesmoke.obd.obd.control.ControlRecipe.retry] ukaz zavrne z NRC 7F */
    var session = false
    /** razširjeni naslovi krmilnikov, ki jih avto nima */
    val missing = mutableSetOf<String>()

    /** izmišljeni kodirni zapisi: naslov → številka dela, zapis, šifra delavnice in koraki prijave */
    class CodedUnit(var part: String, var record: IntArray) { val workshop = listOf(0x00, 0x01, 0x02, 0x03, 0x04, 0x05); var login = 0 }
    val units = if (family != ControlFamily.VAG) mutableMapOf() else mutableMapOf(
        "714" to CodedUnit("5G1920000X", intArrayOf(0x27, 0x20, 0x0A, 0x00, 0x05, 0x20, 0x08, 0x00, 0x48, 0x08, 0x00, 0x21, 0x14, 0x00)),
        "746" to CodedUnit("5G0907044X", intArrayOf(0x00, 0x10, 0x02, 0x00, 0x21, 0x00, 0x00, 0x14, 0x05, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x10)),
        "773" to CodedUnit("5Q0035840X", IntArray(26) { if (it == 24) 0x06 else 0x01 }),
    )

    private fun coding(h: String, cmd: String): List<Int>? {
        val u = units[h] ?: return null
        val b = cmd.chunked(2).map { it.toInt(16) }
        fun no(nrc: Int) = listOf(0x7F, b[0], nrc)
        return when {
            cmd == "22F187" -> listOf(0x62, 0xF1, 0x87) + u.part.padEnd(11).map { it.code }
            cmd == "22F1A5" -> listOf(0x62, 0xF1, 0xA5) + u.workshop
            cmd == "220600" -> listOf(0x62) + b.drop(1) + u.record.toList()
            cmd == "1003" || cmd == "1001" -> { if (cmd == "1003") open[h] = cmd else open -= h; u.login = 0; listOf(0x50, b[1], 0, 0x32, 1, 0xF4) }
            !cmd.startsWith("2E") -> null
            refuse != null -> no(refuse!!)
            open[h] != "1003" -> no(0x7F)
            cmd.startsWith("2EF198") && b.drop(3) == u.workshop -> { u.login = 1; listOf(0x6E, 0xF1, 0x98) }
            cmd.startsWith("2EF199") && b.size == 6 && u.login == 1 -> { u.login = 2; listOf(0x6E, 0xF1, 0x99) }
            cmd.startsWith("2E0600") && b.size == 3 + u.record.size -> if (u.login != 2) no(0x24) else {
                done += cmd
                if (!ignoreWrites) u.record = b.drop(3).toIntArray()
                listOf(0x7F, 0x2E, 0x78) + listOf(0x6E, b[1], b[2])
            }
            else -> no(0x31)
        }
    }

    fun answer(h: String, ext: String?, cmd: String): List<Int>? {
        val f = family ?: return null
        if (silent) return null
        coding(h, cmd)?.let { return it }
        val service = cmd.take(2).toIntOrNull(16) ?: return null
        val b = cmd.chunked(2).map { it.toInt(16) }
        if (ext in missing) return null
        val mine = recipes.filter { it.ecu.header == h && it.ecu.ext == ext }
        val settings = f.settings.filter { it.ecu.header == h }
        settings.firstOrNull { it.read == cmd }?.let { return listOf(service + 0x40) + b.drop(1) + values.getValue(it.id) }
        if (mine.any { it.probe == cmd }) return listOf(0x62) + b.drop(1) + 0
        if (mine.any { it.open == cmd } || settings.any { it.open == cmd }) { open[h] = cmd; return listOf(service + 0x40) + b.drop(1) }
        if (session && mine.any { it.retry == cmd }) { open[h] = cmd; return listOf(service + 0x40) + b.drop(1) }
        if (session && cmd == "1001") { open -= h; return listOf(service + 0x40) + b.drop(1) }
        if (mine.any { it.close == cmd } || settings.any { it.close == cmd }) { open -= h; return listOf(service + 0x40) + b.drop(1) }
        val setting = settings.firstOrNull { s -> s.options.keys.any { s.command(it) == cmd } }
        val recipe = mine.firstOrNull { cmd in it.on || cmd in it.off }
        if (setting == null && recipe == null) return null
        refuse?.let { return listOf(0x7F, service, it) }
        if (cmd in unknown) return listOf(0x7F, service, 0x31)
        if (session && recipe?.retry != null && open[h] != recipe.retry) return listOf(0x7F, service, 0x7F)
        if (recipe?.retry == null && open[h] != (setting?.open ?: recipe?.open)) return listOf(0x7F, service, 0x7F)
        done += cmd
        if (setting != null && !ignoreWrites) values[setting.id] = b.last()
        return listOf(service + 0x40) + b.drop(1).take(2)
    }
}
