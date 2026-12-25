package si.whitesmoke.obd.health

import si.whitesmoke.obd.i18n.L
import si.whitesmoke.obd.obd.pid.PidKeys

/** Resnost opozorila – vedno prikazana z barvo, ikono in besedilom (GR-UX-02). */
enum class Severity { OK, INFO, WARN, DANGER }

/** Vrsta: trenutno stanje, dolgoročni trend (več voženj) ali napoved (kdaj bo vrednost dosegla mejo). */
enum class InsightKind { NOW, TREND, FORECAST }

/**
 * Eno opozorilo ali ugotovitev (FS-HLT-01). [text] pove, kaj aplikacija vidi, [advice] kaj lahko uporabnik naredi.
 * Vse je informativno – ni diagnoza (pogoji uporabe, točka 5).
 */
data class Insight(
    val id: String,
    val severity: Severity,
    val kind: InsightKind,
    val title: L,
    val text: L,
    val advice: L? = null,
    /** senzorji, na katerih temelji ugotovitev */
    val keys: List<Int> = emptyList(),
    /** kako zanesljiv je vzrok (FS-HLT-10); null = ni sklep o vzroku */
    val certainty: Certainty? = null,
    /** vzrok → posledica, po korakih */
    val chain: List<L> = emptyList(),
    /** kode, ki jih vzrok pojasni */
    val codes: List<String> = emptyList(),
    /** kaj kaže na ta vzrok (kode, meritve) */
    val proof: List<L> = emptyList(),
    /** kaj bi sklep še utrdilo */
    val missing: L? = null,
    /** kode, ki jih ta vzrok ne pojasni */
    val unexplained: List<String> = emptyList(),
    /** korenski vzrok: prikaže se prvi */
    val primary: Boolean = false,
)

/** Zanesljivost vzroka: [CONFIRMED] = kode in meritev se ujemajo, [LIKELY] = značilna kombinacija kod, [POSSIBLE] = ena od možnosti. */
enum class Certainty { CONFIRMED, LIKELY, POSSIBLE }

/** Ključni senzorji za opozorila; berejo se tudi, ko niso prikazani (redko, odločitev lastnika 7. 12. 2026). */
object HealthKeys {
    const val MONITOR_STATUS = 0x01
    const val LOAD = 0x04
    const val COOLANT = 0x05
    const val STFT1 = 0x06
    const val LTFT1 = 0x07
    const val STFT2 = 0x08
    const val LTFT2 = 0x09
    const val MAP = 0x0B
    const val RPM = 0x0C
    const val SPEED = 0x0D
    const val IAT = 0x0F
    const val MAF = 0x10
    const val BARO = 0x33
    const val ECU_VOLTAGE = 0x42
    const val AMBIENT = 0x46
    const val FUEL_TYPE = 0x51
    const val OIL = 0x5C
    val O2_B1S1 = PidKeys.sub(0x14, 0)
    val O2_B1S2 = PidKeys.sub(0x15, 0)
    /** tlak goriva v vodu: izmerjeni (0x23) ter zahtevani in dejanski (0x6D) */
    const val RAIL = 0x23
    val RAIL_TARGET = PidKeys.sub(0x6D, 0)
    val RAIL_ACTUAL = PidKeys.sub(0x6D, 1)
    /** diferenčni tlak filtra delcev */
    val DPF_DP = PidKeys.sub(0x7A, 0)

    /** meritve, ki potrdijo ali ovržejo vzrok shranjenih kod; brez kod se dodatno ne bere nič (FS-HLT-10) */
    fun evidence(codes: Collection<String>): Set<Int> = buildSet {
        val c = codes.map { it.uppercase() }
        if (c.any { it.startsWith("P030") || it.startsWith("P02") || it in FUEL }) { add(RAIL); add(RAIL_TARGET); add(RAIL_ACTUAL) }
        if (c.any { it in Links.DPF_CODES }) add(DPF_DP)
        if (c.any { it == "P0420" || it == "P0430" }) { add(O2_B1S1); add(O2_B1S2) }
        if (c.any { it in Links.BOOST_CODES }) add(BARO)
    }
    /** ali kode zadevajo posamezne valje (takrat so koristni števci izpadov in popravki šob) */
    fun aboutCylinders(codes: Collection<String>) = codes.any { val c = it.uppercase(); c.startsWith("P030") || c.startsWith("P02") || c in FUEL }
    private val FUEL = setOf("P1238", "P0087", "P0088", "P0093", "P0094", "P0611", "P062D", "P2146", "P2149")

    /** dizel: poteka regeneracija filtra delcev (PID 0x8B) */
    val DPF_REGEN = PidKeys.sub(0x8B, 0)

    /** branje v ozadju (samo podprti v vozilu); vsak približno enkrat na [BACKGROUND_INTERVAL_MS] */
    val BACKGROUND = listOf(MONITOR_STATUS, DPF_REGEN, RPM, SPEED, COOLANT, LOAD, STFT1, LTFT1, STFT2, LTFT2, MAF, IAT, MAP, OIL, PidKeys.ADAPTER_VOLTAGE, 0x5E)
    const val BACKGROUND_INTERVAL_MS = 4_000.0
}

/**
 * Povzetek ene vožnje (FS-HLT-03) – shrani se samo na telefonu, brez lokacije, za dolgoročne trende
 * (odločitev lastnika 7. 12. 2026). Vrednosti so povprečja; null = ni bilo podatka.
 */
data class DriveSummary(
    val startMs: Long,
    val minutes: Double,
    val km: Double,
    /** napetost akumulatorja tik pred zagonom motorja */
    val restVoltage: Double? = null,
    /** povprečna napetost med delovanjem (polnjenje) */
    val runVoltage: Double? = null,
    val ltft1: Double? = null,
    val ltft2: Double? = null,
    /** minute od hladnega zagona do 80 °C */
    val warmupMin: Double? = null,
    val maxCoolant: Double? = null,
    val idleRpm: Double? = null,
) {
    // pretvorba v JSON je v aplikaciji (data/Json.kt), ker je odvisna od platforme
    companion object
}
