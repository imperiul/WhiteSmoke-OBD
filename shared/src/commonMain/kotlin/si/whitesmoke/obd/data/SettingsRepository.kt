package si.whitesmoke.obd.data

import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import si.whitesmoke.obd.health.DriveSummary
import si.whitesmoke.obd.i18n.AppLanguage
import si.whitesmoke.obd.json.JSONArray
import si.whitesmoke.obd.json.JSONObject
import si.whitesmoke.obd.measure.AccelResult
import si.whitesmoke.obd.measure.BrakeEvent
import si.whitesmoke.obd.measure.CombinedPoint
import si.whitesmoke.obd.measure.CombinedRecord
import si.whitesmoke.obd.measure.ElectricRecord
import si.whitesmoke.obd.measure.PowerPoint
import si.whitesmoke.obd.measure.PowerRecord
import si.whitesmoke.obd.measure.BrakeSpec
import si.whitesmoke.obd.measure.PerfChartType
import si.whitesmoke.obd.measure.RunSpec
import si.whitesmoke.obd.measure.TracePoint
import si.whitesmoke.obd.obd.PollingProfile
import si.whitesmoke.obd.obd.pid.PidCatalog
import si.whitesmoke.obd.obd.pid.PidKeys
import si.whitesmoke.obd.platform.Prefs
import si.whitesmoke.obd.service.CarLog

/** Naključna oznaka vozila ali zapisa (kot UUID.randomUUID). */
@OptIn(ExperimentalUuidApi::class)
internal fun newId(): String = Uuid.random().toString()

/**
 * Prikaz kartice senzorja (FS-DSH-07): AUTO = po splošni nastavitvi [GaugeStyle]; NUMBER = digitalno (številka);
 * ANALOG = analogni števec s kazalcem brez velike številke; GAUGE = oboje (števec s številko); BAR = stolpec; CHART = graf.
 */
enum class DisplayMode { AUTO, NUMBER, ANALOG, GAUGE, BAR, CHART }

/** Splošni prikaz merilnikov (odločitev lastnika 7. 12. 2026): digitalno, analogno ali oboje. */
enum class GaugeStyle(val mode: DisplayMode) { DIGITAL(DisplayMode.NUMBER), ANALOG(DisplayMode.ANALOG), BOTH(DisplayMode.GAUGE) }

/** Dejanski prikaz kartice: AUTO sledi splošni nastavitvi. */
fun DisplayMode.resolve(style: GaugeStyle): DisplayMode = if (this == DisplayMode.AUTO) style.mode else this
enum class WidgetKind { SENSOR, BEST_ACCEL, LAST_BRAKE, BATTERY, TRIP, KEY_BARS, COMBINED, TORQUE_POWER, DRIVETRAIN }

/** Kartici, ki sta na prvi strani vedno (FS-DSH-10, zahteva lastnika 24. 12. 2026): premakneta se, odstraniti ju ni mogoče. */
val PINNED = listOf(WidgetKind.KEY_BARS, WidgetKind.DRIVETRAIN)

/** Doda manjkajoči stalni kartici: stolpci na vrh, slika pogona takoj za njimi. */
fun withPinned(items: List<DashboardItem>): List<DashboardItem> {
    val out = items.toMutableList()
    if (out.none { it.kind == WidgetKind.KEY_BARS }) out.add(0, DashboardItem(kind = WidgetKind.KEY_BARS))
    if (out.none { it.kind == WidgetKind.DRIVETRAIN }) out.add(out.indexOfFirst { it.kind == WidgetKind.KEY_BARS } + 1, DashboardItem(kind = WidgetKind.DRIVETRAIN))
    return out
}

enum class ThemeMode { SYSTEM, LIGHT, DARK }

/** Velikost kartice na prvi strani: pol širine (dve v vrsti), cela širina, velika (velike številke). */
enum class TileSize { HALF, FULL, LARGE }

/** Ena kartica na prvi strani (FS-DSH-01). */
data class DashboardItem(
    val id: String = newId(),
    val kind: WidgetKind = WidgetKind.SENSOR,
    val pid: Int? = null,
    val display: DisplayMode = DisplayMode.AUTO,
    /** okno grafa v sekundah (60 … 3600) */
    val windowS: Int = 60,
    /** za WidgetKind.BEST_ACCEL: id RunSpec */
    val specId: String? = null,
    val size: TileSize = TileSize.FULL,
)

