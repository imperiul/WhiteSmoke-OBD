package si.whitesmoke.obd.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import si.whitesmoke.obd.AppServices
import si.whitesmoke.obd.data.FuelType
import si.whitesmoke.obd.data.Vehicle
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.stringResource
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.obd.ev.HvCatalog
import si.whitesmoke.obd.obd.ev.HvChoice
import si.whitesmoke.obd.obd.ev.HvChooser
import si.whitesmoke.obd.obd.ev.HvFamily
import si.whitesmoke.obd.obd.pid.PidKeys
import si.whitesmoke.obd.ui.components.LocalVehicle
import si.whitesmoke.obd.obd.toyota.HybridData
import si.whitesmoke.obd.obd.toyota.HybridFlow
import si.whitesmoke.obd.obd.toyota.HybridHealth
import si.whitesmoke.obd.obd.toyota.HybridMode
import si.whitesmoke.obd.ui.components.Button
import si.whitesmoke.obd.ui.components.Fmt
import si.whitesmoke.obd.ui.components.HybridCar
import si.whitesmoke.obd.ui.components.HybridModeLine
import si.whitesmoke.obd.ui.components.HybridPowerBar
import si.whitesmoke.obd.ui.components.KeyValue
import si.whitesmoke.obd.ui.components.flowColors
import si.whitesmoke.obd.ui.components.Notice
import si.whitesmoke.obd.ui.components.NoticeKind
import si.whitesmoke.obd.ui.components.OutlinedButton
import si.whitesmoke.obd.ui.components.SectionCard
import si.whitesmoke.obd.ui.theme.LocalStatus
import si.whitesmoke.obd.ui.theme.Overline
import kotlin.math.abs

/** Ali se pokažejo napredni podatki Toyota (FS-TOY-02): nastavitev, proizvajalec iz VIN (Toyota/Lexus) ali demo. */
@Composable
fun rememberToyotaEnabled(app: AppServices): Boolean {
    val s by app.settings.settings.collectAsStateWithLifecycle()
    val vin by app.obd.vehicle.collectAsStateWithLifecycle()
    val state by app.obd.state.collectAsStateWithLifecycle()
    return s.toyotaHybrid || vin?.make == "Toyota" || vin?.make == "Lexus" || (state as? ConnectionState.Connected)?.demo == true
}

/**
 * Vir naprednih podatkov baterije za aktivno vozilo (FS-EV-04): znamka iz VIN ali profila, pogon in ročna izbira.
 * Izbiro sporoči tudi plasti OBD, preden kartica ali zaslon zahteva branje.
 */
@Composable
fun rememberHvChoice(app: AppServices, vehicle: Vehicle? = LocalVehicle.current): HvChoice? {
    val s by app.settings.settings.collectAsStateWithLifecycle()
    val vin by app.obd.vehicle.collectAsStateWithLifecycle()
    val state by app.obd.state.collectAsStateWithLifecycle()
    val supported by app.obd.supported.collectAsStateWithLifecycle()
    val choice = HvChooser.choose(
        make = vin?.make ?: vehicle?.make, fuel = vehicle?.spec?.fuel ?: FuelType.UNKNOWN, setting = vehicle?.hvSource,
        toyotaOn = s.toyotaHybrid, demo = (state as? ConnectionState.Connected)?.demo == true, socPid = 0x5B in supported,
    )
    DisposableEffect(choice) { app.obd.setHybridChoice(choice); onDispose { } }
    return choice
}

/** Izbira znamke za podatke baterije: samodejno, izklopljeno ali znamka. Shrani se v profil vozila. */
@Composable
fun HvSourceDialog(app: AppServices, onDismiss: () -> Unit) {
    val vehicle = LocalVehicle.current ?: return
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.hv_source)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                fun set(v: String?) { app.settings.updateVehicle(vehicle.id) { it.copy(hvSource = v) }; onDismiss() }
                Choice(vehicle.hvSource == null, stringResource(R.string.hv_auto)) { set(null) }
                HvFamily.entries.forEach { f -> Choice(vehicle.hvSource == f.name, f.label.get()) { set(f.name) } }
                Choice(vehicle.hvSource == HvChooser.OFF, stringResource(R.string.hv_off)) { set(HvChooser.OFF) }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.close)) } },
    )
}

