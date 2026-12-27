package si.whitesmoke.obd.ui.screens

import si.whitesmoke.obd.ui.components.TraceChart
import si.whitesmoke.obd.ui.components.PerfChart
import si.whitesmoke.obd.measure.PerfMath
import si.whitesmoke.obd.measure.AccelRecord
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import si.whitesmoke.obd.AppServices
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.stringResource
import si.whitesmoke.obd.measure.BrakeRecord
import si.whitesmoke.obd.measure.BrakeSpec
import si.whitesmoke.obd.measure.PowerRecord
import si.whitesmoke.obd.measure.Records
import si.whitesmoke.obd.ui.components.BasisTag
import si.whitesmoke.obd.ui.components.Fmt
import si.whitesmoke.obd.ui.components.GroupHeader
import si.whitesmoke.obd.ui.components.HP_PER_KW
import si.whitesmoke.obd.ui.components.Notice
import si.whitesmoke.obd.ui.components.CombinedTrace
import si.whitesmoke.obd.ui.components.MotorCurve
import si.whitesmoke.obd.ui.components.PowerCurve
import si.whitesmoke.obd.ui.components.PowerView
import si.whitesmoke.obd.ui.components.PowerViewChips
import si.whitesmoke.obd.ui.components.basisOf
import si.whitesmoke.obd.ui.components.SectionCard
import si.whitesmoke.obd.ui.theme.LocalStatus

/**
 * Rekordi (FS-MER-09, zahteva lastnika 7. 12. 2026): za vsako vozilo, ki je bilo kdaj merjeno, najboljši pospešek
 * (najkrajši čas) in najkrajša zavorna pot po vrsti meritve; na vrhu najboljše med vsemi vozili. Demo se ne šteje.
 */
@Composable
fun RecordsSection(app: AppServices) {
    val vehicles by app.settings.vehicles.collectAsStateWithLifecycle()
    val accel by app.settings.accelResults.collectAsStateWithLifecycle()
    val brakes by app.settings.brakeEvents.collectAsStateWithLifecycle()
    // ponovno izračunaj ob vsaki novi meritvi aktivnega vozila
    val power by app.settings.powerRecords.collectAsStateWithLifecycle()
    // sprememba pri neaktivnem vozilu (brisanje) sproži nov izračun
    var edits by remember { mutableStateOf(0) }
    val powerOf = remember(vehicles, power, edits) { vehicles.associate { it.id to app.settings.powerOf(it.id) } }
    val perVehicle = remember(vehicles, accel, brakes, powerOf) {
        vehicles.map { v -> val (a, b) = app.settings.resultsOf(v.id); Triple(v, Records.bestAccel(a), Records.bestBrake(b)) }
            .filter { it.second.isNotEmpty() || it.third.isNotEmpty() || powerOf[it.first.id].orEmpty().isNotEmpty() }
    }
    Notice(stringResource(R.string.records_intro))
    if (perVehicle.isEmpty()) {
        SectionCard { Text(stringResource(R.string.records_none)) }
        return
    }
    val star = LocalStatus.current.accent
    // najboljše med vsemi vozili
    val allAccel = perVehicle.flatMap { (v, a, _) -> a.map { v to it } }.groupBy { it.second.spec.id }.values.map { l -> l.minBy { it.second.timeS } }
    val allBrake = perVehicle.flatMap { (v, _, b) -> b.map { v to it } }.groupBy { it.second.spec.id }.values.map { l -> l.minBy { it.second.distanceM } }
    if (perVehicle.size > 1 && (allAccel.isNotEmpty() || allBrake.isNotEmpty())) SectionCard(title = stringResource(R.string.records_overall)) {
        allAccel.forEach { (v, r) -> RecordRow(runLabel(r.spec.id), "${Fmt.num(r.timeS, 2)} s", v.name + " · " + formatDate(r.timestampMs) + partText(r.partOf?.let(::runLabel)), star) { AccelMore(app, v.id, r) } }
        allBrake.forEach { (v, e) -> RecordRow(brakeLabel(e.spec), "${Fmt.num(e.distanceM, 1)} m", v.name + " · " + formatDate(e.timestampMs) + partText(e.partText()), star) { BrakeMore(app, v.id, e) } }
    }
    perVehicle.forEach { (v, a, b) ->
        SectionCard(title = v.name) {
            if (a.isNotEmpty()) GroupHeader(stringResource(R.string.records_accel))
            a.forEach { r -> RecordRow(runLabel(r.spec.id), "${Fmt.num(r.timeS, 2)} s", formatDate(r.timestampMs) + partText(r.partOf?.let(::runLabel)), star) { AccelMore(app, v.id, r) } }
            if (b.isNotEmpty()) GroupHeader(stringResource(R.string.records_brake))
            b.forEach { e -> RecordRow(brakeLabel(e.spec), "${Fmt.num(e.distanceM, 1)} m",
                formatDate(e.timestampMs) + " · " + Fmt.num(e.avgDecel, 1) + " m/s²" + partText(e.partText()), star) { BrakeMore(app, v.id, e) } }
            val p = powerOf[v.id].orEmpty()
            if (p.isNotEmpty()) PowerRecords(p, star) { app.settings.deletePower(v.id, it); edits++ }
        }
    }
}