/** Razporedi kartice v vrstice: dve zaporedni kartici pol širine sta v isti vrstici. */
/** Ali je kartica polovične širine (tudi v kompaktnem prikazu). */
fun isHalf(d: DashboardItem, compact: Boolean) =
    d.kind != WidgetKind.DRIVETRAIN && (d.size == TileSize.HALF || (compact && d.size == TileSize.FULL && d.kind != WidgetKind.KEY_BARS))

fun dashboardRows(items: List<DashboardItem>, compact: Boolean = false): List<List<DashboardItem>> {
    // kompakten prikaz (FS-UI-10): kartice cele širine se obnašajo kot pol širine; velike ostanejo velike
    // ključne vrednosti (stolpci) ostanejo cele širine tudi v kompaktnem prikazu
    fun half(d: DashboardItem) = isHalf(d, compact)
    val out = mutableListOf<List<DashboardItem>>()
    var i = 0
    while (i < items.size) {
        val a = items[i]
        if (half(a) && i + 1 < items.size && half(items[i + 1])) {
            out += listOf(a, items[i + 1]); i += 2
        } else {
            out += listOf(a); i++
        }
    }
    return out
}

data class SavedDevice(val address: String, val name: String, val ble: Boolean)

/**
 * Profil vozila (FS-VOZ-02): vsako vozilo ima svoj adapter, svojo prvo stran in svojo zgodovino meritev.
 * VIN, proizvajalec in letnik se izpolnijo sami ob povezavi (iz ukaza 0902), če jih vozilo pošlje; uporabnik jih lahko
 * vpiše tudi sam, skupaj s tehničnimi podatki [spec].
 */
data class Vehicle(
    val id: String = newId(),
    val name: String,
    val vin: String? = null,
    val make: String? = null,
    val year: Int? = null,
    val device: SavedDevice? = null,
    /** tehnični podatki za prilagoditev običajnih meja (FS-VOZ-04) */
    val spec: VehicleSpec? = null,
    /** napredni podatki baterije (FS-EV-04): null = samodejno po znamki, "OFF" ali ime [si.whitesmoke.obd.obd.ev.HvFamily] */
    val hvSource: String? = null,
    /** znamka za stanje naprav (FS-NAP-04): null = samodejno ali ime [si.whitesmoke.obd.obd.body.BodyFamily] */
    val bodySource: String? = null,
)

data class Settings(
    val profile: PollingProfile = PollingProfile.ECONOMY,
    val theme: ThemeMode = ThemeMode.SYSTEM,
    val language: AppLanguage = AppLanguage.EN,
    val onboardingDone: Boolean = false,
    val lastDevice: SavedDevice? = null,
    val reactionS: Double = 1.0,
    val decel: Double = 5.0,
    val lastSeenVersion: String = "",
    /** različica pogojev uporabe, ki jo je uporabnik sprejel (0 = še ni sprejel) */
    val termsAccepted: Int = 0,
    /** splošni prikaz merilnikov: digitalno / analogno / oboje */
    val gaugeStyle: GaugeStyle = GaugeStyle.BOTH,
    /** branje ključnih senzorjev za opozorila v ozadju (FS-HLT-06) */
    val healthBackground: Boolean = true,
    /** »Beri vse, kar avto pošilja« (FS-ELM-09, zahteva lastnika 20. 12. 2026) */
    val readAll: Boolean = false,
    /** samodejno preverjanje nove različice na GitHubu (FS-POS-01) */
    val updateCheck: Boolean = true,
    /** Toyota / Lexus hibrid: napredni podatki in napake drugih krmilnikov (FS-TOY, 8. 12. 2026) */
    val toyotaHybrid: Boolean = false,
    /** kompakten prikaz: dve meritvi v vrsti (Senzorji in prva stran), FS-UI-10 */
    val compact: Boolean = false,
    /** vrsta grafa pri meritvah (FS-MER-11) */
    val perfChart: PerfChartType = PerfChartType.SPEED_TIME,
    /** obdobje grafov na zaslonu Senzorji v sekundah (FS-GRF-02) */
    val chartWindowS: Int = 60,
    /** sestavljeni graf (FS-GRF-05): ključi senzorjev, izrisanih skupaj, največ 4 */
    val combinedKeys: List<Int> = emptyList(),
    /** videz prve strani (FS-DSH-13) */
    val homeStyle: HomeStyle = HomeStyle.CLEAR,
    /** povezava teče naprej, ko aplikacija ni na zaslonu (FS-OZD-01) */
    val keepRunning: Boolean = true,
    /** zvočno obvestilo ob nevarni vrednosti (FS-OZD-02) */
    val alerts: Boolean = true,
)

