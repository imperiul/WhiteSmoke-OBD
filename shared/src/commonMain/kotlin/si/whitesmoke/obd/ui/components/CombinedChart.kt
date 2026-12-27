package si.whitesmoke.obd.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import si.whitesmoke.obd.AppServices
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.stringResource
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.obd.pid.PidCatalog
import si.whitesmoke.obd.obd.pid.PidDef
import si.whitesmoke.obd.obd.pid.PidKeys
import kotlin.math.max

/** največ krivulj na sestavljenem grafu – več jih ni mogoče razločiti */
const val COMBINED_MAX = 4

/** hitri predlogi: pari, ki jih ljudje najpogosteje primerjajo (prikažejo se le, če avto pošilja vse) */
private val PRESETS = listOf(
    listOf(PidKeys.ENGINE_TORQUE, PidKeys.ENGINE_POWER),
    listOf(PidKeys.SPEED, PidKeys.RPM),
    listOf(0x49, PidKeys.RPM, 0x0B),
    listOf(PidKeys.COOLANT, 0x5C),
    listOf(0x10, PidKeys.ENGINE_LOAD),
)

/** vzorec črte vsake krivulje, da se ločijo tudi brez barv (GR-UX-02) */
private val PATTERNS: List<FloatArray?> = listOf(null, floatArrayOf(14f, 8f), floatArrayOf(4f, 6f), floatArrayOf(16f, 6f, 4f, 6f))

/**
 * Sestavljeni graf (FS-GRF-05, zahteva lastnika 20. 12. 2026): uporabnik izbere do 4 senzorje, ki se izrišejo skupaj.
 * Pri dveh ima vsak svojo os (levo, desno) s pravimi vrednostmi; pri treh ali štirih je vsaka krivulja raztegnjena na
 * svoj razpon (najnižja–najvišja v oknu), legenda pa pove trenutno vrednost in razpon – tako se vidi, kaj se spreminja hkrati.
 */
