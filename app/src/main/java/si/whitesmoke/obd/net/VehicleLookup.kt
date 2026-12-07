package si.whitesmoke.obd.net

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import si.whitesmoke.obd.data.FuelType
import si.whitesmoke.obd.data.VehicleSpec
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/** Rezultat spletnega iskanja: proizvajalec, letnik in tehnični podatki (kar storitev pozna). */
data class LookupResult(val make: String?, val year: Int?, val spec: VehicleSpec)

/**
 * Ena različica motorja: iz baze EPA (npr. »Civic 4Dr – Man 6-spd, 4 cyl, 1.5 L, Turbo«; podrobnosti se naložijo ob
 * izbiri) ali iz evropskega registra RDW ([spec] je že znan, oznako sestavi vmesnik).
 */
data class EngineOption(val id: String, val label: String, val spec: VehicleSpec? = null)

/**
 * Spletno iskanje podatkov vozila (FS-VOZ-05, odločitev lastnika 7. 12. 2026) pri dveh brezplačnih javnih storitvah
 * ameriške vlade (brez ključa in registracije, podatki so javna last):
 *  - EPA fueleconomy.gov: iz znamke, modela in letnika različice motorja (prostornina, valji, turbo, gorivo),
 *  - NHTSA vPIC: podatki iz VIN in seznam modelov znamke.
 *
 * Zasebnost: zahteva se pošlje SAMO, ko uporabnik pritisne gumb; pošlje se VIN ali znamka, model in letnik – nič drugega
 * (ne lokacija, ne vrednosti senzorjev). Samo HTTPS na en sam, vnaprej znan strežnik. Nič se ne prenaša samodejno.
 * Omejitev: bazi pokrivata predvsem vozila za ameriški trg – za evropska vozila je prvi vir [EuVehicleData] (RDW).
 */
object VehicleLookup {

    const val HOST = "vpic.nhtsa.dot.gov"
    private const val BASE = "https://$HOST/api/vehicles"
    const val EPA_HOST = "www.fueleconomy.gov"
    private const val EPA = "https://$EPA_HOST/ws/rest/vehicle"

    private fun enc(s: String) = URLEncoder.encode(s.trim(), "UTF-8").replace("+", "%20")

    /**
     * Različice motorja za znamko, model in letnik (EPA). Natančna imena znamke in modela se poiščejo v meniju
     * storitve (npr. »Civic« → »Civic 4Dr«, »Civic 5Dr«); vrne največ 6 modelov z vsemi različicami.
     */
    suspend fun engineOptions(make: String, model: String, year: Int): Result<List<EngineOption>> = runCatching {
        val makes = parseMenu(get("$EPA/menu/make?year=$year")).map { it.second }
        val m = makes.firstOrNull { it.equals(make.trim(), ignoreCase = true) }
            ?: makes.firstOrNull { it.replace("-", " ").equals(make.trim().replace("-", " "), ignoreCase = true) }
            ?: return@runCatching emptyList()
        val models = parseMenu(get("$EPA/menu/model?year=$year&make=${enc(m)}")).map { it.second }
        val wanted = model.trim()
        val picked = models.filter { it.equals(wanted, ignoreCase = true) }.ifEmpty {
            models.filter { it.startsWith(wanted, ignoreCase = true) }.ifEmpty { models.filter { it.contains(wanted, ignoreCase = true) } }
        }.take(6)
        picked.flatMap { mod ->
            parseMenu(get("$EPA/menu/options?year=$year&make=${enc(m)}&model=${enc(mod)}")).map { (text, id) ->
                EngineOption(id, if (picked.size > 1) "$mod – $text" else text)
            }
        }
    }

    /** Podrobnosti izbrane različice motorja (EPA). */
    suspend fun engineDetails(id: String): Result<LookupResult> = runCatching {
        require(id.all { it.isDigit() })
        parseEpaVehicle(get("$EPA/$id")) ?: error("Ni podatkov.")
    }

    /** Podatki iz VIN (17 znakov). */
    suspend fun byVin(vin: String, year: Int? = null): Result<LookupResult> = runCatching {
        val clean = vin.uppercase().filter { it.isLetterOrDigit() }
        require(clean.length == 17) { "VIN mora imeti 17 znakov." }
        val url = "$BASE/DecodeVinValues/$clean?format=json" + (year?.let { "&modelyear=$it" } ?: "")
        parseVinValues(get(url)) ?: error("Storitev za ta VIN nima podatkov.")
    }

    /** Seznam modelov za znamko in letnik (za izbiro modela). */
    suspend fun models(make: String, year: Int?): Result<List<String>> = runCatching {
        val m = enc(make)
        // samo osebna vozila, SUV/enoprostorci in poltovornjaki (brez motorjev, prikolic, avtobusov)
        val y = year?.let { "/modelyear/$it" } ?: ""
        listOf("car", "mpv", "truck").flatMap { type ->
            parseModels(get("$BASE/GetModelsForMakeYear/make/$m$y/vehicletype/$type?format=json"))
        }.distinct().sorted()
    }

