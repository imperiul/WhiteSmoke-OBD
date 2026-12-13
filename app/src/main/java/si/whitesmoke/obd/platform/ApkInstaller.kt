package si.whitesmoke.obd.platform

import si.whitesmoke.obd.i18n.tr
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.content.pm.Signature
import android.os.Build
import androidx.core.content.FileProvider
import androidx.core.content.pm.PackageInfoCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import si.whitesmoke.obd.update.DownloadResult
import si.whitesmoke.obd.update.UpdateFile
import si.whitesmoke.obd.update.UpdateInfo
import si.whitesmoke.obd.update.UpdateInstaller
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

/**
 * Prenos in namestitev APK (FS-POS-02, VARNOST §4). Datoteka gre v zasebni predpomnilnik aplikacije; namestitev se ponudi
 * le, če se ujemajo velikost, prstni odtis SHA-256, ime paketa, višja različica in podpis. Namestitev potrdi uporabnik v
 * Androidovem oknu, kjer podpis preveri še sistem.
 */
class ApkInstaller(private val ctx: Context) : UpdateInstaller {
    private val dir = File(ctx.cacheDir, "updates")
    private val apk = File(dir, "WhiteSmokeOBD.apk")

    override val canInstall = true

    override suspend fun download(file: UpdateFile, onProgress: (Int) -> Unit): DownloadResult = withContext(Dispatchers.IO) {
        discard()
        dir.mkdirs()
        val part = File(dir, "download.part")
        val c = open(file.url)
        try {
            if (c.responseCode != 200) throw IOException("HTTP ${c.responseCode}")
            val md = MessageDigest.getInstance("SHA-256")
            var total = 0L
            var shown = -1
            c.inputStream.use { input ->
                part.outputStream().use { out ->
                    val buf = ByteArray(64 * 1024)
                    while (true) {
                        currentCoroutineContext().ensureActive()
                        val n = input.read(buf)
                        if (n < 0) break
                        total += n
                        if (total > file.size || total > UpdateInfo.MAX_BYTES) return@withContext DownloadResult.NOT_GENUINE
                        out.write(buf, 0, n)
                        md.update(buf, 0, n)
                        val p = (total * 100 / file.size).toInt()
                        if (p != shown) { shown = p; onProgress(p) }
                    }
                }
            }
            if (total < file.size) throw IOException(tr("Prenos je bil prekinjen.", "The download was interrupted."))
            val sha = md.digest().joinToString("") { "%02x".format(it) }
            if (sha != file.sha256 || !part.renameTo(apk) || !isOurs(apk)) return@withContext DownloadResult.NOT_GENUINE
            DownloadResult.OK
        } finally {
            c.disconnect()
        }
    }

    /** Preusmeritve sledi sam in vsak naslov preveri ([isAllowedDownloadUrl]); brez piškotkov. */
    private fun open(start: String): HttpURLConnection {
        var url = start
        repeat(4) {
            if (!isAllowedDownloadUrl(url)) throw IOException(tr("Naslov za prenos ni dovoljen.", "The download address is not allowed."))
            val c = URL(url).openConnection() as HttpURLConnection
            c.connectTimeout = 15_000
            c.readTimeout = 30_000
            c.instanceFollowRedirects = false
            c.useCaches = false
            c.setRequestProperty("User-Agent", "WhiteSmokeOBD")
            if (c.responseCode !in 301..308) return c
            url = c.getHeaderField("Location") ?: ""
            c.disconnect()
        }
        throw IOException(tr("Preveč preusmeritev.", "Too many redirects."))
    }

    @Suppress("DEPRECATION")
    private val signFlags = PackageManager.GET_SIGNATURES or (if (Build.VERSION.SDK_INT >= 28) PackageManager.GET_SIGNING_CERTIFICATES else 0)

    private fun isOurs(f: File): Boolean {
        val pm = ctx.packageManager
        val new = pm.getPackageArchiveInfo(f.path, signFlags) ?: return false
        val mine = pm.getPackageInfo(ctx.packageName, signFlags)
        if (new.packageName != ctx.packageName) return false
        if (PackageInfoCompat.getLongVersionCode(new) <= PackageInfoCompat.getLongVersionCode(mine)) return false
        // nekateri Androidi podpisa datoteke ne vrnejo; takrat ga ob namestitvi preveri sistem (drugačnega zavrne)
        val s = signers(new)
        return s.isEmpty() || s == signers(mine)
    }

    @Suppress("DEPRECATION")
    private fun signers(p: PackageInfo): Set<Signature> {
        val modern = if (Build.VERSION.SDK_INT >= 28) p.signingInfo?.apkContentsSigners else null
        return (modern ?: p.signatures).orEmpty().filterNotNull().toSet()
    }

    override fun install(): Boolean {
        if (!apk.exists()) return false
        val uri = FileProvider.getUriForFile(ctx, ctx.packageName + ".files", apk)
        return runCatching {
            ctx.startActivity(
                Intent(Intent.ACTION_VIEW).setDataAndType(uri, "application/vnd.android.package-archive")
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        }.isSuccess
    }

    override fun discard() { dir.listFiles()?.forEach { it.delete() } }
}
