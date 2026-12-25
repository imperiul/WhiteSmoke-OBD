package si.whitesmoke.obd.health

import si.whitesmoke.obd.i18n.L
import si.whitesmoke.obd.obd.DtcResult
import si.whitesmoke.obd.obd.ObdManager

/**
 * Branje vsega, kar potrebuje iskanje skupnega vzroka (FS-HLT-10): kode motorja, kode ostalih krmilnikov (ABS/VSC …),
 * razmere ob napaki in samopreverjanja z izpadi po valjih. Le obstoječa branja z dovoljenimi ukazi, drugo za drugim.
 */
object FaultReader {
    suspend fun all(obd: ObdManager, make: String?, toyota: Boolean, step: (L) -> Unit = {}) {
        step(L("motor", "engine"))
        val codes = obd.readCodes() as? DtcResult.Codes
        if (toyota) obd.readEcuCodes { step(it.label) }
        if (obd.canReadModules) obd.readModuleCodes(make) { step(it.title) }
        if (codes == null || codes.codes.isEmpty()) return
        step(L("razmere ob napaki", "conditions at the fault"))
        obd.readFreezeFrame()
        if (HealthKeys.aboutCylinders(codes.codes)) {
            step(L("samopreverjanja", "self-tests"))
            obd.readMonitorTests()
        }
    }
}
