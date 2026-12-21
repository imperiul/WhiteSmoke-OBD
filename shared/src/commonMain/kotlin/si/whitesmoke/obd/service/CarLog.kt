package si.whitesmoke.obd.service

import si.whitesmoke.obd.health.Insight
import si.whitesmoke.obd.health.InsightKind
import si.whitesmoke.obd.health.Severity
import si.whitesmoke.obd.i18n.AppLanguage
import si.whitesmoke.obd.i18n.L
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.stringFor
import si.whitesmoke.obd.json.JSONArray
import si.whitesmoke.obd.json.JSONObject
import si.whitesmoke.obd.platform.fixed

/** Vrste vzdrževanja v servisni knjižici (FS-SRV-01). Intervalov aplikacija ne predlaga – uporabnik jih prepiše iz knjižice avta. */
enum class ServiceType(val label: Int) {
    OIL(R.string.srv_oil), BRAKE_FLUID(R.string.srv_brake_fluid), BRAKES(R.string.srv_brakes), TIMING(R.string.srv_timing),
    AIR_FILTER(R.string.srv_air_filter), CABIN_FILTER(R.string.srv_cabin_filter), COOLANT(R.string.srv_coolant),
    GEARBOX(R.string.srv_gearbox), TYRES(R.string.srv_tyres), BATTERY(R.string.srv_battery), INSPECTION(R.string.srv_inspection),
    OTHER(R.string.srv_other);

    companion object { fun of(n: String?) = entries.firstOrNull { it.name == n } ?: OTHER }
}

/** Kaj se vzdržuje in kdaj je bilo nazadnje narejeno; vsaj eden od intervalov je vpisan. */
data class ServiceItem(
    val id: String, val type: ServiceType, val name: String = "",
    val lastDay: Int, val lastKm: Double? = null, val everyKm: Int? = null, val everyMonths: Int? = null,
)

/** Opravljeno vzdrževanje (zgodovina). */
data class ServiceEntry(val id: String, val type: ServiceType, val name: String, val day: Int, val km: Double? = null, val cost: Double? = null)

enum class DueLevel { OK, SOON, DUE }

/** Koliko še manjka: [km] in [days] sta null, če zanju ni intervala ali podatka; negativno = zamujeno. */
data class Due(val level: DueLevel, val km: Double?, val days: Int?)

/** Kako se je zabeleženo čiščenje filtra delcev končalo. */
enum class DpfEnd { DONE, ENGINE_OFF, UNKNOWN }

/** Eno čiščenje filtra delcev (FS-DPF-01). [fromStart] = false: ob povezavi je že potekalo, zato je bilo v resnici daljše. */
data class DpfEvent(val startMs: Long, val minutes: Double, val odoKm: Double?, val end: DpfEnd, val fromStart: Boolean)

/**
 * Servisna knjižica, števec kilometrov, dnevnik DPF in cena goriva enega vozila – samo na telefonu.
 * [odoMeasured] = stanje števca je poslal avto (PID A6); sicer vpis uporabnika + pot, prevožena s povezano aplikacijo (ocena).
 */
