package si.whitesmoke.obd.net

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import si.whitesmoke.obd.data.FuelType
import si.whitesmoke.obd.data.VehicleSpec
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.Normalizer
import kotlin.math.roundToInt

/** Ena različica motorja v registru: prostornina (cm³), valji in število registriranih vozil. */
data class RdwVariant(val cc: Int, val cylinders: Int?, val count: Int)

/**
 * Evropski vir podatkov vozila (FS-VOZ-06, zahteva lastnika 7. 12. 2026): odprti podatki nizozemskega državnega
 * registra vozil **RDW** (opendata.rdw.nl, Socrata API, brez ključa, licenca CC0 – prosta uporaba). Register vsebuje
 * vsa vozila, registrirana na Nizozemskem, zato pokriva praktično vse modele z evropskega trga (Škoda, Renault,
 * Peugeot, VW, Fiat, Dacia …).
 *
 * Iz registra se vzame: prostornina in število valjev (zbirka »Gekentekende voertuigen«), vrsta goriva, hibrid in moč
 * (zbirka »brandstof«). Turba register ne vodi – oceni se iz moči na liter (dizel: turbo; bencin ≥ 66 kW/L: turbo).
 * Zasebnost: pošlje se le znamka, model in letnik; register vrne anonimne tehnične podatke (registrske številke, ki jih
 * vrne kot ključ, se uporabijo samo za drugo poizvedbo in se ne shranijo ali prikažejo).
 */
object EuVehicleData {

    const val HOST = "opendata.rdw.nl"
    private const val VEHICLES = "https://$HOST/resource/m9d7-ebf2.json"
    private const val FUEL = "https://$HOST/resource/8ys7-d773.json"

    /** Znamka v zapisu registra: velike črke brez strešic (Škoda → SKODA), pogoste okrajšave. */
    fun makeName(make: String): String {
        val plain = Normalizer.normalize(make.trim(), Normalizer.Form.NFD).replace(Regex("\\p{M}"), "").uppercase()
        val clean = plain.filter { it.isLetterOrDigit() || it == ' ' || it == '-' }.trim()
        return when (clean) {
            "VW" -> "VOLKSWAGEN"
            "MERCEDES", "MERCEDES BENZ", "MB" -> "MERCEDES-BENZ"
            "ALFA" -> "ALFA ROMEO"
            "LANDROVER" -> "LAND ROVER"
            else -> clean
        }
    }

    /** Model za iskanje (velike črke, brez posebnih znakov – varno za poizvedbo). */
    fun modelName(model: String): String =
        Normalizer.normalize(model.trim(), Normalizer.Form.NFD).replace(Regex("\\p{M}"), "").uppercase()
            .filter { it.isLetterOrDigit() || it == ' ' || it == '-' }.trim()

    private fun enc(s: String) = URLEncoder.encode(s, "UTF-8").replace("+", "%20")

    private fun where(make: String, model: String?, from: Int, to: Int): String {
        val m = makeName(make)
        val parts = mutableListOf("voertuigsoort='Personenauto'", "merk like '$m%'",
            "datum_eerste_toelating between '${from}0101' AND '${to}1231'")
        model?.let { parts += "upper(handelsbenaming) like '%${modelName(it)}%'" }
        return parts.joinToString(" AND ")
    }

    /** Modeli znamke v izbranem letu (najpogostejši najprej). */
    suspend fun models(make: String, year: Int?): Result<List<String>> = runCatching {
        if (makeName(make).isEmpty()) return@runCatching emptyList()
        val y = year ?: 2018
        val json = get(VEHICLES, mapOf(
            "\$select" to "handelsbenaming,count(*) as n",
            "\$where" to where(make, null, y, y),
            "\$group" to "handelsbenaming", "\$order" to "n DESC", "\$limit" to "60",
        ))
        val arr = JSONArray(json)
        (0 until arr.length()).mapNotNull { arr.optJSONObject(it)?.optString("handelsbenaming")?.trim()?.takeIf { n -> n.isNotEmpty() } }
            .map { titleCase(it) }.distinct()
    }

    /**
     * Različice motorja za znamko, model in letnik. Če v tem letu ni zadetkov, se išče še leto prej in potem.
     * Vrne različice, urejene po pogostosti (najpogostejša najprej).
     */
    suspend fun engineOptions(make: String, model: String, year: Int): Result<List<EngineOption>> = runCatching {
        if (makeName(make).isEmpty() || modelName(model).isEmpty()) return@runCatching emptyList()
        var from = year
        var to = year
        var variants = variants(make, model, from, to)
        if (variants.isEmpty()) { from = year - 1; to = year + 1; variants = variants(make, model, from, to) }
        if (variants.isEmpty()) return@runCatching emptyList()
        // za vsako prostornino vzorec vozil → gorivo in moč
        val samples = mutableMapOf<String, Int>() // registrska → cc
        for (v in variants.take(6)) {
            val arr = JSONArray(get(VEHICLES, mapOf(
                "\$select" to "kenteken",
                "\$where" to where(make, model, from, to) + " AND cilinderinhoud='${v.cc}'",
                "\$limit" to "12",
            )))
            for (i in 0 until arr.length()) arr.optJSONObject(i)?.optString("kenteken")?.takeIf { it.isNotEmpty() }?.let { samples[it] = v.cc }
        }
        if (samples.isEmpty()) return@runCatching emptyList()
        val keys = samples.keys.filter { k -> k.all { it.isLetterOrDigit() } }.joinToString(",") { "'$it'" }
        val fuelJson = get(FUEL, mapOf("\$where" to "kenteken in ($keys)", "\$limit" to "500"))
        buildOptions(variants, samples, fuelJson)
    }

