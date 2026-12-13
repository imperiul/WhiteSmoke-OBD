package si.whitesmoke.obd.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material.icons.filled.Warning
import si.whitesmoke.obd.measure.BrakeSpec
import si.whitesmoke.obd.measure.customDistance
import si.whitesmoke.obd.measure.BrakeTestState
import si.whitesmoke.obd.measure.BrakeRetry
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Star
import si.whitesmoke.obd.ui.components.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import si.whitesmoke.obd.ui.components.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import si.whitesmoke.obd.i18n.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.AppServices
import si.whitesmoke.obd.data.DashboardItem
import si.whitesmoke.obd.data.WidgetKind
import si.whitesmoke.obd.measure.AbortReason
import si.whitesmoke.obd.measure.PerfChartType
import si.whitesmoke.obd.measure.PerfMath
import si.whitesmoke.obd.ui.components.CompareColors
import si.whitesmoke.obd.ui.components.PerfChart
import androidx.compose.material3.Checkbox
import androidx.compose.runtime.remember
import androidx.compose.foundation.selection.toggleable
import si.whitesmoke.obd.measure.AccelResult
import si.whitesmoke.obd.measure.G
import si.whitesmoke.obd.measure.RunSpec
import si.whitesmoke.obd.measure.StoppingDistance
import si.whitesmoke.obd.measure.TimerState
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.obd.pid.PidKeys
import si.whitesmoke.obd.ui.components.Fmt
import si.whitesmoke.obd.ui.components.KeyValue
import si.whitesmoke.obd.ui.components.Notice
import si.whitesmoke.obd.ui.components.NoticeKind
import si.whitesmoke.obd.ui.components.SectionCard
import si.whitesmoke.obd.ui.components.SettingsCard
import si.whitesmoke.obd.ui.components.StackedBar
import si.whitesmoke.obd.ui.components.TraceChart
import si.whitesmoke.obd.ui.theme.LocalStatus

