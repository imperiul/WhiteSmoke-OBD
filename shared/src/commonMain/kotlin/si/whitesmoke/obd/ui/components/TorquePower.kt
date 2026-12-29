@file:OptIn(ExperimentalLayoutApi::class)

package si.whitesmoke.obd.ui.components

import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import si.whitesmoke.obd.measure.CombinedPoint
import si.whitesmoke.obd.measure.CombinedRecord
import si.whitesmoke.obd.measure.ElectricRecord
import si.whitesmoke.obd.measure.HybridPower
import si.whitesmoke.obd.measure.PowerPoint
import si.whitesmoke.obd.measure.PowerRecord
import si.whitesmoke.obd.obd.pid.PidCatalog
import si.whitesmoke.obd.obd.pid.PidKeys
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import si.whitesmoke.obd.ui.theme.LocalStatus
import si.whitesmoke.obd.ui.theme.Numerals
import kotlin.math.max
import kotlin.math.min

/** kW → konjske moči (metrične, 1 KM = 0,7355 kW) */
internal const val HP_PER_KW = 1.35962

/** Kaj kaže kartica navora in moči (FS-NAV-04): vse skupaj (glavni prikaz pri hibridu), motor ali elektromotor. */
enum class PowerView(val label: Int) { TOTAL(R.string.tp_view_total), ENGINE(R.string.tp_view_engine), MOTOR(R.string.tp_view_motor) }

/** Preklop pogledov; pri enem samem pogledu se ne pokaže. */
@Composable
internal fun PowerViewChips(views: List<PowerView>, selected: PowerView, onSelect: (PowerView) -> Unit) {
    if (views.size < 2) return
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        views.forEach { v -> FilterChip(selected = v == selected, onClick = { onSelect(v) }, label = { Text(stringResource(v.label)) }) }
    }
}

/** Ali ima vozilo podatke za kartico navora in moči: motor (PID 62/63) ali elektromotor oziroma baterija (hibrid, električno). */
@Composable
fun rememberHasTorque(app: AppServices): Boolean {
    val supported by app.obd.supported.collectAsStateWithLifecycle()
    val unavailable by app.obd.unavailable.collectAsStateWithLifecycle()
    val hybrid by app.obd.hybrid.collectAsStateWithLifecycle()
    return PidCatalog.available(PidKeys.ENGINE_TORQUE, supported, unavailable) || hybrid?.let { it.motorKw != null || it.powerKw != null } == true
}

/**
 * Navor in moč v živo (FS-NAV-01, FS-NAV-04). Hibrid: glavni prikaz je skupna moč (motor + baterija), motor in elektromotor
 * imata vsak svoj pogled. Pogled se ponudi le, če vozilo zanj pošlje podatke. Vse je izračun, zato oznaka ob naslovu.
 */
