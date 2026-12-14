package si.whitesmoke.obd.health

import kotlin.math.min

/**
 * Akumulator in polnjenje (FS-AKU-01, zahteva lastnika 7. 12. 2026): iz napetosti (ATRV ali PID 42) in vrtljajev
 * oceni stanje akumulatorja v mirovanju, najnižjo napetost ob zagonu (padec pri zaganjanju) in napetost, s katero
 * alternator polni. Vse informativno – meritve iz vtičnice OBD so približne (±0,1–0,2 V).
 */
class BatteryMonitor {

    enum class Charging { NOT_RUNNING, OK, LOW, SMART_LOW, HIGH,
        /** motor miruje, akumulator pa se polni: hibrid ali električno vozilo iz glavne baterije, sicer polnilnik */
        CONVERTER }
    enum class Rest { FULL, GOOD, HALF, LOW, FLAT }
    enum class Crank { OK, WEAK, BAD }

    data class State(
        val volts: Double? = null,
        val engineRunning: Boolean = false,
        /** zadnja napetost pri ugasnjenem motorju (vžig vklopljen) */
        val restingV: Double? = null,
        /** najnižja napetost med zadnjim zagonom motorja */
        val crankMinV: Double? = null,
        /** napetost polnjenja (motor teče) – drseče povprečje zadnjih vzorcev */
        val chargingV: Double? = null,
        val charging: Charging = Charging.NOT_RUNNING,
        val rest: Rest? = null,
        val crank: Crank? = null,
        /** ocena napolnjenosti v mirovanju (%), le približno */
        val socPercent: Int? = null,
    )

    var state = State(); private set

    private var lastOffT: Double? = null
    private var crankWindowEnd = -1.0
    private var crankMin: Double? = null
    private val runV = ArrayDeque<Double>()

    /** [tMs] čas, [volts] napetost, [rpm] vrtljaji (null = ni podatka) */
    fun feed(tMs: Double, volts: Double?, rpm: Double?): State {
        val running = rpm != null && rpm > 400
        val cranking = rpm != null && rpm in 1.0..400.0
        var s = state.copy(volts = volts ?: state.volts, engineRunning = running)

        // ugasnjen motor: napetost v mirovanju
        if (volts != null && ((rpm != null && rpm < 1) || (rpm == null && volts < 13.0))) {
            lastOffT = tMs
            runV.clear()
            // nad 13,2 V akumulator ne miruje, zato se napolnjenost iz napetosti ne da oceniti
            s = if (volts >= CONVERTER_V) s.copy(chargingV = volts, charging = Charging.CONVERTER, restingV = null, rest = null, socPercent = null)
            else s.copy(restingV = volts, rest = restOf(volts), socPercent = socOf(volts), charging = Charging.NOT_RUNNING)
        }
        // zagon: od zadnjega trenutka ugasnjenega motorja do ~3 s po zagonu iščemo najnižjo napetost
        if ((cranking || running) && lastOffT != null && tMs - lastOffT!! < 15_000 && crankWindowEnd < tMs && crankMin == null) {
            crankWindowEnd = tMs + 3_000
        }
        if (volts != null && tMs <= crankWindowEnd) {
            crankMin = min(crankMin ?: volts, volts)
            s = s.copy(crankMinV = crankMin, crank = crankOf(crankMin!!))
        } else if (crankMin != null && tMs > crankWindowEnd) {
            crankMin = null // naslednji zagon začne znova; zadnji rezultat ostane v stanju
            lastOffT = null
        }
        // motor teče: napetost polnjenja (prve 3 s po zagonu se ne štejejo)
        if (running && volts != null && tMs > crankWindowEnd) {
            runV.addLast(volts); while (runV.size > 10) runV.removeFirst()
            val avg = runV.average()
            s = s.copy(chargingV = avg, charging = chargingOf(avg))
        }
        state = s
        return s
    }

    companion object {
        const val CONVERTER_V = 13.2

        /** 13,5–14,8 V je običajno; 12,6–13,5 V lahko pomeni pametni alternator (polni po potrebi) ali šibko polnjenje */
        fun chargingOf(v: Double) = when {
            v > 15.0 -> Charging.HIGH
            v >= 13.5 -> Charging.OK
            v >= 12.7 -> Charging.SMART_LOW
            else -> Charging.LOW
        }

        fun restOf(v: Double) = when {
            v >= 12.6 -> Rest.FULL
            v >= 12.4 -> Rest.GOOD
            v >= 12.2 -> Rest.HALF
            v >= 12.0 -> Rest.LOW
            else -> Rest.FLAT
        }

        /** približna napolnjenost svinčevega akumulatorja v mirovanju (11,9 V ≈ 0 %, 12,7 V ≈ 100 %) */
        fun socOf(v: Double): Int = (((v - 11.9) / (12.7 - 11.9)) * 100).toInt().coerceIn(0, 100)

        fun crankOf(v: Double) = when {
            v >= 10.0 -> Crank.OK
            v >= 9.6 -> Crank.WEAK
            else -> Crank.BAD
        }
    }
}
