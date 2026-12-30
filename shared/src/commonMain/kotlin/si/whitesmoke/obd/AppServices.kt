package si.whitesmoke.obd

import kotlinx.coroutines.MainScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import si.whitesmoke.obd.data.Coffee
import si.whitesmoke.obd.data.Recorder
import si.whitesmoke.obd.data.SettingsRepository
import si.whitesmoke.obd.data.SpecFromCar
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.obd.monitor.MonitorResult
import si.whitesmoke.obd.gps.GpsSource
import si.whitesmoke.obd.health.BatteryWatch
import si.whitesmoke.obd.health.HealthMonitor
import si.whitesmoke.obd.i18n.Lang
import si.whitesmoke.obd.measure.MeasurementController
import si.whitesmoke.obd.measure.PowerWatch
import si.whitesmoke.obd.measure.TripWatch
import si.whitesmoke.obd.obd.ObdManager
import si.whitesmoke.obd.obd.vin.VinInfo
import si.whitesmoke.obd.platform.AppPlatform
import si.whitesmoke.obd.platform.PlatformUi
import si.whitesmoke.obd.service.BackgroundWatch
import si.whitesmoke.obd.service.CarLogWatch
import si.whitesmoke.obd.update.Updater

/**
 * Vsebnik storitev za celotno aplikacijo (en primerek, živi toliko kot proces) – enak na Androidu in iPhonu.
 * [platform] in [ui] dajo storitve in dele vmesnika, ki so odvisni od telefona.
 */
class AppServices(val platform: AppPlatform, val ui: PlatformUi) {
    val settings = SettingsRepository(platform.prefs)
    val obd: ObdManager
    val measurements: MeasurementController
    val gps: GpsSource
    val health: HealthMonitor
    val coffee = Coffee.Store(platform.prefs)
    val battery: BatteryWatch
    val trip: TripWatch
    val power: PowerWatch
    val log: CarLogWatch
    val background: BackgroundWatch
    val recorder: Recorder
    val updates = Updater(platform.prefs, platform.versionName, platform.updates)

    init {
        Lang.current = settings.settings.value.language
        obd = ObdManager().apply { profile = settings.settings.value.profile }
        measurements = MeasurementController(obd, settings)
        gps = GpsSource(platform.location, obd)
        health = HealthMonitor(obd, settings)
        battery = BatteryWatch(obd)
        trip = TripWatch(obd, settings)
        power = PowerWatch(obd, settings)
        log = CarLogWatch(obd, trip, settings)
        si.whitesmoke.obd.service.DiscoveryWatch(obd, settings)
        background = BackgroundWatch(obd, health, settings, platform)
        recorder = Recorder(obd, platform.records)
        MainScope().launch { obd.vehicle.collect { info -> if (info != null && obd.demoVehicle == null) matchVehicle(settings, info) } }
        // podatki vozila iz vozila samega (FS-VOZ-10): izpolnijo se le prazna polja, nič se ne prepiše
        MainScope().launch {
            var maxBoost: Double? = null
            while (true) {
                delay(5_000)
                if (obd.state.value !is ConnectionState.Connected || obd.demoVehicle != null) { maxBoost = null; obd.awaitConnection(); continue }
                val v = obd.values.value
                val map = v[0x0B]?.value
                if (map != null) maxBoost = maxOf(maxBoost ?: 0.0, map - (v[0x33]?.value ?: 101.0))
                val e = obd.engine.value
                val facts = SpecFromCar.Facts(e.fuelCode, e.diesel, obd.supported.value,
                    (obd.monitor.value as? MonitorResult.Tests)?.tests.orEmpty(), maxBoost)
                val active = settings.activeVehicle
                SpecFromCar.merge(active.spec, facts)?.let { spec -> settings.updateVehicle(active.id) { it.copy(spec = spec) } }
            }
        }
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
