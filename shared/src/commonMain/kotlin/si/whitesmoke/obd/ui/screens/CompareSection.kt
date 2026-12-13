package si.whitesmoke.obd.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlin.math.floor
import si.whitesmoke.obd.AppServices
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.stringResource
import si.whitesmoke.obd.measure.BrakeSpec
import si.whitesmoke.obd.measure.CompareMetric
import si.whitesmoke.obd.measure.CompareRow
import si.whitesmoke.obd.measure.CompareRun
import si.whitesmoke.obd.measure.Comparison
import si.whitesmoke.obd.measure.PerfChartType
import si.whitesmoke.obd.measure.RunSpec
import si.whitesmoke.obd.measure.SpeedMark
import si.whitesmoke.obd.measure.VehicleResults
import si.whitesmoke.obd.ui.components.AppIcons
import si.whitesmoke.obd.ui.components.ChartDot
import si.whitesmoke.obd.ui.components.CompareColors
import si.whitesmoke.obd.ui.components.Fmt
import si.whitesmoke.obd.ui.components.Notice
import si.whitesmoke.obd.ui.components.PerfChart
import si.whitesmoke.obd.ui.components.SectionCard
import si.whitesmoke.obd.ui.components.SettingsCard
import si.whitesmoke.obd.ui.theme.LocalStatus

/** Koliko poskusov enega vozila je na seznamu (najboljši prvi). */
private const val RUNS_PER_VEHICLE = 5