@Composable
fun CombinedChartCard(app: AppServices) {
    val s by app.settings.settings.collectAsStateWithLifecycle()
    val values by app.obd.values.collectAsStateWithLifecycle()
    val supported by app.obd.supported.collectAsStateWithLifecycle()
    val unavailable by app.obd.unavailable.collectAsStateWithLifecycle()
    val state by app.obd.state.collectAsStateWithLifecycle()
    val connected = state is ConnectionState.Connected
    var picking by rememberSaveable { mutableStateOf(false) }
    // senzorji, ki imajo smiseln graf: brez položaja GPS in nespremenljivih vrednosti
    val choices = (if (connected) PidCatalog.displayable(supported).filter { PidCatalog.available(it.key, supported, unavailable) } else PidCatalog.all)
        .filter { !PidKeys.isStatic(it.key) && it.key !in setOf(PidKeys.GPS_LAT, PidKeys.GPS_LON, PidKeys.GPS_BEARING, PidKeys.GPS_ACC) }
    val keys = s.combinedKeys.filter { k -> choices.any { it.key == k } }
    val defs = keys.mapNotNull { PidCatalog[it] }
    fun save(k: List<Int>) = app.settings.update { it.copy(combinedKeys = k.distinct().take(COMBINED_MAX)) }

    DisposableEffect(keys) {
        app.obd.setDemand("combined", keys.toSet())
        onDispose { app.obd.setDemand("combined", emptySet()) }
    }
    val tick by produceState(0) { while (true) { delay(1_000); value++ } }
    val windowMs = s.chartWindowS * 1000.0
    val colors = listOf(MaterialTheme.colorScheme.primary) + CompareColors.drop(1)

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(stringResource(R.string.cc_title), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        if (defs.isEmpty()) Text(stringResource(R.string.cc_text), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            defs.forEachIndexed { i, d ->
                InputChip(selected = true, onClick = { save(keys - d.key) }, label = { Text(d.name.get(), color = colors[i]) },
                    trailingIcon = { Icon(Icons.Filled.Close, stringResource(R.string.cc_remove, d.name.get())) })
            }
            if (defs.size < COMBINED_MAX) OutlinedButton(onClick = { picking = true }) {
                Icon(Icons.Filled.Add, null); Text(stringResource(R.string.cc_add), Modifier.padding(start = 6.dp))
            }
        }
        // hitri predlogi, ki jih avto podpira
        val presets = PRESETS.filter { p -> p.all { k -> choices.any { it.key == k } } && p != keys }
        if (presets.isNotEmpty()) FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            presets.take(3).forEach { p ->
                AssistChip(onClick = { save(p) }, label = { Text(p.mapNotNull { PidCatalog[it]?.name?.get()?.substringBefore(" (") }.joinToString(" + ")) })
            }
        }
        if (defs.isNotEmpty()) {
            val series = remember(values, tick, keys, windowMs) { defs.map { d -> app.obd.chartHistory(d.key, windowMs) } }
            val now = si.whitesmoke.obd.platform.nanoTime() / 1e6
            val pts = series.map { l -> l.map { (it.timeMs - now) / 1000 to it.value } }
            val long = windowMs > 120_000
            val nowText = stringResource(R.string.chart_now)
            val xLabel: (Double) -> String = { t -> if (t > -0.5) nowText else if (long) Fmt.num(t / 60, 0) else Fmt.num(t, 0) + " s" }
            val axis = stringResource(R.string.chart_time_axis).let { if (long) it.replace("(s)", "(min)") else it }
            if (pts.all { it.size < 2 }) Text(stringResource(R.string.chart_collecting), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            else if (defs.size == 2) DualAxisChart(
                a = pts[0], b = pts[1], xMin = -windowMs / 1000, xMax = 0.0,
                labelA = label(defs[0]), labelB = label(defs[1]), colorA = colors[0], colorB = colors[1], scatter = false,
                xLabel = xLabel, xAxisLabel = axis, solidA = true,
            )
            else NormalizedChart(defs, pts, colors, -windowMs / 1000, xLabel, axis)
            // legenda s trenutno vrednostjo in razponom v oknu
            defs.forEachIndexed { i, d ->
                val v = values[d.key]?.value
                val l = series[i]
                val open = LocalDetails.current
                Row(Modifier.clickable { open(Detail.Sensor(d)) }.heightIn(min = 40.dp), verticalAlignment = Alignment.CenterVertically) {
                    LineSample(colors[i], PATTERNS[i])
                    Text(d.name.get(), style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f).padding(start = 6.dp))
                    Text("${Fmt.value(d, v)} ${d.unit}".trim() + if (defs.size > 2 && l.size >= 2)
                        "  (${Fmt.value(d, l.minOf { it.value })}–${Fmt.value(d, l.maxOf { it.value })})" else "",
                        style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                }
            }
            if (defs.size > 2) Text(stringResource(R.string.cc_scaled), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
    if (picking) AlertDialog(
        onDismissRequest = { picking = false },
        title = { Text(stringResource(R.string.cc_add)) },
        text = {
            LazyColumn(Modifier.heightIn(max = 420.dp)) {
                items(choices.filter { it.key !in keys }) { d ->
                    Text(d.category.label.get() + " · " + d.name.get() + if (d.unit.isNotEmpty()) " (${d.unit})" else "",
                        Modifier.fillMaxWidth().clickable { save(keys + d.key); picking = false }.padding(vertical = 12.dp))
                }
            }
        },
        confirmButton = { TextButton(onClick = { picking = false }) { Text(stringResource(R.string.cancel)) } },
    )
}

private fun label(d: PidDef) = d.name.get() + if (d.unit.isNotEmpty()) " (${d.unit})" else ""

@Composable
private fun LineSample(c: Color, pattern: FloatArray?) {
    Canvas(Modifier.width(24.dp).height(10.dp)) {
        drawLine(c, Offset(0f, size.height / 2), Offset(size.width, size.height / 2), 3.dp.toPx(),
            pathEffect = pattern?.let { PathEffect.dashPathEffect(it) })
    }
}

/** 3–4 krivulje, vsaka raztegnjena na svoj razpon v oknu (0 % = najnižja, 100 % = najvišja vrednost). */
@Composable
private fun NormalizedChart(defs: List<PidDef>, pts: List<List<Pair<Double, Double>>>, colors: List<Color>, xMin: Double, xLabel: (Double) -> String, axis: String) {
    val small = MaterialTheme.typography.labelSmall
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val grid = MaterialTheme.colorScheme.outlineVariant
    val cursor = rememberChartCursor()
    val nowText = stringResource(R.string.chart_now)
    val xTicks = niceTicks(xMin, 0.0, 5).filter { it >= xMin - 1e-9 && it <= 1e-9 }
    val desc = defs.mapIndexed { i, d -> d.name.get() + " " + (pts[i].lastOrNull()?.second?.let { Fmt.value(d, it) } ?: "–") }.joinToString(", ")
    Column(Modifier.semantics { contentDescription = desc }) {
        Canvas(Modifier.fillMaxWidth().height(170.dp).chartTouch(cursor)) {
            fun xOf(x: Double) = ((x - xMin) / -xMin * size.width).toFloat()
            for (i in 0..4) { val y = size.height * i / 4; drawLine(grid, Offset(0f, y), Offset(size.width, y), 1f) }
            xTicks.forEach { drawLine(grid, Offset(xOf(it), 0f), Offset(xOf(it), size.height), 1f) }
            clipRect { pts.forEachIndexed { i, p ->
                if (p.size < 2) return@forEachIndexed
                val lo = p.minOf { it.second }
                val hi = max(p.maxOf { it.second }, lo + 1e-6)
                val path = Path()
                var prev: Double? = null
                p.forEach { (x, v) ->
                    val y = (size.height * 0.95 - (v - lo) / (hi - lo) * size.height * 0.9).toFloat()
                    if (prev == null || x - prev!! > 6) path.moveTo(xOf(x), y) else path.lineTo(xOf(x), y)
                    prev = x
                }
                drawPath(path, colors[i], style = Stroke(2.5.dp.toPx(), pathEffect = PATTERNS[i]?.let { PathEffect.dashPathEffect(it) }))
            } }
            cursor.at?.let { f ->
                val x = pts.firstNotNullOfOrNull { nearest(it, xMin * (1 - f), 6.0) }?.first ?: (xMin * (1 - f))
                drawCursor(cursor, xOf(x), agoText(x, nowText), pts.mapIndexedNotNull { i, p ->
                    val v = nearest(p, x, 6.0) ?: return@mapIndexedNotNull null
                    val lo = p.minOf { it.second }; val hi = max(p.maxOf { it.second }, lo + 1e-6)
                    CursorMark(defs[i].name.get() + ": " + Fmt.value(defs[i], v.second) + " " + defs[i].unit, colors[i],
                        Offset(xOf(v.first), (size.height * 0.95 - (v.second - lo) / (hi - lo) * size.height * 0.9).toFloat()))
                })
            }
        }
        Box(Modifier.fillMaxWidth().height(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                xTicks.forEach { Text(xLabel(it), style = small, color = labelColor) }
            }
        }
        Text(axis, style = small, color = labelColor, modifier = Modifier.fillMaxWidth())
    }
}