    private suspend fun variants(make: String, model: String, from: Int, to: Int): List<RdwVariant> =
        parseVariants(get(VEHICLES, mapOf(
            "\$select" to "cilinderinhoud,aantal_cilinders,count(*) as n",
            "\$where" to where(make, model, from, to),
            "\$group" to "cilinderinhoud,aantal_cilinders", "\$order" to "n DESC", "\$limit" to "12",
        )))

    fun parseVariants(json: String): List<RdwVariant> {
        val arr = JSONArray(json)
        return (0 until arr.length()).mapNotNull { i ->
            val o = arr.optJSONObject(i) ?: return@mapNotNull null
            val cc = o.optString("cilinderinhoud").toIntOrNull()?.takeIf { it in 500..9000 } ?: return@mapNotNull null
            RdwVariant(cc, o.optString("aantal_cilinders").toIntOrNull()?.takeIf { it in 1..16 }, o.optString("n").toIntOrNull() ?: 0)
        }
    }

    /**
     * Združi vzorec vozil v različice motorja (prostornina + gorivo + moč). Utež različice = število vozil s to
     * prostornino × delež v vzorcu. Čista funkcija – preizkus brez omrežja.
     */
    fun buildOptions(variants: List<RdwVariant>, samples: Map<String, Int>, fuelJson: String): List<EngineOption> {
        val arr = JSONArray(fuelJson)
        data class Car(val fuels: MutableSet<String> = mutableSetOf(), var kw: Double? = null, var hybrid: Boolean = false)
        val cars = mutableMapOf<String, Car>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val c = cars.getOrPut(o.optString("kenteken")) { Car() }
            c.fuels += o.optString("brandstof_omschrijving").lowercase()
            o.optString("nettomaximumvermogen").toDoubleOrNull()?.takeIf { it > 0 }?.let { kw -> c.kw = maxOf(c.kw ?: 0.0, kw) }
            if (o.optString("klasse_hybride_elektrisch_voertuig").isNotBlank()) c.hybrid = true
        }
        data class Key(val cc: Int, val fuel: FuelType, val kw: Int?)
        val weights = mutableMapOf<Key, Double>()
        for (v in variants) {
            val inSample = samples.filterValues { it == v.cc }.keys.mapNotNull { cars[it] }
            if (inSample.isEmpty()) continue
            for (c in inSample) {
                val fuel = when {
                    c.hybrid || ("elektriciteit" in c.fuels && c.fuels.size > 1) -> FuelType.HYBRID
                    "diesel" in c.fuels -> FuelType.DIESEL
                    "benzine" in c.fuels -> FuelType.PETROL
                    c.fuels.any { it == "lpg" || it == "cng" || it == "lng" } -> FuelType.GAS
                    else -> continue // samo električno – ni motorja z notranjim zgorevanjem
                }
                val key = Key(v.cc, fuel, c.kw?.roundToInt())
                weights[key] = (weights[key] ?: 0.0) + v.count.toDouble() / inSample.size
            }
        }
        val cylByCc = variants.associate { it.cc to it.cylinders }
        return weights.entries.sortedByDescending { it.value }.take(10).map { (k, _) ->
            val litres = (k.cc / 100.0).roundToInt() / 10.0
            val turbo = when {
                k.fuel == FuelType.DIESEL -> true
                k.kw != null && k.kw / (k.cc / 1000.0) >= 66 -> true
                k.kw != null -> false
                else -> null
            }
            val spec = VehicleSpec(fuel = k.fuel, turbo = turbo, displacementL = litres, cylinders = cylByCc[k.cc],
                powerKw = k.kw?.toDouble(), source = "rdw")
            EngineOption(id = "rdw:${k.cc}:${k.fuel}:${k.kw}", label = "", spec = spec)
        }
    }

    private suspend fun get(base: String, params: Map<String, String>): String = withContext(Dispatchers.IO) {
        val url = base + "?" + params.entries.joinToString("&") { (k, v) -> "${enc(k)}=${enc(v)}" }
        val c = URL(url).openConnection() as HttpURLConnection
        try {
            c.connectTimeout = 10_000
            c.readTimeout = 20_000
            c.instanceFollowRedirects = false
            c.setRequestProperty("Accept", "application/json")
            c.setRequestProperty("User-Agent", "WhiteSmokeOBD")
            val code = c.responseCode
            if (code != 200) error("Register RDW je vrnil napako $code.")
            c.inputStream.bufferedReader().use { it.readText().take(500_000) }
        } finally {
            c.disconnect()
        }
    }

    private fun titleCase(s: String) =
        if (s.length <= 3 || s.any { it.isDigit() }) s else s.lowercase().replace(Regex("(^|[ -])([a-z])")) { it.value.uppercase() }
}
