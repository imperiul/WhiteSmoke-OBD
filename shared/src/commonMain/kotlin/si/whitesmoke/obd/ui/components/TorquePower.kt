package si.whitesmoke.obd.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import si.whitesmoke.obd.AppServices
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.stringResource
import si.whitesmoke.obd.obd.pid.PidKeys
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import si.whitesmoke.obd.ui.theme.Numerals
import kotlin.math.max
import kotlin.math.min

/** kW → konjske moči (metrične, 1 KM = 0,7355 kW) */
private const val HP_PER_KW = 1.35962

/**
 * Navor in moč motorja v živo (FS-NAV-01, zahteva lastnika 20. 12. 2026): trenutni vrednosti, skupni graf z dvema
 * osema (levo Nm, desno kW) skozi čas ali po vrtljajih (kot na dinamometru) in največji vrednosti v tej vožnji.
 * Vse je izračun iz PID 62/63/8E in vrtljajev, zato oznaka »izračun«.
 */
@Composable
fun TorquePowerCard(app: AppServices) {
    val values by app.obd.values.collectAsStateWithLifecycle()
    val peak by app.obd.peak.collectAsStateWithLifecycle()
    val s by app.settings.settings.collectAsStateWithLifecycle()
    var byRpm by rememberSaveable { mutableStateOf(false) }
    DisposableEffect(Unit) {
        app.obd.setDemand("torque", setOf(PidKeys.ENGINE_TORQUE, PidKeys.ENGINE_POWER))
        onDispose { app.obd.setDemand("torque", emptySet()) }
    }
    val tick by produceState(0) { while (true) { delay(1_000); value++ } }
    val nm = values[PidKeys.ENGINE_TORQUE]
    val kw = values[PidKeys.ENGINE_POWER]
    val windowMs = s.chartWindowS * 1000.0
    val torqueColor = MaterialTheme.colorScheme.primary
    val powerColor = CompareColors[1]
    val title = stringResource(R.string.tp_title)

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            BasisTag(Basis.ENGINE_POWER, title)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            Column {
                Text(stringResource(R.string.tp_torque), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text((nm?.let { Fmt.num(it.value, 0) } ?: "–") + " Nm", style = Numerals, fontSize = 30.sp, color = torqueColor)
            }
            Column {
                Text(stringResource(R.string.tp_power), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text((kw?.let { Fmt.num(it.value, 0) } ?: "–") + " kW", style = Numerals, fontSize = 30.sp, color = powerColor)
                Text((kw?.let { Fmt.num(it.value * HP_PER_KW, 0) } ?: "–") + " " + stringResource(R.string.tp_hp),
                    style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FilterChip(selected = !byRpm, onClick = { byRpm = false }, label = { Text(stringResource(R.string.tp_by_time)) })
            FilterChip(selected = byRpm, onClick = { byRpm = true }, label = { Text(stringResource(R.string.tp_by_rpm)) })
        }
        val torqueLabel = stringResource(R.string.tp_torque) + " (Nm)"
        val powerLabel = stringResource(R.string.tp_power) + " (kW)"
        if (byRpm) {
            // po vrtljajih: vse točke zadnje ure in ovojnica (največ v vsakem pasu 250 vrt/min) – »krivulja z dinamometra«
            val pts = remember(kw?.timeMs, tick) { app.obd.dynoPoints(3_600_000.0).filter { it.rpm > 500 } }
            if (pts.size < 5) Text(stringResource(R.string.chart_collecting), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            else {
                val xMin = (pts.minOf { it.rpm } / 500).toInt() * 500.0
                val xMax = max(xMin + 1000, kotlin.math.ceil(pts.maxOf { it.rpm } / 500) * 500.0)
                DualAxisChart(
                    a = pts.map { it.rpm to it.nm }, b = pts.map { it.rpm to it.kw }, xMin = xMin, xMax = xMax,
                    labelA = torqueLabel, labelB = powerLabel, colorA = torqueColor, colorB = powerColor, scatter = true,
                    xLabel = { Fmt.num(it, 0) }, xAxisLabel = stringResource(R.string.tp_rpm_axis),
                )
            }
        } else {
            val a = remember(nm?.timeMs, tick, windowMs) { app.obd.chartHistory(PidKeys.ENGINE_TORQUE, windowMs) }
            val b = remember(kw?.timeMs, tick, windowMs) { app.obd.chartHistory(PidKeys.ENGINE_POWER, windowMs) }
            if (a.size < 2) Text(stringResource(R.string.chart_collecting), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            else {
                val now = si.whitesmoke.obd.platform.nanoTime() / 1e6
                val long = windowMs > 120_000
                val nowText = stringResource(R.string.chart_now)
                DualAxisChart(
                    a = a.map { (it.timeMs - now) / 1000 to it.value }, b = b.map { (it.timeMs - now) / 1000 to it.value },
                    xMin = -windowMs / 1000, xMax = 0.0, labelA = torqueLabel, labelB = powerLabel, colorA = torqueColor, colorB = powerColor,
                    scatter = false,
                    xLabel = { t -> if (t > -0.5) nowText else if (long) Fmt.num(t / 60, 0) else Fmt.num(t, 0) + " s" },
                    xAxisLabel = stringResource(R.string.chart_time_axis).let { if (long) it.replace("(s)", "(min)") else it },
                )
            }
        }
        peak?.let { p ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.tp_peak, Fmt.num(p.kw, 0), Fmt.num(p.kw * HP_PER_KW, 0), Fmt.num(p.kwRpm, 0), Fmt.num(p.nm, 0), Fmt.num(p.nmRpm, 0)),
                    style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                TextButton(onClick = { app.obd.resetPeaks() }) { Text(stringResource(R.string.tp_reset)) }
            }
        }
        Text(stringResource(R.string.tp_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/**
 * Graf dveh količin z ločenima osema y: [a] levo (črtkano), [b] desno (polna črta) – barva in vzorec črte, da se ločita
 * tudi brez barv (GR-UX-02). [scatter] = pike in ovojnica (največ v pasu) namesto črte skozi čas.
 */
@Composable
fun DualAxisChart(
    a: List<Pair<Double, Double>>,
    b: List<Pair<Double, Double>>,
    xMin: Double,
    xMax: Double,
    labelA: String,
    labelB: String,
    colorA: Color,
    colorB: Color,
    scatter: Boolean,
    xLabel: (Double) -> String,
    xAxisLabel: String,
    height: Dp = 170.dp,
    /** [a] polna, [b] črtkana (sestavljeni graf); privzeto obratno */
    solidA: Boolean = false,
) {
    val small = MaterialTheme.typography.labelSmall
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val grid = MaterialTheme.colorScheme.outlineVariant
    fun range(p: List<Pair<Double, Double>>): Pair<Double, Double> {
        val lo = min(0.0, p.minOfOrNull { it.second } ?: 0.0)
        val hi = max(lo + 1, p.maxOfOrNull { it.second } ?: 1.0)
        val t = niceTicks(lo, hi * 1.05, 4)
        return t.first() to t.last()
    }
    val (loA, hiA) = range(a)
    val (loB, hiB) = range(b)
    val xTicks = niceTicks(xMin, xMax, 5).filter { it >= xMin - 1e-9 && it <= xMax + 1e-9 }
    val desc = "$labelA ${a.lastOrNull()?.second?.let { Fmt.num(it, 0) } ?: "–"}, $labelB ${b.lastOrNull()?.second?.let { Fmt.num(it, 0) } ?: "–"}"
    val dash = PathEffect.dashPathEffect(floatArrayOf(14f, 8f))

    Column(Modifier.semantics { contentDescription = desc }) {
        // legenda: vzorec črte + napis
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Canvas(Modifier.width(22.dp).height(10.dp)) {
                drawLine(colorA, Offset(0f, size.height / 2), Offset(size.width, size.height / 2), 3.dp.toPx(), pathEffect = if (solidA) null else dash)
            }
            Text(labelA, style = small, color = labelColor)
            Spacer(Modifier.width(10.dp))
            Canvas(Modifier.width(22.dp).height(10.dp)) {
                drawLine(colorB, Offset(0f, size.height / 2), Offset(size.width, size.height / 2), 3.dp.toPx(), pathEffect = if (solidA) dash else null)
            }
            Text(labelB, style = small, color = labelColor)
        }
        Row(Modifier.fillMaxWidth().height(height)) {
            Column(Modifier.width(40.dp).fillMaxHeight().padding(end = 4.dp), verticalArrangement = Arrangement.SpaceBetween) {
                listOf(hiA, (hiA + loA) / 2, loA).forEach { Text(Fmt.num(it, 0), style = small, color = colorA, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth()) }
            }
            Canvas(Modifier.weight(1f).fillMaxHeight()) {
                val span = (xMax - xMin).takeIf { it > 0 } ?: 1.0
                fun xOf(x: Double) = ((x - xMin) / span * size.width).toFloat()
                fun yOf(v: Double, lo: Double, hi: Double) = (size.height - (v - lo) / (hi - lo) * size.height).toFloat()
                for (i in 0..4) {
                    val y = size.height * i / 4
                    drawLine(grid, Offset(0f, y), Offset(size.width, y), 1f)
                }
                xTicks.forEach { drawLine(grid, Offset(xOf(it), 0f), Offset(xOf(it), size.height), 1f) }
                if (loA < 0) { val y0 = yOf(0.0, loA, hiA); drawLine(labelColor, Offset(0f, y0), Offset(size.width, y0), 1.5f) }
                fun series(p: List<Pair<Double, Double>>, lo: Double, hi: Double, c: Color, dashed: Boolean) {
                    if (scatter) {
                        p.forEach { drawCircle(c.copy(alpha = 0.25f), 2.5.dp.toPx(), Offset(xOf(it.first), yOf(it.second, lo, hi))) }
                        // ovojnica: največja vrednost v vsakem pasu 250 vrt/min
                        val env = p.groupBy { (it.first / 250).toInt() }.entries.sortedBy { it.key }.map { e -> (e.key * 250 + 125.0) to e.value.maxOf { it.second } }
                        if (env.size >= 2) {
                            val path = Path()
                            env.forEachIndexed { i, (x, y) -> if (i == 0) path.moveTo(xOf(x), yOf(y, lo, hi)) else path.lineTo(xOf(x), yOf(y, lo, hi)) }
                            drawPath(path, c, style = Stroke(3.dp.toPx(), pathEffect = if (dashed) dash else null))
                        }
                    } else {
                        // črta skozi čas; vrzel nad 6 s prekine črto (tam meritve ni bilo)
                        val path = Path()
                        var prev: Double? = null
                        p.forEach { (x, y) ->
                            if (prev == null || x - prev!! > 6) path.moveTo(xOf(x), yOf(y, lo, hi)) else path.lineTo(xOf(x), yOf(y, lo, hi))
                            prev = x
                        }
                        drawPath(path, c, style = Stroke(2.5.dp.toPx(), pathEffect = if (dashed) dash else null))
                    }
                }
                clipRect {
                    series(a, loA, hiA, colorA, !solidA)
                    series(b, loB, hiB, colorB, solidA)
                }
            }
            Column(Modifier.width(40.dp).fillMaxHeight().padding(start = 4.dp), verticalArrangement = Arrangement.SpaceBetween) {
                listOf(hiB, (hiB + loB) / 2, loB).forEach { Text(Fmt.num(it, 0), style = small, color = colorB, modifier = Modifier.fillMaxWidth()) }
            }
        }
        // oznake osi x
        Box(Modifier.fillMaxWidth().padding(start = 40.dp, end = 40.dp).height(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                val shown = if (xTicks.size > 5) xTicks.filterIndexed { i, _ -> i % 2 == 0 } else xTicks
                shown.forEach { Text(xLabel(it), style = small, color = labelColor) }
            }
        }
        Text(xAxisLabel, style = small, color = labelColor, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
    }
}
