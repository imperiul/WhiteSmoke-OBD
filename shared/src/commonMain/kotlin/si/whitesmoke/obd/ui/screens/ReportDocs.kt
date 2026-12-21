package si.whitesmoke.obd.ui.screens

import si.whitesmoke.obd.AppServices
import si.whitesmoke.obd.health.Insight
import si.whitesmoke.obd.health.ReportDoc
import si.whitesmoke.obd.health.ReportRow
import si.whitesmoke.obd.health.ReportSection
import si.whitesmoke.obd.health.VehicleReport
import si.whitesmoke.obd.i18n.Lang
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.string
import si.whitesmoke.obd.measure.Records
import si.whitesmoke.obd.obd.toyota.HybridHealth
import si.whitesmoke.obd.service.Days
import si.whitesmoke.obd.ui.components.Fmt

/** Vsebina poročila PDF (FS-POR-01): stanje vozila, rekordi in servisna knjižica; VIN le, če ga uporabnik izrecno vključi. */
internal fun reportDoc(app: AppServices, insights: List<Insight>, ecus: Map<String, List<String>>, whenText: String, withVin: Boolean): ReportDoc {
    val v = app.settings.activeVehicle
    val log = app.settings.carLog.value
    val vin = (app.obd.vehicle.value?.vin ?: v.vin).takeIf { withVin }
    val odo = log.odoKm?.let { string(R.string.srv_odo) + ": " + Fmt.num(it, 0) + " km" + if (log.odoMeasured) "" else " (" + string(R.string.pdf_estimate) + ")" }
    val sections = VehicleReport.sections(app.obd.dtc.value, app.obd.freezeFrame.value, app.obd.readiness.value, insights, app.obd.values.value, ecus).toMutableList()
    // baterije pred trenutnimi vrednostmi: 12 V (izmerjeno v tej povezavi) in pogonska (ugotovitve kot na zaslonu Hibrid)
    val at = sections.size - 1
    val b = app.battery.state.value
    // hibrid nima klasičnega zaganjalnika, zato napetosti ob zagonu ni
    val low = listOfNotNull(
        b.restingV?.let { ReportRow(string(R.string.bat_resting_v), Fmt.num(it, 1) + " V") },
        b.crankMinV?.takeIf { app.obd.hybrid.value?.responding != true }?.let {
            ReportRow(string(R.string.bat_crank_v), Fmt.num(it, 1) + " V") },
        b.chargingV?.let { ReportRow(string(R.string.bat_charging_v), Fmt.num(it, 1) + " V") },
    )
    val hv = app.obd.hybrid.value?.takeIf { it.responding }?.let { d ->
        listOfNotNull(
            d.soh?.let { ReportRow("SOH", Fmt.num(it, 0) + " %") },
            (d.socDisplay ?: d.soc)?.let { ReportRow("SOC", Fmt.num(it, 0) + " %") },
            d.hvVoltage?.let { ReportRow(string(R.string.pdf_voltage), Fmt.num(it, 0) + " V") },
        ) + HybridHealth.assess(d, app.obd.electricDrive).map { ReportRow(it.title.get() + " (" + string(R.string.pdf_estimate) + ")", it.text.get()) }
    }.orEmpty()
    if (hv.isNotEmpty()) sections.add(at, ReportSection(string(R.string.pdf_hv), hv))
    if (low.isNotEmpty()) sections.add(at, ReportSection(string(R.string.srv_battery), low))
    val (accel, brakes) = app.settings.resultsOf(v.id)
    val power = app.settings.powerOf(v.id)
    val records = Records.bestAccel(accel).map { ReportRow(runLabel(it.spec.id), Fmt.num(it.timeS, 2) + " s · " + formatDate(it.timestampMs)) } +
        Records.bestBrake(brakes).map { ReportRow(brakeLabel(it.spec!!), Fmt.num(it.distanceM, 1) + " m · " + formatDate(it.timestampMs)) } +
        listOfNotNull(
            power.mapNotNull { r -> r.combined?.let { r to it } }.maxByOrNull { it.second.kw }?.let { (r, c) -> ReportRow(string(R.string.tp_total), "${Fmt.num(c.kw, 0)} kW · ${formatDate(r.startMs)}") },
            power.filter { it.hasEngine }.maxByOrNull { it.kw }?.let { ReportRow(string(R.string.tp_view_engine) + " – " + string(R.string.tp_power), "${Fmt.num(it.kw, 0)} kW · ${formatDate(it.startMs)}") },
            power.filter { it.hasEngine }.maxByOrNull { it.nm }?.let { ReportRow(string(R.string.tp_view_engine) + " – " + string(R.string.tp_torque), "${Fmt.num(it.nm, 0)} Nm · ${formatDate(it.startMs)}") },
            power.mapNotNull { r -> r.electric?.let { r to it } }.maxByOrNull { it.second.kw }?.let { (r, e) ->
                ReportRow(string(if (e.fromMotor) R.string.tp_view_motor else R.string.tp_from_battery) + " – " + string(R.string.tp_power), "${Fmt.num(e.kw, 0)} kW · ${formatDate(r.startMs)}") },
            power.mapNotNull { r -> r.electric?.nm?.let { r to it } }.maxByOrNull { it.second }?.let { (r, nm) ->
                ReportRow(string(R.string.tp_view_motor) + " – " + string(R.string.tp_torque), "${Fmt.num(nm, 0)} Nm · ${formatDate(r.startMs)}") },
            power.takeIf { p -> p.any { it.hasEngine && !it.net } }?.let { ReportRow(string(R.string.tp_gross)) },
        )
    if (records.isNotEmpty()) sections += ReportSection(string(R.string.pdf_records), records)
    if (log.history.isNotEmpty()) sections += ReportSection(string(R.string.srv_history), log.history.map { e ->
        ReportRow(e.name.ifBlank { string(e.type.label) }, listOfNotNull(Days.text(e.day, Lang.current), e.km?.let { Fmt.num(it, 0) + " km" }).joinToString(" · "))
    })
    return ReportDoc(string(R.string.pdf_title), listOfNotNull(VehicleReport.summary(v).ifEmpty { v.name }, vin?.let { "VIN: $it" }, odo, whenText),
        sections, "WhiteSmoke OBD · " + VehicleReport.disclaimer)
}
