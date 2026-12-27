package si.whitesmoke.obd.health

import si.whitesmoke.obd.data.FuelType
import si.whitesmoke.obd.data.Vehicle
import si.whitesmoke.obd.i18n.L
import si.whitesmoke.obd.obd.DtcKind
import si.whitesmoke.obd.obd.DtcResult
import si.whitesmoke.obd.obd.FreezeFrame
import si.whitesmoke.obd.obd.LiveValue
import si.whitesmoke.obd.obd.dtc.DtcLibrary
import si.whitesmoke.obd.obd.monitor.Readiness
import si.whitesmoke.obd.obd.pid.PidCatalog
import si.whitesmoke.obd.obd.pid.PidKeys
import si.whitesmoke.obd.obd.pid.PidScale
import si.whitesmoke.obd.platform.fixed

/**
 * Poročilo za mehanika (FS-HLT-05, zahteva lastnika 12. 12. 2026): navadno besedilo za kopiranje ali PDF (FS-POR-01).
 * Namenoma brez VIN, lokacije in drugih osebnih podatkov (v PDF gre VIN le na izrecno izbiro uporabnika); česar aplikacija
 * ni prebrala, to tudi pove (prazno ni isto kot »brez napak«).
 */
object VehicleReport {

    fun summary(vehicle: Vehicle?): String {
        val sp = vehicle?.spec
        return listOfNotNull(
            vehicle?.make, sp?.model, vehicle?.year?.toString(), sp?.fuel?.takeIf { it != FuelType.UNKNOWN }?.label?.get(),
            sp?.displacementL?.let { it.fixed(1) + " l" }, sp?.powerKw?.let { it.fixed(0) + " kW" },
        ).joinToString(" · ")
    }

    val disclaimer get() = L("Informativno, ni diagnoza.", "For information only, not a diagnosis.").get()

    fun sections(
        dtc: DtcResult?, freeze: FreezeFrame?, readiness: Readiness?,
        insights: List<Insight>, values: Map<Int, LiveValue>, otherEcus: Map<String, List<String>>,
        make: String? = null, extra: List<ReportSection> = emptyList(),
    ): List<ReportSection> = buildList {
        val notRead = L("ni prebrano", "not read").get()
        val none = L("brez", "none").get()
        fun section(sl: String, en: String, rows: List<ReportRow>) = add(ReportSection(L(sl, en).get(), rows))
        section("Napake motorja", "Engine codes", when (dtc) {
            is DtcResult.Codes -> DtcKind.entries.map { k ->
                val name = when (k) {
                    DtcKind.STORED -> L("shranjene", "stored"); DtcKind.PENDING -> L("čakajoče", "pending"); DtcKind.PERMANENT -> L("trajne", "permanent")
                }
                ReportRow(name.get(), if (k in dtc.unsupported) notRead else dtc.byKind[k].orEmpty().joinToString().ifEmpty { none })
            } + if (dtc.partial) listOf(ReportRow(L("odgovor ni popoln, kod je lahko še več", "incomplete answer, there may be more codes").get())) else emptyList()
            else -> listOf(ReportRow(notRead))
        })
        if (otherEcus.isNotEmpty()) section("Napake drugih krmilnikov", "Codes of other control units",
            otherEcus.map { (n, c) -> ReportRow(n, c.joinToString().ifEmpty { none }) })
        // pomen in nujnost vsake kode, varnostna opozorila najprej (FS-DTC-11)
        val all = ((dtc as? DtcResult.Codes)?.codes.orEmpty() + otherEcus.values.flatten()).distinct().map { it to DtcLibrary.explain(it, make) }
        if (all.isNotEmpty()) section("Pomen kod", "Meaning of the codes", all.sortedByDescending { it.second.severity }.map { (c, e) ->
            ReportRow(c, e.title.get() + (e.failure?.let { " (" + it.get() + ")" } ?: "") + " – " + e.severity.label.get())
        } + all.filter { it.second.danger != null }.groupBy { it.second.danger!!.get() }.map { (t, c) -> ReportRow(L("Opozorilo", "Warning").get() + " " + c.joinToString(", ") { it.first }, t) })
        if (freeze != null && !freeze.isEmpty) section("Razmere ob napaki ${freeze.code.orEmpty()}", "Conditions at fault ${freeze.code.orEmpty()}",
            freeze.values.map { (d, v) -> ReportRow(d.name.get(), "${v.fixed(d.decimals)} ${d.unit}") })
        section("Samopreverjanja", "Self-tests", readiness?.monitors?.map {
            ReportRow(it.name.get(), (if (it.complete) L("opravljeno", "complete") else L("ni končano", "not complete")).get())
        } ?: listOf(ReportRow(notRead)))
        insights.firstOrNull { it.primary }?.let { r ->
            section("Najverjetnejši skupni vzrok (ocena)", "Most likely root cause (estimate)", buildList {
                add(ReportRow(r.title.get(), r.text.get()))
                r.chain.forEachIndexed { k, s -> add(ReportRow("${k + 1}. ${s.get()}")) }
                r.proof.forEach { add(ReportRow(L("Dokaz", "Evidence").get(), it.get())) }
                r.advice?.let { add(ReportRow(L("Kaj preveriti", "What to check").get(), it.get())) }
                add(ReportRow(L("Pojasni kode", "Explains the codes").get(), r.codes.joinToString()))
                if (r.unexplained.isNotEmpty()) add(ReportRow(L("Ne pojasni", "Does not explain").get(), r.unexplained.joinToString()))
            })
        }
        val warn = insights.filter { it.severity >= Severity.WARN && !it.primary }
        if (warn.isNotEmpty()) section("Opozorila aplikacije (ocena iz meritev)", "App warnings (estimated from readings)",
            warn.map { ReportRow(it.title.get(), it.text.get()) })
        addAll(extra)
        val shown = PidCatalog.all.filter { !PidKeys.isGps(it.key) && it.key in values && it.pid != PidScale.RANGES && it.pid != PidScale.MAF_RANGE }
        if (shown.isNotEmpty()) section("Trenutne vrednosti", "Current values",
            shown.map { d -> ReportRow(d.name.get(), "${values.getValue(d.key).value.fixed(d.decimals)} ${d.unit}") })
    }

    /** Navadno besedilo za kopiranje. */
    fun build(
        vehicle: Vehicle?, dtc: DtcResult?, freeze: FreezeFrame?, readiness: Readiness?,
        insights: List<Insight>, values: Map<Int, LiveValue>, otherEcus: Map<String, List<String>>, whenText: String,
        make: String? = null, extra: List<ReportSection> = emptyList(),
    ): String = buildString {
        appendLine("WhiteSmoke OBD · $whenText")
        summary(vehicle).takeIf { it.isNotEmpty() }?.let { appendLine(it) }
        sections(dtc, freeze, readiness, insights, values, otherEcus, make ?: vehicle?.make, extra).forEach { s ->
            appendLine(); appendLine(s.title.uppercase())
            s.rows.forEach { r -> appendLine("- ${r.label}" + (r.value?.let { ": $it" } ?: "")) }
        }
        appendLine()
        append(disclaimer)
    }
}
