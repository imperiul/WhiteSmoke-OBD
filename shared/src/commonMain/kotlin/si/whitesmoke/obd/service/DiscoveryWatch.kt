package si.whitesmoke.obd.service

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import si.whitesmoke.obd.data.SettingsRepository
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.obd.ObdManager
import si.whitesmoke.obd.obd.discover.DiscoveryStore

/** Ob povezavi pove, kateremu vozilu pripada iskanje, da se začeto nadaljuje tudi brez odprtega zaslona (FS-ISK-09). */
class DiscoveryWatch(obd: ObdManager, settings: SettingsRepository) {
    init {
        CoroutineScope(SupervisorJob() + Dispatchers.Default).launch {
            combine(obd.state, obd.vehicle, settings.vehicles, settings.activeId) { st, _, _, _ -> st is ConnectionState.Connected }.collect { on -> if (on) open(obd, settings) }
        }
    }

    companion object {
        /** Iskanje aktivnega vozila z najdenim v ostalih vozilih; ob istem vozilu se nič ne spremeni, v demu se nič ne shrani. */
        fun open(obd: ObdManager, settings: SettingsRepository) {
            val v = settings.activeVehicle
            val car = obd.vehicle.value
            val make = car?.make ?: v.make
            val saved = settings.discoveryOf(v.id)
            // priključen je drug avto kot izbrano vozilo: tuje iskanje se ne nadaljuje in ne prepiše
            val other = car?.vin != null && v.vin != null && car.vin != v.vin || !DiscoveryStore.fits(saved, make)
            if (obd.demoVehicle != null) return obd.setDiscovery(null, make, null)
            val others = settings.vehicles.value.filter { it.id != v.id || other }.mapNotNull { o -> settings.discoveryOf(o.id)?.let { o.make to it } }
            if (other) obd.setDiscovery(null, make, null, others) else obd.setDiscovery(v.id, make, saved, others)
        }
    }
}
