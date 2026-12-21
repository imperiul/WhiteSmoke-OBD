package si.whitesmoke.obd.platform

import androidx.compose.runtime.Composable
import si.whitesmoke.obd.AppServices
import si.whitesmoke.obd.data.Vehicle
import si.whitesmoke.obd.health.PdfCanvas
import si.whitesmoke.obd.i18n.tr
import si.whitesmoke.obd.update.UpdateInstaller

/**
 * Storitve telefona, ki jih skupna koda potrebuje (Android: app/…/AndroidPlatform, iPhone: iosMain/IosPlatform).
 * Vse, kar zadeva brskalnik, odložišče ali datoteke, sproži le uporabnik s pritiskom gumba.
 */
interface AppPlatform {
    /** Trajna hramba nastavitev (Android: SharedPreferences `whitesmoke`, iPhone: NSUserDefaults). */
    val prefs: Prefs
    val versionName: String
    val location: LocationProvider
    val records: RecordStorage
    /** prenos in namestitev nove različice (samo Android) */
    val updates: UpdateInstaller get() = UpdateInstaller.None

    /** Odpre spletni naslov v brskalniku telefona; false, če ni brskalnika. */
    fun openUrl(url: String): Boolean
    /** Iskanje na spletu z brskalnikom telefona (iskanje izvede brskalnik, ne aplikacija). */
    fun webSearch(query: String)
    fun copyText(text: String)
    fun readClipboard(): String?
    /** Kratko obvestilo na zaslonu. */
    fun toast(text: String)
    /** Obvestilo z zvokom ob nevarni vrednosti (FS-OZD-02); vidno tudi, ko je odprta druga aplikacija. */
    fun alert(title: String, text: String) {}
    /** Nariše PDF (FS-POR-01); null, če ni uspelo. */
    fun renderPdf(draw: (PdfCanvas) -> Unit): ByteArray? = null
    /** Odpre okno telefona za deljenje datoteke; false, če ni uspelo. */
    fun shareFile(name: String, mime: String, bytes: ByteArray): Boolean = false
    /** Zapre aplikacijo (zavrnitev pogojev uporabe). Na iPhonu se aplikacija ne zapira – ostane pri pogojih. */
    fun exitApp()
}

/** Enak vmesnik kot Androidov SharedPreferences (zato se SettingsRepository skoraj ni spremenil). */
interface Prefs {
    fun getString(key: String, def: String?): String?
    fun getBoolean(key: String, def: Boolean): Boolean
    fun getInt(key: String, def: Int): Int
    fun getLong(key: String, def: Long): Long
    fun getFloat(key: String, def: Float): Float
    fun contains(key: String): Boolean
    fun edit(): PrefsEditor
}

interface PrefsEditor {
    fun putString(key: String, value: String?): PrefsEditor
    fun putBoolean(key: String, value: Boolean): PrefsEditor
    fun putInt(key: String, value: Int): PrefsEditor
    fun putLong(key: String, value: Long): PrefsEditor
    fun putFloat(key: String, value: Float): PrefsEditor
    fun remove(key: String): PrefsEditor
    fun apply()
}

/** Ena lokacija GPS (samo v pomnilniku, nikoli shranjena). */
class GpsFix(
    val lat: Double,
    val lon: Double,
    val altitude: Double?,
    /** m/s */
    val speed: Double?,
    val bearing: Double?,
    val accuracy: Double?,
)

/** Lokacija telefona v živo (Android LocationManager, iPhone CoreLocation). */
interface LocationProvider {
    fun hasPermission(): Boolean
    /** Začne poslušati; false, če ni mogoče. */
    fun start(onFix: (GpsFix) -> Unit): Boolean
    fun stop()
}

/** Datoteka posnetka CSV (FS-SNE-01). */
interface RecordFile {
    val name: String
    fun writeLine(line: String)
    fun flush()
    fun close()
}

interface RecordStorage {
    /** Nova datoteka (stari posnetki se zbrišejo). */
    fun create(): RecordFile
    /** Odpre okno za deljenje datoteke (e-pošta, Datoteke …). */
    fun share(file: RecordFile)
}

/**
 * Deli vmesnika, ki so na vsakem telefonu drugačni: izbira adapterja (Android: Bluetooth Classic + BLE;
 * iPhone: BLE + Wi-Fi) in prošnja za dovoljenje za lokacijo.
 */
interface PlatformUi {
    /**
     * Gumbi za izbiro in ponovno povezavo adapterja z obvestili. [extra] = skupni gumbi (npr. Prekini), ki se
     * prikažejo v isti vrsti.
     */
    @Composable
    fun AdapterControls(app: AppServices, active: Vehicle, extra: @Composable () -> Unit)

    /** Vrne funkcijo, ki vpraša za dovoljenje za lokacijo; [onResult] se pokliče po odgovoru. */
    @Composable
    fun rememberLocationRequest(onResult: () -> Unit): () -> Unit

