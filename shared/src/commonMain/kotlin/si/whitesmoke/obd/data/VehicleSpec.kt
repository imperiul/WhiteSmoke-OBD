package si.whitesmoke.obd.data

import si.whitesmoke.obd.i18n.L

/** Vrsta goriva vozila – določa večino običajnih meja (FS-VOZ-04). */
enum class FuelType(val label: L) {
    UNKNOWN(L("neznano", "unknown")),
    PETROL(L("bencin", "petrol")),
    DIESEL(L("dizel", "diesel")),
    HYBRID(L("hibrid", "hybrid")),
    GAS(L("plin (LPG/CNG)", "gas (LPG/CNG)")),
    ELECTRIC(L("elektrika", "electric")),
    ;

    companion object {
        /** gorivo, kot ga sporoča krmilnik (PID 0x51, SAE J1979) */
        fun ofPid51(code: Int?): FuelType = when (code) {
            1, 2, 3, 9, 10, 11 -> PETROL
            4, 19, 23 -> DIESEL
            5, 6, 7, 12, 13, 14 -> GAS
            8 -> ELECTRIC
            in 15..22 -> HYBRID
            else -> UNKNOWN
        }
    }
}

/**
 * Tehnični podatki vozila (FS-VOZ-04): vpiše jih uporabnik ali se izpolnijo iz spletne storitve NHTSA vPIC
 * (odločitev lastnika 7. 12. 2026). Iz njih [si.whitesmoke.obd.obd.pid.TypicalRanges] prilagodi običajne meje.
 * Vsa polja so neobvezna; prazno polje pomeni splošno mejo.
 */
data class VehicleSpec(
    val model: String? = null,
    val fuel: FuelType = FuelType.UNKNOWN,
    val turbo: Boolean? = null,
    val displacementL: Double? = null,
    val cylinders: Int? = null,
    val powerKw: Double? = null,
    /** vrtljaji prostega teka (ogret motor), če jih uporabnik pozna */
    val idleRpm: Double? = null,
    /** začetek rdečega polja na merilniku vrtljajev */
    val redlineRpm: Double? = null,
    /** največji nadtlak polnjenja v barih (npr. 1,2) */
    val maxBoostBar: Double? = null,
    /** od kod so podatki: "manual" (uporabnik), "rdw" (register EU), "epa" ali "vpic" (ZDA), "ai" (prilepljen odgovor AI) */
    val source: String? = null,
) {
    /** true, če ni nobenega podatka, ki bi vplival na meje */
    val isEmpty: Boolean
        get() = fuel == FuelType.UNKNOWN && turbo == null && displacementL == null && idleRpm == null &&
            redlineRpm == null && maxBoostBar == null

    /** true, če so znani podatki motorja (ne le gorivo) – takrat meje niso le okvirna ocena */
    val hasEngineData: Boolean
        get() = displacementL != null || powerKw != null || idleRpm != null || redlineRpm != null

    // pretvorba v JSON je v aplikaciji (data/Json.kt), ker je odvisna od platforme
    companion object
}
