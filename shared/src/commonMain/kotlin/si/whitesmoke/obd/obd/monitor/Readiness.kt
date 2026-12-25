package si.whitesmoke.obd.obd.monitor

import si.whitesmoke.obd.i18n.L

/**
 * Pripravljenost za tehnični pregled (FS-RDY-01; po zgledu Car Scanner / OBD Auto Doctor): PID 0101 (Mode 01,
 * samo branje) pove, ali so samopreverjanja emisijskih sistemov dokončana. Po brisanju napak ali odklopu akumulatorja
 * so »nedokončana«, dokler vozilo ne prevozi ustreznih ciklov – takrat vozilo pogosto ne opravi pregleda emisij.
 */
data class Readiness(val mil: Boolean, val dtcCount: Int, val diesel: Boolean, val monitors: List<Item>) {
    data class Item(val name: L, val complete: Boolean)

    val incomplete get() = monitors.count { !it.complete }

    companion object {
        private val CONTINUOUS = listOf(
            L("Izpadi vžiga", "Misfire"), L("Sistem goriva", "Fuel system"), L("Sestavni deli", "Components"),
        )
        private val SPARK = listOf(
            L("Katalizator", "Catalyst"), L("Ogrevani katalizator", "Heated catalyst"), L("Izhlapevanje (EVAP)", "Evaporative system (EVAP)"),
            L("Sekundarni zrak", "Secondary air"), L("Hladivo klime", "A/C refrigerant"), L("Lambda sonde", "Oxygen sensors"),
            L("Grelci lambda sond", "Oxygen sensor heaters"), L("Recirkulacija (EGR/VVT)", "EGR / VVT system"),
        )
        private val COMPRESSION = listOf(
            L("Katalizator NMHC", "NMHC catalyst"), L("Čiščenje NOx / SCR", "NOx / SCR aftertreatment"), null,
            L("Tlak polnjenja", "Boost pressure"), null, L("Senzor izpušnih plinov", "Exhaust gas sensor"),
            L("Filter delcev (DPF)", "Particulate filter (DPF)"), L("Recirkulacija (EGR/VVT)", "EGR / VVT system"),
        )

        /**
         * PID 01 pošlje vsak krmilnik zase (motor, menjalnik …), vrstni red pa je naključen: lučka gori, če jo zahteva kateri
         * koli, kode se seštejejo, samopreverjanja pa veljajo od krmilnika, ki jih ima največ (motor).
         */
        fun merge(rows: List<IntArray>): IntArray? {
            val r = rows.filter { it.size >= 4 }.ifEmpty { return null }
            val main = r.maxBy { (it[1] and 0x07).countOneBits() + it[2].countOneBits() }
            val count = r.sumOf { it[0] and 0x7F }.coerceAtMost(0x7F)
            return intArrayOf((if (r.any { it[0] and 0x80 != 0 }) 0x80 else 0) or count, main[1], main[2], main[3])
        }

        /** [d] = podatkovni bajti A, B, C, D odgovora 41 01 */
        fun decode(d: IntArray): Readiness? {
            if (d.size < 4) return null
            val (a, b, c, dd) = d
            val diesel = b and 0x08 != 0
            val items = mutableListOf<Item>()
            // neprekinjeni nadzorniki: podpora v bitih 0–2, nedokončano v bitih 4–6 bajta B
            for (i in 0..2) if (b and (1 shl i) != 0) items += Item(CONTINUOUS[i], b and (1 shl (i + 4)) == 0)
            // občasni nadzorniki: podpora v bajtu C, nedokončano v bajtu D
            val names = if (diesel) COMPRESSION else SPARK
            for (i in 0..7) {
                val n = names[i] ?: continue
                if (c and (1 shl i) != 0) items += Item(n, dd and (1 shl i) == 0)
            }
            return Readiness(mil = a and 0x80 != 0, dtcCount = a and 0x7F, diesel = diesel, monitors = items)
        }
    }
}
