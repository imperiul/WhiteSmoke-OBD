package si.whitesmoke.obd.health

import si.whitesmoke.obd.data.FuelType
import si.whitesmoke.obd.data.Vehicle
import si.whitesmoke.obd.i18n.L
import si.whitesmoke.obd.obd.DtcKind
import si.whitesmoke.obd.obd.DtcResult
import si.whitesmoke.obd.obd.FreezeFrame
import si.whitesmoke.obd.obd.LiveValue
import si.whitesmoke.obd.obd.monitor.Readiness
import si.whitesmoke.obd.obd.pid.PidCatalog
import si.whitesmoke.obd.obd.pid.PidKeys
import si.whitesmoke.obd.platform.fixed

/**
 * Poročilo za mehanika (FS-HLT-05, zahteva lastnika 12. 12. 2026): navadno besedilo za kopiranje. Namenoma brez VIN,
 * lokacije in drugih osebnih podatkov; česar aplikacija ni prebrala, to tudi pove (prazno ni isto kot »brez napak«).
 */
object VehicleReport {

    fun build(
        vehicle: Vehicle?, dtc: DtcResult?, freeze: FreezeFrame?, readiness: Readiness?,
        insights: List<Insight>, values: Map<Int, LiveValue>, otherEcus: Map<String, List<String>>, whenText: String,
    ): String = buildString {
        val notRead = L("ni prebrano", "not read").get()
        fun head(sl: String, en: String) { appendLine(); appendLine(L(sl, en).get().uppercase()) }
        appendLine("WhiteSmoke OBD · $whenText")
        val sp = vehicle?.spec
        listOfNotNull(
            vehicle?.make, sp?.model, vehicle?.year?.toString(), sp?.fuel?.takeIf { it != FuelType.UNKNOWN }?.label?.get(),
            sp?.displacementL?.let { it.fixed(1) + " l" }, sp?.powerKw?.let { it.fixed(0) + " kW" },
        ).joinToString(" · ").takeIf { it.isNotEmpty() }?.let { appendLine(it) }

        head("Napake motorja", "Engine codes")
        when (dtc) {
            is DtcResult.Codes -> DtcKind.entries.forEach { k ->
                val name = when (k) {
                    DtcKind.STORED -> L("shranjene", "stored"); DtcKind.PENDING -> L("čakajoče", "pending"); DtcKind.PERMANENT -> L("trajne", "permanent")
                }
                appendLine("- ${name.get()}: " + if (k in dtc.unsupported) notRead else dtc.byKind[k].orEmpty().joinToString().ifEmpty { L("brez", "none").get() })
            }
            else -> appendLine("- $notRead")
        }
        if (otherEcus.isNotEmpty()) {
            head("Napake drugih krmilnikov", "Codes of other control units")
            otherEcus.forEach { (n, c) -> appendLine("- $n: " + c.joinToString().ifEmpty { L("brez", "none").get() }) }
        }
        if (freeze != null && !freeze.isEmpty) {
            head("Razmere ob napaki ${freeze.code.orEmpty()}", "Conditions at fault ${freeze.code.orEmpty()}")
            freeze.values.forEach { (d, v) -> appendLine("- ${d.name.get()}: ${v.fixed(d.decimals)} ${d.unit}") }
        }
        head("Samopreverjanja", "Self-tests")
        if (readiness == null) appendLine("- $notRead")
        else readiness.monitors.forEach { appendLine("- ${it.name.get()}: " + (if (it.complete) L("opravljeno", "complete") else L("ni končano", "not complete")).get()) }

        val warn = insights.filter { it.severity >= Severity.WARN }
        if (warn.isNotEmpty()) {
            head("Opozorila aplikacije (ocena iz meritev)", "App warnings (estimated from readings)")
            warn.forEach { appendLine("- ${it.title.get()}: ${it.text.get()}") }
        }
        val shown = PidCatalog.all.filter { !PidKeys.isGps(it.key) && it.key in values }
        if (shown.isNotEmpty()) {
            head("Trenutne vrednosti", "Current values")
            shown.forEach { d -> appendLine("- ${d.name.get()}: ${values.getValue(d.key).value.fixed(d.decimals)} ${d.unit}") }
        }
        appendLine()
        append(L("Informativno, ni diagnoza.", "For information only, not a diagnosis.").get())
    }
}
