@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package si.whitesmoke.obd.ios

import kotlinx.cinterop.CPointer
import kotlinx.cinterop.useContents
import platform.CoreLocation.CLLocation
import platform.CoreLocation.CLLocationManager
import platform.CoreLocation.CLLocationManagerDelegateProtocol
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedAlways
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedWhenInUse
import platform.CoreLocation.kCLLocationAccuracyBest
import platform.Foundation.NSBundle
import platform.Foundation.NSDate
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSLocale
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSURL
import platform.Foundation.NSUserDefaults
import platform.Foundation.NSUserDomainMask
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIAlertController
import platform.UIKit.UIAlertControllerStyleAlert
import platform.UIKit.UIApplication
import platform.UIKit.UIPasteboard
import platform.UIKit.UIViewController
import platform.darwin.DISPATCH_TIME_NOW
import platform.darwin.NSObject
import platform.darwin.dispatch_after
import platform.darwin.dispatch_get_main_queue
import platform.darwin.dispatch_time
import platform.posix.FILE
import platform.posix.fclose
import platform.posix.fflush
import platform.posix.fopen
import platform.posix.fputs
import si.whitesmoke.obd.platform.AppPlatform
import si.whitesmoke.obd.platform.GpsFix
import si.whitesmoke.obd.platform.LocationProvider
import si.whitesmoke.obd.platform.Prefs
import si.whitesmoke.obd.platform.PrefsEditor
import si.whitesmoke.obd.platform.RecordFile
import si.whitesmoke.obd.platform.RecordStorage
import si.whitesmoke.obd.platform.urlEncode

/** Povezave med Kotlinom in gostiteljsko aplikacijo v Swiftu (ios/Sources). */
object IosHooks {
    /** Swift nastavi barvo zgornje vrstice (ura, baterija) po temi aplikacije. */
    var onDarkChange: ((Boolean) -> Unit)? = null
}

/** Trenutno vidni zaslon (za okno za deljenje in obvestila). */
internal fun topViewController(): UIViewController? {
    var vc = UIApplication.sharedApplication.keyWindow?.rootViewController
    while (vc?.presentedViewController != null) vc = vc.presentedViewController
    return vc
}

/** Storitve iPhona za skupno kodo (AppPlatform). */
class IosPlatform : AppPlatform {
    override val prefs: Prefs = UserDefaultsPrefs(NSUserDefaults.standardUserDefaults)
    override val versionName: String =
        NSBundle.mainBundle.objectForInfoDictionaryKey("CFBundleShortVersionString") as? String ?: "?"
    override val location: IosLocation = IosLocation()
    override val records: RecordStorage = IosRecords()

    override fun openUrl(url: String): Boolean {
        val u = NSURL.URLWithString(url) ?: return false
        UIApplication.sharedApplication.openURL(u, options = emptyMap<Any?, Any?>(), completionHandler = null)
        return true
    }

    override fun webSearch(query: String) {
        openUrl("https://duckduckgo.com/?q=" + urlEncode(query))
    }

    override fun copyText(text: String) { UIPasteboard.generalPasteboard.string = text }

    override fun readClipboard(): String? = UIPasteboard.generalPasteboard.string?.takeIf { it.isNotBlank() }

    /** Kratko obvestilo: okno, ki se samo zapre po dveh sekundah. */
    override fun toast(text: String) {
        val vc = topViewController() ?: return
        val alert = UIAlertController.alertControllerWithTitle(null, message = text, preferredStyle = UIAlertControllerStyleAlert)
        vc.presentViewController(alert, animated = true, completion = null)
        dispatch_after(dispatch_time(DISPATCH_TIME_NOW, 2_000_000_000L), dispatch_get_main_queue()) {
            alert.dismissViewControllerAnimated(true, completion = null)
        }
    }

    override fun alert(title: String, text: String) = IosNotifications.show(title, text)
    override fun renderPdf(draw: (si.whitesmoke.obd.health.PdfCanvas) -> Unit): ByteArray? = runCatching { IosPdf().render(draw) }.getOrNull()
    override fun shareFile(name: String, mime: String, bytes: ByteArray): Boolean = shareBytes(name, bytes)

    /** Aplikacij na iPhonu se ne zapira (Applova pravila) – ob zavrnitvi pogojev ostane okno s pogoji. */
    override fun exitApp() {}
}

/** Nastavitve v NSUserDefaults (enaki ključi kot SharedPreferences `whitesmoke` na Androidu). */
private class UserDefaultsPrefs(private val d: NSUserDefaults) : Prefs {
    override fun getString(key: String, def: String?): String? = d.stringForKey(key) ?: def
    override fun getBoolean(key: String, def: Boolean) = if (d.objectForKey(key) == null) def else d.boolForKey(key)
    override fun getInt(key: String, def: Int) = if (d.objectForKey(key) == null) def else d.integerForKey(key).toInt()
    override fun getLong(key: String, def: Long) = if (d.objectForKey(key) == null) def else d.integerForKey(key)
    override fun getFloat(key: String, def: Float) = if (d.objectForKey(key) == null) def else d.floatForKey(key)
    override fun contains(key: String) = d.objectForKey(key) != null
    override fun edit(): PrefsEditor = Editor()

