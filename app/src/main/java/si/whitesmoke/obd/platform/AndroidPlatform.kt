package si.whitesmoke.obd.platform

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.SearchManager
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.net.Uri
import android.os.Bundle
import android.os.Looper
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import java.io.BufferedWriter
import java.io.File
import java.lang.ref.WeakReference
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import si.whitesmoke.obd.BuildConfig
import si.whitesmoke.obd.background.Notifications
import si.whitesmoke.obd.health.PdfCanvas
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.string

/** Storitve Androida za skupno kodo (AppPlatform). */
class AndroidPlatform(private val ctx: Context) : AppPlatform {
    /** odprta aktivnost (za zaprtje aplikacije ob zavrnitvi pogojev) */
    var activity: WeakReference<Activity>? = null

    override val prefs: Prefs = SharedPrefs(ctx.getSharedPreferences("whitesmoke", Context.MODE_PRIVATE))
    override val versionName: String = BuildConfig.VERSION_NAME
    override val location: LocationProvider = AndroidLocation(ctx)
    override val records: RecordStorage = AndroidRecords(ctx)
    override val updates = ApkInstaller(ctx)

    private fun start(intent: Intent): Boolean = try {
        ctx.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); true
    } catch (_: ActivityNotFoundException) { false }

    override fun openUrl(url: String): Boolean = start(Intent(Intent.ACTION_VIEW, Uri.parse(url)))

    override fun webSearch(query: String) {
        if (start(Intent(Intent.ACTION_WEB_SEARCH).putExtra(SearchManager.QUERY, query))) return
        if (!openUrl("https://duckduckgo.com/?q=" + Uri.encode(query))) toast(string(R.string.dtc_no_browser))
    }

    override fun copyText(text: String) {
        val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("WhiteSmoke OBD", text))
    }

    override fun readClipboard(): String? {
        val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        return cm.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.coerceToText(ctx)?.toString()?.takeIf { it.isNotBlank() }
    }

    override fun toast(text: String) { Toast.makeText(ctx, text, Toast.LENGTH_LONG).show() }

    override fun alert(title: String, text: String) = Notifications.alert(ctx, title, text)

    override fun renderPdf(draw: (PdfCanvas) -> Unit): ByteArray? = runCatching { AndroidPdf().render(draw) }.getOrNull()

    override fun shareFile(name: String, mime: String, bytes: ByteArray): Boolean = runCatching {
        // ena sama začasna datoteka v mapi, ki jo FileProvider sme deliti
        val dir = File(ctx.cacheDir, "reports").apply { mkdirs(); listFiles()?.forEach { it.delete() } }
        val f = File(dir, name.replace(Regex("[^A-Za-z0-9._-]"), "_")).apply { writeBytes(bytes) }
        val uri = FileProvider.getUriForFile(ctx, ctx.packageName + ".files", f)
        val send = Intent(Intent.ACTION_SEND).setType(mime).putExtra(Intent.EXTRA_STREAM, uri).putExtra(Intent.EXTRA_SUBJECT, f.name)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION).apply { clipData = ClipData.newRawUri(f.name, uri) }
        start(Intent.createChooser(send, null).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION))
    }.getOrDefault(false)

    override fun exitApp() { activity?.get()?.finish() }
}

private class SharedPrefs(private val p: SharedPreferences) : Prefs {
    override fun getString(key: String, def: String?): String? = p.getString(key, def)
    override fun getBoolean(key: String, def: Boolean) = p.getBoolean(key, def)
    override fun getInt(key: String, def: Int) = p.getInt(key, def)
    override fun getLong(key: String, def: Long) = p.getLong(key, def)
    override fun getFloat(key: String, def: Float) = p.getFloat(key, def)
    override fun contains(key: String) = p.contains(key)
    override fun edit(): PrefsEditor = Editor(p.edit())

    private class Editor(private val e: SharedPreferences.Editor) : PrefsEditor {
        override fun putString(key: String, value: String?) = apply { e.putString(key, value) }
        override fun putBoolean(key: String, value: Boolean) = apply { e.putBoolean(key, value) }
        override fun putInt(key: String, value: Int) = apply { e.putInt(key, value) }
        override fun putLong(key: String, value: Long) = apply { e.putLong(key, value) }
        override fun putFloat(key: String, value: Float) = apply { e.putFloat(key, value) }
        override fun remove(key: String) = apply { e.remove(key) }
        override fun apply() = e.apply()
    }
}

/** GPS telefona (LocationManager); posluša le, ko je podatek GPS na zaslonu (GpsSource). */
private class AndroidLocation(private val ctx: Context) : LocationProvider {
    private val lm = ctx.getSystemService(LocationManager::class.java)
    private var listener: LocationListener? = null

    override fun hasPermission() =
        ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

    @SuppressLint("MissingPermission")
    override fun start(onFix: (GpsFix) -> Unit): Boolean {
        if (lm == null) return false
        val l = object : LocationListener {
            override fun onLocationChanged(location: Location) = onFix(location.toFix())
            override fun onProviderEnabled(provider: String) {}
            override fun onProviderDisabled(provider: String) {}
            // potrebno za Android < 11 (tam metoda nima privzete izvedbe)
            @Deprecated("Deprecated in Java")
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
        }
        lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000L, 0f, l, Looper.getMainLooper())
        listener = l
        return true
    }

    override fun stop() {
        listener?.let { runCatching { lm?.removeUpdates(it) } }
        listener = null
    }

    private fun Location.toFix() = GpsFix(
        lat = latitude, lon = longitude,
        altitude = if (hasAltitude()) altitude else null,
        speed = if (hasSpeed()) speed.toDouble() else null,
        bearing = if (hasBearing()) bearing.toDouble() else null,
        accuracy = if (hasAccuracy()) accuracy.toDouble() else null,
    )
}

/** Posnetki CSV v predpomnilniku; deljenje z Androidovim oknom za deljenje (FileProvider). */
private class AndroidRecords(private val ctx: Context) : RecordStorage {
    private class CsvFile(val file: File) : RecordFile {
        private val w: BufferedWriter = file.bufferedWriter()
        override val name: String get() = file.name
        override fun writeLine(line: String) { w.write(line); w.newLine() }
        override fun flush() = w.flush()
        override fun close() = w.close()
    }

    override fun create(): RecordFile {
        val dir = File(ctx.cacheDir, "recordings").apply { mkdirs(); listFiles()?.forEach { it.delete() } }
        return CsvFile(File(dir, "whitesmoke-" + SimpleDateFormat("yyyyMMdd-HHmmss", Locale.ROOT).format(Date()) + ".csv"))
    }

    override fun share(file: RecordFile) {
        val f = (file as CsvFile).file
        val uri = FileProvider.getUriForFile(ctx, ctx.packageName + ".files", f)
        val intent = Intent.createChooser(
            Intent(Intent.ACTION_SEND).setType("text/csv").putExtra(Intent.EXTRA_STREAM, uri)
                .putExtra(Intent.EXTRA_SUBJECT, f.name).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION),
            null,
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { ctx.startActivity(intent) }
    }
}