@Composable
fun TorquePowerCard(app: AppServices) {
    val supported by app.obd.supported.collectAsStateWithLifecycle()
    val unavailable by app.obd.unavailable.collectAsStateWithLifecycle()
    val hybrid by app.obd.hybrid.collectAsStateWithLifecycle()
    DisposableEffect(Unit) {
        app.obd.setDemand("torque", setOf(PidKeys.ENGINE_TORQUE, PidKeys.ENGINE_POWER))
        app.obd.setElectricPowerDemand("torque", true)
        onDispose { app.obd.setDemand("torque", emptySet()); app.obd.setElectricPowerDemand("torque", false) }
    }
    val hasEngine = PidCatalog.available(PidKeys.ENGINE_TORQUE, supported, unavailable)
    val hasElectric = hybrid?.let { it.motorKw != null || it.powerKw != null } == true
    val hasTotal = hasElectric && hybrid?.powerKw != null && PidCatalog.available(PidKeys.ENGINE_POWER, supported, unavailable)
    val views = listOfNotNull(PowerView.TOTAL.takeIf { hasTotal }, PowerView.ENGINE.takeIf { hasEngine || !hasElectric }, PowerView.MOTOR.takeIf { hasElectric })
    var picked by rememberSaveable { mutableStateOf<String?>(null) }
    val view = views.firstOrNull { it.name == picked } ?: views.first()
    val tick by produceState(0) { while (true) { delay(1_000); value++ } }
    val title = stringResource(if (hasElectric) R.string.tp_title_all else R.string.tp_title)

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            BasisTag(basisOf(view, hybrid?.motorTorque != null), title)
        }
        PowerViewChips(views, view) { picked = it.name }
        when (view) {
            PowerView.TOTAL -> TotalPower(app, tick)
            PowerView.ENGINE -> EnginePower(app, tick)
            PowerView.MOTOR -> MotorPower(app, tick, hybrid?.motorTorque != null)
        }
        if (hasElectric && !hasEngine && !app.obd.electricDrive) Text(stringResource(R.string.tp_no_engine), style = MaterialTheme.typography.bodySmall)
        Text(stringResource(R.string.tp_saved), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (hasElectric) Text(stringResource(R.string.tp_saved_electric), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (view == PowerView.ENGINE) Text(stringResource(R.string.tp_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

internal fun basisOf(view: PowerView, motorTorque: Boolean): Basis = when (view) {
    PowerView.TOTAL -> Basis.SYSTEM_POWER
    PowerView.ENGINE -> Basis.ENGINE_POWER
    PowerView.MOTOR -> if (motorTorque) Basis.MOTOR_POWER else Basis.HV_POWER
}

/** Velika številka z napisom in neobvezno vrstico pod njo. */
@Composable
private fun BigValue(label: String, value: String, color: Color, sub: String? = null, detail: Detail? = null) {
    val open = LocalDetails.current
    Column(if (detail != null) Modifier.clickable(role = Role.Button) { open(detail) } else Modifier) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = Numerals, fontSize = 30.sp, color = color)
        if (sub != null) Text(sub, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun hp(kw: Double) = Fmt.num(kw * HP_PER_KW, 0) + " " + stringResource(R.string.tp_hp)

@Composable
private fun Collecting() = Text(stringResource(R.string.chart_collecting), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

@Composable
private fun PeakRow(app: AppServices, text: String) = Row(verticalAlignment = Alignment.CenterVertically) {
    Text(text, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
    TextButton(onClick = { app.obd.resetPeaks() }) { Text(stringResource(R.string.tp_reset)) }
}

@Composable
private fun timeLabel(windowMs: Double): (Double) -> String {
    val now = stringResource(R.string.chart_now)
    return { t -> if (t > -0.5) now else if (windowMs > 120_000) Fmt.num(t / 60, 0) else Fmt.num(t, 0) + " s" }
}

@Composable
private fun timeAxis(windowMs: Double) = stringResource(R.string.chart_time_axis).let { if (windowMs > 120_000) it.replace("(s)", "(min)") else it }

/** Glavni prikaz hibrida: skupna moč, od tega motor in baterija, na isti osi – krivulji se seštejeta v skupno. */
@Composable
private fun TotalPower(app: AppServices, tick: Int) {
    val s by app.settings.settings.collectAsStateWithLifecycle()
    val windowMs = s.chartWindowS * 1000.0
    val pts = remember(tick, windowMs) { app.obd.combinedPoints(windowMs) }
    val now = si.whitesmoke.obd.platform.nanoTime() / 1e6
    val last = pts.lastOrNull()?.takeIf { now - it.timeMs < 5_000 }
    val c = powerColors()
    val charging = last != null && last.batteryKw < -0.05
    Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
        BigValue(stringResource(if (last != null && last.kw <= -0.5) R.string.tp_recovering else R.string.tp_total),
            (last?.let { Fmt.num(kotlin.math.abs(it.kw), 0) } ?: "–") + " kW", c.total, last?.let { hp(kotlin.math.abs(it.kw)) }, Detail.How(Basis.SYSTEM_POWER, stringResource(R.string.tp_total)))
        BigValue(stringResource(R.string.tp_from_engine), (last?.let { Fmt.num(it.engineKw, 0) } ?: "–") + " kW", c.engine, detail = Detail.pid(PidKeys.ENGINE_POWER))
        BigValue(stringResource(if (charging) R.string.tp_to_battery else R.string.tp_from_battery),
            (last?.let { Fmt.num(kotlin.math.abs(it.batteryKw), 0) } ?: "–") + " kW", c.electric, detail = Detail.Hybrid(HybridValue.POWER))
    }
    if (pts.size < 2) Collecting()
    else PowerLinesChart(pts.map { it.copy(timeMs = (it.timeMs - now) / 1000) }, -windowMs / 1000, 0.0, timeLabel(windowMs), timeAxis(windowMs))
    val peak = remember(tick) { app.obd.combinedPeak() }
    peak?.let { PeakRow(app, stringResource(R.string.tp_total_peak, Fmt.num(it.kw, 0), hp(it.kw), Fmt.num(it.engineKw, 0), Fmt.num(it.batteryKw, 0))) }
    Text(stringResource(R.string.tp_total_note), style = MaterialTheme.typography.bodySmall)
}

/** Elektromotor: navor in moč skozi čas ali po vrtljajih; brez navora iz vozila le moč, ki jo daje baterija. */
@Composable
private fun MotorPower(app: AppServices, tick: Int, hasTorque: Boolean) {
    val s by app.settings.settings.collectAsStateWithLifecycle()
    val windowMs = s.chartWindowS * 1000.0
    val now = si.whitesmoke.obd.platform.nanoTime() / 1e6
    val c = powerColors()
    var byRpm by rememberSaveable { mutableStateOf(false) }
    val peak = remember(tick) { app.obd.electricPeak() }
    val torqueLabel = stringResource(R.string.tp_torque) + " (Nm)"
    val powerLabel = stringResource(R.string.tp_power) + " (kW)"
    if (!hasTorque) {
        val pts = remember(tick, windowMs) { app.obd.batteryPoints(windowMs) }
        val last = pts.lastOrNull()?.takeIf { now - it.timeMs < 5_000 }
        BigValue(stringResource(if (last != null && last.kw < -0.05) R.string.tp_to_battery else R.string.tp_from_battery),
            (last?.let { Fmt.num(kotlin.math.abs(it.kw), 0) } ?: "–") + " kW", c.electric, last?.let { hp(kotlin.math.abs(it.kw)) }, Detail.Hybrid(HybridValue.POWER))
        if (pts.size < 2) Collecting()
        else LinesChart(listOf(PowerLine(powerLabel, c.electric, null, pts.map { (it.timeMs - now) / 1000 to it.kw })), -windowMs / 1000, 0.0, timeLabel(windowMs), timeAxis(windowMs))
        peak?.let { PeakRow(app, stringResource(R.string.tp_battery_peak, Fmt.num(it.kw, 0), hp(it.kw))) }
        Text(stringResource(R.string.tp_battery_only), style = MaterialTheme.typography.bodySmall)
        return
    }
    val live = remember(tick, windowMs) { app.obd.motorPoints(windowMs) }
    val last = live.lastOrNull()?.takeIf { now - it.timeMs < 5_000 }
    Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
        BigValue(stringResource(R.string.tp_torque), (last?.let { Fmt.num(it.nm, 0) } ?: "–") + " Nm", MaterialTheme.colorScheme.primary, detail = Detail.Hybrid(HybridValue.MOTOR_TORQUE))
        BigValue(stringResource(if (last != null && last.kw <= -0.5) R.string.tp_recovering else R.string.tp_power),
            (last?.let { Fmt.num(kotlin.math.abs(it.kw), 0) } ?: "–") + " kW", c.electric, last?.let { hp(kotlin.math.abs(it.kw)) }, Detail.Hybrid(HybridValue.MOTOR_POWER))
    }
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        FilterChip(selected = !byRpm, onClick = { byRpm = false }, label = { Text(stringResource(R.string.tp_by_time)) })
        FilterChip(selected = byRpm, onClick = { byRpm = true }, label = { Text(stringResource(R.string.tp_by_motor_rpm)) })
    }
    if (byRpm) {
        // le poganjanje naprej – zaviranje z elektromotorjem ni del krivulje zmogljivosti
        val pts = remember(tick) { app.obd.motorPoints(3_600_000.0).filter { it.nm > 0 && it.rpm >= 0 } }
        if (pts.size < 5) Collecting()
        else DualAxisChart(
            a = pts.map { it.rpm to it.nm }, b = pts.map { it.rpm to it.kw }, xMin = 0.0, xMax = motorAxisMax(pts.maxOf { it.rpm }),
            labelA = torqueLabel, labelB = powerLabel, colorA = MaterialTheme.colorScheme.primary, colorB = c.electric, scatter = true,
            xLabel = { Fmt.num(it, 0) }, xAxisLabel = stringResource(R.string.tp_motor_rpm_axis), binRpm = HybridPower.BIN_RPM,
        )
    } else if (live.size < 2) Collecting()
    else DualAxisChart(
        a = live.map { (it.timeMs - now) / 1000 to it.nm }, b = live.map { (it.timeMs - now) / 1000 to it.kw },
        xMin = -windowMs / 1000, xMax = 0.0, labelA = torqueLabel, labelB = powerLabel, colorA = MaterialTheme.colorScheme.primary, colorB = c.electric,
        scatter = false, xLabel = timeLabel(windowMs), xAxisLabel = timeAxis(windowMs),
    )
    if (peak?.fromMotor == true) PeakRow(app, motorPeakText(peak))
    Text(stringResource(R.string.tp_motor_note), style = MaterialTheme.typography.bodySmall)
}

@Composable
internal fun motorPeakText(e: ElectricRecord) = stringResource(R.string.tp_motor_peak, Fmt.num(e.kw, 0), hp(e.kw),
    Fmt.num(e.kwRpm ?: 0.0, 0), Fmt.num(e.nm ?: 0.0, 0), Fmt.num(e.nmRpm ?: 0.0, 0))

private fun motorAxisMax(rpm: Double) = max(2_000.0, kotlin.math.ceil(rpm / 1000) * 1000.0)

/** barve treh krivulj moči: skupna, motor (gorivo), elektromotor oziroma baterija */
private class PowerColors(val total: Color, val engine: Color, val electric: Color)

@Composable
private fun powerColors() = LocalStatus.current.let { PowerColors(MaterialTheme.colorScheme.primary, it.fuel, it.ok) }

/** Navor in moč motorja z notranjim izgorevanjem (FS-NAV-01). */
@Composable
private fun EnginePower(app: AppServices, tick: Int) {
    val values by app.obd.values.collectAsStateWithLifecycle()
    val peak by app.obd.peak.collectAsStateWithLifecycle()
    val s by app.settings.settings.collectAsStateWithLifecycle()
    var byRpm by rememberSaveable { mutableStateOf(false) }
    val nm = values[PidKeys.ENGINE_TORQUE]
    val kw = values[PidKeys.ENGINE_POWER]
    val windowMs = s.chartWindowS * 1000.0
    val torqueColor = MaterialTheme.colorScheme.primary
    val powerColor = CompareColors[1]
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            BigValue(stringResource(R.string.tp_torque), (nm?.let { Fmt.num(it.value, 0) } ?: "–") + " Nm", torqueColor, detail = Detail.pid(PidKeys.ENGINE_TORQUE))
            BigValue(stringResource(R.string.tp_power), (kw?.let { Fmt.num(it.value, 0) } ?: "–") + " kW", powerColor, (kw?.let { Fmt.num(it.value * HP_PER_KW, 0) } ?: "–") + " " + stringResource(R.string.tp_hp), Detail.pid(PidKeys.ENGINE_POWER))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FilterChip(selected = !byRpm, onClick = { byRpm = false }, label = { Text(stringResource(R.string.tp_by_time)) })
            FilterChip(selected = byRpm, onClick = { byRpm = true }, label = { Text(stringResource(R.string.tp_by_rpm)) })
        }
        val torqueLabel = stringResource(R.string.tp_torque) + " (Nm)"
        val powerLabel = stringResource(R.string.tp_power) + " (kW)"
        if (byRpm) {
            // po vrtljajih: pike so posamezna branja zadnje ure, črta je en poteg v eni prestavi (FS-NAV-05)
            val pull = remember(kw?.timeMs, tick) { app.obd.dynoPull() }
            // dokler takega potega ni: najvišje doslej po vrtljajih, z razlago, da to ni zmogljivost motorja (FS-NAV-06)
            val best = remember(kw?.timeMs, tick) { app.obd.dynoHighest() }.takeIf { pull == null && it.torque.size >= 2 }
            val pts = remember(kw?.timeMs, tick) { app.obd.dynoPoints(3_600_000.0).filter { it.rpm > 500 } }
            if (pts.size < 5) Text(stringResource(R.string.chart_collecting), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            else {
                val xMin = (pts.minOf { it.rpm } / 500).toInt() * 500.0
                val xMax = max(xMin + 1000, kotlin.math.ceil(pts.maxOf { it.rpm } / 500) * 500.0)
                DualAxisChart(
                    a = pts.map { it.rpm to it.nm }, b = pts.map { it.rpm to it.kw }, xMin = xMin, xMax = xMax,
                    labelA = torqueLabel, labelB = powerLabel, colorA = torqueColor, colorB = powerColor, scatter = true,
                    xLabel = { Fmt.num(it, 0) }, xAxisLabel = stringResource(R.string.tp_rpm_axis), curve = pull?.curve ?: best?.torque.orEmpty(), curveB = best?.power, thin = best != null,
                    tops = peak?.let { p -> ChartTops(p.nmRpm to p.nm, Fmt.num(p.nm, 0) + " Nm", p.kwRpm to p.kw, Fmt.num(p.kw, 0) + " kW") },
                )
                if (best != null) Text(stringResource(R.string.tp_best), style = MaterialTheme.typography.bodySmall)
                Text(stringResource(if (app.obd.gearless) R.string.tp_gearless else if (best != null) R.string.tp_best_next else pullText(pull?.fullThrottle)), style = MaterialTheme.typography.bodySmall)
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
                Text(stringResource(R.string.tp_peak, Fmt.num(p.kw, 0), hp(p.kw), Fmt.num(p.kwRpm, 0), Fmt.num(p.nm, 0), Fmt.num(p.nmRpm, 0)),
                    style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                TextButton(onClick = { app.obd.resetPeaks() }) { Text(stringResource(R.string.tp_reset)) }
            }
        }
        // brez trenja iz vozila so številke višje od tovarniških – to mora biti vidno ob njih, ne le v razlagi
        if (nm != null && values[PidKeys.FRICTION_TORQUE] == null) Text(stringResource(R.string.tp_gross), style = MaterialTheme.typography.bodySmall)
    }
}

/** Shranjena krivulja navora in moči po vrtljajih (rekordi, FS-NAV-02). */
@Composable
fun PowerCurve(r: PowerRecord) {
    if (r.curve.size < 2) { Text(stringResource(R.string.tp_pull_none), style = MaterialTheme.typography.bodySmall); return }
    val xMin = (r.curve.minOf { it.rpm } / 500).toInt() * 500.0
    val xMax = max(xMin + 1000, kotlin.math.ceil(r.curve.maxOf { it.rpm } / 500) * 500.0)
    DualAxisChart(
        a = r.curve.map { it.rpm to it.nm }, b = r.curve.map { it.rpm to it.kw }, xMin = xMin, xMax = xMax,
        labelA = stringResource(R.string.tp_torque) + " (Nm)", labelB = stringResource(R.string.tp_power) + " (kW)",
        colorA = MaterialTheme.colorScheme.primary, colorB = CompareColors[1], scatter = true,
        xLabel = { Fmt.num(it, 0) }, xAxisLabel = stringResource(R.string.tp_rpm_axis), curve = r.curve,
    )
    if (r.checked) Text(stringResource(pullText(r.fullThrottle)), style = MaterialTheme.typography.bodySmall)
}

/** Kaj pomeni črta po vrtljajih: null = potega še ni. */
private fun pullText(full: Boolean?): Int = when (full) { null -> R.string.tp_pull_none; true -> R.string.tp_pull_full; false -> R.string.tp_pull_unverified }

/** Shranjena krivulja elektromotorja po vrtljajih (rekordi, FS-NAV-04). */
@Composable
fun MotorCurve(e: ElectricRecord) = DualAxisChart(
    a = e.curve.map { it.rpm to it.nm }, b = e.curve.map { it.rpm to it.kw }, xMin = 0.0, xMax = motorAxisMax(e.curve.maxOf { it.rpm }),
    labelA = stringResource(R.string.tp_torque) + " (Nm)", labelB = stringResource(R.string.tp_power) + " (kW)",
    colorA = MaterialTheme.colorScheme.primary, colorB = powerColors().electric, scatter = true,
    xLabel = { Fmt.num(it, 0) }, xAxisLabel = stringResource(R.string.tp_motor_rpm_axis), binRpm = HybridPower.BIN_RPM,
)

/** Potek skupne moči okrog vrha (rekordi, FS-NAV-04). */
@Composable
fun CombinedTrace(r: CombinedRecord) = PowerLinesChart(r.trace.map { it.copy(timeMs = it.timeMs / 1000) },
    min(-1.0, r.trace.minOf { it.timeMs } / 1000), max(1.0, r.trace.maxOf { it.timeMs } / 1000),
    { Fmt.num(it, 0) + " s" }, stringResource(R.string.tp_trace_axis))

/** Skupna moč (polna črta), motor (črtkano) in baterija (pikčasto); [p] ima čas že v sekundah. */
@Composable
private fun PowerLinesChart(p: List<CombinedPoint>, xMin: Double, xMax: Double, xLabel: (Double) -> String, xAxisLabel: String) {
    val c = powerColors()
    LinesChart(listOf(
        PowerLine(stringResource(R.string.tp_total) + " (kW)", c.total, null, p.map { it.timeMs to it.kw }),
        PowerLine(stringResource(R.string.tp_view_engine), c.engine, floatArrayOf(14f, 8f), p.map { it.timeMs to it.engineKw }),
        PowerLine(stringResource(R.string.hyb_battery), c.electric, floatArrayOf(4f, 6f), p.map { it.timeMs to it.batteryKw }),
    ), xMin, xMax, xLabel, xAxisLabel)
}

private class PowerLine(val label: String, val color: Color, val dash: FloatArray?, val points: List<Pair<Double, Double>>)

private fun agoOrAfter(t: Double, now: String) = if (t > 0.5) "+" + Fmt.num(t, 0) + " s" else agoText(t, now)

/** Več krivulj iste enote na skupni osi; ločijo se po barvi, debelini in vzorcu črte (GR-UX-02). Prva je glavna. */
@Composable
private fun LinesChart(lines: List<PowerLine>, xMin: Double, xMax: Double, xLabel: (Double) -> String, xAxisLabel: String) {
    val small = MaterialTheme.typography.labelSmall
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val grid = MaterialTheme.colorScheme.outlineVariant
    val all = lines.flatMap { l -> l.points.map { it.second } }
    val lo0 = min(0.0, all.minOrNull() ?: 0.0)
    val ticks = niceTicks(lo0, max(lo0 + 10, all.maxOrNull() ?: 0.0) * 1.05, 4)
    val lo = min(ticks.first(), lo0); val hi = ticks.last()
    val xTicks = niceTicks(xMin, xMax, 5).filter { it >= xMin - 1e-9 && it <= xMax + 1e-9 }
    val cursor = rememberChartCursor()
    val nowText = stringResource(R.string.chart_now)
    val desc = lines.joinToString { l -> l.label + " " + (l.points.lastOrNull()?.let { Fmt.num(it.second, 0) } ?: "–") }
    Column(Modifier.semantics { contentDescription = desc }) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            lines.forEachIndexed { i, l ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Canvas(Modifier.width(22.dp).height(10.dp)) {
                        drawLine(l.color, Offset(0f, size.height / 2), Offset(size.width, size.height / 2), (if (i == 0) 3.5.dp else 2.5.dp).toPx(),
                            pathEffect = l.dash?.let { PathEffect.dashPathEffect(it) })
                    }
                    Text(l.label, style = small, color = labelColor)
                }
            }
        }
        Row(Modifier.fillMaxWidth().height(180.dp)) {
            Column(Modifier.width(40.dp).fillMaxHeight().padding(end = 4.dp), verticalArrangement = Arrangement.SpaceBetween) {
                listOf(hi, (hi + lo) / 2, lo).forEach { Text(Fmt.num(it, 0), style = small, color = labelColor, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth()) }
            }
            Canvas(Modifier.weight(1f).fillMaxHeight().chartTouch(cursor)) {
                val span = (xMax - xMin).takeIf { it > 0 } ?: 1.0
                fun xOf(x: Double) = ((x - xMin) / span * size.width).toFloat()
                fun yOf(v: Double) = (size.height - (v - lo) / (hi - lo) * size.height).toFloat()
                for (i in 0..4) drawLine(grid, Offset(0f, size.height * i / 4), Offset(size.width, size.height * i / 4), 1f)
                xTicks.forEach { drawLine(grid, Offset(xOf(it), 0f), Offset(xOf(it), size.height), 1f) }
                if (lo < 0) drawLine(labelColor, Offset(0f, yOf(0.0)), Offset(size.width, yOf(0.0)), 1.5f)
                clipRect {
                    // glavna črta zadnja, da je na vrhu
                    lines.indices.reversed().forEach { i ->
                        val l = lines[i]
                        val path = Path()
                        var prev: Double? = null
                        l.points.forEach { (x, y) ->
                            // vrzel nad 6 s: tam meritve ni bilo
                            if (prev == null || x - prev!! > 6) path.moveTo(xOf(x), yOf(y)) else path.lineTo(xOf(x), yOf(y))
                            prev = x
                        }
                        drawPath(path, l.color, style = Stroke((if (i == 0) 3.5.dp else 2.5.dp).toPx(), pathEffect = l.dash?.let { PathEffect.dashPathEffect(it) }))
                    }
                }
                cursor.at?.let { f ->
                    val x = nearest(lines[0].points, xMin + f * span, 6.0)?.first ?: (xMin + f * span)
                    val marks = lines.mapNotNull { l -> nearest(l.points, x, 6.0)?.let { v -> CursorMark(l.label + ": " + Fmt.num(v.second, 1), l.color, Offset(xOf(v.first), yOf(v.second))) } }
                    drawCursor(cursor, xOf(x), agoOrAfter(x, nowText), marks)
                }
            }
        }
        AxisLabels(xTicks, xMin, xMax, xLabel, Modifier.fillMaxWidth().padding(start = 40.dp))
        Text(xAxisLabel, style = small, color = labelColor, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
    }
}

/** Najvišji vrednosti na grafu: točka (x, y) in napis za levo in desno os. */
class ChartTops(val a: Pair<Double, Double>, val textA: String, val b: Pair<Double, Double>, val textB: String)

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
    /** širina pasu ovojnice pri [scatter] */
    binRpm: Int = 250,
    /** že izračunana krivulja namesto ovojnice pik; prazna = le pike */
    curve: List<PowerPoint>? = null,
    /** krivulja za [b], kadar ni ista kot [curve] */
    curveB: List<PowerPoint>? = null,
    /** tanjša črta: [curve] ni krivulja zmogljivosti, le najvišje doslej */
    thin: Boolean = false,
    /** označena vrhova z napisoma */
    tops: ChartTops? = null,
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
    val (loA0, hiA) = range(a + curve.orEmpty().map { it.rpm to it.nm } + listOfNotNull(tops?.a))
    val (loB0, hiB) = range(b + (curveB ?: curve).orEmpty().map { it.rpm to it.kw } + listOfNotNull(tops?.b))
    // ničla obeh osi je na isti višini, sicer bi bila moč videti pozitivna, ko je negativna
    val below = max(-loA0 / hiA, -loB0 / hiB)
    val loA = -below * hiA; val loB = -below * hiB
    val xTicks = niceTicks(xMin, xMax, 5).filter { it >= xMin - 1e-9 && it <= xMax + 1e-9 }
    val desc = "$labelA ${a.lastOrNull()?.second?.let { Fmt.num(it, 0) } ?: "–"}, $labelB ${b.lastOrNull()?.second?.let { Fmt.num(it, 0) } ?: "–"}"
    val dash = PathEffect.dashPathEffect(floatArrayOf(14f, 8f))
    val cursor = rememberChartCursor()
    val nowText = stringResource(R.string.chart_now)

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
            Canvas(Modifier.weight(1f).fillMaxHeight().chartTouch(cursor)) {
                val span = (xMax - xMin).takeIf { it > 0 } ?: 1.0
                fun xOf(x: Double) = ((x - xMin) / span * size.width).toFloat()
                fun yOf(v: Double, lo: Double, hi: Double) = (size.height - (v - lo) / (hi - lo) * size.height).toFloat()
                for (i in 0..4) {
                    val y = size.height * i / 4
                    drawLine(grid, Offset(0f, y), Offset(size.width, y), 1f)
                }
                xTicks.forEach { drawLine(grid, Offset(xOf(it), 0f), Offset(xOf(it), size.height), 1f) }
                if (loA < 0) { val y0 = yOf(0.0, loA, hiA); drawLine(labelColor, Offset(0f, y0), Offset(size.width, y0), 1.5f) }
                fun series(p: List<Pair<Double, Double>>, line: List<Pair<Double, Double>>?, lo: Double, hi: Double, c: Color, dashed: Boolean) {
                    if (scatter) {
                        p.forEach { drawCircle(c.copy(alpha = if (line == null) 0.25f else 0.12f), 2.5.dp.toPx(), Offset(xOf(it.first), yOf(it.second, lo, hi))) }
                        // ovojnica: največja vrednost v vsakem pasu vrtljajev
                        val env = line ?: p.groupBy { (it.first / binRpm).toInt() }.entries.sortedBy { it.key }.map { e -> ((e.key + 0.5) * binRpm) to e.value.maxOf { it.second } }
                        if (env.size >= 2) {
                            val path = Path()
                            env.forEachIndexed { i, (x, y) -> if (i == 0) path.moveTo(xOf(x), yOf(y, lo, hi)) else path.lineTo(xOf(x), yOf(y, lo, hi)) }
                            drawPath(path, c, style = Stroke((if (thin) 2.dp else 3.dp).toPx(), pathEffect = if (dashed) dash else null))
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
                    series(a, curve?.map { it.rpm to it.nm }, loA, hiA, colorA, !solidA)
                    series(b, (curveB ?: curve)?.map { it.rpm to it.kw }, loB, hiB, colorB, solidA)
                }
                if (tops != null && cursor.at == null) {
                    val pa = Offset(xOf(tops.a.first), yOf(tops.a.second, loA, hiA)); val pb = Offset(xOf(tops.b.first), yOf(tops.b.second, loB, hiB))
                    // napis višje točke nad njo, nižje pod njo, da se ne prekrijeta
                    drawTop(cursor, pa, tops.textA, colorA, pa.y <= pb.y)
                    drawTop(cursor, pb, tops.textB, colorB, pa.y > pb.y)
                }
                cursor.at?.let { f ->
                    // po vrtljajih se bere s črte (poteg), dokler je še ni, z najbližjih pik
                    val la = curve?.takeIf { it.isNotEmpty() }?.map { it.rpm to it.nm } ?: a
                    val lb = (curveB ?: curve)?.takeIf { it.isNotEmpty() }?.map { it.rpm to it.kw } ?: b
                    val near = if (scatter) binRpm.toDouble() else 6.0
                    val x = nearest(la, xMin + f * span, near)?.first ?: (xMin + f * span)
                    fun mark(p: List<Pair<Double, Double>>, label: String, c: Color, lo: Double, hi: Double) = nearest(p, x, near)?.let { v ->
                        CursorMark(label + ": " + Fmt.num(v.second, if (kotlin.math.abs(v.second) < 100) 1 else 0), c, Offset(xOf(v.first), yOf(v.second, lo, hi)))
                    }
                    drawCursor(cursor, xOf(x), if (scatter) Fmt.num(x, 0) + " /min" else agoText(x, nowText), listOfNotNull(mark(la, labelA, colorA, loA, hiA), mark(lb, labelB, colorB, loB, hiB)))
                }
            }
            Column(Modifier.width(40.dp).fillMaxHeight().padding(start = 4.dp), verticalArrangement = Arrangement.SpaceBetween) {
                listOf(hiB, (hiB + loB) / 2, loB).forEach { Text(Fmt.num(it, 0), style = small, color = colorB, modifier = Modifier.fillMaxWidth()) }
            }
        }
        AxisLabels(xTicks, xMin, xMax, xLabel, Modifier.fillMaxWidth().padding(horizontal = 40.dp), overhang = 40.dp)
        Text(xAxisLabel, style = small, color = labelColor, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
    }
}
