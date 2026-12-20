package si.whitesmoke.obd.measure

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import si.whitesmoke.obd.data.AppStore
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.obd.ObdManager
import si.whitesmoke.obd.obd.pid.PidKeys

/** Poveže [TripComputer] z živimi vrednostmi; pot se začne ob povezavi (ali ob »Ponastavi«). Nič se ne shrani. */
class TripWatch(private val obd: ObdManager, private val settings: AppStore) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var trip = newTrip()
    private val _state = MutableStateFlow(TripComputer.State())
    val state: StateFlow<TripComputer.State> = _state.asStateFlow()
    val keys = setOf(PidKeys.SPEED, FUEL_RATE, MAF)

    private fun newTrip() = TripComputer(petrolEstimate = obd.engine.value.let { TripComputer.canEstimate(settings.activeSpec?.fuel, it.fuelCode, it.diesel) })

    init {
        scope.launch {
            var lastT = -1.0
            var wasConnected = false
            obd.values.collect { values ->
                val connected = obd.state.value is ConnectionState.Connected
                if (connected && !wasConnected) reset()
                wasConnected = connected
                if (!connected) return@collect
                val t = listOfNotNull(values[PidKeys.SPEED], values[FUEL_RATE], values[MAF]).maxOfOrNull { it.timeMs } ?: return@collect
                if (t <= lastT) return@collect
                lastT = t
                fun fresh(k: Int) = values[k]?.takeIf { t - it.timeMs < 10_000 }?.value
                _state.value = trip.feed(t, fresh(PidKeys.SPEED), fresh(FUEL_RATE), fresh(MAF), values[PidKeys.RPM]?.takeIf { t - it.timeMs < 3_000 }?.value)
            }
        }
    }

    fun reset() { trip = newTrip(); _state.value = trip.state }

    companion object {
        const val FUEL_RATE = 0x5E
        const val MAF = 0x10
    }
}
