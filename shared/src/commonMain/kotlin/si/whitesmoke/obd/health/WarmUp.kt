package si.whitesmoke.obd.health

import si.whitesmoke.obd.data.FuelType

/**
 * Ali je motor dovolj ogret za višje vrtljaje (FS-DSH-12, zahteva lastnika 12. 12. 2026): vrednost je lahko povsem
 * običajna, a hladno olje še ne maže dovolj dobro. Šteje temperatura olja; če je vozilo ne pošilja, hladilna tekočina –
 * ta se ogreje prej kot olje, zato je takrat prag višji. Okvirna priporočila, ne podatek proizvajalca.
 */
object WarmUp {
    enum class Phase { COLD, WARMING, READY }

    data class State(val phase: Phase, val tempC: Double, val fromOil: Boolean, /** priporočeni vrtljaji; null = brez omejitve */ val maxRpm: Int?)

    const val OIL_COLD = 50.0
    const val OIL_READY = 80.0
    const val COOLANT_COLD = 60.0
    const val COOLANT_READY = 85.0

    fun oilPhase(c: Double) = if (c < OIL_COLD) Phase.COLD else if (c < OIL_READY) Phase.WARMING else Phase.READY
    fun coolantPhase(c: Double) = if (c < COOLANT_COLD) Phase.COLD else if (c < COOLANT_READY) Phase.WARMING else Phase.READY

    /**
     * Opozorilo šele, ko so obrati za več kot 10 % nad priporočeno mejo – kratek prehod meje ob prestavljanju ali
     * speljevanju ni napaka (mehanikovo pravilo; zgornja kartica sicer po nepotrebnem pordeči).
     */
    fun isOver(rpm: Double?, limit: Int?): Boolean = limit != null && rpm != null && rpm > limit * 1.1

    fun of(oilC: Double?, coolantC: Double?, fuel: FuelType?): State? {
        if (fuel == FuelType.ELECTRIC) return null
        val (t, oil) = if (oilC != null) oilC to true else (coolantC ?: return null) to false
        val phase = if (oil) oilPhase(t) else coolantPhase(t)
        val diesel = fuel == FuelType.DIESEL
        val rpm = when (phase) {
            Phase.COLD -> if (diesel) 2000 else 2500
            Phase.WARMING -> if (diesel) 2500 else 3500
            Phase.READY -> null
        }
        return State(phase, t, oil, rpm)
    }
}
