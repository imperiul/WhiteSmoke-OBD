package si.whitesmoke.obd.ios

import androidx.compose.ui.window.ComposeUIViewController
import kotlin.experimental.ExperimentalNativeApi
import kotlin.native.Platform
import platform.Foundation.NSProcessInfo
import platform.UIKit.UIViewController
import si.whitesmoke.obd.AppServices
import si.whitesmoke.obd.data.ThemeMode
import si.whitesmoke.obd.i18n.AppLanguage
import si.whitesmoke.obd.i18n.Lang
import si.whitesmoke.obd.ui.AppRoot
import si.whitesmoke.obd.ui.Tab
import si.whitesmoke.obd.ui.components.Terms

/** Skupne storitve aplikacije (en primerek, kot WhiteSmokeApp na Androidu). */
private val services: AppServices by lazy {
    val platform = IosPlatform()
    AppServices(platform, IosUi(platform.location))
}

/**
 * Glavni zaslon za gostiteljsko aplikacijo v Swiftu (ios/Sources/WhiteSmokeApp.swift). [onDarkChange] nastavi
 * barvo zgornje vrstice po temi aplikacije.
 */
fun MainViewController(onDarkChange: (Boolean) -> Unit): UIViewController {
    IosHooks.onDarkChange = onDarkChange
    val app = services
    val tab = debugSetup(app)
    return ComposeUIViewController { AppRoot(app, tab) }
}

/**
 * Samo razvojna gradnja (preizkusi v iPhone simulatorju na GitHub Actions): zagonski argumenti
 * `-demo` (demo vozilo), `-shot` (pogoji sprejeti, brez uvodnih oken), `-lang DE`, `-theme DARK`, `-tab SENSORS`.
 * V izdaji (.ipa) se ne upoštevajo – demo ni del vmesnika (odločitev lastnika 7. 12. 2026).
 */
@OptIn(ExperimentalNativeApi::class)
private fun debugSetup(app: AppServices): Tab {
    if (!Platform.isDebugBinary) return Tab.DASHBOARD
    val args = NSProcessInfo.processInfo.arguments.map { it.toString() }
    fun arg(name: String) = args.indexOf(name).takeIf { it >= 0 }?.let { args.getOrNull(it + 1) }
    arg("-lang")?.let { code ->
        val lang = AppLanguage.of(code.uppercase())
        app.settings.update { it.copy(language = lang) }
        Lang.current = lang
    }
    arg("-theme")?.let { t -> ThemeMode.entries.firstOrNull { it.name == t.uppercase() }?.let { m -> app.settings.update { it.copy(theme = m) } } }
    if ("-shot" in args) app.settings.update {
        it.copy(termsAccepted = Terms.VERSION, onboardingDone = true, lastSeenVersion = app.platform.versionName)
    }
    if ("-demo" in args) app.obd.connectDemo()
    return arg("-tab")?.let { t -> Tab.entries.firstOrNull { it.name == t.uppercase() } } ?: Tab.DASHBOARD
}
