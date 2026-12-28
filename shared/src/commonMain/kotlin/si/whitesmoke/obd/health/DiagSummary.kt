package si.whitesmoke.obd.health

import si.whitesmoke.obd.obd.DtcResult
import si.whitesmoke.obd.obd.EcuDtc
import si.whitesmoke.obd.obd.dtc.CodeStyle
import si.whitesmoke.obd.obd.dtc.DtcLibrary
import si.whitesmoke.obd.obd.dtc.DtcSeverity

/**
 * Prvi odgovor na zaslonu Diagnoza (FS-NVG-07): ali je kaj narobe. »Ni napak« se pove šele po celotnem odgovoru avta;
 * nujnost je le pri kodah, katerih pomen je znan (notranje številke proizvajalca je nimajo).
 */
data class DiagSummary(val state: State, /** vse kode */ val codes: Int, /** kode drugih krmilnikov */ val unitCodes: Int, val severity: DtcSeverity? = null) {
    enum class State { UNREAD, PARTIAL, CLEAN, CODES }

    companion object {
        fun of(engine: DtcResult?, others: List<EcuDtc.Codes>, make: String?, diesel: Boolean): DiagSummary {
            val own = engine as? DtcResult.Codes
            val main = own?.codes.orEmpty().toSet()
            val units = others.flatMap { it.codes }
            val all = main.toList() + units.filter { it !in main }
            val state = when {
                all.isNotEmpty() -> State.CODES
                own == null -> State.UNREAD
                own.partial || others.any { it.partial } -> State.PARTIAL
                else -> State.CLEAN
            }
            val worst = all.filterNot { CodeStyle.isInternal(it) }.maxOfOrNull { DtcLibrary.explain(it, make, diesel).severity }
            return DiagSummary(state, all.size, units.size, worst)
        }
    }
}
