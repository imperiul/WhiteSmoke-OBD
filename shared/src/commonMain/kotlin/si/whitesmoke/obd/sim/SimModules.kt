package si.whitesmoke.obd.sim

/**
 * Izmišljeni krmilniki drugih znamk za demo in preizkuse (FS-MOD): kateri odgovorijo na branje napak (19020D / 03) in
 * s katerimi kodami. Pri Fordu so instrumentna plošča, karoserija in klima na vodilu MS-CAN – berljivi le, ko je
 * navidezni adapter (s čipom STN) preklopljen nanj. Vse kode so izmišljene.
 */
internal class SimModules(private val car: DemoCar, private val vehicle: VehicleSimulator) {

    /** krmilnik → kode (pari bajtov) ali null = se odzove, a branja napak ne pozna (7F 19 11) */
    private fun hs(): Map<String, List<Pair<Int, Int>>?> = when (car) {
        DemoCar.PETROL -> mapOf("7E1" to emptyList(), "713" to listOf(0x40 to 0x35), "715" to emptyList(), "714" to emptyList(),
            "710" to emptyList(), "746" to null)
        DemoCar.FORD_DIESEL -> mapOf("7E1" to emptyList(), "760" to listOf(0xC1 to 0x00), "737" to emptyList(), "730" to emptyList())
        DemoCar.EV, DemoCar.HYUNDAI_HYBRID -> mapOf("7D1" to emptyList(), "7D2" to emptyList(), "7C6" to emptyList(), "7A0" to emptyList())
        DemoCar.RENAULT_EV, DemoCar.LPG -> mapOf("740" to emptyList(), "752" to emptyList(), "743" to listOf(0x91 to 0x30), "745" to emptyList())
        else -> emptyMap()
    }

    private fun ms(): Map<String, List<Pair<Int, Int>>?> = when (car) {
        DemoCar.FORD_DIESEL -> mapOf("720" to emptyList(), "726" to listOf(0x91 to 0x17), "733" to emptyList())
        else -> emptyMap()
    }

    /** Odgovor (bajti) ali null, če krmilnika [header] ni ali ukaz ni branje napak. */
    fun answer(header: String, cmd: String, onMs: Boolean): List<Int>? {
        if (cmd != "19020D" && cmd != "03") return null
        if (!onMs && header == "7E0") {
            val codes = vehicle.storedCodes
            return if (cmd == "03") listOf(0x43, codes.size) + codes.flatMap { listOf(it.first, it.second) }
            else listOf(0x59, 0x02, 0xFF) + codes.flatMap { listOf(it.first, it.second, 0x00, 0x09) }
        }
        val map = if (onMs) ms() else hs()
        if (header !in map) return null
        val codes = map[header] ?: return listOf(0x7F, 0x19, 0x11)
        if (cmd == "03") return listOf(0x7F, 0x03, 0x11)
        return listOf(0x59, 0x02, 0xFF) + codes.flatMap { listOf(it.first, it.second, 0x00, 0x09) }
    }
}
