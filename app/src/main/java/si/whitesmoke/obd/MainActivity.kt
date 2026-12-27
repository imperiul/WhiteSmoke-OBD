package si.whitesmoke.obd

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import java.util.Locale
import si.whitesmoke.obd.i18n.AppLanguage
import si.whitesmoke.obd.i18n.Lang
import si.whitesmoke.obd.ui.AppRoot

class MainActivity : ComponentActivity() {

    /** Jezik vmesnika iz nastavitev aplikacije (privzeto angleščina), ne iz jezika telefona (URS-JEZ-01). */
    override fun attachBaseContext(newBase: Context) {
        val lang = AppLanguage.of(newBase.getSharedPreferences("whitesmoke", MODE_PRIVATE).getString("language", "EN"))
        val locale = Locale.forLanguageTag(lang.code)
        Locale.setDefault(locale)
        val cfg = Configuration(newBase.resources.configuration).apply { setLocale(locale) }
        super.attachBaseContext(newBase.createConfigurationContext(cfg))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // zaslon ostane prižgan, dokler je aplikacija odprta (vožnja, meritve)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        // zaščita pred prekrivanjem (tapjacking, OWASP MASVS-PLATFORM-3): dotik se ne upošteva, če čez aplikacijo
        // leži okno druge aplikacije – pomembno pri potrditvi brisanja napak
        window.decorView.filterTouchesWhenObscured = true
        val host = application as WhiteSmokeApp
        host.platform.activity = java.lang.ref.WeakReference(this)
        val app = host.services
        Lang.current = app.settings.settings.value.language
        // demo način ni del vmesnika (odločitev lastnika 7. 12. 2026); za preizkuse na emulatorju le v razvojni gradnji
        if (BuildConfig.DEBUG && intent?.getBooleanExtra("demo", false) == true) app.obd.connectDemo(nimh = intent.getBooleanExtra("nimh", false), car = si.whitesmoke.obd.sim.DemoCar.of(intent.getStringExtra("car")),
            fault = si.whitesmoke.obd.sim.Fault.of(intent.getStringExtra("fault")), stn = intent.getBooleanExtra("stn", false), vin = intent.getStringExtra("vin"), secret = intent.getBooleanExtra("secret", false))
        setContent { AppRoot(app) }
    }
}