/**
 * Lokalna hramba (FS-DSH-04): nastavitve, postavitev prve strani in zgodovina meritev ostanejo na telefonu
 * (SharedPreferences + JSON). Nič se ne pošilja drugam; edina izjema je izrecno iskanje podatkov vozila (VehicleLookup).
 */
class SettingsRepository(private val prefs: Prefs) : AppStore {

    private val _settings = MutableStateFlow(loadSettings())
    val settings: StateFlow<Settings> = _settings.asStateFlow()

    private val _vehicles = MutableStateFlow(loadVehicles())
    val vehicles: StateFlow<List<Vehicle>> = _vehicles.asStateFlow()

    private val _activeId = MutableStateFlow(
        prefs.getString("activeVehicle", null)?.takeIf { id -> _vehicles.value.any { it.id == id } } ?: _vehicles.value.first().id
    )
    val activeId: StateFlow<String> = _activeId.asStateFlow()

    override val activeSpec: VehicleSpec? get() = activeVehicle.spec
    override val activeMake: String? get() = activeVehicle.make
    override val healthBackground: Flow<Boolean> get() = settings.map { it.healthBackground }
    override val readAll: Flow<Boolean> get() = settings.map { it.readAll }

    val activeVehicle: Vehicle get() = _vehicles.value.firstOrNull { it.id == _activeId.value } ?: _vehicles.value.first()

    private val _dashboard = MutableStateFlow(loadDashboard())
    val dashboard: StateFlow<List<DashboardItem>> = _dashboard.asStateFlow()

    /** ploščice videza »Jasno stanje« in »Kokpit« za aktivno vozilo; null = samodejni izbor po pogonu ([HomeTiles]) */
    private val _homeTiles = MutableStateFlow(loadHomeTiles())
    val homeTiles: StateFlow<List<Int>?> = _homeTiles.asStateFlow()

    private val _accel = MutableStateFlow(loadAccel())
    val accelResults: StateFlow<List<AccelResult>> = _accel.asStateFlow()

    private val _brakes = MutableStateFlow(loadBrakes())
    val brakeEvents: StateFlow<List<BrakeEvent>> = _brakes.asStateFlow()

    /** največji navor in moč po vožnjah aktivnega vozila (FS-NAV-02), najnovejša prva */
    private val _power = MutableStateFlow(loadPower())
    val powerRecords: StateFlow<List<PowerRecord>> = _power.asStateFlow()

    /** servisna knjižica, števec kilometrov, dnevnik DPF in cena goriva aktivnega vozila (FS-SRV-01) */
    private val _carLog = MutableStateFlow(loadCarLog())
    override val carLog: StateFlow<CarLog> = _carLog.asStateFlow()

    /** povzetki voženj aktivnega vozila za trende (FS-HLT-03), najstarejši prvi */
    private val _drives = MutableStateFlow(loadDrives())
    override val drives: StateFlow<List<DriveSummary>> = _drives.asStateFlow()

    // -------------------------------------------------------------------------------- nastavitve
    fun update(change: (Settings) -> Settings) {
        val s = change(_settings.value)
        _settings.value = s
        prefs.edit()
            .putString("profile", s.profile.name)
            .putString("theme", s.theme.name)
            .putString("language", s.language.name)
            .putString("perfChart", s.perfChart.name)
            .putBoolean("onboardingDone", s.onboardingDone)
            .putString("lastDevice", s.lastDevice?.let { JSONObject().put("a", it.address).put("n", it.name).put("b", it.ble).toString() })
            .putFloat("reactionS", s.reactionS.toFloat())
            .putFloat("decel", s.decel.toFloat())
            .putString("lastSeenVersion", s.lastSeenVersion)
            .putInt("termsAccepted", s.termsAccepted)
            .putString("gaugeStyle", s.gaugeStyle.name)
            .putBoolean("healthBackground", s.healthBackground)
            .putBoolean("readAll", s.readAll)
            .putBoolean("updateCheck", s.updateCheck)
            .putBoolean("toyotaHybrid", s.toyotaHybrid)
            .putBoolean("compact", s.compact)
            .putInt("chartWindowS", s.chartWindowS)
            .putString("combinedKeys", s.combinedKeys.joinToString(","))
            .putString("homeStyle", s.homeStyle.name)
            .putBoolean("keepRunning", s.keepRunning)
            .putBoolean("alerts", s.alerts)
            .apply()
    }

