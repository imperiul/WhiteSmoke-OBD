package si.whitesmoke.obd

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import si.whitesmoke.obd.platform.HttpResponse
import si.whitesmoke.obd.platform.Prefs
import si.whitesmoke.obd.platform.PrefsEditor
import si.whitesmoke.obd.platform.isAllowedDownloadUrl
import si.whitesmoke.obd.platform.isAllowedUrl
import si.whitesmoke.obd.update.DownloadResult
import si.whitesmoke.obd.update.UpdateFile
import si.whitesmoke.obd.update.UpdateInfo
import si.whitesmoke.obd.update.UpdateInstaller
import si.whitesmoke.obd.update.UpdateState
import si.whitesmoke.obd.update.Updater

/** FS-POS: preverjanje, prenos in ponudba nove različice (brez interneta, izmišljeni odgovori). */
class UpdaterTest {
    private val sha = "ab".repeat(32)
    private fun asset(name: String, url: String = "${UpdateInfo.REPO}/releases/download/v9.1.0/$name", digest: String? = "sha256:$sha", size: Long = 20_000_000) =
        """{"name":"$name","browser_download_url":"$url","size":$size,"digest":${digest?.let { "\"$it\"" }}}"""
    private fun release(tag: String = "v9.1.0", extra: String = "", vararg assets: String = arrayOf(asset("App-9.1.0-debug.apk"), asset("App-9.1.0.apk"), asset("App.ipa"))) =
        """{"tag_name":"$tag","draft":false,"prerelease":false,$extra"body":"## New\n- **Fast** and\n  nice\n- `b`","assets":[${assets.joinToString(",")}]}"""

    @Test fun comparesVersionsAsNumbers() {
        assertTrue(UpdateInfo.isNewer("v2.10.0", "2.9.9")); assertTrue(UpdateInfo.isNewer("2.1.1", "2.1.0-debug")); assertTrue(UpdateInfo.isNewer("3.0", "2.9.9"))
        assertFalse(UpdateInfo.isNewer("v2.1.0", "2.1.0-debug")); assertFalse(UpdateInfo.isNewer("v2.0.0", "2.1.0")); assertFalse(UpdateInfo.isNewer("2.1", "2.1.0"))
        assertFalse(UpdateInfo.isNewer("latest", "2.1.0")); assertFalse(UpdateInfo.isNewer("2.2.0", "?"))
    }

    @Test fun picksFileForThisBuildAndRejectsForeignOnes() {
        assertTrue(UpdateInfo.parse(release(), "2.1.0-debug", true)!!.file!!.url.endsWith("-debug.apk"))
        val u = UpdateInfo.parse(release(), "2.1.0", false)!!
        assertTrue(u.file!!.url.endsWith("App-9.1.0.apk")); assertEquals("9.1.0", u.version); assertEquals(sha, u.file!!.sha256)
        assertEquals("New\n• Fast and nice\n• b", u.notes)
        fun file(a: String) = UpdateInfo.parse(release(assets = arrayOf(a)), "2.1.0", false)!!.file
        assertNull(file(asset("App-debug.apk")))                                                     // drug podpis
        assertNull(file(asset("App.apk", url = "https://github.com/drugi/repo/releases/download/v9/App.apk")))
        assertNull(file(asset("App.apk", digest = null))); assertNull(file(asset("App.apk", digest = "sha256:12")))
        assertNull(file(asset("App.apk", size = 0))); assertNull(file(asset("App.apk", size = UpdateInfo.MAX_BYTES + 1)))
        assertNull(UpdateInfo.parse(release("v2.1.0"), "2.1.0", false))
        assertNull(UpdateInfo.parse(release().replace("\"prerelease\":false", "\"prerelease\":true"), "2.1.0", false))
    }

    @Test fun onlyGitHubHostsAreAllowed() {
        assertTrue(isAllowedUrl(UpdateInfo.API))
        assertTrue(isAllowedDownloadUrl("${UpdateInfo.REPO}/releases/download/v9/App.apk")); assertTrue(isAllowedDownloadUrl("https://release-assets.githubusercontent.com/x?sig=1"))
        listOf("http://github.com/x", "https://github.com.example.com/x", "https://github.com@example.com/x", "https://raw.githubusercontent.com/x", "").forEach { assertFalse(it, isAllowedDownloadUrl(it)) }
        // prenos ne sme do virov za vozila in obratno
        assertFalse(isAllowedUrl("https://github.com/x")); assertFalse(isAllowedDownloadUrl("https://opendata.rdw.nl/x"))
    }

