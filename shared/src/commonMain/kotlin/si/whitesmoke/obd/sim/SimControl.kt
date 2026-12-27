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

    fun answer(h: String, ext: String?, cmd: String): List<Int>? {
        val f = family ?: return null
        if (silent) return null
        val service = cmd.take(2).toIntOrNull(16) ?: return null
        val b = cmd.chunked(2).map { it.toInt(16) }
        val mine = recipes.filter { it.ecu.header == h && it.ecu.ext == ext }
        val settings = f.settings.filter { it.ecu.header == h }
        settings.firstOrNull { it.read == cmd }?.let { return listOf(service + 0x40) + b.drop(1) + values.getValue(it.id) }
        if (mine.any { it.open == cmd } || settings.any { it.open == cmd }) { open[h] = cmd; return listOf(service + 0x40) + b.drop(1) }
        if (mine.any { it.close == cmd } || settings.any { it.close == cmd }) { open -= h; return listOf(service + 0x40) + b.drop(1) }
        val setting = settings.firstOrNull { s -> s.options.keys.any { s.command(it) == cmd } }
        val recipe = mine.firstOrNull { cmd in it.on || cmd in it.off }
        if (setting == null && recipe == null) return null
        refuse?.let { return listOf(0x7F, service, it) }
        if (open[h] != (setting?.open ?: recipe?.open)) return listOf(0x7F, service, 0x7F)
        done += cmd
        if (setting != null && !ignoreWrites) values[setting.id] = b.last()
        return listOf(service + 0x40) + b.drop(1).take(2)
    }
}