/** Meritve zmogljivosti: pospeški in zavorna pot (FS-MER, FS-ZAV). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerformanceScreen(app: AppServices) {
    var sub by rememberSaveable { mutableStateOf(0) }
    // trenutna hitrost se bere, dokler je zaslon odprt
    DisposableEffect(Unit) {
        app.obd.setDemand("performance", setOf(PidKeys.SPEED))
        onDispose { app.obd.setDemand("performance", emptySet()) }
    }
    // ob začetku in koncu meritve pokaži vrh – velika plošča stanja je vedno vidna brez pomikanja
    val scroll = rememberScrollState()
    val timer by app.measurements.timerState.collectAsStateWithLifecycle()
    val brake by app.measurements.brakeTestState.collectAsStateWithLifecycle()
    val phase = if (sub == 0) (if (timer is TimerState.Finished) 2 else if (timer is TimerState.Idle || timer is TimerState.Aborted) 0 else 1)
        else if (sub == 1) (if (brake is BrakeTestState.Finished) 2 else if (brake is BrakeTestState.Idle) 0 else 1) else 0
    androidx.compose.runtime.LaunchedEffect(sub, phase) { if (phase > 0) scroll.scrollTo(0) }
    Column(Modifier.fillMaxSize()) {
        PrimaryTabRow(selectedTabIndex = sub, containerColor = MaterialTheme.colorScheme.background) {
            Tab(sub == 0, { sub = 0 }, unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant, text = { Text(stringResource(R.string.perf_accel)) })
            Tab(sub == 1, { sub = 1 }, unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant, text = { Text(stringResource(R.string.perf_braking)) })
            Tab(sub == 2, { sub = 2 }, unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant, text = { Text(stringResource(R.string.perf_records)) })
        }
        Column(
            Modifier.fillMaxSize().verticalScroll(scroll).padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Notice(stringResource(R.string.perf_disclaimer), NoticeKind.WARN, stringResource(R.string.safety_title))
            when (sub) { 0 -> AccelSection(app); 1 -> BrakingSection(app); else -> RecordsSection(app) }
        }
    }
}

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun AccelSection(app: AppServices) {
    val spec by app.measurements.spec.collectAsStateWithLifecycle()
    val st by app.measurements.timerState.collectAsStateWithLifecycle()
    val results by app.settings.accelResults.collectAsStateWithLifecycle()
    val conn by app.obd.state.collectAsStateWithLifecycle()
    val values by app.obd.values.collectAsStateWithLifecycle()
    val diag by app.obd.diagnostics.collectAsStateWithLifecycle()
    val connected = conn is ConnectionState.Connected
    val demo = (conn as? ConnectionState.Connected)?.demo == true
    val busy = st is TimerState.NeedsSetup || st is TimerState.Armed || st is TimerState.Running
    var customFrom by rememberSaveable { mutableStateOf("50") }
    var customTo by rememberSaveable { mutableStateOf("100") }
    var customDist by rememberSaveable { mutableStateOf("201") }

    // med meritvijo ostane na zaslonu le velika plošča stanja (pregled iz voznikovega sedeža)
    if (!busy && st !is TimerState.Finished) SettingsCard(stringResource(R.string.accel_choose), si.whitesmoke.obd.ui.components.AppIcons.Tune) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            RunSpec.PRESETS.forEach { p ->
                FilterChip(selected = spec.id == p.id, enabled = !busy, onClick = { app.measurements.select(p) }, label = { Text(runLabel(p.id)) },
                    leadingIcon = if (spec.id == p.id) { { Icon(Icons.Filled.Check, null) } } else null)
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(customFrom, { customFrom = it.filter(Char::isDigit).take(3) }, Modifier.width(112.dp),
                label = { Text(stringResource(R.string.from_kmh)) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            OutlinedTextField(customTo, { customTo = it.filter(Char::isDigit).take(3) }, Modifier.width(112.dp),
                label = { Text(stringResource(R.string.to_kmh)) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            val f = customFrom.toDoubleOrNull(); val t = customTo.toDoubleOrNull()
            OutlinedButton(enabled = !busy && f != null && t != null && t > f, onClick = { app.measurements.select(RunSpec.custom(f!!, t!!)) }) {
                Text(stringResource(R.string.use_custom))
            }
        }
        // poljubna razdalja z mesta, npr. 0–100 m ali 0–201 m (FS-MER-07)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(customDist, { customDist = it.filter(Char::isDigit).take(4) }, Modifier.width(120.dp),
                label = { Text(stringResource(R.string.custom_distance_m)) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            val d = customDist.toDoubleOrNull()
            OutlinedButton(enabled = !busy && d != null && d in 10.0..2000.0, onClick = { app.measurements.select(RunSpec.customDistance(d!!)) }) {
                Text(stringResource(R.string.use_custom))
            }
        }
        SelectedBanner(stringResource(R.string.selected_measurement), runLabel(spec.id))
    }

    SectionCard {
        if (busy) Text(runLabel(spec.id), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        val status = LocalStatus.current
        val speed = values[PidKeys.SPEED]?.value
        val speedText = speed?.let { "${Fmt.num(it, 0)} km/h" } ?: "–"
        // velika barvna plošča stanja (FS-MER-08): rdeče/oranžno = še ni pripravljeno, zeleno = pripravljeno, modro = teče
        when (val s = st) {
            TimerState.Idle -> Text(stringResource(R.string.timer_idle))
            TimerState.NeedsSetup -> StatusPanel(status.warn, status.warnSoft, Icons.Filled.Warning,
                stringResource(if (spec.standingStart) R.string.timer_stop_first else R.string.timer_below_start, Fmt.num(spec.fromKmh, 0)), speedText)
            TimerState.Armed -> StatusPanel(status.ok, status.okSoft, Icons.Filled.Check,
                stringResource(if (spec.standingStart) R.string.timer_armed_launch else R.string.timer_armed_range, Fmt.num(spec.fromKmh, 0)), speedText)
            is TimerState.Running -> StatusPanel(status.info, status.infoSoft, si.whitesmoke.obd.ui.components.AppIcons.Pulse,
                stringResource(R.string.timer_running), "${Fmt.num(s.elapsedS, 1)} s") {
                KeyValue(stringResource(R.string.speed), "${Fmt.num(s.kmh, 0)} km/h")
                KeyValue(stringResource(R.string.distance), "${Fmt.num(s.distanceM, 0)} m")
            }
            is TimerState.Finished -> ResultView(app, s.result, highlight = true)
            is TimerState.Aborted -> StatusPanel(status.danger, status.dangerSoft, Icons.Filled.Warning, stringResource(abortText(s.reason)), null)
        }
        val lastAbort by app.measurements.lastAbort.collectAsStateWithLifecycle()
        lastAbort?.takeIf { busy }?.let { Notice(stringResource(abortText(it)) + " " + stringResource(R.string.timer_rearmed), NoticeKind.INFO) }
        if (busy) Text(stringResource(R.string.timer_dips_ok), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (st is TimerState.Idle || st is TimerState.Finished || st is TimerState.Aborted) KeyValue(stringResource(R.string.current_speed), speedText)
        KeyValue(stringResource(R.string.sample_rate), if (diag.speedHz > 0) "${Fmt.num(diag.speedHz, 1)} Hz" else "–")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (busy) OutlinedButton(onClick = { app.measurements.cancel() }) { Text(stringResource(R.string.cancel)) }
            else Button(enabled = connected, onClick = { app.measurements.arm() }) { Text(stringResource(R.string.arm)) }
            // nazaj na izbiro meritve
            if (st is TimerState.Finished) OutlinedButton(onClick = { app.measurements.cancel() }) { Text(stringResource(R.string.close)) }
            if (demo && busy) Button(onClick = { app.measurements.demoLaunch() }) { Text(stringResource(R.string.demo_launch)) }
        }
        if (!connected) Text(stringResource(R.string.need_connection), style = MaterialTheme.typography.bodySmall)
        if (demo && !spec.standingStart) Text(stringResource(R.string.demo_range_hint), style = MaterialTheme.typography.bodySmall)
    }

    if (!busy) Notice(stringResource(R.string.accel_precision), NoticeKind.INFO, stringResource(R.string.accel_precision_title))

    SectionCard(title = stringResource(R.string.history)) {
        val mine = results.filter { it.spec.id == spec.id }
        if (mine.isEmpty()) Text(stringResource(R.string.no_results_yet))
        val best = mine.minByOrNull { it.timeS }
        best?.let { b ->
            val sp = PerfMath.splits(b.trace, b.spec.fromKmh, b.spec.toKmh)
            if (sp.isNotEmpty()) SplitTable(sp, b.spec.fromKmh)
        }
        mine.take(10).forEach { r ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (r == best) Icon(Icons.Filled.Star, stringResource(R.string.best), tint = LocalStatus.current.accent)
                Column(Modifier.weight(1f).padding(start = 6.dp)) {
                    Text("${Fmt.num(r.timeS, 2)} s · ${Fmt.num(r.endKmh, 0)} km/h", fontWeight = FontWeight.Bold)
                    Text(formatDate(r.timestampMs) + if (r.demo) " · " + stringResource(R.string.demo_tag) else "", style = MaterialTheme.typography.bodySmall)
                }
                IconButton(onClick = { app.settings.deleteAccel(r) }) { Icon(Icons.Filled.Delete, stringResource(R.string.delete_result)) }
            }
        }
        if (best != null) {
            Text(stringResource(R.string.best_trace), style = MaterialTheme.typography.labelMedium)
            ChartTypePicker(app)
            PerfChart(best.trace, chartType(app), markKmh = best.spec.toKmh, splits = PerfMath.splits(best.trace, best.spec.fromKmh, best.spec.toKmh))
        }
        val dash by app.settings.dashboard.collectAsStateWithLifecycle()
        val onDash = dash.any { it.kind == WidgetKind.BEST_ACCEL && it.specId == spec.id }
        OutlinedButton(enabled = !onDash, onClick = { app.settings.setDashboard(dash + DashboardItem(kind = WidgetKind.BEST_ACCEL, specId = spec.id)) }) {
            Icon(if (onDash) Icons.Filled.Check else Icons.Filled.Add, null)
            Text(stringResource(if (onDash) R.string.on_dashboard else R.string.add_to_dashboard), Modifier.padding(start = 6.dp))
        }
    }

    CompareSection(app, spec, results)
}

@Composable
private fun chartType(app: AppServices): PerfChartType = app.settings.settings.collectAsStateWithLifecycle().value.perfChart

/** Izbira vrste grafa (FS-MER-11) – velja za vse grafe meritev pospeška. */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun ChartTypePicker(app: AppServices) {
    val cur = chartType(app)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        PerfChartType.entries.forEach { t ->
            FilterChip(selected = cur == t, onClick = { app.settings.update { it.copy(perfChart = t) } },
                label = { Text(stringResource(chartTypeLabel(t))) },
                leadingIcon = if (cur == t) { { Icon(Icons.Filled.Check, null) } } else null)
        }
    }
}

