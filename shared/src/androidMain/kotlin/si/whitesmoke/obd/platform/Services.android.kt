package si.whitesmoke.obd.platform

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.text.DateFormat
import java.text.Normalizer
import java.text.NumberFormat
import java.util.Date
import java.util.Locale

actual suspend fun httpGet(url: String, connectTimeoutMs: Int, readTimeoutMs: Int): HttpResponse = withContext(Dispatchers.IO) {
    val c = URL(url).openConnection() as HttpURLConnection
    try {
        c.connectTimeout = connectTimeoutMs
        c.readTimeout = readTimeoutMs
        c.instanceFollowRedirects = false
        c.setRequestProperty("Accept", "application/json")
        c.setRequestProperty("User-Agent", "WhiteSmokeOBD")
        val code = c.responseCode
        val body = if (code == 200) c.inputStream.bufferedReader().use { it.readText().take(500_000) } else ""
        HttpResponse(code, body)
    } finally {
        c.disconnect()
    }
}

actual fun stripAccents(s: String): String = Normalizer.normalize(s, Normalizer.Form.NFD).replace(Regex("\\p{M}"), "")

private fun locale(langCode: String): Locale = when (langCode) {
    "en" -> Locale.UK
    "sl" -> Locale.forLanguageTag("sl-SI")
    else -> Locale.forLanguageTag(langCode)
}

actual fun formatLocalized(v: Double, decimals: Int, langCode: String): String =
    NumberFormat.getNumberInstance(locale(langCode)).apply {
        minimumFractionDigits = decimals; maximumFractionDigits = decimals
    }.format(v)

actual fun formatDateTimeShort(ms: Long, langCode: String): String =
    DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT, Locale.forLanguageTag(langCode)).format(Date(ms))