    private suspend fun get(url: String): String = withContext(Dispatchers.IO) {
        val c = URL(url).openConnection() as HttpURLConnection
        try {
            c.connectTimeout = 10_000
            c.readTimeout = 15_000
            c.instanceFollowRedirects = false
            c.setRequestProperty("Accept", "application/json")
            c.setRequestProperty("User-Agent", "WhiteSmokeOBD")
            val code = c.responseCode
            if (code != 200) error("Storitev je vrnila napako $code.")
            c.inputStream.bufferedReader().use { it.readText().take(500_000) }
        } finally {
            c.disconnect()
        }
    }

    /** Razčlenitev odgovora DecodeVinValues; null, če ni uporabnih podatkov. */
    fun parseVinValues(json: String): LookupResult? {
        val r = JSONObject(json).optJSONArray("Results")?.optJSONObject(0) ?: return null
        fun s(k: String) = r.optString(k).trim().takeIf { it.isNotEmpty() && it != "Not Applicable" && it != "null" }
        val make = s("Make")?.let(::titleCase)
        val year = s("ModelYear")?.toIntOrNull()
        val fuelText = listOfNotNull(s("FuelTypePrimary"), s("FuelTypeSecondary"), s("ElectrificationLevel")).joinToString(" ").lowercase()
        val fuel = when {
            "hybrid" in fuelText || "hev" in fuelText -> FuelType.HYBRID
            "diesel" in fuelText -> FuelType.DIESEL
            "lpg" in fuelText || "cng" in fuelText || "natural gas" in fuelText || "propane" in fuelText -> FuelType.GAS
            "gasoline" in fuelText || "petrol" in fuelText || "flex" in fuelText || "ethanol" in fuelText -> FuelType.PETROL
            else -> FuelType.UNKNOWN
        }
        val engineText = listOfNotNull(s("Turbo"), s("OtherEngineInfo"), s("EngineConfiguration")).joinToString(" ").lowercase()
        val turbo = when {
            s("Turbo")?.lowercase() == "no" -> false
            "turbo" in engineText || s("Turbo")?.lowercase() == "yes" -> true
            else -> null
        }
        val kw = s("EngineKW")?.toDoubleOrNull() ?: s("EngineHP")?.toDoubleOrNull()?.let { it * 0.7457 }
        val spec = VehicleSpec(
            model = s("Model"),
            fuel = fuel,
            turbo = turbo,
            displacementL = s("DisplacementL")?.toDoubleOrNull()?.takeIf { it in 0.5..10.0 },
            cylinders = s("EngineCylinders")?.toIntOrNull()?.takeIf { it in 1..16 },
            powerKw = kw?.takeIf { it in 20.0..1500.0 }?.let { Math.round(it).toDouble() },
            source = "vpic",
        )
        if (make == null && year == null && spec.model == null && spec.isEmpty) return null
        return LookupResult(make, year, spec)
    }

    /** Meni EPA: pari (besedilo, vrednost); en sam vnos pride kot predmet, več kot tabela. */
    fun parseMenu(json: String): List<Pair<String, String>> {
        val o = JSONObject(json)
        val items: List<JSONObject> = when (val x = o.opt("menuItem")) {
            is JSONArray -> (0 until x.length()).mapNotNull { x.optJSONObject(it) }
            is JSONObject -> listOf(x)
            else -> emptyList()
        }
        return items.mapNotNull { i -> i.optString("value").takeIf { it.isNotEmpty() }?.let { i.optString("text", it) to it } }
    }

    /** Podrobnosti vozila EPA → podatki za meje. */
    fun parseEpaVehicle(json: String): LookupResult? {
        val o = JSONObject(json)
        fun s(k: String) = o.optString(k).trim().takeIf { it.isNotEmpty() && it != "null" }
        val atv = s("atvType")?.lowercase() ?: ""
        val fuelText = (s("fuelType1") ?: s("fuelType") ?: "").lowercase()
        val fuel = when {
            "hybrid" in atv -> FuelType.HYBRID
            "diesel" in atv || "diesel" in fuelText -> FuelType.DIESEL
            "cng" in atv || "natural gas" in fuelText || "propane" in fuelText -> FuelType.GAS
            "gasoline" in fuelText || "e85" in fuelText -> FuelType.PETROL
            else -> FuelType.UNKNOWN
        }
        val turbo = if (s("tCharger") != null || s("sCharger") != null) true else if (s("displ") != null) false else null
        val spec = VehicleSpec(
            model = s("baseModel") ?: s("model"), fuel = fuel, turbo = turbo,
            displacementL = s("displ")?.toDoubleOrNull()?.takeIf { it in 0.5..10.0 },
            cylinders = s("cylinders")?.toIntOrNull()?.takeIf { it in 1..16 },
            source = "epa",
        )
        if (spec.isEmpty) return null
        return LookupResult(s("make"), s("year")?.toIntOrNull(), spec)
    }

    fun parseModels(json: String): List<String> {
        val arr = JSONObject(json).optJSONArray("Results") ?: return emptyList()
        return (0 until arr.length()).mapNotNull { arr.optJSONObject(it)?.optString("Model_Name")?.trim()?.takeIf { n -> n.isNotEmpty() } }
            .distinct().sorted()
    }

    private fun titleCase(s: String) =
        if (s.length <= 3) s else s.lowercase().replace(Regex("(^|[ -])([a-z])")) { it.value.uppercase() }
}