private fun chartTypeLabel(t: PerfChartType) = when (t) {
    PerfChartType.SPEED_TIME -> R.string.ct_speed_time
    PerfChartType.SPEED_AREA -> R.string.ct_speed_area
    PerfChartType.SPEED_DISTANCE -> R.string.ct_speed_distance
    PerfChartType.ACCEL_TIME -> R.string.ct_accel
    PerfChartType.DISTANCE_TIME -> R.string.ct_distance_time
}

/** Vmesni časi (FS-MER-13): npr. 0–60, 0–80, 0–100 … km/h. */
@Composable
private fun SplitTable(splits: List<PerfMath.Split>, fromKmh: Double) {
    Text(stringResource(R.string.splits_title), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
    splits.forEach { s -> KeyValue("${Fmt.num(fromKmh, 0)}–${Fmt.num(s.kmh, 0)} km/h", "${Fmt.num(s.timeS, 2)} s") }
}

/**
 * Primerjava meritev na istem grafu (FS-MER-12): vse meritve izbrane vrste iz vseh vozil; uporabnik obkljuka do 6,
 * vsaka ima svojo barvo, legenda pove vozilo, datum in čas.
 */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun CompareSection(app: AppServices, spec: RunSpec, results: List<AccelResult>) {
    val vehicles by app.settings.vehicles.collectAsStateWithLifecycle()
    val all = remember(vehicles, results, spec.id) {
        vehicles.flatMap { v -> app.settings.resultsOf(v.id).first.filter { it.spec.id == spec.id }.map { v.name to it } }
            .sortedBy { it.second.timeS }
    }
    if (all.size < 2) return
    var picked by rememberSaveable(spec.id) { mutableStateOf(listOf<Long>()) }
    SectionCard(title = stringResource(R.string.compare_title)) {
        Text(stringResource(R.string.compare_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        all.take(20).forEach { (vName, r) ->
            val idx = picked.indexOf(r.timestampMs)
            Row(
                Modifier.fillMaxWidth().toggleable(idx >= 0, role = androidx.compose.ui.semantics.Role.Checkbox) { on ->
                    picked = if (on) (picked + r.timestampMs).takeLast(CompareColors.size) else picked - r.timestampMs
                },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(idx >= 0, onCheckedChange = null)
                if (idx >= 0) androidx.compose.foundation.layout.Box(Modifier.padding(start = 4.dp).size(14.dp).background(CompareColors[idx], androidx.compose.foundation.shape.CircleShape))
                Column(Modifier.weight(1f).padding(start = 8.dp)) {
                    Text("$vName · ${Fmt.num(r.timeS, 2)} s", fontWeight = FontWeight.Bold)
                    Text(formatDate(r.timestampMs) + if (r.demo) " · " + stringResource(R.string.demo_tag) else "", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        val sel = picked.mapNotNull { ts -> all.firstOrNull { it.second.timestampMs == ts } }
        if (sel.isNotEmpty()) {
            ChartTypePicker(app)
            PerfChart(
                sel.first().second.trace, chartType(app), markKmh = spec.toKmh,
                compare = sel.drop(1).mapIndexed { i, (_, r) -> r.trace to CompareColors[i + 1] }, color = CompareColors[0], height = 200.dp,
            )
            // legenda in razlika do najhitrejše izbrane
            val bestT = sel.minOf { it.second.timeS }
            sel.forEachIndexed { i, (vName, r) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    androidx.compose.foundation.layout.Box(Modifier.size(12.dp).background(CompareColors[i], androidx.compose.foundation.shape.CircleShape))
                    Text("  $vName: ${Fmt.num(r.timeS, 2)} s" + if (r.timeS > bestT) " (+${Fmt.num(r.timeS - bestT, 2)} s)" else " ★",
                        style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun ResultView(app: AppServices, r: AccelResult, highlight: Boolean) {
    Text(stringResource(R.string.result_title, runLabel(r.spec.id)), fontWeight = FontWeight.Bold, color = LocalStatus.current.ok)
    Text("${Fmt.num(r.timeS, 2)} s", fontSize = 48.sp, fontWeight = FontWeight.Bold)
    r.spec.distanceM?.let { d -> KeyValue(stringResource(R.string.speed_at_402, Fmt.num(d, 0)), "${Fmt.num(r.endKmh, 1)} km/h") }
    r.split100S?.let { KeyValue(stringResource(R.string.split_100), "${Fmt.num(it, 2)} s") }
    KeyValue(stringResource(R.string.max_speed), "${Fmt.num(r.maxKmh, 0)} km/h")
    val dip = PerfMath.maxDip(r.trace)
    if (dip >= 3) Text(stringResource(R.string.accel_dip, Fmt.num(dip, 0)), style = MaterialTheme.typography.bodySmall)
    KeyValue(stringResource(R.string.distance), "${Fmt.num(r.distanceM, 0)} m")
    KeyValue(stringResource(R.string.sample_rate), "${Fmt.num(r.sampleHz, 1)} Hz")
    val sp = PerfMath.splits(r.trace, r.spec.fromKmh, r.spec.toKmh)
    if (sp.isNotEmpty()) SplitTable(sp, r.spec.fromKmh)
    ChartTypePicker(app)
    PerfChart(r.trace, chartType(app), markKmh = r.spec.toKmh, splits = sp)
}

private fun abortText(r: AbortReason) = when (r) {
    AbortReason.SPEED_DROPPED -> R.string.abort_speed_dropped
    AbortReason.TIMEOUT -> R.string.abort_timeout
    AbortReason.STOPPED -> R.string.abort_stopped
    AbortReason.NO_DATA -> R.string.abort_no_data
}

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun BrakingSection(app: AppServices) {
    val settings by app.settings.settings.collectAsStateWithLifecycle()
    val values by app.obd.values.collectAsStateWithLifecycle()
    val watching by app.measurements.brakeWatching.collectAsStateWithLifecycle()
    val events by app.settings.brakeEvents.collectAsStateWithLifecycle()
    val conn by app.obd.state.collectAsStateWithLifecycle()
    val demo = (conn as? ConnectionState.Connected)?.demo == true
    val status = LocalStatus.current
    var speedSel by rememberSaveable { mutableStateOf(100.0) }
    var useCurrent by rememberSaveable { mutableStateOf(false) }
    var custom by rememberSaveable { mutableStateOf("") }
    val current = values[PidKeys.SPEED]?.value
    val v = if (useCurrent) current ?: 0.0 else speedSel

    BrakeTestCard(app, current)

    SettingsCard(stringResource(R.string.brake_calc_title), si.whitesmoke.obd.ui.components.AppIcons.Tune) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(50.0, 80.0, 100.0, 130.0).forEach { s ->
                FilterChip(selected = !useCurrent && speedSel == s, onClick = { useCurrent = false; speedSel = s }, label = { Text("${s.toInt()} km/h") })
            }
            FilterChip(selected = useCurrent, onClick = { useCurrent = true }, label = { Text(stringResource(R.string.current_speed_chip)) })
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(custom, { custom = it.filter(Char::isDigit).take(3) }, Modifier.width(120.dp), singleLine = true,
                label = { Text(stringResource(R.string.custom_kmh)) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            OutlinedButton(enabled = custom.toDoubleOrNull() != null, onClick = { useCurrent = false; speedSel = custom.toDouble() }) { Text(stringResource(R.string.use_custom)) }
        }
        Text(stringResource(R.string.decel_label, Fmt.num(settings.decel, 1), Fmt.num(settings.decel / G, 2)))
        Slider(settings.decel.toFloat(), { x -> app.settings.update { it.copy(decel = kotlin.math.floor(x * 10 + 0.5) / 10.0) } }, valueRange = 2f..10f)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FilterChip(settings.decel == StoppingDistance.NORMAL, { app.settings.update { it.copy(decel = StoppingDistance.NORMAL) } }, label = { Text(stringResource(R.string.decel_normal)) })
            FilterChip(settings.decel == StoppingDistance.STRONG, { app.settings.update { it.copy(decel = StoppingDistance.STRONG) } }, label = { Text(stringResource(R.string.decel_strong)) })
            FilterChip(settings.decel == 4.0, { app.settings.update { it.copy(decel = 4.0) } }, label = { Text(stringResource(R.string.decel_wet)) })
        }
        Text(stringResource(R.string.reaction_label, Fmt.num(settings.reactionS, 1)))
        Slider(settings.reactionS.toFloat(), { x -> app.settings.update { it.copy(reactionS = kotlin.math.floor(x * 10 + 0.5) / 10.0) } }, valueRange = 0.5f..2.5f)

        val reaction = StoppingDistance.reactionM(v, settings.reactionS)
        val braking = StoppingDistance.brakingM(v, settings.decel)
        Text(stringResource(R.string.from_speed, Fmt.num(v, 0)), fontWeight = FontWeight.Bold)
        KeyValue(stringResource(R.string.reaction_distance), "${Fmt.num(reaction, 1)} m")
        KeyValue(stringResource(R.string.braking_distance), "${Fmt.num(braking, 1)} m")
        Text(stringResource(R.string.total_distance, Fmt.num(reaction + braking, 1)), fontSize = 28.sp, fontWeight = FontWeight.Bold)
        StackedBar(listOf(reaction to status.warn, braking to status.danger))
        Text(stringResource(R.string.brake_legend), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }

    SectionCard(title = stringResource(R.string.brake_watch_title)) {
        Text(stringResource(R.string.brake_watch_text), style = MaterialTheme.typography.bodySmall)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.brake_watch_toggle), Modifier.weight(1f))
            Switch(watching, { app.measurements.setBrakeWatching(it) }, enabled = conn is ConnectionState.Connected)
        }
        if (demo) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(50.0, 100.0).forEach { s ->
                    OutlinedButton(enabled = watching, onClick = { app.measurements.demoBrake(s) }) { Text(stringResource(R.string.demo_brake, s.toInt())) }
                }
            }
        }
        if (events.isEmpty()) Text(stringResource(R.string.no_results_yet))
        events.take(8).forEachIndexed { i, e ->
            Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Text((e.spec?.let { sp -> stringResource(R.string.brake_test_label, brakeLabel(sp)) }
                    ?: stringResource(R.string.brake_event_title, Fmt.num(e.startKmh, 0), Fmt.num(e.endKmh, 0))) +
                    if (e.demo) " · " + stringResource(R.string.demo_tag) else "", fontWeight = FontWeight.Bold)
                KeyValue(stringResource(R.string.avg_decel), "${Fmt.num(e.avgDecel, 1)} m/s² (${Fmt.num(e.avgDecel / G, 2)} g)")
                KeyValue(stringResource(R.string.peak_decel), "${Fmt.num(e.peakDecel, 1)} m/s²")
                KeyValue(stringResource(R.string.measured_distance), "${Fmt.num(e.distanceM, 1)} m · ${Fmt.num(e.durationS, 1)} s")
                KeyValue(stringResource(R.string.projected_stop), "${Fmt.num(e.projectedStopM, 1)} m")
                Text(formatDate(e.timestampMs), style = MaterialTheme.typography.bodySmall)
                if (i == 0 && e.trace.size > 1) TraceChart(e.trace.map { it.tS to it.kmh })
            }
        }
        if (events.isNotEmpty()) OutlinedButton(onClick = { app.settings.clearBrakes() }) { Text(stringResource(R.string.clear_history)) }
        val dash by app.settings.dashboard.collectAsStateWithLifecycle()
        val onDash = dash.any { it.kind == WidgetKind.LAST_BRAKE }
        OutlinedButton(enabled = !onDash, onClick = { app.settings.setDashboard(dash + DashboardItem(kind = WidgetKind.LAST_BRAKE)) }) {
            Icon(if (onDash) Icons.Filled.Check else Icons.Filled.Add, null)
            Text(stringResource(if (onDash) R.string.on_dashboard else R.string.add_to_dashboard), Modifier.padding(start = 6.dp))
        }
    }
}

fun brakeLabel(s: BrakeSpec) = "${Fmt.num(s.fromKmh, 0)} → ${Fmt.num(s.toKmh, 0)} km/h"

/**
 * Ciljno zaviranje (FS-ZAV-04): izbira začetne in končne hitrosti (npr. 50 → 0 km/h). Plošča se obarva glede na
 * stanje: sivo = pospešite, oranžno = skoraj, ZELENO = »Zavirajte zdaj«, modro = meritev teče.
 */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun BrakeTestCard(app: AppServices, current: Double?) {
    val spec by app.measurements.brakeSpec.collectAsStateWithLifecycle()
    val st by app.measurements.brakeTestState.collectAsStateWithLifecycle()
    val events by app.settings.brakeEvents.collectAsStateWithLifecycle()
    val conn by app.obd.state.collectAsStateWithLifecycle()
    val connected = conn is ConnectionState.Connected
    val demo = (conn as? ConnectionState.Connected)?.demo == true
    val busy = st is BrakeTestState.Approach || st is BrakeTestState.Ready || st is BrakeTestState.Running
    val status = LocalStatus.current
    var from by rememberSaveable { mutableStateOf("60") }
    var to by rememberSaveable { mutableStateOf("0") }
    val speedText = current?.let { "${Fmt.num(it, 0)} km/h" } ?: "–"

    if (!busy && st !is BrakeTestState.Finished) SettingsCard(stringResource(R.string.brake_test_title), si.whitesmoke.obd.ui.components.AppIcons.Tune,
        subtitle = stringResource(R.string.brake_test_text)) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            BrakeSpec.PRESETS.forEach { p ->
                FilterChip(selected = spec == p, enabled = !busy, onClick = { app.measurements.selectBrake(p) }, label = { Text(brakeLabel(p)) },
                    leadingIcon = if (spec == p) { { Icon(Icons.Filled.Check, null) } } else null)
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(from, { from = it.filter(Char::isDigit).take(3) }, Modifier.width(112.dp),
                label = { Text(stringResource(R.string.from_kmh)) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            OutlinedTextField(to, { to = it.filter(Char::isDigit).take(3) }, Modifier.width(112.dp),
                label = { Text(stringResource(R.string.to_kmh)) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            val f = from.toDoubleOrNull(); val t = to.toDoubleOrNull()
            OutlinedButton(enabled = !busy && f != null && t != null && f in 20.0..250.0 && t < f - 10,
                onClick = { app.measurements.selectBrake(BrakeSpec(f!!, t!!)) }) { Text(stringResource(R.string.use_custom)) }
        }
        SelectedBanner(stringResource(R.string.selected_measurement), brakeLabel(spec))
    }

    SectionCard {
        if (busy) Text(brakeLabel(spec), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        when (val s = st) {
            BrakeTestState.Idle -> Text(stringResource(R.string.brake_test_idle, brakeLabel(spec)))
            is BrakeTestState.Approach -> {
                s.retry?.let { Notice(stringResource(if (it == BrakeRetry.RELEASED) R.string.brake_retry_released else R.string.brake_retry_slow), NoticeKind.INFO) }
                if (s.near)
                StatusPanel(status.warn, status.warnSoft, Icons.Filled.Warning, stringResource(R.string.brake_test_near, Fmt.num(spec.fromKmh, 0)), speedText)
            else
                StatusPanel(MaterialTheme.colorScheme.onSurfaceVariant, MaterialTheme.colorScheme.surfaceVariant, si.whitesmoke.obd.ui.components.AppIcons.Gauge,
                    stringResource(R.string.brake_test_approach, Fmt.num(spec.fromKmh, 0)), speedText)
            }
            is BrakeTestState.Ready -> StatusPanel(status.ok, status.okSoft, Icons.Filled.Check,
                stringResource(R.string.brake_test_ready), "${Fmt.num(s.kmh, 0)} km/h", big = true) {
                Text(stringResource(R.string.brake_test_ready_text, Fmt.num(spec.fromKmh, 0)), style = MaterialTheme.typography.bodyMedium)
            }
            is BrakeTestState.Running -> StatusPanel(status.info, status.infoSoft, si.whitesmoke.obd.ui.components.AppIcons.Pulse,
                stringResource(R.string.brake_test_running), "${Fmt.num(s.distanceM, 1)} m") {
                KeyValue(stringResource(R.string.speed), "${Fmt.num(s.kmh, 0)} km/h")
                KeyValue(stringResource(R.string.time), "${Fmt.num(s.elapsedS, 1)} s")
            }
            is BrakeTestState.Finished -> {
                val e = s.event
                val best = events.filter { it.spec == e.spec && !it.demo }.minByOrNull { it.distanceM }
                StatusPanel(status.ok, status.okSoft, Icons.Filled.Check, stringResource(R.string.brake_test_done, brakeLabel(spec)),
                    "${Fmt.num(e.distanceM, 1)} m") {
                    KeyValue(stringResource(R.string.time), "${Fmt.num(e.durationS, 2)} s")
                    KeyValue(stringResource(R.string.avg_decel), "${Fmt.num(e.avgDecel, 1)} m/s² (${Fmt.num(e.avgDecel / G, 2)} g)")
                    KeyValue(stringResource(R.string.peak_decel), "${Fmt.num(e.peakDecel, 1)} m/s²")
                    if (e.normalized) Text(stringResource(R.string.brake_normalized, Fmt.num(e.startKmh, 0), Fmt.num(spec.fromKmh, 0)), style = MaterialTheme.typography.bodySmall)
                    if (best != null && best.timestampMs == e.timestampMs) Text(stringResource(R.string.new_record), fontWeight = FontWeight.Bold, color = status.ok)
                }
                if (e.trace.size > 1) TraceChart(e.trace.map { it.tS to it.kmh }, markY = spec.toKmh.takeIf { it > 0 })
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (busy) OutlinedButton(onClick = { app.measurements.cancelBrake() }) { Text(stringResource(R.string.cancel)) }
            else Button(enabled = connected, onClick = { app.measurements.armBrake() }) { Text(stringResource(R.string.arm)) }
            if (st is BrakeTestState.Finished) OutlinedButton(onClick = { app.measurements.cancelBrake() }) { Text(stringResource(R.string.close)) }
            if (demo && busy && st !is BrakeTestState.Running) Button(onClick = { app.measurements.demoBrake(spec.fromKmh + 5) }) {
                Text(stringResource(R.string.demo_brake, spec.fromKmh.toInt()))
            }
        }
        if (!connected) Text(stringResource(R.string.need_connection), style = MaterialTheme.typography.bodySmall)
    }
}

/** Velika barvna plošča stanja: barva + ikona + besedilo (GR-UX: stanje nikoli samo z barvo). */
@Composable
private fun StatusPanel(
    fg: Color, bg: Color, icon: ImageVector, title: String, value: String?, big: Boolean = false,
    extra: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit = {},
) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(bg).border(2.dp, fg, RoundedCornerShape(14.dp))
            .padding(if (big) 20.dp else 14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = fg, modifier = Modifier.size(if (big) 36.dp else 24.dp))
            Text(title, color = fg, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp),
                style = if (big) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.titleMedium)
        }
        if (value != null) Text(value, fontSize = if (big) 56.sp else 44.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        extra()
    }
}

/** Izrazit prikaz izbrane meritve: barvna plošča z ikono in velikim besedilom (zahteva lastnika 7. 12. 2026). */
@Composable
private fun SelectedBanner(title: String, value: String) {
    val c = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(c.primaryContainer)
            .border(2.dp, c.primary, RoundedCornerShape(12.dp)).padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Filled.Check, null, tint = c.primary, modifier = Modifier.size(28.dp))
        Column(Modifier.padding(start = 10.dp)) {
            Text(title.uppercase(), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = c.onPrimaryContainer)
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = c.onPrimaryContainer)
        }
    }
}
