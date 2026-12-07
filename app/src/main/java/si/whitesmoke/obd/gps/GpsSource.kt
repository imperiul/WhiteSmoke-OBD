package si.whitesmoke.obd.gps

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Job
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.obd.ObdManager
import si.whitesmoke.obd.obd.pid.PidKeys
import kotlin.math.cos
import kotlin.math.sin

/**
 * GPS telefona kot vir podatkov (FS-GPS-01, odločitev 6. 12. 2026): lokacija se posluša SAMO, ko je kakšen podatek
 * GPS na zaslonu, vrednosti so samo v pomnilniku (prikaz v živo) in se nikoli ne shranijo ali pošljejo.
 * V demo načinu se pot izmisli (brez dovoljenja za lokacijo).
 */
class GpsSource(private val ctx: Context, private val obd: ObdManager) {

    private val scope = MainScope()
    private val lm = ctx.getSystemService(LocationManager::class.java)
    private var listening = false
    private var demoJob: Job? = null

    private val _permission = MutableStateFlow(hasPermission())
    /** ali je lokacija dovoljena (za prikaz gumba »Dovoli lokacijo«) */
    val permission: StateFlow<Boolean> = _permission.asStateFlow()

    private val listener = object : LocationListener {
        override fun onLocationChanged(location: Location) = publish(location)
        override fun onProviderEnabled(provider: String) {}
        override fun onProviderDisabled(provider: String) {}
        // potrebno za Android < 11 (tam metoda nima privzete izvedbe)
        @Deprecated("Deprecated in Java")
        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
    }

    init {
        scope.launch {
            combine(obd.demanded, obd.state, _permission) { d, s, _ -> d to s }.collect { (d, s) -> update(d, s) }
        }
    }

    fun hasPermission() =
        ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

    /** Po odgovoru na prošnjo za dovoljenje (ali ob vrnitvi v aplikacijo). */
    fun refreshPermission() { _permission.value = hasPermission() }

    private fun update(demanded: Set<Int>, state: ConnectionState) {
        val want = demanded.any { PidKeys.isGps(it) }
        val demo = obd.demoVehicle != null && state is ConnectionState.Connected
        if (want && demo) startDemo() else stopDemo()
        if (want && !demo && hasPermission()) startReal() else stopReal()
    }

    @SuppressLint("MissingPermission")
    private fun startReal() {
        if (listening || lm == null) return
        listening = runCatching {
            lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000L, 0f, listener, Looper.getMainLooper())
            true
        }.getOrDefault(false)
    }

    private fun stopReal() {
        if (!listening) return
        runCatching { lm?.removeUpdates(listener) }
        listening = false
    }

    private fun publish(l: Location) {
        obd.publishLocal(PidKeys.GPS_LAT, l.latitude)
        obd.publishLocal(PidKeys.GPS_LON, l.longitude)
        if (l.hasAltitude()) obd.publishLocal(PidKeys.GPS_ALT, l.altitude)
        if (l.hasSpeed()) obd.publishLocal(PidKeys.GPS_SPEED, l.speed * 3.6)
        if (l.hasBearing() && l.speed > 1f) obd.publishLocal(PidKeys.GPS_BEARING, l.bearing.toDouble())
        if (l.hasAccuracy()) obd.publishLocal(PidKeys.GPS_ACC, l.accuracy.toDouble())
    }

    /** Izmišljena pot za demo: krožna vožnja z hitrostjo simuliranega vozila. */
    private fun startDemo() {
        if (demoJob?.isActive == true) return
        demoJob = scope.launch {
            var lat = 46.0
            var lon = 14.5
            var bearing = 0.0
            var t = 0.0
            while (isActive) {
                val kmh = obd.demoVehicle?.value(PidKeys.SPEED) ?: 0.0
                val m = kmh / 3.6
                lat += m * cos(Math.toRadians(bearing)) / 111_320.0
                lon += m * sin(Math.toRadians(bearing)) / (111_320.0 * cos(Math.toRadians(lat)))
                if (kmh > 3) bearing = (bearing + 1.5) % 360
                t += 1
                obd.publishLocal(PidKeys.GPS_LAT, lat)
                obd.publishLocal(PidKeys.GPS_LON, lon)
                obd.publishLocal(PidKeys.GPS_ALT, 300 + 12 * sin(t / 90))
                obd.publishLocal(PidKeys.GPS_SPEED, kmh * 0.97) // števec v vozilu kaže malo več
                if (kmh > 3) obd.publishLocal(PidKeys.GPS_BEARING, bearing)
                obd.publishLocal(PidKeys.GPS_ACC, 4.0)
                delay(1000)
            }
        }
    }

    private fun stopDemo() { demoJob?.cancel(); demoJob = null }
}