/**
 * Zavihek »Primerjava« (FS-MER-13, zahteva lastnika 13. 12. 2026): avtomobili drug ob drugem – številke v tabeli in
 * krivulje na istem grafu. Ob odprtju je že izbran najboljši poskus vsakega vozila.
 * [braking] in [targetId] določa starševski zaslon, da gumb »Primerjaj avtomobile« odpre pravo meritev.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CompareSection(app: AppServices, braking: Boolean, targetId: String?, onSelect: (Boolean, String?) -> Unit) {
    val vehicles by app.settings.vehicles.collectAsStateWithLifecycle()
    val accel by app.settings.accelResults.collectAsStateWithLifecycle()
    val brakes by app.settings.brakeEvents.collectAsStateWithLifecycle()
    // ponovno preberi ob vsaki novi meritvi aktivnega vozila
    val all = remember(vehicles, accel, brakes) {
        vehicles.map { v -> val (a, b) = app.settings.resultsOf(v.id); VehicleResults(v.id, v.name, a, b) }
    }
    val accelTargets = remember(all) { Comparison.accelTargets(all) }
    val brakeTargets = remember(all) { Comparison.brakeTargets(all) }
    if (accelTargets.isEmpty() && brakeTargets.isEmpty()) {
        Notice(stringResource(R.string.compare_none))
        return
    }
    val onBrakes = if (braking) brakeTargets.isNotEmpty() else accelTargets.isEmpty()
    // brez izbire: meritev, ki jo ima največ vozil
    val a: Pair<RunSpec, Int>? = if (onBrakes) null else (accelTargets.firstOrNull { it.first.id == targetId } ?: accelTargets.maxBy { it.second })
    val b: Pair<BrakeSpec, Int>? = if (!onBrakes) null else (brakeTargets.firstOrNull { it.first.id == targetId } ?: brakeTargets.maxBy { it.second })
    val id = a?.first?.id ?: b!!.first.id
    val label = if (a != null) runLabel(id) else brakeLabel(b!!.first)

    SettingsCard(stringResource(R.string.compare_what), AppIcons.Tune, subtitle = stringResource(R.string.compare_what_hint)) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            CompareChip(!onBrakes, stringResource(R.string.perf_accel), accelTargets.isNotEmpty()) { onSelect(false, null) }
            CompareChip(onBrakes, stringResource(R.string.perf_braking), brakeTargets.isNotEmpty()) { onSelect(true, null) }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            if (onBrakes) brakeTargets.forEach { (t, n) -> CompareChip(t.id == id, "${brakeLabel(t)} ($n)") { onSelect(true, t.id) } }
            else accelTargets.forEach { (t, n) -> CompareChip(t.id == id, "${runLabel(t.id)} ($n)") { onSelect(false, t.id) } }
        }
    }
    if ((a?.second ?: b!!.second) < 2) Notice(stringResource(R.string.compare_one))

    val runs = remember(all, id, onBrakes) { if (a != null) Comparison.accelRuns(all, a.first) else Comparison.brakeRuns(all, b!!.first) }
    var picked by rememberSaveable(onBrakes, id) { mutableStateOf<List<String>?>(null) }
    val keys: List<String> = picked ?: Comparison.bestPerVehicle(runs, CompareColors.size).map { it.key }
    val sel: List<CompareRun> = keys.mapNotNull { k -> runs.firstOrNull { it.key == k } }

    if (sel.isNotEmpty()) {
        SectionCard(title = "${stringResource(R.string.compare_numbers)} · $label") {
            NumbersTable(sel, if (a != null) Comparison.accelRows(sel, a.first) else Comparison.brakeRows(sel, b!!.first), label, b?.first?.toKmh ?: 0.0)
        }
        SectionCard(title = "${stringResource(R.string.compare_chart)} · $label") {
            ChartTypePicker(app)
            val type = chartType(app)
            val marks = sel.map { if (a != null) Comparison.accelMarks(it, a.first) else Comparison.brakeMarks(it, b!!.first) }
            val speedY = type.yUnit == "km/h"
            PerfChart(
                sel.first().trace, type, markKmh = if (a != null) a.first.toKmh else b!!.first.toKmh.takeIf { it > 0 },
                compare = sel.drop(1).mapIndexed { i, r -> r.trace to CompareColors[i + 1] }, color = CompareColors[0], height = 260.dp,
                dots = marks.flatMapIndexed { i, l -> l.mapNotNull { markDot(it, type, onBrakes, CompareColors[i]) } },
                guides = if (speedY) marks.flatten().map { it.kmh }.distinct() else emptyList(),
            )
            if (type != PerfChartType.ACCEL_TIME && marks.any { it.isNotEmpty() })
                Text(stringResource(if (onBrakes) R.string.compare_dots_brake else R.string.compare_dots_accel),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                sel.forEachIndexed { i, r ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        NumberDot(i)
                        Text(r.vehicle, Modifier.padding(start = 6.dp), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }

    SectionCard(title = stringResource(R.string.compare_runs)) {
        Text(stringResource(R.string.compare_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        runs.groupBy { it.vehicleId }.values.forEach { own ->
            Text(own.first().vehicle, Modifier.padding(top = 4.dp), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            own.filterIndexed { i, r -> i < RUNS_PER_VEHICLE || r.key in keys }.forEach { r ->
                val i = sel.indexOf(r)
                Row(
                    Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp).toggleable(i >= 0, role = Role.Checkbox) { on ->
                        val now = sel.map { it.key }
                        picked = if (on) (now + r.key).takeLast(CompareColors.size) else now - r.key
                    },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(i >= 0, onCheckedChange = null)
                    Column(Modifier.weight(1f).padding(start = 10.dp)) {
                        Text(if (onBrakes) "${Fmt.num(r.distanceM, 1)} m" else "${Fmt.num(r.timeS, 2)} s", fontWeight = FontWeight.Bold)
                        Text(runNote(r, onBrakes), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (i >= 0) NumberDot(i)
                }
            }
        }
    }
}

/** Pika vmesne hitrosti: pri pospeševanju čas ali pot do nje, pri zaviranju metri, ki so še ostali do konca. */
private fun markDot(m: SpeedMark, type: PerfChartType, braking: Boolean, color: Color): ChartDot? {
    val left = "${Fmt.num(m.remainingM, 1)} m"
    return when (type) {
        PerfChartType.SPEED_TIME, PerfChartType.SPEED_AREA -> ChartDot(m.timeS, m.kmh, color, if (braking) left else "${Fmt.num(m.timeS, 1)} s")
        PerfChartType.SPEED_DISTANCE -> ChartDot(m.distanceM, m.kmh, color, if (braking) left else "${Fmt.num(m.distanceM, 0)} m")
        PerfChartType.DISTANCE_TIME -> ChartDot(m.timeS, m.distanceM, color, if (braking) left else "${Fmt.num(m.kmh, 0)} km/h")
        PerfChartType.ACCEL_TIME -> null
    }
}

@Composable
private fun runNote(r: CompareRun, braking: Boolean): String {
    val part = r.partOf?.let { " · " + stringResource(R.string.compare_part_of, if (braking) it.replace("-", " → ") + " km/h" else runLabel(it)) } ?: ""
    return formatDate(r.timestampMs) + part + if (r.demo) " · " + stringResource(R.string.demo_tag) else ""
}

