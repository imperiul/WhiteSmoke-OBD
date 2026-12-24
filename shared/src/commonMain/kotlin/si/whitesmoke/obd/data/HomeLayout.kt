package si.whitesmoke.obd.data

import si.whitesmoke.obd.obd.pid.PidCatalog
import si.whitesmoke.obd.obd.pid.PidKeys

/**
 * Videz prve strani (odločitev lastnika 12. 12. 2026, FS-DSH-13): CLEAR = »Jasno stanje« (ugotovitev v enem stavku in
 * ploščice), COCKPIT = »Kokpit« (merilniki), CARDS = dosedanje kartice, ki jih uporabnik sestavi sam.
 */
enum class HomeStyle { CLEAR, COCKPIT, CARDS }

/** Samodejni izbor ploščic glede na pogon; uporabnik ga lahko zamenja s svojim (največ [MAX]). */
object HomeTiles {
    const val MAX = 8
    private const val OIL = 0x5C
    private const val FUEL = 0x2F
    private const val HV = 0x5B
    private const val MAP = 0x0B
    private const val IAT = 0x0F
    private const val AMBIENT = 0x46
    private const val RATE = 0x5E
    private val BOOST = PidKeys.sub(0x70, 1)
    private val EGT = PidKeys.sub(0x78, 0)
    /** dizel: temperatura filtra delcev, diferenčni tlak (zamašenost) in nivo AdBlue */
    private const val DPF_T = 0x7C
    private val DPF_DP = PidKeys.sub(0x7A, 0)
    private val ADBLUE = PidKeys.sub(0x85, 2)
    private val DPF_LOAD = PidKeys.sub(0x8B, 1)

    private fun wanted(fuel: FuelType, cockpit: Boolean): List<Int> {
        val main = when (fuel) {
            FuelType.ELECTRIC -> return listOf(HV, PidKeys.ADAPTER_VOLTAGE, PidKeys.SPEED, AMBIENT).filter { !cockpit || it != PidKeys.SPEED } // v Kokpitu je hitrost na velikem števcu
            FuelType.DIESEL -> listOf(OIL, PidKeys.COOLANT, BOOST, DPF_LOAD, DPF_T, DPF_DP, ADBLUE, PidKeys.RPM, PidKeys.ADAPTER_VOLTAGE, EGT)
            // napolnjenost je že na kartici hibridnega sklopa, zato je ploščica le, če ostane prostor
            FuelType.HYBRID -> listOf(OIL, PidKeys.COOLANT, PidKeys.ADAPTER_VOLTAGE, PidKeys.RPM, FUEL, PidKeys.SPEED, HV)
            else -> listOf(OIL, PidKeys.RPM, PidKeys.COOLANT, FUEL, PidKeys.ADAPTER_VOLTAGE, RATE)
        }
        // v Kokpitu so vrtljaji že na velikem števcu, zato je prva ploščica hitrost
        val list = if (cockpit) listOf(PidKeys.SPEED) + (main - PidKeys.RPM) else main
        return list + listOf(PidKeys.SPEED, BOOST, PidKeys.ENGINE_LOAD, IAT, FUEL, MAP)
    }

    /**
     * Ploščice na zaslonu: izbrane, ki jih vozilo pošilja; prosta mesta zapolnijo samodejne, da izbor z drugega vozila
     * ne pusti skoraj prazne strani (FS-DSH-14).
     */
    fun visible(chosen: List<Int>?, auto: List<Int>, available: (Int) -> Boolean): List<Int> {
        if (chosen == null) return auto
        val ok = chosen.filter(available)
        return ok + auto.filter { it !in ok }.take(chosen.size - ok.size)
    }

    /**
     * [supported] = PID-i, ki jih vozilo podpira (prazno = še ni znano), [unavailable] = senzorji, ki jih odgovor
     * ne vsebuje. Vrne sodo število ploščic (do 6, v Kokpitu do 4), da v dveh stolpcih ni luknje.
     */
    fun auto(fuel: FuelType, supported: Set<Int>, unavailable: Set<Int> = emptySet(), cockpit: Boolean = false): List<Int> {
        val ok = wanted(fuel, cockpit).distinct().filter { k ->
            k !in unavailable && (k == PidKeys.ADAPTER_VOLTAGE || (if (supported.isEmpty()) k < 0x10000 && k != HV else PidCatalog[k]?.pid in supported))
        }
        val n = minOf(ok.size, if (cockpit) 4 else 6)
        return ok.take(if (n > 1) n - n % 2 else n)
    }
}
