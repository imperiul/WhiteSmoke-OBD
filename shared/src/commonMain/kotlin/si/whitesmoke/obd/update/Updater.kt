package si.whitesmoke.obd.update

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import si.whitesmoke.obd.json.JSONObject
import si.whitesmoke.obd.platform.HttpResponse
import si.whitesmoke.obd.platform.Prefs
import si.whitesmoke.obd.platform.currentTimeMillis
import si.whitesmoke.obd.platform.httpGet

/** Datoteka za namestitev na izdaji; [sha256] je prstni odtis, ki ga objavi GitHub. */
data class UpdateFile(val url: String, val size: Long, val sha256: String)

/** Novejša izdaja aplikacije; [file] = null, če je na tem telefonu ni mogoče namestiti neposredno (iPhone). */
data class AppUpdate(val version: String, val notes: String, val page: String, val file: UpdateFile?)

/**
 * Razbiranje odgovora GitHuba (FS-POS-01). Vse, kar ni točno v pričakovani obliki in iz repozitorija aplikacije, se
 * zavrže – odgovor je zunanji podatek.
 */
object UpdateInfo {
    const val REPO = "https://github.com/imperiul/WhiteSmoke-OBD"
    /** zadnja objavljena izdaja (brez osnutkov in predizdaj); pošlje se samo ta naslov, brez podatkov o telefonu */
    const val API = "https://api.github.com/repos/imperiul/WhiteSmoke-OBD/releases/latest"
    const val MAX_BYTES = 150_000_000L

    /** "v2.1.0" ali "2.1.0-debug" → [2, 1, 0]; null, če to ni različica */
    fun numbers(version: String): List<Int>? =
        Regex("^v?(\\d{1,4}(?:\\.\\d{1,4}){1,3})(?:-[a-z]+)?$").find(version.trim())?.groupValues?.get(1)?.split('.')?.map { it.toInt() }

    fun isNewer(candidate: String, current: String): Boolean {
        val a = numbers(candidate) ?: return false
        val b = numbers(current) ?: return false
        for (i in 0 until maxOf(a.size, b.size)) {
            val d = a.getOrElse(i) { 0 } - b.getOrElse(i) { 0 }
            if (d != 0) return d > 0
        }
        return false
    }

    /** Novejša izdaja ali null, če je nameščena najnovejša. [debug] izbere razvojni ali redni APK (podpisa sta različna). */
    fun parse(json: String, current: String, debug: Boolean): AppUpdate? {
        val o = JSONObject(json)
        val tag = o.getString("tag_name")
        requireNotNull(numbers(tag)) { "Neznana oznaka izdaje." }
        if (o.optBoolean("draft") || o.optBoolean("prerelease") || !isNewer(tag, current)) return null
        val assets = o.optJSONArray("assets")
        val file = (0 until (assets?.length() ?: 0)).mapNotNull { assets?.optJSONObject(it) }.firstNotNullOfOrNull { a ->
            val name = a.optString("name")
            val url = a.optString("browser_download_url")
            val sha = a.optString("digest").removePrefix("sha256:").lowercase()
            val size = a.optLong("size")
            UpdateFile(url, size, sha).takeIf {
                name.endsWith(".apk") && name.contains("-debug") == debug && url.startsWith("$REPO/releases/download/") &&
                    Regex("^[0-9a-f]{64}$").matches(sha) && size in 1..MAX_BYTES
            }
        }
        return AppUpdate(tag.removePrefix("v"), plain(o.optString("body")), "$REPO/releases/latest", file)
    }

    /** Opis izdaje brez oznak Markdown, skrajšan za okno. */
    fun plain(body: String): String = body.replace("\r", "").lines()
        .map { it.replace("**", "").replace("`", "").replace(Regex("^#+ *"), "").replace(Regex("^[-*] "), "• ").trim() }
        .fold(StringBuilder()) { sb, l ->
            // prelomljene vrstice istega odstavka se združijo
            if (l.isNotEmpty() && !l.startsWith("•") && sb.isNotEmpty() && !sb.endsWith("\n")) sb.append(' ').append(l)
            else { if (sb.isNotEmpty() && !sb.endsWith("\n")) sb.append('\n'); sb.append(l) }
        }.toString().trim().let { if (it.length > 1500) it.take(1500).substringBeforeLast(' ') + " …" else it }
}

enum class DownloadResult { OK, NETWORK, NOT_GENUINE }

/** Prenos in namestitev na telefonu (Android: ApkInstaller; iPhone tega ne omogoča). */
interface UpdateInstaller {
    val canInstall: Boolean
    /** Prenese in preveri datoteko; [onProgress] 0–100. */
    suspend fun download(file: UpdateFile, onProgress: (Int) -> Unit): DownloadResult
    /** Odpre sistemsko okno za namestitev že preverjene datoteke; namestitev vedno potrdi uporabnik. */
    fun install(): Boolean
    /** Pobriše ostanke prenosa. */
    fun discard()