/** Potek rekordne meritve z vmesnimi časi (dotik vrstice). */
@Composable
private fun AccelMore(app: AppServices, vehicleId: String, r: AccelRecord) {
    val run = remember(r) { Records.accelRuns(app.settings.resultsOf(vehicleId).first.filter { !it.demo }, r.spec).firstOrNull { it.timestampMs == r.timestampMs } } ?: return
    ChartTypePicker(app)
    PerfChart(run.trace, chartType(app), markKmh = r.spec.toKmh, splits = PerfMath.splits(run.trace, r.spec.fromKmh, r.spec.toKmh))
}

@Composable
private fun BrakeMore(app: AppServices, vehicleId: String, e: BrakeRecord) {
    val run = remember(e) { app.settings.resultsOf(vehicleId).second.firstOrNull { it.timestampMs == e.timestampMs } } ?: return
    if (run.trace.size > 1) TraceChart(run.trace.map { it.tS to it.kmh }, markY = e.spec.toKmh.takeIf { it > 0 })
}

/** » · iz meritve 0–120 km/h«, kadar je bil rekord dosežen med daljšo meritvijo */
@Composable
private fun partText(label: String?): String = label?.let { " · " + stringResource(R.string.compare_part_of, it) } ?: ""
private fun BrakeRecord.partText(): String? = partOf?.let { BrakeSpec.parse(it) }?.let(::brakeLabel)

