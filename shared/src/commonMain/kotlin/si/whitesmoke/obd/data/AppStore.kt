package si.whitesmoke.obd.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import si.whitesmoke.obd.health.DriveSummary
import si.whitesmoke.obd.measure.AccelResult
import si.whitesmoke.obd.measure.BrakeEvent

/**
 * Kar skupna koda (meritve, opozorila, potovalni računalnik) potrebuje od lokalne hrambe.
 * Na Androidu ga izvaja SettingsRepository (SharedPreferences); na iPhonu bo lastna izvedba.
 */
interface AppStore {
    /** podatki motorja izbranega vozila (null = neznani) */
    val activeSpec: VehicleSpec?
    /** ali se ključni senzorji za opozorila berejo tudi v ozadju */
    val healthBackground: Flow<Boolean>
    /** povzetki preteklih voženj (za trende) */
    val drives: StateFlow<List<DriveSummary>>
    fun addDrive(d: DriveSummary)
    fun addAccel(r: AccelResult)
    fun addBrake(e: BrakeEvent)
}