data class CarLog(
    val odoKm: Double? = null,
    val odoMeasured: Boolean = false,
    val items: List<ServiceItem> = emptyList(),
    val history: List<ServiceEntry> = emptyList(),
    val dpf: List<DpfEvent> = emptyList(),
    val fuelPrice: Double? = null,
    val currency: String = "€",
) {
    fun due(i: ServiceItem, today: Int): Due {
        val km = if (i.everyKm != null && i.lastKm != null && odoKm != null) i.lastKm + i.everyKm - odoKm else null
        val days = i.everyMonths?.let { Days.addMonths(i.lastDay, it) - today }
        val level = when {
            (km != null && km <= 0) || (days != null && days <= 0) -> DueLevel.DUE
            (km != null && km <= SOON_KM) || (days != null && days <= SOON_DAYS) -> DueLevel.SOON
            else -> DueLevel.OK
        }
        return Due(level, km, days)
    }

    fun done(item: ServiceItem, day: Int, km: Double?, cost: Double?, entryId: String): CarLog = copy(
        items = items.map { if (it.id == item.id) it.copy(lastDay = day, lastKm = km ?: it.lastKm) else it },
        history = (listOf(ServiceEntry(entryId, item.type, item.name, day, km, cost)) + history).sortedByDescending { it.day }.take(MAX_HISTORY),
    )

    fun addDpf(e: DpfEvent): CarLog = copy(dpf = (listOf(e) + dpf).take(MAX_DPF))

    /** Kilometri med čiščenjem [index] in prejšnjim; null, če stanje števca pri katerem ni znano. */
    fun kmSincePrevious(index: Int): Double? {
        val a = dpf.getOrNull(index)?.odoKm ?: return null
        val b = dpf.getOrNull(index + 1)?.odoKm ?: return null
        return (a - b).takeIf { it >= 0 }
    }

    /** Opomniki med opozorili aplikacije (Diagnoza), ko je avto povezan. */
    fun insights(today: Int): List<Insight> = items.mapNotNull { i ->
        val d = due(i, today)
        if (d.level == DueLevel.OK) return@mapNotNull null
        fun name(l: AppLanguage) = i.name.ifBlank { stringFor(l, i.type.label) }
        val slLeft = listOfNotNull(d.km?.let { if (it > 0) "še ${it.fixed(0)} km" else "zamujeno ${(-it).fixed(0)} km" },
            d.days?.let { if (it > 0) "še $it dni" else "zamujeno ${-it} dni" }).joinToString(", ")
        val enLeft = listOfNotNull(d.km?.let { if (it > 0) "${it.fixed(0)} km left" else "${(-it).fixed(0)} km overdue" },
            d.days?.let { if (it > 0) "$it days left" else "${-it} days overdue" }).joinToString(", ")
        val due = d.level == DueLevel.DUE
        Insight(
            "service-${i.id}", if (due) Severity.WARN else Severity.INFO, InsightKind.NOW,
            L((if (due) "Čas za vzdrževanje: " else "Bliža se vzdrževanje: ") + name(AppLanguage.SL), (if (due) "Maintenance due: " else "Maintenance coming up: ") + name(AppLanguage.EN)),
            L("Po vaši servisni knjižici v aplikaciji: $slLeft.", "According to your service book in the app: $enLeft."),
            L("Ko je opravljeno, to označite v zavihku Vozilo → Servisna knjižica.", "When it is done, mark it in Vehicle → Service book."),
        )
    }

    fun toJson(): JSONObject = JSONObject().put("odo", odoKm).put("odoM", odoMeasured).put("price", fuelPrice).put("cur", currency)
        .put("items", JSONArray().apply { items.forEach { put(JSONObject().put("id", it.id).put("t", it.type.name).put("n", it.name).put("d", it.lastDay)
            .put("km", it.lastKm).put("ekm", it.everyKm).put("emo", it.everyMonths)) } })
        .put("hist", JSONArray().apply { history.forEach { put(JSONObject().put("id", it.id).put("t", it.type.name).put("n", it.name).put("d", it.day)
            .put("km", it.km).put("c", it.cost)) } })
        .put("dpf", JSONArray().apply { dpf.forEach { put(JSONObject().put("ts", it.startMs).put("min", it.minutes).put("km", it.odoKm).put("end", it.end.name).put("fs", it.fromStart)) } })

    companion object {
        const val SOON_KM = 1_000.0
        const val SOON_DAYS = 30
        const val MAX_HISTORY = 200
        const val MAX_DPF = 100

        fun fromJson(o: JSONObject): CarLog {
            fun JSONObject.d(k: String): Double? = optDouble(k).takeIf { it.isFinite() && it >= 0 }
            fun JSONObject.i(k: String): Int? = d(k)?.toInt()?.takeIf { it > 0 }
            fun list(k: String): List<JSONObject> = o.optJSONArray(k)?.let { a -> (0 until a.length()).mapNotNull { a.optJSONObject(it) } }.orEmpty()
            return CarLog(
                odoKm = o.d("odo"), odoMeasured = o.optBoolean("odoM"), fuelPrice = o.d("price"), currency = o.optString("cur", "€").take(5).ifBlank { "€" },
                items = list("items").map { ServiceItem(it.getString("id"), ServiceType.of(it.optString("t")), it.optString("n").take(60), it.optInt("d"), it.d("km"), it.i("ekm"), it.i("emo")) },
                history = list("hist").map { ServiceEntry(it.getString("id"), ServiceType.of(it.optString("t")), it.optString("n").take(60), it.optInt("d"), it.d("km"), it.d("c")) }.take(MAX_HISTORY),
                dpf = list("dpf").map { DpfEvent(it.optLong("ts"), it.d("min") ?: 0.0, it.d("km"), DpfEnd.entries.firstOrNull { e -> e.name == it.optString("end") } ?: DpfEnd.UNKNOWN, it.optBoolean("fs")) }.take(MAX_DPF),
            )
        }
    }
}

/** Datumi kot število dni od 1. 1. 1970 (brez Jave, deluje tudi na iPhonu). */
object Days {
    const val MS = 86_400_000L
    fun of(ms: Long): Int = ms.floorDiv(MS).toInt()

    fun of(y: Int, m: Int, d: Int): Int {
        val yy = if (m <= 2) y - 1 else y
        val era = yy.floorDiv(400)
        val yoe = yy - era * 400
        val doy = (153 * (if (m > 2) m - 3 else m + 9) + 2) / 5 + d - 1
        return era * 146_097 + (yoe * 365 + yoe / 4 - yoe / 100 + doy) - 719_468
    }

    /** leto, mesec, dan */
    fun ymd(day: Int): Triple<Int, Int, Int> {
        val z = day + 719_468
        val era = z.floorDiv(146_097)
        val doe = z - era * 146_097
        val yoe = (doe - doe / 1460 + doe / 36_524 - doe / 146_096) / 365
        val doy = doe - (365 * yoe + yoe / 4 - yoe / 100)
        val mp = (5 * doy + 2) / 153
        val m = if (mp < 10) mp + 3 else mp - 9
        return Triple(yoe + era * 400 + (if (m <= 2) 1 else 0), m, doy - (153 * mp + 2) / 5 + 1)
    }

    /** Isti dan čez [months] mesecev; 31. se skrajša na zadnji dan meseca. */
    fun addMonths(day: Int, months: Int): Int {
        val (y, m, d) = ymd(day)
        val total = y * 12 + (m - 1) + months
        val ny = total.floorDiv(12); val nm = total.mod(12) + 1
        val last = (if (nm == 12) of(ny + 1, 1, 1) else of(ny, nm + 1, 1)) - of(ny, nm, 1)
        return of(ny, nm, minOf(d, last))
    }

    private val EN = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")

    fun text(day: Int, lang: AppLanguage): String {
        val (y, m, d) = ymd(day)
        fun p(x: Int) = x.toString().padStart(2, '0')
        return when (lang) {
            AppLanguage.EN -> "$d ${EN[m - 1]} $y"
            AppLanguage.SL -> "$d. $m. $y"
            AppLanguage.DE, AppLanguage.PL -> "${p(d)}.${p(m)}.$y"
            else -> "${p(d)}/${p(m)}/$y"
        }
    }
}
