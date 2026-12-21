package si.whitesmoke.obd

import android.app.Application
import si.whitesmoke.obd.background.ConnectionService
import si.whitesmoke.obd.platform.AndroidPlatform
import si.whitesmoke.obd.ui.AndroidUi

/** Androidova aplikacija: ustvari skupni vsebnik storitev (AppServices) z Androidovimi storitvami. */
class WhiteSmokeApp : Application() {
    lateinit var platform: AndroidPlatform; private set
    lateinit var services: AppServices; private set

    override fun onCreate() {
        super.onCreate()
        platform = AndroidPlatform(this)
        services = AppServices(platform, AndroidUi)
        ConnectionService.watch(this, services)
    }
}
