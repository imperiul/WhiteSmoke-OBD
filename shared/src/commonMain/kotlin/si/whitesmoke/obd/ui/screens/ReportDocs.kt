package si.whitesmoke.obd.ui.screens

import si.whitesmoke.obd.AppServices
import si.whitesmoke.obd.health.Insight
import si.whitesmoke.obd.health.ReportDoc
import si.whitesmoke.obd.health.ReportRow
import si.whitesmoke.obd.health.ReportSection
import si.whitesmoke.obd.health.VehicleReport
import si.whitesmoke.obd.i18n.L
import si.whitesmoke.obd.i18n.Lang
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.string
import si.whitesmoke.obd.measure.PowerRecord
import si.whitesmoke.obd.measure.Records
import si.whitesmoke.obd.obd.toyota.HybridHealth
import si.whitesmoke.obd.service.Days
import si.whitesmoke.obd.ui.components.Fmt

/** Podatki, ki jih splošni OBD ne pozna: hibrid ali električni pogon, krmilniki in »Vsi podatki« – v besedilu in v PDF (FS-POR-02). */
internal fun carSections(app: AppServices): List<ReportSection> = buildList {
    app.obd.hybrid.value?.takeIf { it.responding }?.let { d ->
        fun row(l: L, v: Double?, dec: Int, unit: String) = v?.let { ReportRow(l.get(), Fmt.num(it, dec) + " " + unit) }
        fun list(l: L, v: List<Double>, dec: Int, unit: String) = v.takeIf { it.isNotEmpty() }?.let { x -> ReportRow(l.get(), x.joinToString(" · ") { Fmt.num(it, dec) } + " " + unit) }
        val rows = listOfNotNull(
            row(L("Napolnjenost", "State of charge"), d.socShown, 0, "%"), row(L("Zdravje baterije (SOH)", "Battery health (SOH)"), d.soh, 0, "%"),
            row(L("Napetost baterije", "Battery voltage"), d.hvVoltage, 0, "V"), row(L("Tok baterije (+ praznjenje)", "Battery current (+ discharge)"), d.hvCurrent, 1, "A"),
            list(L("Bloki baterije", "Battery blocks"), d.blocks, 2, "V"), list(L("Upornost blokov", "Block resistance"), d.blockResistance, 0, "mΩ"),
            row(L("Najvišja celica", "Highest cell"), d.cellMax ?: d.cells.maxOrNull(), 3, "V"), row(L("Najnižja celica", "Lowest cell"), d.cellMin ?: d.cells.minOrNull(), 3, "V"),
            list(L("Temperature baterije", "Battery temperatures"), d.batteryTemps, 0, "°C"), row(L("Ventilator baterije", "Battery fan"), d.fanPercent, 0, "%"),
            row(L("Elektromotor – vrtljaji", "Drive motor speed"), d.motorRpm, 0, "rpm"), row(L("Elektromotor – navor", "Drive motor torque"), d.motorTorque, 0, "Nm"), row(L("Elektromotor – temperatura", "Drive motor temperature"), d.motorT, 0, "°C"),
            row(L("Generator – vrtljaji", "Generator speed"), d.genRpm, 0, "rpm"), row(L("Generator – temperatura", "Generator temperature"), d.genT, 0, "°C"),
            row(L("Inverter motorja", "Motor inverter"), d.motorInverterT, 0, "°C"), row(L("Inverter generatorja", "Generator inverter"), d.genInverterT, 0, "°C"),
            row(L("Hladilna tekočina inverterja", "Inverter coolant"), d.inverterCoolantT, 0, "°C"), row(L("Pretvornik napetosti", "Boost converter"), d.converterT, 0, "°C"),
            row(L("Napetost po pretvorniku", "Boosted voltage"), d.voltageAfterBoost, 0, "V"),
        )
        if (rows.isNotEmpty()) add(ReportSection(L("Hibridni / električni pogon (preizkusno)", "Hybrid / electric drive (experimental)").get(), rows))
    }
    app.obd.car.value?.let { d ->
        val rows = d.odometers.map { ReportRow(it.source.get(), Fmt.num(it.km, 0) + " km") } + d.values.entries.sortedBy { it.key.ordinal }.map { (i, v) -> ReportRow(i.group.label.get() + " – " + i.label.get(), Fmt.num(v, i.decimals) + " " + i.unit) }
        if (rows.isNotEmpty()) add(ReportSection(L("Podatki krmilnikov (preizkusno)", "Control unit data (experimental)").get(), rows))
    }
    app.obd.raw.value?.takeIf { it.answers.isNotEmpty() }?.let { d ->
        val sure = d.answers.entries.flatMap { (c, a) -> a.distinctSignals().map { it.value }.filter { it.confirmed && !it.varies }.mapNotNull { s -> s.show(a)?.let { ReportRow(rawEcuName(d.family, c) + " – " + s.label, it) } } }
        if (sure.isNotEmpty()) add(ReportSection(L("Vsi podatki avta (javna zbirka, potrjeni zapisi)", "All car data (public collection, confirmed records)").get(), sure.take(MAX_RAW) +
            if (sure.size > MAX_RAW) listOf(ReportRow("+ ${sure.size - MAX_RAW}")) else emptyList()))
    }
}
private const val MAX_RAW = 250

/** Vsebina poročila PDF (FS-POR-01): stanje vozila, rekordi in servisna knjižica; VIN le, če ga uporabnik izrecno vključi. */
internal fun reportDoc(app: AppServices, insights: List<Insight>, ecus: Map<String, List<String>>, whenText: String, withVin: Boolean): ReportDoc {
    val v = app.settings.activeVehicle
    val log = app.settings.carLog.value
    val vin = (app.obd.vehicle.value?.vin ?: v.vin).takeIf { withVin }
    val odo = log.odoKm?.let { string(R.string.srv_odo) + ": " + Fmt.num(it, 0) + " km" + if (log.odoMeasured) "" else " (" + string(R.string.pdf_estimate) + ")" }
    val sections = VehicleReport.sections(app.obd.dtc.value, app.obd.freezeFrame.value, app.obd.readiness.value, insights, app.obd.values.value, ecus, app.obd.vehicle.value?.make ?: v.make, carSections(app)).toMutableList()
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
        Records.bestBrake(brakes).map { ReportRow(brakeLabel(it.spec), Fmt.num(it.distanceM, 1) + " m · " + formatDate(it.timestampMs)) } +
        listOfNotNull(
            PowerRecord.trusted(power.filter { it.combined != null }).mapNotNull { r -> r.combined?.let { r to it } }.maxByOrNull { it.second.kw }?.let { (r, c) -> ReportRow(string(R.string.tp_total), "${Fmt.num(c.kw, 0)} kW · ${formatDate(r.startMs)}") },
            PowerRecord.trusted(power.filter { it.hasEngine }).maxByOrNull { it.kw }?.let { ReportRow(string(R.string.tp_view_engine) + " – " + string(R.string.tp_power), "${Fmt.num(it.kw, 0)} kW · ${formatDate(it.startMs)}") },
            PowerRecord.trusted(power.filter { it.hasEngine }).maxByOrNull { it.nm }?.let { ReportRow(string(R.string.tp_view_engine) + " – " + string(R.string.tp_torque), "${Fmt.num(it.nm, 0)} Nm · ${formatDate(it.startMs)}") },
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