/** Trenutna znamka in gumb za zamenjavo (zaslon baterije in Nastavitve). */
@Composable
fun HvSourceRow(app: AppServices) {
    val choice = rememberHvChoice(app)
    val auto = LocalVehicle.current?.hvSource == null
    var pick by remember { mutableStateOf(false) }
    val name = choice?.family?.label?.get()
    Text(stringResource(R.string.hv_source), style = MaterialTheme.typography.titleSmall)
    Text(stringResource(R.string.hv_source_text), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Text(listOfNotNull(if (auto) stringResource(R.string.hv_auto) else null, name ?: if (auto) null else stringResource(R.string.hv_off)).joinToString(": "),
        style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
    OutlinedButton(onClick = { pick = true }) { Text(stringResource(R.string.hv_choose)) }
    if (pick) HvSourceDialog(app) { pick = false }
}

/**
 * Zaslon Hibridni sistem / Električni pogon (FS-TOY-01 … 04, FS-EV-05): dinamična slika pretoka energije, baterija, celice, temperature,
 * ocena stanja in zajem za razvijalca. Bere se le, dokler je zaslon odprt (setHybridDemand).
 */
@Composable
fun HybridScreen(app: AppServices) {
    val choice = rememberHvChoice(app)
    val state by app.obd.state.collectAsStateWithLifecycle()
    val hybrid by app.obd.hybrid.collectAsStateWithLifecycle()
    val values by app.obd.values.collectAsStateWithLifecycle()
    DisposableEffect(Unit) {
        app.obd.setHybridDemand("hybrid-screen", true)
        app.obd.setDemand("hybrid-screen", setOf(PidKeys.RPM, PidKeys.SPEED))
        onDispose {
            app.obd.setHybridDemand("hybrid-screen", false)
            app.obd.setDemand("hybrid-screen", emptySet())
        }
    }
    val connected = state is ConnectionState.Connected
    val d = hybrid
    val rpm = values[PidKeys.RPM]?.value
    val kmh = values[PidKeys.SPEED]?.value
    val ev = choice?.electric == true
    val toyota = choice == null || choice.toyota
    val variant = HvCatalog.all.firstOrNull { it.id == d?.variant }
    val model = LocalVehicle.current?.let { listOfNotNull(it.spec?.model, it.name).joinToString(" ") }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        when {
            !connected -> { Text(stringResource(R.string.health_connect_first)); return@Column }
            !app.obd.canReadHybrid -> { Notice(stringResource(R.string.hyb_not_can), NoticeKind.WARN); return@Column }
            d == null -> { Text(stringResource(if (toyota) R.string.hyb_waiting else R.string.hv_waiting)); LinearProgressIndicator(Modifier.fillMaxWidth()) }
            d.silent -> Notice(if (toyota) stringResource(R.string.hyb_no_response) else stringResource(R.string.hv_no_response, choice?.family?.label?.get() ?: ""), NoticeKind.WARN)
        }
        if (d != null && d.responding) {
            val mode = if (ev) HybridFlow.electric(d, kmh) else HybridFlow.mode(d, rpm, kmh)
            SectionCard(title = stringResource(R.string.hyb_flow_title)) {
                HybridCar(d, mode, rpm, kmh, electric = ev, rearMotor = HvChooser.rearMotor(variant, model))
                HybridModeLine(mode, ev)
                HybridPowerBar(d.powerKw, rpm, ev)
            }
            BatteryCard(d, ev, kmh)
            if (d.soh != null) SohCard(d.soh)
            if (toyota || d.cells.size >= 4 || d.cellSpread != null) CellsCard(d)
            HealthCard(d, ev)
            TemperatureCard(d)
            DetailsCard(d, toyota)
            when {
                toyota -> Notice(stringResource(R.string.hyb_experimental), NoticeKind.INFO, stringResource(R.string.hyb_experimental_title))
                variant === HvCatalog.generic -> Notice(stringResource(R.string.hv_basic), NoticeKind.INFO)
                else -> Notice(stringResource(R.string.hv_experimental, choice?.family?.label?.get() ?: ""), NoticeKind.INFO, stringResource(R.string.hyb_experimental_title))
            }
        }
        SectionCard {
            HvSourceRow(app)
            if (variant != null && variant !== HvCatalog.generic) Text(stringResource(R.string.hv_models, variant.models),
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        CaptureCard(app, toyota)
    }
}

/** Kompaktna kartica za Mojo stran: majhna dinamična slika + napolnjenost; dotik odpre zaslon Hibrid. */
@Composable
fun HybridMiniCard(app: AppServices, choice: HvChoice, onOpen: () -> Unit) {
    val hybrid by app.obd.hybrid.collectAsStateWithLifecycle()
    val values by app.obd.values.collectAsStateWithLifecycle()
    DisposableEffect(Unit) {
        app.obd.setHybridDemand("hybrid-card", true)
        app.obd.setDemand("hybrid-card", setOf(PidKeys.RPM, PidKeys.SPEED))
        onDispose {
            app.obd.setHybridDemand("hybrid-card", false)
            app.obd.setDemand("hybrid-card", emptySet())
        }
    }
    val d = hybrid
    val ev = choice.electric
    if (!app.obd.canReadHybrid) return
    if (d != null && d.silent) {
        // električno vozilo brez podatkov: pomagamo z izbiro znamke; hibrid brez odgovora kartice ne potrebuje
        if (ev || choice.manual) SectionCard(Modifier.clickable(onClick = onOpen)) {
            Text(stringResource(if (ev) R.string.ev_title else R.string.hyb_title).uppercase(), style = Overline, color = MaterialTheme.colorScheme.primary)
            Text(if (choice.family == HvFamily.OTHER) stringResource(R.string.hv_pick_hint) else stringResource(R.string.hv_no_response, choice.family.label.get()),
                style = MaterialTheme.typography.bodySmall)
            OutlinedButton(onClick = onOpen) { Text(stringResource(R.string.hv_choose)) }
        }
        return
    }
    val variant = HvCatalog.all.firstOrNull { it.id == d?.variant }
    val model = LocalVehicle.current?.let { listOfNotNull(it.spec?.model, it.name).joinToString(" ") }
    val rpm = values[PidKeys.RPM]?.value
    val kmh = values[PidKeys.SPEED]?.value
    SectionCard(Modifier.clickable(onClick = onOpen)) {
        Text(stringResource(if (ev) R.string.ev_title else R.string.hyb_title).uppercase(), style = Overline, color = MaterialTheme.colorScheme.primary)
        if (d == null || !d.responding) {
            Text(stringResource(if (choice.toyota) R.string.hyb_waiting else R.string.hv_waiting), style = MaterialTheme.typography.bodySmall)
        } else {
            val mode = if (ev) HybridFlow.electric(d, kmh) else HybridFlow.mode(d, rpm, kmh)
            HybridModeLine(mode, ev)
            HybridCar(d, mode, rpm, kmh, electric = ev, rearMotor = HvChooser.rearMotor(variant, model))
            HybridPowerBar(d.powerKw, rpm, ev)
        }
        Text(stringResource(if (ev) R.string.ev_card_text else R.string.hyb_card_text), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Napolnjenost (obroč) in moč baterije. */
@Composable
private fun BatteryCard(d: HybridData, ev: Boolean, kmh: Double?) {
    val c = flowColors()
    val st = LocalStatus.current
    SectionCard(title = stringResource(R.string.hyb_battery_title)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            val soc by animateFloatAsState(((d.socShown ?: 0.0) / 100).toFloat().coerceIn(0f, 1f), label = "socRing")
            Box(Modifier.size(140.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    val sw = size.minDimension * 0.1f
                    val inset = sw * 1.2f
                    val arcSize = Size(size.width - 2 * inset, size.height - 2 * inset)
                    drawArc(c.idle, 135f, 270f, false, Offset(inset, inset), arcSize, style = Stroke(sw, cap = StrokeCap.Round))
                    // okno, ki ga sistem uporablja (hibrid privzeto 40–80 %); pri električnem območje za vsakdanjo rabo 20–80 %
                    val lo = ((d.socMin ?: if (ev) 20.0 else 40.0) / 100).toFloat()
                    val hi = ((d.socMax ?: 80.0) / 100).toFloat()
                    val o = sw * 0.25f
                    drawArc(c.regen, 135f + 270f * lo, 270f * (hi - lo), false, Offset(o, o), Size(size.width - 2 * o, size.height - 2 * o), style = Stroke(sw * 0.28f, cap = StrokeCap.Round))
                    drawArc(if (soc < if (ev) 0.15f else 0.35f) c.engine else c.electric, 135f, 270f * soc, false, Offset(inset, inset), arcSize, style = Stroke(sw, cap = StrokeCap.Round))
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(d.socShown?.let { Fmt.num(it, 0) + " %" } ?: "–", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text(stringResource(R.string.hyb_soc), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                val p = d.powerKw
                Text(stringResource(R.string.hyb_power), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    if (p == null) "–" else Fmt.num(abs(p), 1) + " kW",
                    style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold,
                    color = when { p == null -> MaterialTheme.colorScheme.onSurface; p < -0.5 -> st.ok; else -> c.electric },
                )
                if (p != null) Text(
                    stringResource(if (p < -0.5) R.string.hyb_charging else if (p > 0.5) R.string.hyb_discharging else R.string.hyb_idle),
                    style = MaterialTheme.typography.bodySmall,
                )
                KeyValue(stringResource(R.string.hyb_voltage), d.hvVoltage?.let { Fmt.num(it, 0) + " V" } ?: "–")
                KeyValue(stringResource(R.string.hyb_current), d.hvCurrent?.let { Fmt.num(it, 1) + " A" } ?: "–")
                if (d.socMin != null && d.socMax != null) Text(
                    stringResource(R.string.hyb_soc_window, Fmt.num(d.socMin, 0), Fmt.num(d.socMax, 0)),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        val kw = d.powerKw
        if (ev) KeyValue(stringResource(R.string.ev_consumption), if (kw != null && kmh != null && kmh > 10) Fmt.num(kw / kmh * 100, 1) + " kWh/100 km" else "–")
        d.energyKwh?.let { KeyValue(stringResource(R.string.ev_energy), Fmt.num(it, 1) + " kWh") }
        d.capacityAh?.let { KeyValue(stringResource(R.string.ev_capacity), Fmt.num(it, 1) + " Ah") }
        if (d.socDisplay != null && d.soc != null) KeyValue(stringResource(R.string.hv_soc_raw), Fmt.num(d.soc, 1) + " %")
        val res = d.resistanceMilliOhm
        KeyValue(stringResource(R.string.hyb_resistance), if (res == null) "–" else "≈ " + Fmt.num(res, 0) + " mΩ")
        Text(stringResource(if (res == null) R.string.hyb_resistance_wait else R.string.hyb_resistance_help),
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Zdravje baterije (SOH): odstotek in trak z mejo garancije pri 70 %. */
@Composable
private fun SohCard(soh: Double) {
    val st = LocalStatus.current
    val c = flowColors()
    val color = if (soh >= HybridHealth.SOH_GOOD) st.ok else if (soh >= HybridHealth.SOH_WARRANTY) st.info else st.warn
    SectionCard(title = stringResource(R.string.ev_soh)) {
        Text(Fmt.num(soh, 1) + " %", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = color)
        Canvas(Modifier.fillMaxWidth().height(18.dp)) {
            val h = 10.dp.toPx(); val top = (size.height - h) / 2
            drawRoundRect(c.idle, Offset(0f, top), Size(size.width, h), CornerRadius(h / 2))
            drawRoundRect(Brush.horizontalGradient(listOf(color.copy(alpha = 0.55f), color)), Offset(0f, top), Size(size.width * (soh / 100).toFloat().coerceIn(0.03f, 1f), h), CornerRadius(h / 2))
            val x = size.width * (HybridHealth.SOH_WARRANTY / 100).toFloat()
            drawLine(c.ink, Offset(x, 0f), Offset(x, size.height), 2.dp.toPx())
        }
        Text(stringResource(R.string.ev_soh_text), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Napetosti celic kot stolpci (povečan razpon), najšibkejša poudarjena. */
@Composable
private fun CellsCard(d: HybridData) {
    val st = LocalStatus.current
    val c = flowColors()
    SectionCard(title = stringResource(R.string.hyb_cells_title)) {
        if (d.cells.size < 4 && d.cellMin != null && d.cellMax != null) {
            Text(stringResource(R.string.hv_cells_range, Fmt.num(d.cellMin, 3), Fmt.num(d.cellMax, 3), Fmt.num((d.cellMax - d.cellMin) * 1000, 0)),
                style = MaterialTheme.typography.titleSmall)
            Text(stringResource(R.string.hv_cells_range_text), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            return@SectionCard
        }
        if (d.cells.size < 4) {
            Text(stringResource(R.string.hyb_cells_none), style = MaterialTheme.typography.bodySmall)
            return@SectionCard
        }
        val lo = d.cells.min()
        val hi = d.cells.max()
        val spread = hi - lo
        val weakest = d.cells.indexOf(lo)
        // obarvana je le najšibkejša celica – ostale so v redu, tudi če se ena razlikuje
        val weakColor = when {
            spread <= HybridHealth.CELL_SPREAD_OK -> c.electric
            spread <= HybridHealth.CELL_SPREAD_WARN -> st.warn
            else -> st.danger
        }
        // razpon: od 50 mV pod najnižjo do najvišje, da se razlike vidijo
        val floor = lo - maxOf(0.05, spread)
        val avg = d.cells.average()
        val small = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.sp)
        Row(Modifier.fillMaxWidth().height(150.dp)) {
            Column(Modifier.width(52.dp).fillMaxHeight(), verticalArrangement = Arrangement.SpaceBetween) {
                listOf(hi, (hi + floor) / 2, floor).forEach { Text(Fmt.num(it, 2) + " V", style = small, color = c.muted) }
            }
            Canvas(Modifier.weight(1f).fillMaxHeight()) {
                val n = d.cells.size
                val slot = size.width / n
                val bw = slot * 0.66f
                val range = (hi - floor).coerceAtLeast(0.01)
                fun h(v: Double) = ((v - floor) / range * size.height).toFloat()
                listOf(0f, size.height / 2, size.height).forEach { drawLine(c.idle, Offset(0f, it), Offset(size.width, it), 1f) }
                d.cells.forEachIndexed { i, v ->
                    val x = i * slot + (slot - bw) / 2
                    val bh = h(v).coerceAtLeast(bw)
                    val col = if (i == weakest) weakColor else st.ok
                    drawRoundRect(Brush.verticalGradient(listOf(col, col.copy(alpha = 0.35f)), size.height - bh, size.height),
                        Offset(x, size.height - bh), Size(bw, bh), CornerRadius(bw / 2))
                }
                drawLine(c.ink.copy(alpha = 0.7f), Offset(0f, size.height - h(avg)), Offset(size.width, size.height - h(avg)), 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx())))
            }
        }
        Text(
            stringResource(R.string.hyb_cells_summary, d.cells.size, Fmt.num(lo, 3), Fmt.num(hi, 3), Fmt.num(spread * 1000, 0)),
            style = MaterialTheme.typography.bodySmall,
        )
        Text(stringResource(R.string.hyb_weakest, weakest + 1), style = MaterialTheme.typography.bodySmall, color = weakColor, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun HealthCard(d: HybridData, ev: Boolean) {
    val findings = HybridHealth.assess(d, ev)
    if (findings.isEmpty()) return
    val st = LocalStatus.current
    SectionCard(title = stringResource(R.string.hyb_health_title)) {
        findings.forEach { f ->
            val (color, icon) = when (f.level) {
                HybridHealth.Level.OK -> st.ok to Icons.Filled.CheckCircle
                HybridHealth.Level.WARN -> st.warn to Icons.Filled.Warning
                HybridHealth.Level.DANGER -> st.danger to Icons.Filled.Warning
                HybridHealth.Level.INFO -> st.info to Icons.Filled.Info
            }
            Row(verticalAlignment = Alignment.Top, modifier = Modifier.padding(vertical = 2.dp)) {
                Icon(icon, null, tint = color, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(f.title.get(), color = color, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                    Text(f.text.get(), style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

/** Temperature baterije in pretvornikov kot vodoravni stolpci z besedo o stanju (meje so okvirne). */
@Composable
private fun TemperatureCard(d: HybridData) {
    val rows = d.batteryTemps.mapIndexed { i, v -> Triple(stringResource(R.string.hyb_bat_temp, i + 1), v, 60.0 to 45.0) } + listOfNotNull(
        d.tempMax?.takeIf { d.batteryTemps.isEmpty() }?.let { Triple(stringResource(R.string.hv_temp_max), it, 60.0 to 45.0) },
        d.tempMin?.takeIf { d.batteryTemps.isEmpty() }?.let { Triple(stringResource(R.string.hv_temp_min), it, 60.0 to 45.0) },
        d.tempAvg?.takeIf { d.batteryTemps.isEmpty() && d.tempMin == null }?.let { Triple(stringResource(R.string.hv_temp_avg), it, 60.0 to 45.0) },
        d.motorT?.let { Triple(stringResource(R.string.ev_motor_t), it, 150.0 to 120.0) },
        d.motorInverterT?.let { Triple(stringResource(R.string.hyb_inv_motor), it, 120.0 to 90.0) },
        d.genInverterT?.let { Triple(stringResource(R.string.hyb_inv_gen), it, 120.0 to 90.0) },
        d.inverterCoolantT?.let { Triple(stringResource(R.string.hyb_inv_coolant), it, 120.0 to 75.0) },
    )
    if (rows.isEmpty()) return
    val st = LocalStatus.current
    val track = MaterialTheme.colorScheme.outlineVariant
    SectionCard(title = stringResource(R.string.hyb_temps_title)) {
        rows.forEach { (name, v, limits) ->
            val (max, warm) = limits
            val color = if (v >= warm) st.warn else if (v < 5) st.info else st.ok
            Column(Modifier.padding(vertical = 2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(name, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                    Text(stringResource(if (v >= warm) R.string.range_above else if (v < 5) R.string.state_cold else R.string.range_in) + "  ",
                        style = MaterialTheme.typography.labelMedium, color = color)
                    Text(Fmt.num(v, 0) + " °C", style = MaterialTheme.typography.titleSmall)
                }
                Canvas(Modifier.fillMaxWidth().height(6.dp).clip(CircleShape)) {
                    drawRect(track)
                    drawRect(Brush.horizontalGradient(listOf(color.copy(alpha = 0.5f), color)), size = Size(size.width * (v / max).toFloat().coerceIn(0.02f, 1f), size.height))
                }
            }
        }
    }
}

@Composable
private fun DetailsCard(d: HybridData, toyota: Boolean) {
    if (!toyota) {
        // druge znamke pošljejo le vrtljaje elektromotorja
        d.motorRpm?.let { SectionCard(title = stringResource(R.string.hyb_motor)) { KeyValue(stringResource(R.string.hyb_motor_rpm), Fmt.num(abs(it), 0) + " min⁻¹") } }
        return
    }
    SectionCard(title = stringResource(R.string.hyb_details_title)) {
        KeyValue(stringResource(R.string.hyb_motor_rpm), d.motorRpm?.let { Fmt.num(it, 0) + " min⁻¹" } ?: "–")
        KeyValue(stringResource(R.string.hyb_motor_torque), d.motorTorque?.let { Fmt.num(it, 0) + " Nm" } ?: "–")
        KeyValue(stringResource(R.string.hyb_regen), d.regen?.let { Fmt.num(it, 1) + " kW" } ?: "–")
        KeyValue(stringResource(R.string.hyb_boost), if (d.voltageBeforeBoost != null && d.voltageAfterBoost != null)
            Fmt.num(d.voltageBeforeBoost, 0) + " → " + Fmt.num(d.voltageAfterBoost, 0) + " V" else "–")
        KeyValue(stringResource(R.string.hyb_fan), d.fanPercent?.let { Fmt.num(it, 0) + " %" } ?: "–")
    }
}

/** Zajem za razvijalca (FS-TOY-04): surovi odgovori za kopiranje – tako se doda podpora za druge modele. */
@Composable
private fun CaptureCard(app: AppServices, toyota: Boolean) {
    val state by app.obd.state.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var progress by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var result by remember { mutableStateOf<String?>(null) }
    SectionCard(title = stringResource(R.string.hyb_capture)) {
        Text(stringResource(if (toyota) R.string.hyb_capture_text else R.string.hv_capture_text), style = MaterialTheme.typography.bodySmall)
        val p = progress
        if (p != null) {
            Text(stringResource(R.string.hyb_capture_running, p.first, p.second), style = MaterialTheme.typography.bodySmall)
            LinearProgressIndicator({ if (p.second == 0) 0f else p.first.toFloat() / p.second }, Modifier.fillMaxWidth())
        }
        OutlinedButton(
            onClick = {
                scope.launch {
                    progress = 0 to 1
                    val text = if (toyota) app.obd.captureToyota { a, b -> progress = a to b } else app.obd.captureHv { a, b -> progress = a to b }
                    progress = null
                    result = text
                }
            },
            enabled = p == null && state is ConnectionState.Connected && app.obd.canReadHybrid,
        ) { Text(stringResource(R.string.hyb_capture)) }
    }
    result?.let { text ->
        AlertDialog(
            onDismissRequest = { result = null },
            title = { Text(stringResource(R.string.hyb_capture_done)) },
            text = {
                SelectionContainer {
                    Text(text, style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                        modifier = Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState()))
                }
            },
            confirmButton = { Button(onClick = { app.platform.copyText(text) }) { Text(stringResource(R.string.hyb_copy)) } },
            dismissButton = { TextButton(onClick = { result = null }) { Text(stringResource(R.string.close)) } },
        )
    }
}