    /** Prošnja za dovoljenje za obvestila ob prvi povezavi (Android 13+, iPhone); pri zavrnitvi se nič drugega ne spremeni. */
    @Composable
    fun NotificationPermission(app: AppServices) {}

    /** Vrne funkcijo (ime, vrsta, vsebina), ki uporabnika vpraša, kam shrani datoteko; [onDone] pove, ali je uspelo. */
    @Composable
    fun rememberFileSaver(onDone: (Boolean) -> Unit): (String, String, ByteArray) -> Unit

    /** Vrne funkcijo, ki odpre izbiro datoteke in prebere besedilo; null = datoteke ni mogoče prebrati. */
    @Composable
    fun rememberTextPicker(onText: (String?) -> Unit): () -> Unit
}

/** Odgovor spletnega vira (koda HTTP in besedilo). */
class HttpResponse(val code: Int, val body: String)

/**
 * Edini spletni strežniki, s katerimi se aplikacija sme povezati: iskanje podatkov vozila (FS-VOZ-05) in preverjanje nove
 * različice (api.github.com, FS-POS-01); OWASP MASVS-NETWORK.
 * Drug naslov ali naslov brez HTTPS se zavrne, še preden se karkoli pošlje.
 */
val ALLOWED_HOSTS = setOf("opendata.rdw.nl", "vpic.nhtsa.dot.gov", "www.fueleconomy.gov", "api.github.com")

/** Strežniki za prenos nove različice: GitHub in njegova shramba datotek, kamor preusmeri (FS-POS-02). */
val DOWNLOAD_HOSTS = setOf("github.com", "release-assets.githubusercontent.com", "objects.githubusercontent.com")

/** Največja velikost odgovora spletnega vira (zaščita pred prevelikimi ali zlonamernimi odgovori). */
const val MAX_RESPONSE_BYTES = 500_000

/** Ali je naslov dovoljen: samo https:// do strežnika na [ALLOWED_HOSTS], brez uporabnika, gesla in drugih vrat. */
fun isAllowedUrl(url: String): Boolean = isHttpsTo(url, ALLOWED_HOSTS)

fun isAllowedDownloadUrl(url: String): Boolean = isHttpsTo(url, DOWNLOAD_HOSTS)

private fun isHttpsTo(url: String, hosts: Set<String>): Boolean {
    if (!url.startsWith("https://")) return false
    val rest = url.removePrefix("https://")
    val authority = rest.substringBefore('/').substringBefore('?').substringBefore('#')
    if ('@' in authority || ':' in authority || '\\' in authority) return false
    return authority.lowercase() in hosts
}

/**
 * GET do dovoljenega vira (pošlje se le naslov; brez piškotkov, brez preusmeritev). Iskanje podatkov vozila
 * (VehicleLookup, EuVehicleData) le na pritisk gumba; preverjanje različice (Updater) samodejno, izklopljivo.
 */
suspend fun httpGet(url: String, connectTimeoutMs: Int, readTimeoutMs: Int): HttpResponse {
    if (!isAllowedUrl(url)) throw IllegalArgumentException(tr("Spletni naslov ni dovoljen.", "This web address is not allowed."))
    return platformHttpGet(url, connectTimeoutMs, readTimeoutMs, MAX_RESPONSE_BYTES)
}

/**
 * Izvedba za telefon: HTTPS GET brez preusmeritev in piškotkov; odgovor večji od [maxBytes] se zavrne.
 * Kliče jo le [httpGet] (po preverjanju naslova).
 */
expect suspend fun platformHttpGet(url: String, connectTimeoutMs: Int, readTimeoutMs: Int, maxBytes: Int): HttpResponse

/** Odstrani naglasna znamenja: "Škoda" → "Skoda" (kot Normalizer NFD + odstranitev \p{M}). */
expect fun stripAccents(s: String): String

/** Število v zapisu jezika ([langCode] = "en", "sl" …): ločilo tisočic in decimalna vejica/pika. */
expect fun formatLocalized(v: Double, decimals: Int, langCode: String): String

/** Kratek datum in ura v zapisu jezika (kot DateFormat SHORT/SHORT). */
expect fun formatDateTimeShort(ms: Long, langCode: String): String

/** Zakodira besedilo za spletni naslov (kot URLEncoder UTF-8, presledek = %20). */
fun urlEncode(s: String): String {
    val sb = StringBuilder()
    for (b in s.encodeToByteArray()) {
        val c = b.toInt() and 0xFF
        val ch = c.toChar()
        if (ch in 'a'..'z' || ch in 'A'..'Z' || ch in '0'..'9' || ch == '.' || ch == '-' || ch == '*' || ch == '_') sb.append(ch)
        else sb.append('%').append(c.hex(2))
    }
    return sb.toString()
}
