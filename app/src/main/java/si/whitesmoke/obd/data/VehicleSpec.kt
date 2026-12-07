package si.whitesmoke.obd.data

import org.json.JSONObject
import si.whitesmoke.obd.i18n.L

/** Vrsta goriva vozila – določa večino običajnih meja (FS-VOZ-04). */
enum class FuelType(val label: L) {
    UNKNOWN(L("neznano", "unknown")),
    PETROL(L("bencin", "petrol")),
    DIESEL(L("dizel", "diesel")),
    HYBRID(L("hibrid", "hybrid")),
    GAS(L("plin (LPG/CNG)", "gas (LPG/CNG)")),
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

    fun toJson(): JSONObject = JSONObject()
        .put("model", model ?: "").put("fuel", fuel.name).put("turbo", turbo?.let { if (it) 1 else 0 } ?: -1)
        .put("disp", displacementL ?: -1.0).put("cyl", cylinders ?: -1).put("kw", powerKw ?: -1.0)
        .put("idle", idleRpm ?: -1.0).put("red", redlineRpm ?: -1.0).put("boost", maxBoostBar ?: -1.0)
        .put("src", source ?: "")

    companion object {
        fun fromJson(o: JSONObject?): VehicleSpec? {
            if (o == null) return null
            fun d(k: String) = o.optDouble(k, -1.0).takeIf { it > 0 }
            return VehicleSpec(
                model = o.optString("model").ifEmpty { null },
                fuel = runCatching { FuelType.valueOf(o.optString("fuel")) }.getOrDefault(FuelType.UNKNOWN),
                turbo = when (o.optInt("turbo", -1)) { 1 -> true; 0 -> false; else -> null },
                displacementL = d("disp"), cylinders = o.optInt("cyl", -1).takeIf { it > 0 }, powerKw = d("kw"),
                idleRpm = d("idle"), redlineRpm = d("red"), maxBoostBar = d("boost"),
                source = o.optString("src").ifEmpty { null },
            )
        }
    }
}