    object None : UpdateInstaller {
        override val canInstall = false
        override suspend fun download(file: UpdateFile, onProgress: (Int) -> Unit) = DownloadResult.NETWORK
        override fun install() = false
        override fun discard() {}
    }
}

sealed interface UpdateState {
    data object Idle : UpdateState
    data object Checking : UpdateState
    data object Latest : UpdateState
    data object CheckFailed : UpdateState
    /** stanja z znano novejšo izdajo */
    sealed interface Found : UpdateState { val update: AppUpdate }
    data class Available(override val update: AppUpdate) : Found
    data class Downloading(override val update: AppUpdate, val percent: Int) : Found
    data class Ready(override val update: AppUpdate) : Found
    data class Failed(override val update: AppUpdate, val genuine: Boolean) : Found
}

/**
 * Preverjanje in prenos novih različic (FS-POS, odločitev lastnika 12. 12. 2026). Samodejno največ enkrat na dan in le,
 * če je vključeno v Nastavitvah; prenos se začne šele, ko ga uporabnik potrdi.
 */
class Updater(
    private val prefs: Prefs,
    private val version: String,
    private val installer: UpdateInstaller,
    private val scope: CoroutineScope = MainScope(),
    private val now: () -> Long = ::currentTimeMillis,
    private val fetch: suspend (String) -> HttpResponse = { httpGet(it, 8_000, 10_000) },
) {
    private val _state = MutableStateFlow<UpdateState>(UpdateState.Idle)
    val state: StateFlow<UpdateState> = _state.asStateFlow()
    /** okno s ponudbo posodobitve */
    private val _prompt = MutableStateFlow(false)
    val prompt: StateFlow<Boolean> = _prompt.asStateFlow()
    private var job: Job? = null
    /** razvojna in redna gradnja imata različen podpis – vsaka se posodobi s svojo datoteko */
    private val debug = version.endsWith("-debug")

    /** Ob zagonu: brez sporočil, če interneta ni ali je različica najnovejša. */
    fun autoCheck(enabled: Boolean) {
        if (!enabled || job?.isActive == true || _state.value is UpdateState.Found) return
        if (now() - prefs.getLong(LAST, 0) in 0 until DAY) return
        runCheck(manual = false)
    }

    fun checkNow() {
        if (job?.isActive == true) return
        if (_state.value is UpdateState.Found) _prompt.value = true else runCheck(manual = true)
    }

    private fun runCheck(manual: Boolean) {
        if (manual) _state.value = UpdateState.Checking
        job = scope.launch {
            try {
                val r = fetch(UpdateInfo.API)
                // 404 = v repozitoriju ni izdaje
                val u = if (r.code == 404) null else { require(r.code == 200) { "HTTP ${r.code}" }; UpdateInfo.parse(r.body, version, debug) }
                prefs.edit().putLong(LAST, now()).apply()
                if (u == null) {
                    installer.discard()
                    _state.value = if (manual) UpdateState.Latest else UpdateState.Idle
                } else {
                    _state.value = UpdateState.Available(if (installer.canInstall) u else u.copy(file = null))
                    val snoozed = prefs.getString(SNOOZED, null) == u.version && now() - prefs.getLong(SNOOZED_AT, 0) in 0 until SNOOZE
                    if (manual || !snoozed) _prompt.value = true
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _state.value = if (manual) UpdateState.CheckFailed else UpdateState.Idle
            }
        }
    }

    fun download() {
        val u = (_state.value as? UpdateState.Found)?.update ?: return
        val file = u.file ?: return
        if (job?.isActive == true) return
        // če namestitev ne bo dokončana (zaprto okno, ugasnjen telefon), se ob naslednjem zagonu ponudi spet
        prefs.edit().remove(LAST).apply()
        _state.value = UpdateState.Downloading(u, 0)
        job = scope.launch {
            val r = try {
                installer.download(file) { p -> if (_state.value is UpdateState.Downloading) _state.value = UpdateState.Downloading(u, p) }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                DownloadResult.NETWORK
            }
            if (r == DownloadResult.OK) {
                _state.value = UpdateState.Ready(u)
                installer.install()
            } else {
                installer.discard()
                _state.value = UpdateState.Failed(u, genuine = r != DownloadResult.NOT_GENUINE)
            }
        }
    }

    fun install(): Boolean = _state.value is UpdateState.Ready && installer.install()

    /** »Kasneje« ali prekinitev prenosa: ista različica se ponudi spet čez nekaj dni. */
    fun later() {
        val s = _state.value
        _prompt.value = false
        if (s is UpdateState.Downloading) {
            job?.cancel(); job = null
            installer.discard()
            _state.value = UpdateState.Available(s.update)
        }
        if (s is UpdateState.Found) prefs.edit().putString(SNOOZED, s.update.version).putLong(SNOOZED_AT, now()).apply()
    }

    companion object {
        private const val DAY = 24L * 3600 * 1000
        private const val SNOOZE = 3 * DAY
        private const val LAST = "update.lastCheck"
        private const val SNOOZED = "update.snoozed"
        private const val SNOOZED_AT = "update.snoozedAt"
    }
}
