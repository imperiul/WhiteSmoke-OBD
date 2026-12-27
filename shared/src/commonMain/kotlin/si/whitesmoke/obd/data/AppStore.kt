package si.whitesmoke.obd.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf
import si.whitesmoke.obd.health.DriveSummary
import si.whitesmoke.obd.measure.AccelResult
import si.whitesmoke.obd.measure.BrakeEvent
import si.whitesmoke.obd.measure.PowerRecord

/**
 * Kar skupna koda (meritve, opozorila, potovalni računalnik) potrebuje od lokalne hrambe.
 * Na Androidu ga izvaja SettingsRepository (SharedPreferences); na iPhonu bo lastna izvedba.
 */
interface AppStore {
    /** podatki motorja izbranega vozila (null = neznani) */
    val activeSpec: VehicleSpec?
    /** znamka izbranega vozila (null = neznana) */
    val activeMake: String? get() = null
    /** ali se ključni senzorji za opozorila berejo tudi v ozadju */
    val healthBackground: Flow<Boolean>
    /** »Beri vse«: vsi podprti senzorji in hibridni podatki se berejo tudi neprikazani (FS-ELM-09) */
    val readAll: Flow<Boolean> get() = flowOf(false)
    /** povzetki preteklih voženj (za trende) */
    val drives: StateFlow<List<DriveSummary>>
    fun addDrive(d: DriveSummary)
    fun addAccel(r: AccelResult)
    fun addBrake(e: BrakeEvent)
    /** servisna knjižica aktivnega vozila (opomniki med opozorili) */
    val carLog: StateFlow<si.whitesmoke.obd.service.CarLog> get() = kotlinx.coroutines.flow.MutableStateFlow(si.whitesmoke.obd.service.CarLog())
    /** ukazi, na katere je aktivno vozilo odgovorilo (FS-VSE-03) */
    fun saveRawKnown(keys: Set<String>) {}
    /** kaj je iskanje neobjavljenih podatkov našlo pri vozilu [vehicleId] (FS-ISK-06) */
    fun saveDiscovery(vehicleId: String, text: String) {}
    /** največji navor in moč vožnje (FS-NAV-02); isti [PowerRecord.startMs] = posodobitev */
    fun savePower(r: PowerRecord) {}
}
