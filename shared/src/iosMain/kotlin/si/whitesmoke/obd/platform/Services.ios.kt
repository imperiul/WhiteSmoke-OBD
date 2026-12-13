@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class, kotlinx.cinterop.BetaInteropApi::class)

package si.whitesmoke.obd.platform

import si.whitesmoke.obd.i18n.tr
import kotlinx.cinterop.ObjCSignatureOverride
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.Foundation.NSURLRequest
import platform.Foundation.NSURLSessionTask
import platform.Foundation.NSURLSessionTaskDelegateProtocol
import platform.darwin.NSObject
import platform.Foundation.NSDate
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSDateFormatterShortStyle
import platform.Foundation.NSDiacriticInsensitiveSearch
import platform.Foundation.NSHTTPURLResponse
import platform.Foundation.NSLocale
import platform.Foundation.NSMutableURLRequest
import platform.Foundation.NSNumber
import platform.Foundation.NSNumberFormatter
import platform.Foundation.NSNumberFormatterDecimalStyle
import platform.Foundation.NSString
import platform.Foundation.NSURL
import platform.Foundation.NSURLRequestReloadIgnoringLocalCacheData
import platform.Foundation.NSURLSession
import platform.Foundation.NSURLSessionConfiguration
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.create
import platform.Foundation.dataTaskWithRequest
import platform.Foundation.dateWithTimeIntervalSince1970
import platform.Foundation.HTTPShouldHandleCookies
import platform.Foundation.setValue
import platform.Foundation.stringByFoldingWithOptions
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

actual suspend fun platformHttpGet(url: String, connectTimeoutMs: Int, readTimeoutMs: Int, maxBytes: Int): HttpResponse =
    suspendCancellableCoroutine { cont ->
        val nsUrl = NSURL.URLWithString(url)
        if (nsUrl == null) {
            cont.resumeWithException(IllegalArgumentException(tr("Napačen spletni naslov.", "Invalid web address.")))
            return@suspendCancellableCoroutine
        }
        val req = NSMutableURLRequest.requestWithURL(nsUrl, NSURLRequestReloadIgnoringLocalCacheData, (connectTimeoutMs + readTimeoutMs) / 1000.0)
        req.setValue("application/json", forHTTPHeaderField = "Accept")
        req.setValue("WhiteSmokeOBD", forHTTPHeaderField = "User-Agent")
        req.HTTPShouldHandleCookies = false
        // brez piškotkov in predpomnilnika na disku (ephemeral)
        val config = NSURLSessionConfiguration.ephemeralSessionConfiguration
        config.HTTPShouldSetCookies = false
        config.HTTPCookieStorage = null
        config.URLCache = null
        val session = NSURLSession.sessionWithConfiguration(config, delegate = NoRedirects(), delegateQueue = null)
        val task = session.dataTaskWithRequest(req) { data, response, error ->
            if (error != null) {
                cont.resumeWithException(Exception(error.localizedDescription))
            } else if ((data?.length ?: 0uL) > maxBytes.toULong()) {
                cont.resumeWithException(Exception(tr("Odgovor spletnega vira je prevelik.", "The reply of the web source is too large.")))
            } else {
                val code = (response as? NSHTTPURLResponse)?.statusCode?.toInt() ?: 0
                val body = data?.let { NSString.create(data = it, encoding = NSUTF8StringEncoding)?.toString() } ?: ""
                cont.resume(HttpResponse(code, body))
            }
            session.finishTasksAndInvalidate()
        }
        cont.invokeOnCancellation { task.cancel() }
        task.resume()
    }

/** Preusmeritve se ne izvedejo (kot na Androidu): odgovor 3xx se vrne kot napaka, nič se ne pošlje drugam. */
private class NoRedirects : NSObject(), NSURLSessionTaskDelegateProtocol {
    @ObjCSignatureOverride
    override fun URLSession(
        session: NSURLSession,
        task: NSURLSessionTask,
        willPerformHTTPRedirection: NSHTTPURLResponse,
        newRequest: NSURLRequest,
        completionHandler: (NSURLRequest?) -> Unit,
    ) = completionHandler(null)
}

actual fun stripAccents(s: String): String =
    NSString.create(string = s).stringByFoldingWithOptions(NSDiacriticInsensitiveSearch, locale = null)

private fun localeId(langCode: String) = when (langCode) {
    "en" -> "en_GB"
    "sl" -> "sl_SI"
    else -> langCode
}

private val cacheLock = Lock()
private val numberFormatters = HashMap<String, NSNumberFormatter>()
private val dateFormatters = HashMap<String, NSDateFormatter>()

actual fun formatLocalized(v: Double, decimals: Int, langCode: String): String = cacheLock.withLock {
    val f = numberFormatters.getOrPut("$langCode/$decimals") {
        NSNumberFormatter().apply {
            numberStyle = NSNumberFormatterDecimalStyle
            locale = NSLocale(localeIdentifier = localeId(langCode))
            minimumFractionDigits = decimals.toULong()
            maximumFractionDigits = decimals.toULong()
        }
    }
    f.stringFromNumber(NSNumber(double = v)) ?: formatNumber(v, decimals)
}

actual fun formatDateTimeShort(ms: Long, langCode: String): String = cacheLock.withLock {
    val f = dateFormatters.getOrPut(langCode) {
        NSDateFormatter().apply {
            dateStyle = NSDateFormatterShortStyle
            timeStyle = NSDateFormatterShortStyle
            locale = NSLocale(localeIdentifier = localeId(langCode))
        }
    }
    f.stringFromDate(NSDate.dateWithTimeIntervalSince1970(ms / 1000.0))
}