    private fun loadSettings(): Settings {
        val d = Settings()
        return Settings(
            profile = enumOr(prefs.getString("profile", null), d.profile),
            theme = enumOr(prefs.getString("theme", null), d.theme),
            // od 1.4 je privzeta angleščina (odločitev lastnika 7. 12. 2026): ob prvem zagonu nove različice enkrat preklopi
            language = if (!prefs.getBoolean("langDefaultEn", false)) d.language.also { prefs.edit().putBoolean("langDefaultEn", true).putString("language", it.name).apply() }
                else enumOr(prefs.getString("language", null), d.language),
            onboardingDone = prefs.getBoolean("onboardingDone", false),
            lastDevice = prefs.getString("lastDevice", null)?.let {
                runCatching { JSONObject(it).let { j -> SavedDevice(j.getString("a"), j.getString("n"), j.optBoolean("b")) } }.getOrNull()
            },
            reactionS = prefs.getFloat("reactionS", d.reactionS.toFloat()).toDouble(),
            decel = prefs.getFloat("decel", d.decel.toFloat()).toDouble(),
            lastSeenVersion = prefs.getString("lastSeenVersion", "") ?: "",
            termsAccepted = prefs.getInt("termsAccepted", 0),
            gaugeStyle = enumOr(prefs.getString("gaugeStyle", null), d.gaugeStyle),
            healthBackground = prefs.getBoolean("healthBackground", true),
            readAll = prefs.getBoolean("readAll", false),
            updateCheck = prefs.getBoolean("updateCheck", true),
            toyotaHybrid = prefs.getBoolean("toyotaHybrid", false),
            compact = prefs.getBoolean("compact", false),
            chartWindowS = prefs.getInt("chartWindowS", d.chartWindowS),
            combinedKeys = prefs.getString("combinedKeys", null).orEmpty().split(',').mapNotNull { it.trim().toIntOrNull() }.take(4),
            homeStyle = enumOr(prefs.getString("homeStyle", null), d.homeStyle),
            keepRunning = prefs.getBoolean("keepRunning", d.keepRunning),
            alerts = prefs.getBoolean("alerts", d.alerts),
            perfChart = enumOr(prefs.getString("perfChart", null), d.perfChart),
        )
    }

    // -------------------------------------------------------------------------------- vozila
    /**
     * Ključ za podatke aktivnega vozila. Prvo vozilo (id [FIRST_ID]) uporablja prvotne ključe, zato obstoječa
     * prva stran in zgodovina meritev iz različice 1.0 brez selitve ostaneta pri njem.
     */
    private fun vk(name: String, id: String = _activeId.value) = if (id == FIRST_ID) name else "v.$id.$name"

    private fun loadVehicles(): List<Vehicle> {
        val raw = prefs.getString("vehicles", null)
        val list = raw?.let {
            runCatching {
                val arr = JSONArray(it)
                (0 until arr.length()).map { i ->
                    val o = arr.getJSONObject(i)
                    Vehicle(
                        id = o.getString("id"), name = o.getString("name"),
                        vin = o.optString("vin").ifEmpty { null }, make = o.optString("make").ifEmpty { null },
                        year = o.optInt("year", 0).takeIf { y -> y > 0 },
                        device = o.optJSONObject("device")?.let { d -> SavedDevice(d.getString("a"), d.getString("n"), d.optBoolean("b")) },
                        spec = VehicleSpec.fromJson(o.optJSONObject("spec")),
                        hvSource = o.optString("hv").ifEmpty { null },
                        bodySource = o.optString("body").ifEmpty { null },
                    )
                }
            }.getOrNull()
        }
        if (!list.isNullOrEmpty()) return list
        // prvi zagon ali selitev iz 1.0: eno vozilo z dosedanjim adapterjem
        val first = Vehicle(FIRST_ID, defaultName(1), device = _settings.value.lastDevice)
        saveVehicles(listOf(first))
        return listOf(first)
    }

    private fun defaultName(n: Int) = if (_settings.value.language == AppLanguage.SL) "Vozilo $n" else "Vehicle $n"