    private class MemPrefs : Prefs {
        val m = HashMap<String, Any?>()
        override fun getString(key: String, def: String?) = m[key] as String? ?: def
        override fun getBoolean(key: String, def: Boolean) = m[key] as Boolean? ?: def
        override fun getInt(key: String, def: Int) = m[key] as Int? ?: def
        override fun getLong(key: String, def: Long) = m[key] as Long? ?: def
        override fun getFloat(key: String, def: Float) = m[key] as Float? ?: def
        override fun contains(key: String) = key in m
        override fun edit() = object : PrefsEditor {
            override fun putString(key: String, value: String?) = apply { m[key] = value }
            override fun putBoolean(key: String, value: Boolean) = apply { m[key] = value }
            override fun putInt(key: String, value: Int) = apply { m[key] = value }
            override fun putLong(key: String, value: Long) = apply { m[key] = value }
            override fun putFloat(key: String, value: Float) = apply { m[key] = value }
            override fun remove(key: String) = apply { m.remove(key) }
            override fun apply() {}
        }
    }

    private class FakeInstaller(var result: DownloadResult = DownloadResult.OK, override val canInstall: Boolean = true) : UpdateInstaller {
        var installs = 0; var discards = 0; var gate: CompletableDeferred<Unit>? = null
        override suspend fun download(file: UpdateFile, onProgress: (Int) -> Unit): DownloadResult { onProgress(40); gate?.await(); return result }
        override fun install(): Boolean { installs++; return true }
        override fun discard() { discards++ }
    }

    private var now = 1_000_000_000_000L
    private var calls = 0
    private var reply: () -> HttpResponse = { HttpResponse(200, release()) }
    private fun updater(i: UpdateInstaller, p: Prefs = MemPrefs()) =
        Updater(p, "2.1.0", false, i, CoroutineScope(Dispatchers.Unconfined), { now }) { assertEquals(UpdateInfo.API, it); calls++; reply() }

    @Test fun checksOnceADayAndRespectsSwitchAndLater() {
        val day = 24L * 3600 * 1000
        val p = MemPrefs()
        updater(FakeInstaller(), p).autoCheck(false); assertEquals(0, calls)
        val a = updater(FakeInstaller(), p); a.autoCheck(true)
        assertEquals(1, calls); assertTrue(a.prompt.value); a.later(); assertFalse(a.prompt.value)
        updater(FakeInstaller(), p).autoCheck(true); assertEquals(1, calls)                          // isti dan
        now += day + 1
        val b = updater(FakeInstaller(), p); b.autoCheck(true)
        assertEquals(2, calls); assertFalse(b.prompt.value); assertTrue(b.state.value is UpdateState.Available)
        b.checkNow(); assertTrue(b.prompt.value)                                                     // na zahtevo vedno
        now += 3 * day
        updater(FakeInstaller(), p).let { it.autoCheck(true); assertTrue(it.prompt.value) }
    }

    @Test fun silentWithoutInternetButReportsOnDemand() {
        reply = { throw java.io.IOException("ni povezave") }
        val p = MemPrefs(); val u = updater(FakeInstaller(), p)
        u.autoCheck(true); assertEquals(UpdateState.Idle, u.state.value); assertFalse(u.prompt.value)
        u.autoCheck(true); assertEquals(2, calls) // neuspeh ne šteje kot današnje preverjanje
        u.checkNow(); assertEquals(UpdateState.CheckFailed, u.state.value)
        reply = { HttpResponse(200, "<html>") }; u.checkNow(); assertEquals(UpdateState.CheckFailed, u.state.value)
        reply = { HttpResponse(404, "") }; u.checkNow(); assertEquals(UpdateState.Latest, u.state.value)
    }

    @Test fun installsOnlyVerifiedFileAfterConsent() {
        val p = MemPrefs(); val ok = FakeInstaller(); val u = updater(ok, p); u.autoCheck(true)
        assertEquals(0, ok.installs); assertFalse(u.install())
        u.download(); assertTrue(u.state.value is UpdateState.Ready); assertEquals(1, ok.installs)
        updater(FakeInstaller(), p).let { it.autoCheck(true); assertTrue(it.prompt.value) }          // nedokončana namestitev se ponudi spet
        val bad = FakeInstaller(DownloadResult.NOT_GENUINE); val v = updater(bad); v.autoCheck(true); v.download()
        assertFalse((v.state.value as UpdateState.Failed).genuine); assertEquals(0, bad.installs); assertTrue(bad.discards > 0); assertFalse(v.install())
        val phone = updater(FakeInstaller(canInstall = false)); phone.autoCheck(true)
        assertNull((phone.state.value as UpdateState.Available).update.file); phone.download(); assertNotNull(phone.state.value as? UpdateState.Available)
    }

    @Test fun cancelStopsDownload() {
        val i = FakeInstaller().apply { gate = CompletableDeferred() }; val u = updater(i); u.autoCheck(true); u.download()
        assertEquals(40, (u.state.value as UpdateState.Downloading).percent)
        u.later(); assertTrue(u.state.value is UpdateState.Available); i.gate!!.complete(Unit)
        assertEquals(0, i.installs); assertTrue(u.state.value is UpdateState.Available)
    }
}
