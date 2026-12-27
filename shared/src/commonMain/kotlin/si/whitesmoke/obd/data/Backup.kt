package si.whitesmoke.obd.data

import si.whitesmoke.obd.json.JSONObject
import si.whitesmoke.obd.platform.Prefs

/**
 * Varnostna kopija (FS-KOP-01): vozila, meritve, rekordi, vožnje, servisna knjižica in nastavitve v eni datoteki JSON, ki jo
 * uporabnik shrani sam. Datoteka vsebuje VIN in naslov adapterja (to piše ob gumbu). Pri obnovitvi se vzamejo samo ključi s
 * seznama in pravih vrst; sprejem pogojev uporabe se ne prenaša – na novem telefonu jih mora uporabnik sprejeti.
 */
object Backup {
    const val FORMAT = "whitesmoke-obd-backup"
    const val VERSION = 1
    const val MAX_CHARS = 20_000_000

    private val STRINGS = listOf("profile", "theme", "language", "perfChart", "lastDevice", "gaugeStyle", "combinedKeys", "homeStyle", "vehicles", "activeVehicle")
    private val BOOLEANS = listOf("healthBackground", "readAll", "updateCheck", "toyotaHybrid", "compact", "keepRunning", "alerts")
    private val INTS = listOf("chartWindowS")
    private val FLOATS = listOf("reactionS", "decel")
    /** podatki posameznega vozila (glej SettingsRepository.vk) */
    val PER_VEHICLE = listOf("dashboard", "homeTiles", "accel", "brakes", "drives", "power", "carlog", "raw", "ctl", "disc")

    private val ID = Regex("^[A-Za-z0-9-]{1,64}$")
    private fun key(name: String, id: String) = if (id == SettingsRepository.FIRST_ID) name else "v.$id.$name"

    fun create(p: Prefs, vehicleIds: List<String>, version: String, createdMs: Long): String {
        val data = JSONObject()
        STRINGS.forEach { k -> p.getString(k, null)?.let { data.put(k, it) } }
        BOOLEANS.forEach { k -> if (p.contains(k)) data.put(k, p.getBoolean(k, false)) }
        INTS.forEach { k -> if (p.contains(k)) data.put(k, p.getInt(k, 0)) }
        FLOATS.forEach { k -> if (p.contains(k)) data.put(k, p.getFloat(k, 0f).toDouble()) }
        for (id in vehicleIds) for (n in PER_VEHICLE) p.getString(key(n, id), null)?.let { data.put(key(n, id), it) }
        return JSONObject().put("format", FORMAT).put("version", VERSION).put("app", version).put("created", createdMs).put("data", data).toString()
    }

    class Content(val createdMs: Long, val vehicleIds: List<String>, val data: JSONObject)

    /** Prebere in preveri datoteko; null = ni (veljavna) kopija te aplikacije ali je iz novejše oblike. */
    fun read(text: String): Content? = runCatching {
        if (text.length > MAX_CHARS) return null
        val o = JSONObject(text)
        if (o.optString("format") != FORMAT || o.optInt("version") !in 1..VERSION) return null
        val data = o.getJSONObject("data")
        val ids = SettingsRepository.vehicleIds(data.getString("vehicles"))
        if (ids.isEmpty() || ids.toSet().size != ids.size || ids.any { !ID.matches(it) }) return null
        Content(o.optLong("created"), ids, data)
    }.getOrNull()

    /** Zamenja podatke na telefonu z vsebino kopije. Kliče [SettingsRepository.restore]. */
    internal fun apply(p: Prefs, c: Content, oldIds: List<String>) {
        val e = p.edit()
        for (id in oldIds) for (n in PER_VEHICLE + "barsAdded") e.remove(key(n, id))
        fun str(k: String) { (c.data.opt(k) as? String)?.let { e.putString(k, it) } }
        STRINGS.forEach(::str)
        BOOLEANS.forEach { k -> (c.data.opt(k) as? Boolean)?.let { e.putBoolean(k, it) } }
        INTS.forEach { k -> (c.data.opt(k) as? Number)?.let { e.putInt(k, it.toInt()) } }
        FLOATS.forEach { k -> (c.data.opt(k) as? Number)?.toFloat()?.takeIf { it.isFinite() }?.let { e.putFloat(k, it) } }
        for (id in c.vehicleIds) { PER_VEHICLE.forEach { str(key(it, id)) }; e.putBoolean(key("barsAdded", id), true) }
        e.putBoolean("langDefaultEn", true).apply()
    }
}
