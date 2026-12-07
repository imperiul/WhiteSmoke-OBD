package si.whitesmoke.obd.data

import si.whitesmoke.obd.json.JSONObject
import si.whitesmoke.obd.health.DriveSummary

// Pretvorba skupnih podatkovnih razredov v JSON za SharedPreferences (Android in iPhone).
// Oblika zapisa je enaka kot pred različico s skupno kodo – shranjeni podatki ostanejo berljivi.

fun VehicleSpec.toJson(): JSONObject = JSONObject()
    .put("model", model ?: "").put("fuel", fuel.name).put("turbo", turbo?.let { if (it) 1 else 0 } ?: -1)
    .put("disp", displacementL ?: -1.0).put("cyl", cylinders ?: -1).put("kw", powerKw ?: -1.0)
    .put("idle", idleRpm ?: -1.0).put("red", redlineRpm ?: -1.0).put("boost", maxBoostBar ?: -1.0)
    .put("src", source ?: "")

fun VehicleSpec.Companion.fromJson(o: JSONObject?): VehicleSpec? {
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

private const val NONE = -9999.0

fun DriveSummary.toJson(): JSONObject = JSONObject().put("t", startMs).put("min", minutes).put("km", km)
    .put("rv", restVoltage ?: NONE).put("v", runVoltage ?: NONE).put("lt1", ltft1 ?: NONE).put("lt2", ltft2 ?: NONE)
    .put("wu", warmupMin ?: NONE).put("cmax", maxCoolant ?: NONE).put("idle", idleRpm ?: NONE)

fun DriveSummary.Companion.fromJson(o: JSONObject): DriveSummary {
    fun d(k: String) = o.optDouble(k, NONE).takeIf { it > NONE + 1 }
    return DriveSummary(o.optLong("t"), o.optDouble("min"), o.optDouble("km"), d("rv"), d("v"), d("lt1"), d("lt2"),
        d("wu"), d("cmax"), d("idle"))
}