    private inner class Editor : PrefsEditor {
        private val ops = ArrayList<() -> Unit>()
        override fun putString(key: String, value: String?) = apply { ops += { if (value == null) d.removeObjectForKey(key) else d.setObject(value, forKey = key) } }
        override fun putBoolean(key: String, value: Boolean) = apply { ops += { d.setBool(value, forKey = key) } }
        override fun putInt(key: String, value: Int) = apply { ops += { d.setInteger(value.toLong(), forKey = key) } }
        override fun putLong(key: String, value: Long) = apply { ops += { d.setInteger(value, forKey = key) } }
        override fun putFloat(key: String, value: Float) = apply { ops += { d.setFloat(value, forKey = key) } }
        override fun remove(key: String) = apply { ops += { d.removeObjectForKey(key) } }
        override fun apply() { ops.forEach { it() }; ops.clear() }
    }
}

/** GPS telefona v živo (CoreLocation); nič se ne shranjuje. */
class IosLocation : LocationProvider {
    private val delegate = LocationDelegate()
    private val manager = CLLocationManager().also { it.delegate = delegate }

    override fun hasPermission(): Boolean {
        val s = manager.authorizationStatus
        return s == kCLAuthorizationStatusAuthorizedWhenInUse || s == kCLAuthorizationStatusAuthorizedAlways
    }

    /** Prošnja za lokacijo »med uporabo aplikacije« (FS-GPS-02). */
    fun request(onResult: () -> Unit) {
        delegate.onAuth = onResult
        manager.requestWhenInUseAuthorization()
    }

    override fun start(onFix: (GpsFix) -> Unit): Boolean {
        delegate.onFix = onFix
        manager.desiredAccuracy = kCLLocationAccuracyBest
        manager.startUpdatingLocation()
        return true
    }

    override fun stop() {
        manager.stopUpdatingLocation()
        delegate.onFix = null
    }
}

/** Sprejemnik dogodkov CoreLocation (razred Objective-C ne sme hkrati izvajati vmesnika Kotlina). */
private class LocationDelegate : NSObject(), CLLocationManagerDelegateProtocol {
    var onFix: ((GpsFix) -> Unit)? = null
    var onAuth: (() -> Unit)? = null

    override fun locationManagerDidChangeAuthorization(manager: CLLocationManager) {
        onAuth?.invoke()
    }

    override fun locationManager(manager: CLLocationManager, didUpdateLocations: List<*>) {
        val l = didUpdateLocations.lastOrNull() as? CLLocation ?: return
        val (lat, lon) = l.coordinate.useContents { latitude to longitude }
        onFix?.invoke(
            GpsFix(
                lat = lat, lon = lon,
                altitude = if (l.verticalAccuracy >= 0) l.altitude else null,
                speed = l.speed.takeIf { it >= 0 },
                bearing = l.course.takeIf { it >= 0 },
                accuracy = l.horizontalAccuracy.takeIf { it >= 0 },
            ),
        )
    }
}

/** Posnetki CSV v mapi Dokumenti aplikacije (vidni tudi v aplikaciji Datoteke); deljenje z oknom za deljenje. */
private class IosRecords : RecordStorage {
    private class CsvFile(val path: String, override val name: String) : RecordFile {
        private var f: CPointer<FILE>? = fopen(path, "w")
        override fun writeLine(line: String) { f?.let { fputs(line + "\n", it) } }
        override fun flush() { f?.let { fflush(it) } }
        override fun close() { f?.let { fclose(it) }; f = null }
    }

    private fun dir(): String {
        val docs = NSSearchPathForDirectoriesInDomains(NSDocumentDirectory, NSUserDomainMask, true).first() as String
        val d = "$docs/recordings"
        NSFileManager.defaultManager.createDirectoryAtPath(d, withIntermediateDirectories = true, attributes = null, error = null)
        return d
    }

    override fun create(): RecordFile {
        val d = dir()
        val fm = NSFileManager.defaultManager
        fm.contentsOfDirectoryAtPath(d, error = null)?.forEach { fm.removeItemAtPath("$d/$it", error = null) }
        val fmt = NSDateFormatter().apply {
            dateFormat = "yyyyMMdd-HHmmss"
            locale = NSLocale(localeIdentifier = "en_US_POSIX")
        }
        val name = "whitesmoke-" + fmt.stringFromDate(NSDate()) + ".csv"
        return CsvFile("$d/$name", name)
    }

    override fun share(file: RecordFile) {
        val url = NSURL.fileURLWithPath((file as CsvFile).path)
        val vc = UIActivityViewController(activityItems = listOf(url), applicationActivities = null)
        topViewController()?.presentViewController(vc, animated = true, completion = null)
    }
}
