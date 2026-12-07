package si.whitesmoke.obd

import android.app.Application
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import si.whitesmoke.obd.data.SettingsRepository
import si.whitesmoke.obd.gps.GpsSource
import si.whitesmoke.obd.health.HealthMonitor
import si.whitesmoke.obd.i18n.Lang
import si.whitesmoke.obd.measure.MeasurementController
import si.whitesmoke.obd.obd.ObdManager
import si.whitesmoke.obd.obd.vin.VinInfo

/** Vsebnik storitev za celotno aplikacijo (en primerek, živi toliko kot proces). */
class WhiteSmokeApp : Application() {
    lateinit var settings: SettingsRepository; private set
    lateinit var obd: ObdManager; private set
    lateinit var measurements: MeasurementController; private set
    lateinit var gps: GpsSource; private set
    lateinit var health: HealthMonitor; private set
    lateinit var battery: si.whitesmoke.obd.health.BatteryWatch; private set
    lateinit var trip: si.whitesmoke.obd.measure.TripWatch; private set
    lateinit var recorder: si.whitesmoke.obd.data.Recorder; private set
    lateinit var coffee: si.whitesmoke.obd.data.Coffee.Store; private set

    override fun onCreate() {
        super.onCreate()
        settings = SettingsRepository(this)
        Lang.current = settings.settings.value.language
        obd = ObdManager().apply { profile = settings.settings.value.profile }
        measurements = MeasurementController(obd, settings)
        gps = GpsSource(this, obd)
        health = HealthMonitor(obd, settings)
        coffee = si.whitesmoke.obd.data.Coffee.Store(this)
        battery = si.whitesmoke.obd.health.BatteryWatch(obd)
        trip = si.whitesmoke.obd.measure.TripWatch(obd, settings)
        recorder = si.whitesmoke.obd.data.Recorder(this, obd)
        MainScope().launch { obd.vehicle.collect { info -> if (info != null && obd.demoVehicle == null) matchVehicle(settings, info) } }
    }

    companion object {
        /**
         * Prepoznava vozila ob povezavi (FS-VOZ-03): znan VIN izbere svoj profil; izbrani profil brez VIN ga
         * prevzame. Če ima izbrani profil drug VIN, se nič ne spremeni – zaslon Vozilo ponudi novo vozilo.
         */
        fun matchVehicle(repo: SettingsRepository, info: VinInfo) {
            val known = repo.vehicles.value.firstOrNull { it.vin == info.vin }
            val active = repo.activeVehicle
            when {
                known != null -> if (known.id != active.id) repo.selectVehicle(known.id)
                active.vin == null -> repo.updateVehicle(active.id) { it.copy(vin = info.vin, make = info.make, year = info.modelYear) }
            }
        }
    }
}