    private fun saveVehicles(list: List<Vehicle>) {
        val arr = JSONArray()
        list.forEach { v ->
            arr.put(JSONObject().put("id", v.id).put("name", v.name).put("vin", v.vin ?: "").put("make", v.make ?: "")
                .put("year", v.year ?: 0)
                .put("device", v.device?.let { JSONObject().put("a", it.address).put("n", it.name).put("b", it.ble) })
                .put("spec", v.spec?.toJson()).put("hv", v.hvSource ?: "").put("body", v.bodySource ?: ""))
        }
        prefs.edit().putString("vehicles", arr.toString()).apply()
    }

    private fun setVehicles(list: List<Vehicle>) {
        _vehicles.value = list
        saveVehicles(list)
    }

    fun updateVehicle(id: String, change: (Vehicle) -> Vehicle) =
        setVehicles(_vehicles.value.map { if (it.id == id) change(it) else it })

    /** Doda vozilo in ga izbere; nova prva stran je privzeta. */
    fun addVehicle(name: String? = null, vin: String? = null, make: String? = null, year: Int? = null): Vehicle {
        val v = Vehicle(name = name?.takeIf { it.isNotBlank() } ?: defaultName(_vehicles.value.size + 1), vin = vin, make = make, year = year)
        setVehicles(_vehicles.value + v)
        selectVehicle(v.id)
        return v
    }

    /** Izbriše vozilo in njegove podatke. Zadnjega vozila ni mogoče izbrisati. */
    fun deleteVehicle(id: String) {
        if (_vehicles.value.size <= 1) return
        prefs.edit().apply { Backup.PER_VEHICLE.forEach { remove(vk(it, id)) } }.apply()
        setVehicles(_vehicles.value.filter { it.id != id })
        if (_activeId.value == id) selectVehicle(_vehicles.value.first().id)
    }

    fun selectVehicle(id: String) {
        if (_vehicles.value.none { it.id == id }) return
        _activeId.value = id
        prefs.edit().putString("activeVehicle", id).apply()
        _dashboard.value = loadDashboard()
        _homeTiles.value = loadHomeTiles()
        _accel.value = loadAccel()
        _brakes.value = loadBrakes()
        _power.value = loadPower()
        _carLog.value = loadCarLog()
        _drives.value = loadDrives()
    }

    // -------------------------------------------------------------------------------- servisna knjižica
    fun updateCarLog(change: (CarLog) -> CarLog) {
        val v = change(_carLog.value)
        _carLog.value = v
        prefs.edit().putString(vk("carlog"), v.toJson().toString()).apply()
    }

    private fun loadCarLog(): CarLog =
        prefs.getString(vk("carlog"), null)?.let { runCatching { CarLog.fromJson(JSONObject(it)) }.getOrNull() } ?: CarLog()

    // -------------------------------------------------------------------------------- varnostna kopija
    fun backup(appVersion: String, nowMs: Long): String = Backup.create(prefs, _vehicles.value.map { it.id }, appVersion, nowMs)

    /** Zamenja vse podatke z vsebino kopije (po potrditvi uporabnika). Sprejeti pogoji in prvi vstop ostanejo, kot so. */
    fun restore(c: Backup.Content) {
        Backup.apply(prefs, c, _vehicles.value.map { it.id })
        _settings.value = loadSettings()
        _vehicles.value = loadVehicles()
        selectVehicle(prefs.getString("activeVehicle", null)?.takeIf { id -> _vehicles.value.any { it.id == id } } ?: _vehicles.value.first().id)
    }

    // -------------------------------------------------------------------------------- prva stran
    fun setDashboard(items: List<DashboardItem>) {
        _dashboard.value = items
        writeDashboard(items)
    }

    fun setHomeTiles(keys: List<Int>?) {
        val v = keys?.distinct()?.take(HomeTiles.MAX)?.ifEmpty { null }
        _homeTiles.value = v
        prefs.edit().putString(vk("homeTiles"), v?.joinToString(",")).apply()
    }

    private fun loadHomeTiles(): List<Int>? =
        prefs.getString(vk("homeTiles"), null)?.split(',')?.mapNotNull { it.toIntOrNull() }?.filter { PidCatalog[it] != null }?.ifEmpty { null }

