package si.whitesmoke.obd.background

import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.ServiceCompat
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import si.whitesmoke.obd.AppServices
import si.whitesmoke.obd.WhiteSmokeApp
import si.whitesmoke.obd.obd.ConnectionState

/**
 * Ohranja povezavo z avtom, ko je odprta druga aplikacija ali je zaslon ugasnjen (FS-OZD-01). Teče le med povezavo in le, če
 * je to v nastavitvah vklopljeno; uporabnik ga vidi kot stalno obvestilo z gumbom »Prekini«. Sam ne bere ničesar – branje je
 * isto kot pri odprti aplikaciji (ObdManager), storitev samo prepreči, da bi ga Android ustavil.
 */
class ConnectionService : Service() {
    private var wake: PowerManager.WakeLock? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val app = (application as WhiteSmokeApp).services
        if (intent?.action == ACTION_STOP) { disconnect(app); return START_NOT_STICKY }
        val type = if (Build.VERSION.SDK_INT >= 29) ServiceInfo.FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE else 0
        try {
            ServiceCompat.startForeground(this, Notifications.ONGOING_ID, Notifications.ongoing(this, app.settings.activeVehicle.name), type)
        } catch (_: Exception) { // npr. odvzeto dovoljenje za Bluetooth – aplikacija deluje naprej kot doslej
            stopSelf(); return START_NOT_STICKY
        }
        if (wake == null) wake = getSystemService(PowerManager::class.java)
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "whitesmoke:obd").apply { setReferenceCounted(false); acquire(MAX_AWAKE_MS) }
        return START_NOT_STICKY
    }

    private fun disconnect(app: AppServices) {
        app.measurements.cancel()
        app.measurements.setBrakeWatching(false)
        app.obd.disconnect()
        stopSelf()
    }

    /** Uporabnik je aplikacijo zaprl s seznama odprtih aplikacij – konča se tudi povezava. */
    override fun onTaskRemoved(rootIntent: Intent?) = disconnect((application as WhiteSmokeApp).services)

    override fun onDestroy() {
        wake?.let { if (it.isHeld) it.release() }
        wake = null
        super.onDestroy()
    }

    companion object {
        const val ACTION_STOP = "si.whitesmoke.obd.STOP"
        private const val MAX_AWAKE_MS = 12 * 3_600_000L

        /**
         * Zažene in ustavi storitev glede na stanje povezave in nastavitev. Povezavo vedno začne uporabnik v odprti aplikaciji,
         * zato zadošča startService (brez obveze startForegroundService, ki bi ob takojšnji prekinitvi zrušila aplikacijo).
         */
        fun watch(ctx: Context, app: AppServices) {
            MainScope().launch {
                combine(app.obd.state, app.settings.settings) { st, s ->
                    when {
                        !s.keepRunning -> false
                        st is ConnectionState.Connected -> true
                        st is ConnectionState.Connecting -> null // med ponovnim povezovanjem ostane, kot je
                        else -> false
                    }
                }.distinctUntilChanged().collect { on ->
                    val i = Intent(ctx, ConnectionService::class.java)
                    if (on == true) runCatching { ctx.startService(i) }
                    else if (on == false) ctx.stopService(i)
                }
            }
        }
    }
}