/** Rekordi navora in moči (FS-NAV-02, FS-NAV-04): pri hibridu najprej skupna moč, nato motor in elektromotor posebej. */
@Composable
private fun PowerRecords(list: List<PowerRecord>, star: Color, onDelete: (PowerRecord) -> Unit) {
    val views = listOfNotNull(PowerView.TOTAL.takeIf { list.any { it.combined != null } }, PowerView.ENGINE.takeIf { list.any { it.hasEngine } },
        PowerView.MOTOR.takeIf { list.any { it.electric != null } })
    if (views.isEmpty()) return
    var pickedView by remember { mutableStateOf<PowerView?>(null) }
    val view = pickedView?.takeIf { it in views } ?: views.first()
    val shownList = list.filter { when (view) { PowerView.TOTAL -> it.combined != null; PowerView.ENGINE -> it.hasEngine; PowerView.MOTOR -> it.electric != null } }
    val good = PowerRecord.trusted(shownList)
    val best = (if (view == PowerView.MOTOR) shownList else good).maxBy { when (view) { PowerView.TOTAL -> it.combined!!.kw; PowerView.ENGINE -> it.kw; PowerView.MOTOR -> it.electric!!.kw } }
    var picked by remember { mutableStateOf<Long?>(null) }
    val shown = shownList.firstOrNull { it.startMs == picked } ?: best
    val title = stringResource(if (views.size > 1) R.string.tp_title_all else if (view == PowerView.MOTOR) R.string.tp_view_motor else R.string.tp_title)
    val hp = stringResource(R.string.tp_hp)
    @Composable fun kwRow(label: String, kw: Double, rpm: Double?, date: Long) = RecordRow(label, "${Fmt.num(kw, 0)} kW",
        listOfNotNull("${Fmt.num(kw * HP_PER_KW, 0)} $hp", rpm?.let { "${Fmt.num(it, 0)} /min" }, formatDate(date)).joinToString(" · "), star)
    @Composable fun nmRow(nm: Double, rpm: Double?, date: Long) = RecordRow(stringResource(R.string.tp_torque), "${Fmt.num(nm, 0)} Nm",
        listOfNotNull(rpm?.let { "${Fmt.num(it, 0)} /min" }, formatDate(date)).joinToString(" · "), star)

    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) { GroupHeader(title) }
        BasisTag(basisOf(view, best.electric?.fromMotor == true), title)
    }
    PowerViewChips(views, view) { pickedView = it; picked = null }
    when (view) {
        PowerView.TOTAL -> best.combined!!.let { kwRow(stringResource(R.string.tp_total), it.kw, null, best.startMs) }
        PowerView.ENGINE -> {
            val bestNm = good.maxBy { it.nm }
            kwRow(stringResource(R.string.tp_power), best.kw, best.kwRpm, best.startMs)
            nmRow(bestNm.nm, bestNm.nmRpm, bestNm.startMs)
            if (!best.net || !bestNm.net || !shown.net) Text(stringResource(R.string.tp_gross), style = MaterialTheme.typography.bodySmall)
        }
        PowerView.MOTOR -> {
            kwRow(stringResource(if (best.electric!!.fromMotor) R.string.tp_power else R.string.tp_from_battery), best.electric!!.kw, best.electric!!.kwRpm, best.startMs)
            shownList.filter { it.electric!!.nm != null }.maxByOrNull { it.electric!!.nm!! }?.let { nmRow(it.electric!!.nm!!, it.electric!!.nmRpm, it.startMs) }
        }
    }
    if (shownList.size > 1) FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        shownList.forEach { r -> FilterChip(selected = r.startMs == shown.startMs, onClick = { picked = r.startMs }, label = { Text(formatDate(r.startMs)) }) }
    }
    when (view) {
        PowerView.TOTAL -> shown.combined!!.let { c ->
            Text(stringResource(R.string.tp_drive_total, formatDate(shown.startMs), Fmt.num(c.kw, 0), Fmt.num(c.engineKw, 0), Fmt.num(c.batteryKw, 0)), style = MaterialTheme.typography.bodySmall)
            if (c.trace.size >= 2) CombinedTrace(c)
        }
        PowerView.ENGINE -> {
            Text(stringResource(R.string.tp_drive, formatDate(shown.startMs), Fmt.num(shown.kw, 0), Fmt.num(shown.nm, 0)), style = MaterialTheme.typography.bodySmall)
            PowerCurve(shown)
        }
        PowerView.MOTOR -> shown.electric!!.let { e ->
            if (e.fromMotor && e.curve.isNotEmpty()) {
                Text(stringResource(R.string.tp_drive, formatDate(shown.startMs), Fmt.num(e.kw, 0), Fmt.num(e.nm ?: 0.0, 0)), style = MaterialTheme.typography.bodySmall)
                MotorCurve(e)
            } else Text(stringResource(R.string.tp_battery_only), style = MaterialTheme.typography.bodySmall)
        }
    }
    if (!shown.checked && view != PowerView.MOTOR) Text(stringResource(R.string.tp_old), style = MaterialTheme.typography.bodySmall)
    TextButton(onClick = { picked = null; onDelete(shown) }) { Text(stringResource(R.string.delete_result)) }
}

@Composable
private fun RecordRow(label: String, value: String, sub: String, star: Color, more: (@Composable () -> Unit)? = null) {
    var shown by rememberSaveable(label, sub) { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth().then(if (more != null) Modifier.clickable(role = Role.Button) { shown = !shown } else Modifier).padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Filled.Star, null, tint = star)
        Column(Modifier.weight(1f).padding(start = 8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(label, fontWeight = FontWeight.Bold)
            Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        if (more != null) Icon(if (shown) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    if (shown) more?.invoke()
}