    private fun writeDashboard(items: List<DashboardItem>) {
        val arr = JSONArray()
        items.forEach {
            arr.put(JSONObject().put("id", it.id).put("kind", it.kind.name).put("pid", it.pid ?: -1)
                .put("display", it.display.name).put("windowS", it.windowS).put("specId", it.specId ?: "").put("size", it.size.name))
        }
        prefs.edit().putString(vk("dashboard"), arr.toString()).apply()
    }

    private fun loadDashboard(): List<DashboardItem> {
        val raw = prefs.getString(vk("dashboard"), null) ?: return defaultDashboard()
        val list = parseDashboard(raw) ?: return defaultDashboard()
        // stalni kartici se vrneta tudi, če ju je uporabnik v starejši različici odstranil
        return withPinned(list).also { if (it.size != list.size) writeDashboard(it) }
    }

    private fun parseDashboard(raw: String): List<DashboardItem>? {
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                DashboardItem(
                    id = o.getString("id"),
                    kind = enumOr(o.optString("kind"), WidgetKind.SENSOR),
                    pid = o.optInt("pid", -1).takeIf { it >= 0 },
                    display = enumOr(o.optString("display"), DisplayMode.NUMBER),
                    windowS = o.optInt("windowS", 60),
                    specId = o.optString("specId").ifEmpty { null },
                    size = enumOr(o.optString("size"), TileSize.FULL),
                )
            }
        }.getOrNull()
    }

    // -------------------------------------------------------------------------------- vožnje (trendi)
    /** Doda povzetek vožnje k aktivnemu vozilu (največ 60, samo na telefonu, brez lokacije). */
    override fun addDrive(d: DriveSummary) {
        val list = (_drives.value + d).takeLast(60)
        _drives.value = list
        prefs.edit().putString(vk("drives"), JSONArray().apply { list.forEach { put(it.toJson()) } }.toString()).apply()
    }

    fun clearDrives() {
        _drives.value = emptyList()
        prefs.edit().remove(vk("drives")).apply()
    }

    private fun loadDrives(): List<DriveSummary> = runCatching {
        val arr = JSONArray(prefs.getString(vk("drives"), "[]"))
        (0 until arr.length()).map { DriveSummary.fromJson(arr.getJSONObject(it)) }
    }.getOrElse { emptyList() }

    /** Vsi podatki (FS-VSE-03): ukazi, na katere je to vozilo že odgovorilo; brez vrednosti in brez osebnih podatkov. */
    override fun saveRawKnown(keys: Set<String>) { prefs.edit().putString(vk("raw"), keys.joinToString("\n")).apply() }
    fun rawKnown(): Set<String> = prefs.getString(vk("raw"), null)?.lines()?.filter { it.isNotBlank() }?.toSet().orEmpty()

    /** Najdeni neobjavljeni podatki vozila (FS-ISK-06): naslovi, identifikatorji in uporabnikova imena; brez vrednosti, brez VIN. */
    override fun saveDiscovery(vehicleId: String, text: String) {
        if (_vehicles.value.any { it.id == vehicleId }) prefs.edit().putString(vk("disc", vehicleId), text).apply()
    }
    fun discoveryOf(vehicleId: String): String? = prefs.getString(vk("disc", vehicleId), null)

    /** Prvotne vrednosti spremenjenih nastavitev vozila (FS-UPR-05): »id=vrednost«; prva prebrana ostane, da jo je mogoče vrniti. */
    fun controlOriginals(): Map<String, Int> = prefs.getString(vk("ctl"), null)?.lines().orEmpty()
        .mapNotNull { l -> l.split("=").takeIf { it.size == 2 }?.let { (k, v) -> v.toIntOrNull()?.let { k to it } } }.toMap()
    fun saveControlOriginal(id: String, value: Int) {
        val m = controlOriginals()
        if (id !in m) prefs.edit().putString(vk("ctl"), (m + (id to value)).entries.joinToString("\n") { "${it.key}=${it.value}" }).apply()
    }

    // -------------------------------------------------------------------------------- meritve
    override fun addAccel(r: AccelResult) { saveAccel((listOf(r) + _accel.value).take(50)) }
    fun deleteAccel(r: AccelResult) = saveAccel(_accel.value - r)
    override fun addBrake(e: BrakeEvent) { saveBrakes((listOf(e) + _brakes.value).take(30)) }
    fun clearBrakes() = saveBrakes(emptyList())

    /** rezultati meritev poljubnega vozila – za rekorde vseh vozil (FS-MER-08) */
    fun resultsOf(vehicleId: String): Pair<List<AccelResult>, List<BrakeEvent>> = loadAccel(vehicleId) to loadBrakes(vehicleId)

    /** Vožnja, ki je že zapisana pri katerem od vozil, se posodobi tam (vozilo se lahko med vožnjo zamenja), sicer pri aktivnem. */
    override fun savePower(r: PowerRecord) {
        val id = _vehicles.value.firstOrNull { v -> powerOf(v.id).any { it.startMs == r.startMs } }?.id ?: _activeId.value
        writePower(id, PowerRecord.merge(powerOf(id), r))
    }

    fun deletePower(vehicleId: String, r: PowerRecord) = writePower(vehicleId, powerOf(vehicleId).filter { it.startMs != r.startMs })

    fun powerOf(vehicleId: String): List<PowerRecord> = if (vehicleId == _activeId.value) _power.value else loadPower(vehicleId)

    private fun writePower(id: String, list: List<PowerRecord>) {
        if (id == _activeId.value) _power.value = list
        val arr = JSONArray()
        list.forEach { r ->
            val c = JSONArray()
            r.curve.forEach { c.put(JSONArray().put(it.rpm).put(it.nm).put(it.kw)) }
            arr.put(JSONObject().put("ts", r.startMs).put("kw", r.kw).put("kwRpm", r.kwRpm).put("nm", r.nm).put("nmRpm", r.nmRpm)
                .put("net", r.net).put("curve", c).apply {
                    if (r.checked) put("v", 2)
                    if (r.fullThrottle) put("wot", true)
                    r.electric?.let { e ->
                        val ec = JSONArray()
                        e.curve.forEach { ec.put(JSONArray().put(it.rpm).put(it.nm).put(it.kw)) }
                        put("el", JSONObject().put("kw", e.kw).put("curve", ec).apply {
                            e.kwRpm?.let { put("kwRpm", it) }; e.nm?.let { put("nm", it) }; e.nmRpm?.let { put("nmRpm", it) }
                        })
                    }
                    r.combined?.let { m ->
                        val t = JSONArray()
                        m.trace.forEach { t.put(JSONArray().put(it.timeMs).put(it.engineKw).put(it.batteryKw)) }
                        put("sum", JSONObject().put("ice", m.engineKw).put("bat", m.batteryKw).put("trace", t))
                    }
                })
        }
        prefs.edit().putString(vk("power", id), arr.toString()).apply()
    }

    private fun powerPoints(c: JSONArray): List<PowerPoint> =
        (0 until c.length()).map { k -> c.getJSONArray(k).let { PowerPoint(it.getDouble(0), it.getDouble(1), it.getDouble(2)) } }

    private fun loadPower(id: String = _activeId.value): List<PowerRecord> = runCatching {
        val arr = JSONArray(prefs.getString(vk("power", id), "[]"))
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            val c = o.getJSONArray("curve")
            PowerRecord(o.getLong("ts"), o.getDouble("kw"), o.getDouble("kwRpm"), o.getDouble("nm"), o.getDouble("nmRpm"), o.optBoolean("net"),
                powerPoints(c),
                o.optJSONObject("el")?.let { e ->
                    fun num(k: String) = if (e.has(k)) e.getDouble(k) else null
                    ElectricRecord(e.getDouble("kw"), num("kwRpm"), num("nm"), num("nmRpm"), powerPoints(e.getJSONArray("curve")))
                },
                o.optJSONObject("sum")?.let { m ->
                    val t = m.getJSONArray("trace")
                    CombinedRecord(m.getDouble("ice"), m.getDouble("bat"),
                        (0 until t.length()).map { k -> t.getJSONArray(k).let { CombinedPoint(it.getDouble(0), it.getDouble(1), it.getDouble(2)) } })
                }, checked = o.optInt("v") >= 2, fullThrottle = o.optBoolean("wot"))
        }
    }.getOrElse { emptyList() }

    private fun saveAccel(list: List<AccelResult>) {
        _accel.value = list
        val arr = JSONArray()
        list.forEach { r ->
            arr.put(JSONObject()
                .put("id", r.spec.id).put("from", r.spec.fromKmh).put("to", r.spec.toKmh ?: -1.0).put("dist", r.spec.distanceM ?: -1.0)
                .put("t", r.timeS).put("end", r.endKmh).put("d", r.distanceM).put("max", r.maxKmh).put("s100", r.split100S ?: -1.0)
                .put("hz", r.sampleHz).put("ts", r.timestampMs).put("demo", r.demo).put("trace", traceJson(r.trace)))
        }
        prefs.edit().putString(vk("accel"), arr.toString()).apply()
    }

    private fun loadAccel(id: String = _activeId.value): List<AccelResult> = runCatching {
        val arr = JSONArray(prefs.getString(vk("accel", id), "[]"))
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            AccelResult(
                spec = RunSpec(o.getString("id"), o.getDouble("from"), o.getDouble("to").takeIf { it >= 0 }, o.getDouble("dist").takeIf { it >= 0 }),
                timeS = o.getDouble("t"), endKmh = o.getDouble("end"), distanceM = o.getDouble("d"), maxKmh = o.getDouble("max"),
                split100S = o.getDouble("s100").takeIf { it >= 0 }, sampleHz = o.getDouble("hz"), timestampMs = o.getLong("ts"),
                demo = o.optBoolean("demo"), trace = traceFrom(o.optJSONArray("trace")),
            )
        }
    }.getOrElse { emptyList() }

    private fun saveBrakes(list: List<BrakeEvent>) {
        _brakes.value = list
        val arr = JSONArray()
        list.forEach { e ->
            arr.put(JSONObject().put("v0", e.startKmh).put("v1", e.endKmh).put("t", e.durationS).put("d", e.distanceM)
                .put("avg", e.avgDecel).put("peak", e.peakDecel).put("stop", e.fullStop).put("proj", e.projectedStopM)
                .put("ts", e.timestampMs).put("demo", e.demo).put("trace", traceJson(e.trace))
                .put("spec", e.spec?.id ?: ""))
        }
        prefs.edit().putString(vk("brakes"), arr.toString()).apply()
    }

    private fun loadBrakes(id: String = _activeId.value): List<BrakeEvent> = runCatching {
        val arr = JSONArray(prefs.getString(vk("brakes", id), "[]"))
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            BrakeEvent(o.getDouble("v0"), o.getDouble("v1"), o.getDouble("t"), o.getDouble("d"), o.getDouble("avg"),
                o.getDouble("peak"), o.getBoolean("stop"), o.getDouble("proj"), o.getLong("ts"), o.optBoolean("demo"),
                traceFrom(o.optJSONArray("trace")), BrakeSpec.parse(o.optString("spec")))
        }
    }.getOrElse { emptyList() }

    private fun traceJson(t: List<TracePoint>): JSONArray {
        val step = maxOf(1, t.size / 200) // največ ~200 točk na meritev
        val arr = JSONArray()
        t.filterIndexed { i, _ -> i % step == 0 || i == t.lastIndex }.forEach { arr.put(JSONArray().put(it.tS).put(it.kmh)) }
        return arr
    }

    private fun traceFrom(arr: JSONArray?): List<TracePoint> =
        if (arr == null) emptyList() else (0 until arr.length()).map { arr.getJSONArray(it).let { p -> TracePoint(p.getDouble(0), p.getDouble(1)) } }

    companion object {
        /** id prvega vozila – uporablja prvotne ključe iz različice 1.0 */
        const val FIRST_ID = "first"

        /** oznake vozil iz zapisa `vehicles` (za preverjanje varnostne kopije) */
        internal fun vehicleIds(raw: String): List<String> = JSONArray(raw).let { a -> (0 until a.length()).map { i -> a.getJSONObject(i).also { o -> o.getString("name") }.getString("id") } }

        fun defaultDashboard() = listOf(
            DashboardItem(kind = WidgetKind.KEY_BARS),
            DashboardItem(kind = WidgetKind.DRIVETRAIN),
            DashboardItem(pid = PidKeys.RPM, display = DisplayMode.AUTO),
            DashboardItem(pid = PidKeys.SPEED, display = DisplayMode.NUMBER),
            DashboardItem(pid = PidKeys.COOLANT, display = DisplayMode.BAR),
            DashboardItem(pid = PidKeys.ADAPTER_VOLTAGE, display = DisplayMode.NUMBER),
            DashboardItem(pid = PidKeys.ENGINE_LOAD, display = DisplayMode.CHART),
        )

        private inline fun <reified E : Enum<E>> enumOr(name: String?, default: E): E =
            runCatching { enumValueOf<E>(name ?: "") }.getOrDefault(default)
    }
}