@Composable
private fun CompareChip(selected: Boolean, text: String, enabled: Boolean = true, onClick: () -> Unit) {
    FilterChip(selected, onClick, label = { Text(text) }, enabled = enabled, leadingIcon = if (selected) { { Icon(Icons.Filled.Check, null) } } else null)
}

/** Barvna pika s številko: poskus je prepoznaven tudi brez barve (GR-UX). */
@Composable
private fun NumberDot(i: Int) {
    Box(Modifier.size(22.dp).background(CompareColors[i], CircleShape), contentAlignment = Alignment.Center) {
        Text("${i + 1}", color = Color.White, fontSize = 13.sp, lineHeight = 14.sp, fontWeight = FontWeight.Bold)
    }
}

/** Vsak poskus je stolpec, vsaka količina vrstica; najboljša vrednost ima ★. Pri več vozilih se tabela pomika vodoravno. */
@Composable
private fun NumbersTable(runs: List<CompareRun>, rows: List<CompareRow>, label: String, endKmh: Double) {
    val scale = LocalDensity.current.fontScale.coerceIn(1f, 1.6f)
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val head = 104.dp * scale
        val space = maxWidth - head
        val fit = space / (64.dp * scale)
        // če vsi stolpci ne gredo na zaslon, je zadnji viden do polovice – znak, da se tabela pomika
        val cell = if (runs.size <= fit) space / runs.size else space / maxOf(1.5f, floor(fit - 0.5f) + 0.5f)
        Column(Modifier.horizontalScroll(rememberScrollState())) {
            Row(Modifier.padding(bottom = 6.dp)) {
                Box(Modifier.width(head))
                runs.forEachIndexed { i, r ->
                    Column(Modifier.width(cell).padding(horizontal = 4.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        NumberDot(i)
                        Text(r.vehicle, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
            rows.forEachIndexed { n, row ->
                HorizontalDivider(Modifier.width(head + cell * runs.size), color = MaterialTheme.colorScheme.outlineVariant)
                Row(Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.width(head)) {
                        Text(rowLabel(row, label, n == 0, endKmh), style = MaterialTheme.typography.bodyMedium, fontWeight = if (n == 0) FontWeight.Bold else null)
                        Text(row.metric.unit, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    row.values.forEachIndexed { i, v -> NumberCell(row, i, v, n == 0, Modifier.width(cell)) }
                }
            }
        }
    }
}

@Composable
private fun NumberCell(row: CompareRow, i: Int, v: Double?, main: Boolean, modifier: Modifier) {
    val best = i in row.best
    Column(modifier.padding(horizontal = 2.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            (v?.let { Fmt.num(it, row.metric.decimals) } ?: "–") + if (best) " ★" else "",
            style = if (main) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            fontWeight = if (best || main) FontWeight.Bold else null,
            color = if (best) LocalStatus.current.ok else MaterialTheme.colorScheme.onSurface, maxLines = 1, softWrap = false,
        )
        // razlika do najboljšega pri časih in zavorni poti
        val top = row.best.firstOrNull()?.let { row.values[it] }
        if (v != null && top != null && !best && row.metric.lowerBetter == true)
            Text("+${Fmt.num(v - top, row.metric.decimals)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        // kje je bila vmesna hitrost dosežena
        row.marks.getOrNull(i)?.let {
            Text(stringResource(R.string.compare_after, "${Fmt.num(it.distanceM, if (row.metric == CompareMetric.REMAINING) 1 else 0)} m"),
                style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun rowLabel(row: CompareRow, label: String, main: Boolean, endKmh: Double): String = when (row.metric) {
    CompareMetric.TIME -> if (main) label else stringResource(R.string.time)
    CompareMetric.SPLIT -> "→ ${Fmt.num(row.kmh!!, 0)} km/h"
    CompareMetric.REMAINING -> "${Fmt.num(row.kmh!!, 0)} → ${Fmt.num(endKmh, 0)} km/h"
    CompareMetric.BRAKE_DISTANCE -> stringResource(R.string.perf_braking)
    CompareMetric.DISTANCE -> stringResource(R.string.distance)
    CompareMetric.END_SPEED -> stringResource(R.string.compare_end_speed)
    CompareMetric.AVG_ACCEL -> stringResource(R.string.compare_avg_accel)
    CompareMetric.PEAK_ACCEL -> stringResource(R.string.compare_peak_accel)
    CompareMetric.AVG_DECEL -> stringResource(R.string.avg_decel)
    CompareMetric.PEAK_DECEL -> stringResource(R.string.peak_decel)
}
