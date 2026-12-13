package si.whitesmoke.obd.gps

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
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
import si.whitesmoke.obd.platform.GpsFix
import si.whitesmoke.obd.platform.LocationProvider

/**
 * GPS telefona kot vir podatkov (FS-GPS-01, odločitev 6. 12. 2026): lokacija se posluša SAMO, ko je kakšen podatek
 * GPS na zaslonu, vrednosti so samo v pomnilniku (prikaz v živo) in se nikoli ne shranijo ali pošljejo.
 * V demo načinu se pot izmisli (brez dovoljenja za lokacijo).
 */
class GpsSource(private val provider: LocationProvider, private val obd: ObdManager) {

    private val scope = MainScope()
    private var listening = false
    private var demoJob: Job? = null

    private val _permission = MutableStateFlow(provider.hasPermission())
    /** ali je lokacija dovoljena (za prikaz gumba »Dovoli lokacijo«) */
    val permission: StateFlow<Boolean> = _permission.asStateFlow()

    /** prevožena pot zadnjih [TRAIL_MAX] točk – samo v pomnilniku, ob zaprtju aplikacije izgine (FS-GPS-03) */
    private val _trail = MutableStateFlow<List<Pair<Double, Double>>>(emptyList())
    val trail: StateFlow<List<Pair<Double, Double>>> = _trail.asStateFlow()

    private fun track(lat: Double, lon: Double, accuracyM: Double?) {
        if (accuracyM != null && accuracyM > 50) return // nezanesljiva lega bi narisala skoke
        val last = _trail.value.lastOrNull()
        if (last != null && GeoMath.distanceM(last.first, last.second, lat, lon) < 5) return
        _trail.value = (_trail.value + (lat to lon)).takeLast(TRAIL_MAX)
    }

    init {
        scope.launch {
            combine(obd.demanded, obd.state, _permission) { d, s, _ -> d to s }.collect { (d, s) -> update(d, s) }
        }
    }

    fun hasPermission() = provider.hasPermission()

    /** Po odgovoru na prošnjo za dovoljenje (ali ob vrnitvi v aplikacijo). */
    fun refreshPermission() { _permission.value = hasPermission() }

    private fun update(demanded: Set<Int>, state: ConnectionState) {
        val want = demanded.any { PidKeys.isGps(it) }
        val demo = obd.demoVehicle != null && state is ConnectionState.Connected
        if (want && demo) startDemo() else stopDemo()
        if (want && !demo && hasPermission()) startReal() else stopReal()
    }

    private fun startReal() {
        if (listening) return
        listening = runCatching { provider.start(::publish) }.getOrDefault(false)
    }

    private fun stopReal() {
        if (!listening) return
        runCatching { provider.stop() }
        listening = false
    }

    private fun publish(l: GpsFix) {
        obd.publishLocal(PidKeys.GPS_LAT, l.lat)
        obd.publishLocal(PidKeys.GPS_LON, l.lon)
        l.altitude?.let { obd.publishLocal(PidKeys.GPS_ALT, it) }
        l.speed?.let { obd.publishLocal(PidKeys.GPS_SPEED, it * 3.6) }
        if (l.bearing != null && (l.speed ?: 0.0) > 1.0) obd.publishLocal(PidKeys.GPS_BEARING, l.bearing)
        l.accuracy?.let { obd.publishLocal(PidKeys.GPS_ACC, it) }
        track(l.lat, l.lon, l.accuracy)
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
                lat += m * cos(rad(bearing)) / 111_320.0
                lon += m * sin(rad(bearing)) / (111_320.0 * cos(rad(lat)))
                if (kmh > 3) bearing = (bearing + 1.5) % 360
                t += 1
                obd.publishLocal(PidKeys.GPS_LAT, lat)
                obd.publishLocal(PidKeys.GPS_LON, lon)
                obd.publishLocal(PidKeys.GPS_ALT, 300 + 12 * sin(t / 90))
                obd.publishLocal(PidKeys.GPS_SPEED, kmh * 0.97) // števec v vozilu kaže malo več
                if (kmh > 3) obd.publishLocal(PidKeys.GPS_BEARING, bearing)
                obd.publishLocal(PidKeys.GPS_ACC, 4.0)
                track(lat, lon, 4.0)
                delay(1000)
            }
        }
    }

    private fun rad(deg: Double) = deg * PI / 180.0

    private fun stopDemo() { demoJob?.cancel(); demoJob = null }

    companion object { const val TRAIL_MAX = 600 }
}

/** Preprosta geometrija za kratke razdalje. */
object GeoMath {
    /** zamik v metrih (vzhod, sever) od prve do druge točke */
    fun offsetM(lat0: Double, lon0: Double, lat: Double, lon: Double): Pair<Double, Double> =
        (lon - lon0) * 111_320.0 * cos(lat0 * PI / 180) to (lat - lat0) * 111_320.0

    fun distanceM(lat0: Double, lon0: Double, lat: Double, lon: Double): Double =
        offsetM(lat0, lon0, lat, lon).let { (x, y) -> sqrt(x * x + y * y) }

    /** ena od 8 strani neba (0 = sever, 2 = vzhod …) */
    fun octant(bearing: Double): Int = (((bearing % 360 + 360) % 360 + 22.5) / 45).toInt() % 8

    /** najkrajši zasuk od [from] do [to] v stopinjah (−180 … 180) */
    fun turn(from: Double, to: Double): Double = ((to - from) % 360 + 540) % 360 - 180
}
