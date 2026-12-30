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

actual suspend fun platformHttpGet(url: String, connectTimeoutMs: Int, readTimeoutMs: Int, maxBytes: Int): HttpResponse = withContext(Dispatchers.IO) {
    val c = URL(url).openConnection() as HttpURLConnection
    try {
        c.connectTimeout = connectTimeoutMs
        c.readTimeout = readTimeoutMs
        c.instanceFollowRedirects = false
        c.setRequestProperty("Accept", "application/json")
        c.setRequestProperty("User-Agent", "WhiteSmokeOBD")
        c.useCaches = false
        val code = c.responseCode
        val body = if (code == 200) readLimited(c, maxBytes) else ""
        HttpResponse(code, body)
    } finally {
        c.disconnect()
    }
}

/** Prebere največ [maxBytes] bajtov; večji odgovor se zavrne (ne prebere se v celoti v pomnilnik). */
private fun readLimited(c: HttpURLConnection, maxBytes: Int): String {
    val out = java.io.ByteArrayOutputStream()
    c.inputStream.use { input ->
        val buf = ByteArray(8192)
        while (true) {
            val n = input.read(buf)
            if (n < 0) break
            out.write(buf, 0, n)
            if (out.size() > maxBytes) throw java.io.IOException("Odgovor spletnega vira je prevelik.")
        }
    }
    return out.toString("UTF-8")
}

actual fun stripAccents(s: String): String = Normalizer.normalize(s, Normalizer.Form.NFD).replace(Regex("\\p{M}"), "")

private fun locale(langCode: String): Locale = when (langCode) {
    "en" -> Locale.UK
    "sl" -> Locale.forLanguageTag("sl-SI")
    else -> Locale.forLanguageTag(langCode)
}

/** Oblikovalnik je drag za izdelavo in ni varen za več niti, zato ima vsaka nit svoje. */
private val numberFormats = object : ThreadLocal<HashMap<String, NumberFormat>>() { override fun initialValue() = HashMap<String, NumberFormat>() }

actual fun formatLocalized(v: Double, decimals: Int, langCode: String): String =
    numberFormats.get()!!.getOrPut(langCode + decimals) {
        NumberFormat.getNumberInstance(locale(langCode)).apply { minimumFractionDigits = decimals; maximumFractionDigits = decimals }
    }.format(v)

actual fun formatDateTimeShort(ms: Long, langCode: String): String =
    DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT, Locale.forLanguageTag(langCode)).format(Date(ms))
