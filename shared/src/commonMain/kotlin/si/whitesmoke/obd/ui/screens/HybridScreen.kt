package si.whitesmoke.obd.ui.screens

import androidx.compose.foundation.layout.FlowRow
import si.whitesmoke.obd.ui.components.Basis
import si.whitesmoke.obd.ui.components.BasisTag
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlin.math.abs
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
import si.whitesmoke.obd.obd.toyota.CellBalance
import si.whitesmoke.obd.obd.toyota.HybridData
import si.whitesmoke.obd.obd.toyota.HybridFlow
import si.whitesmoke.obd.obd.toyota.HybridHealth
import si.whitesmoke.obd.ui.components.DevReportButton
import si.whitesmoke.obd.ui.components.Fmt
import si.whitesmoke.obd.ui.components.HybridCar
import si.whitesmoke.obd.ui.components.HybridModeLine
import si.whitesmoke.obd.ui.components.HybridPowerBar
import si.whitesmoke.obd.ui.components.KeyValue
import si.whitesmoke.obd.ui.components.LocalVehicle
import si.whitesmoke.obd.ui.components.Notice
import si.whitesmoke.obd.ui.components.NoticeKind
import si.whitesmoke.obd.ui.components.OutlinedButton
import si.whitesmoke.obd.ui.components.SectionCard
import si.whitesmoke.obd.ui.components.flowColors
import si.whitesmoke.obd.ui.theme.LocalStatus
import si.whitesmoke.obd.ui.theme.Overline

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
                MotorPower(d)
            }
            BatteryCard(d, ev, kmh)
            if (d.hvCurrent != null && (d.comparable.isNotEmpty() || d.cellSpread != null)) CellHealthCard(d)
            if (d.soh != null) SohCard(d.soh)
            if (d.comparable.isNotEmpty() || d.cellSpread != null) CellsCard(d)
            HealthCard(d, ev)
            TemperatureCard(d, ev)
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
        // kartica brez podatkov se ne pokaže; le pri neznani znamki električnega vozila ponudimo izbiro
        if (ev && choice.family == HvFamily.OTHER) SectionCard(Modifier.clickable(onClick = onOpen)) {
            Text(stringResource(if (ev) R.string.ev_title else R.string.hyb_title).uppercase(), style = Overline, color = MaterialTheme.colorScheme.primary)
            Text(stringResource(R.string.hv_pick_hint), style = MaterialTheme.typography.bodySmall)
            OutlinedButton(onClick = onOpen) { Text(stringResource(R.string.hv_choose)) }
        }
        return
    }
    if (d == null || !d.responding) return
    val variant = HvCatalog.all.firstOrNull { it.id == d?.variant }
    val model = LocalVehicle.current?.let { listOfNotNull(it.spec?.model, it.name).joinToString(" ") }
    val rpm = values[PidKeys.RPM]?.value
    val kmh = values[PidKeys.SPEED]?.value
    SectionCard(Modifier.clickable(onClick = onOpen)) {
        Text(stringResource(if (ev) R.string.ev_title else R.string.hyb_title).uppercase(), style = Overline, color = MaterialTheme.colorScheme.primary)
        val mode = if (ev) HybridFlow.electric(d, kmh) else HybridFlow.mode(d, rpm, kmh)
        HybridModeLine(mode, ev)
        HybridCar(d, mode, rpm, kmh, electric = ev, rearMotor = HvChooser.rearMotor(variant, model))
        HybridPowerBar(d.powerKw, rpm, ev)
        MotorPower(d)
        // »dobro« le, ko je izmerjeno tudi pod obremenitvijo: šibka celica se v mirovanju skrije
        d.balance?.takeIf { it.complete || it.grade != CellBalance.Grade.GOOD }?.let { b ->
            val (color, icon, word) = gradeStyle(b.grade)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.cell_title), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                Icon(icon, null, tint = color, modifier = Modifier.size(18.dp))
                Text(" " + word, color = color, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                BasisTag(Basis.CELL_HEALTH, stringResource(R.string.cell_title), Modifier.padding(start = 2.dp))
            }
        }
        Text(stringResource(if (ev) R.string.ev_card_text else R.string.hyb_card_text), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Mehanska moč elektromotorja (vrtljaji × navor) – le, če vozilo pošlje oboje (FS-TOY-09). */
@Composable
private fun MotorPower(d: HybridData) {
    val kw = d.motorKw ?: return
    val way = if (kw > 0.5) " · " + stringResource(R.string.hyb_bar_drive) else if (kw < -0.5) " · " + stringResource(R.string.hyb_bar_charge) else ""
    KeyValue(stringResource(R.string.hyb_motor_power), Fmt.num(abs(kw), 1) + " kW" + way, Basis.MOTOR_POWER)
}

@Composable
private fun gradeStyle(g: CellBalance.Grade): Triple<Color, ImageVector, String> {
    val st = LocalStatus.current
    return when (g) {
        CellBalance.Grade.GOOD -> Triple(st.ok, Icons.Filled.CheckCircle, stringResource(R.string.cell_good))
        CellBalance.Grade.FAIR -> Triple(st.warn, Icons.Filled.Warning, stringResource(R.string.cell_fair))
        CellBalance.Grade.WEAK -> Triple(st.danger, Icons.Filled.Warning, stringResource(R.string.cell_weak))
    }
}

/** Skupna ocena zdravja iz razlik med celicami v mirovanju in pod obremenitvijo (FS-TOY-08) – beseda, ne izmišljen odstotek. */
@Composable
private fun CellHealthCard(d: HybridData) {
    val b = d.balance
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    SectionCard(title = stringResource(R.string.cell_title), basis = Basis.CELL_HEALTH) {
        if (b == null) {
            Text(stringResource(R.string.cell_wait), style = MaterialTheme.typography.bodySmall)
        } else {
            val (color, icon, word) = gradeStyle(b.grade)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, tint = color, modifier = Modifier.size(28.dp))
                Spacer(Modifier.width(10.dp))
                Text(word, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = color)
            }
            // tri stopnje (šibko, zmerno, dobro): dosežena je polna, ostali dve sta prazni
            val idle = flowColors().idle
            Canvas(Modifier.fillMaxWidth().height(10.dp)) {
                val gap = 4.dp.toPx(); val w = (size.width - 2 * gap) / 3
                val at = CellBalance.Grade.entries.size - 1 - b.grade.ordinal
                repeat(3) { i -> drawRoundRect(if (i == at) color else idle, Offset(i * (w + gap), 0f), Size(w, size.height), CornerRadius(size.height / 2)) }
            }
            fun volts(v: Double) = if (b.blocks) Fmt.num(v, 2) + " V" else Fmt.num(v * 1000, 0) + " mV"
            b.restV?.let { KeyValue(stringResource(R.string.cell_rest), volts(it)) }
            b.loadV?.let { KeyValue(stringResource(R.string.cell_load), volts(it)) }
            Text(stringResource(when (b.grade) {
                CellBalance.Grade.GOOD -> R.string.cell_good_text
                CellBalance.Grade.FAIR -> R.string.cell_fair_text
                CellBalance.Grade.WEAK -> R.string.cell_weak_text
            }), style = MaterialTheme.typography.bodyMedium)
            if (b.grade != CellBalance.Grade.GOOD) b.weakest?.let {
                Text(stringResource(if (b.blocks) R.string.hyb_blocks_weakest else R.string.hyb_weakest, it), style = MaterialTheme.typography.bodySmall, color = color, fontWeight = FontWeight.Bold)
            }
            if (!b.complete) Text(stringResource(if (b.loadV == null) R.string.cell_need_load else R.string.cell_need_rest), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
        }
        Text(stringResource(R.string.cell_help), style = MaterialTheme.typography.bodySmall, color = muted)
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
                    // okno, ki ga sistem uporablja – le, če ga vozilo pošlje
                    d.socWindow?.let { (from, to) ->
                        val lo = (from / 100).toFloat(); val hi = (to / 100).toFloat()
                        val o = sw * 0.25f
                        drawArc(c.regen, 135f + 270f * lo, 270f * (hi - lo), false, Offset(o, o), Size(size.width - 2 * o, size.height - 2 * o), style = Stroke(sw * 0.28f, cap = StrokeCap.Round))
                    }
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
                if (p != null) FlowRow(itemVerticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.hyb_power), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    BasisTag(Basis.HV_POWER, stringResource(R.string.hyb_power))
                }
                if (p != null) Text(
                    Fmt.num(abs(p), 1) + " kW",
                    style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold,
                    color = when { p < -0.5 -> st.ok; else -> c.electric },
                )
                if (p != null) Text(
                    stringResource(if (p < -0.5) R.string.hyb_charging else if (p > 0.5) R.string.hyb_discharging else R.string.hyb_idle),
                    style = MaterialTheme.typography.bodySmall,
                )
                d.hvVoltage?.let { KeyValue(stringResource(R.string.hyb_voltage), Fmt.num(it, 0) + " V") }
                d.hvCurrent?.let { KeyValue(stringResource(R.string.hyb_current), Fmt.num(it, 1) + " A") }
                d.socWindow?.let { (lo, hi) -> Text(
                    stringResource(R.string.hyb_soc_window, Fmt.num(lo, 0), Fmt.num(hi, 0)),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                ) }
            }
        }
        val kw = d.powerKw
        if (ev && kw != null && kmh != null && kmh > 10) KeyValue(stringResource(R.string.ev_consumption), Fmt.num(kw / kmh * 100, 1) + " kWh/100 km", Basis.HV_POWER)
        d.energyKwh?.let { KeyValue(stringResource(R.string.ev_energy), Fmt.num(it, 1) + " kWh") }
        d.capacityAh?.let { KeyValue(stringResource(R.string.ev_capacity), Fmt.num(it, 1) + " Ah") }
        if (d.socDisplay != null && d.soc != null) KeyValue(stringResource(R.string.hv_soc_raw), Fmt.num(d.soc, 1) + " %")
        val res = d.resistanceMilliOhm
        if (res != null) KeyValue(stringResource(R.string.hyb_resistance), "≈ " + Fmt.num(res, 0) + " mΩ", Basis.RESISTANCE)
        // ocena je mogoča le, če vozilo pošlje napetost in tok
        if (kw != null) Text(stringResource(if (res == null) R.string.hyb_resistance_wait else R.string.hyb_resistance_help),
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Zdravje baterije (SOH): odstotek in trak z mejo garancije pri 70 %. */
@Composable
private fun SohCard(soh: Double) {
    val st = LocalStatus.current
    val c = flowColors()
    val color = if (soh >= HybridHealth.SOH_GOOD) st.ok else if (soh >= HybridHealth.SOH_WARRANTY) st.info else st.warn
    SectionCard(title = stringResource(R.string.ev_soh), basis = Basis.SOH) {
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
    val units = d.blockUnits
    if (d.cells.size < 4 && units.isNotEmpty()) {
        // baterija NiMH: vozilo meri napetost po blokih, ne po celicah
        SectionCard(title = stringResource(R.string.hyb_blocks_title)) {
            val lo = units.min(); val hi = units.max(); val spread = hi - lo
            val color = when {
                spread <= HybridHealth.BLOCK_SPREAD_OK -> c.electric
                spread <= HybridHealth.BLOCK_SPREAD_WARN -> st.warn
                else -> st.danger
            }
            VoltageBars(units, color, 0.2)
            Text(stringResource(R.string.hyb_blocks_summary, units.size, Fmt.num(lo, 2), Fmt.num(hi, 2), Fmt.num(spread, 2)), style = MaterialTheme.typography.bodySmall)
            Text(stringResource(R.string.hyb_blocks_weakest, units.indexOf(lo) + 1), style = MaterialTheme.typography.bodySmall, color = color, fontWeight = FontWeight.Bold)
            Text(stringResource(R.string.hyb_blocks_text), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        return
    }
    SectionCard(title = stringResource(R.string.hyb_cells_title)) {
        if (d.cells.size < 4 && d.cellMin != null && d.cellMax != null) {
            Text(stringResource(R.string.hv_cells_range, Fmt.num(d.cellMin, 3), Fmt.num(d.cellMax, 3), Fmt.num((d.cellMax - d.cellMin) * 1000, 0)),
                style = MaterialTheme.typography.titleSmall)
            Text(stringResource(R.string.hv_cells_range_text), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
        VoltageBars(d.cells, weakColor, 0.05)
        Text(
            stringResource(R.string.hyb_cells_summary, d.cells.size, Fmt.num(lo, 3), Fmt.num(hi, 3), Fmt.num(spread * 1000, 0)),
            style = MaterialTheme.typography.bodySmall,
        )
        Text(stringResource(R.string.hyb_weakest, weakest + 1), style = MaterialTheme.typography.bodySmall, color = weakColor, fontWeight = FontWeight.Bold)
    }
}

/** Stolpci napetosti (povečan razpon); obarvana je najšibkejša, črtkana črta je povprečje. [pad] = prostor pod najnižjo (V). */
@Composable
private fun VoltageBars(v: List<Double>, weakColor: Color, pad: Double) {
    val st = LocalStatus.current
    val c = flowColors()
    val hi = v.max(); val lo = v.min()
    val weakest = v.indexOf(lo)
    val floor = lo - maxOf(pad, hi - lo)
    val avg = v.average()
    val small = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.sp)
    Row(Modifier.fillMaxWidth().height(150.dp)) {
        Column(Modifier.width(52.dp).fillMaxHeight(), verticalArrangement = Arrangement.SpaceBetween) {
            listOf(hi, (hi + floor) / 2, floor).forEach { Text(Fmt.num(it, 2) + " V", style = small, color = c.muted) }
        }
        Canvas(Modifier.weight(1f).fillMaxHeight()) {
            val slot = size.width / v.size
            val bw = slot * 0.66f
            val range = (hi - floor).coerceAtLeast(0.01)
            fun h(x: Double) = ((x - floor) / range * size.height).toFloat()
            listOf(0f, size.height / 2, size.height).forEach { drawLine(c.idle, Offset(0f, it), Offset(size.width, it), 1f) }
            // pri malo stolpcih (bloki) rob ni povsem okrogel, da ostane višina berljiva
            val corner = CornerRadius(minOf(bw / 2, 6.dp.toPx()))
            v.forEachIndexed { i, x ->
                val left = i * slot + (slot - bw) / 2
                val bh = h(x).coerceAtLeast(minOf(bw, 12.dp.toPx()))
                val col = if (i == weakest) weakColor else st.ok
                drawRoundRect(Brush.verticalGradient(listOf(col, col.copy(alpha = 0.35f)), size.height - bh, size.height), Offset(left, size.height - bh), Size(bw, bh), corner)
            }
            drawLine(c.ink.copy(alpha = 0.7f), Offset(0f, size.height - h(avg)), Offset(size.width, size.height - h(avg)), 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx())))
        }
    }
}

@Composable
private fun HealthCard(d: HybridData, ev: Boolean) {
    val findings = HybridHealth.assess(d, ev)
    if (findings.isEmpty()) return
    val st = LocalStatus.current
    SectionCard(title = stringResource(R.string.hyb_health_title), basis = Basis.FINDINGS) {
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
private fun TemperatureCard(d: HybridData, ev: Boolean) {
    // iste meje kot v oceni stanja, da si kartici ne nasprotujeta
    val bat = if (ev) HybridHealth.BATTERY_WARM_EV else HybridHealth.BATTERY_WARM_HYBRID
    val rows = d.batteryTemps.mapIndexed { i, v -> Triple(stringResource(R.string.hyb_bat_temp, i + 1), v, 60.0 to bat) } + listOfNotNull(
        d.tempMax?.takeIf { d.batteryTemps.isEmpty() }?.let { Triple(stringResource(R.string.hv_temp_max), it, 60.0 to bat) },
        d.tempMin?.takeIf { d.batteryTemps.isEmpty() }?.let { Triple(stringResource(R.string.hv_temp_min), it, 60.0 to bat) },
        d.tempAvg?.takeIf { d.batteryTemps.isEmpty() && d.tempMin == null }?.let { Triple(stringResource(R.string.hv_temp_avg), it, 60.0 to bat) },
        d.motorT?.let { Triple(stringResource(R.string.ev_motor_t), it, 150.0 to 120.0) },
        d.motorInverterT?.let { Triple(stringResource(R.string.hyb_inv_motor), it, 120.0 to HybridHealth.INVERTER_WARM) },
        d.genInverterT?.let { Triple(stringResource(R.string.hyb_inv_gen), it, 120.0 to HybridHealth.INVERTER_WARM) },
        d.inverterCoolantT?.let { Triple(stringResource(R.string.hyb_inv_coolant), it, 120.0 to HybridHealth.INVERTER_WARM) },
    )
    if (rows.isEmpty()) return
    val st = LocalStatus.current
    val track = MaterialTheme.colorScheme.outlineVariant
    SectionCard(title = stringResource(R.string.hyb_temps_title), basis = Basis.FINDINGS) {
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
    if (d.motorRpm == null && d.motorTorque == null && d.voltageAfterBoost == null && d.fanPercent == null) return
    SectionCard(title = stringResource(R.string.hyb_details_title)) {
        MotorPower(d)
        d.motorRpm?.let { KeyValue(stringResource(R.string.hyb_motor_rpm), Fmt.num(it, 0) + " min⁻¹") }
        d.motorTorque?.let { KeyValue(stringResource(R.string.hyb_motor_torque), Fmt.num(it, 0) + " Nm") }
        if (d.voltageBeforeBoost != null && d.voltageAfterBoost != null) KeyValue(stringResource(R.string.hyb_boost),
            Fmt.num(d.voltageBeforeBoost, 0) + " → " + Fmt.num(d.voltageAfterBoost, 0) + " V")
        d.fanPercent?.let { KeyValue(stringResource(R.string.hyb_fan), Fmt.num(it, 0) + " %") }
        if (d.motorKw != null) Text(stringResource(R.string.hyb_motor_power_help), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Zajem za razvijalca (FS-TOY-04): surovi odgovori za kopiranje – tako se doda podpora za druge modele. */
@Composable
private fun CaptureCard(app: AppServices, toyota: Boolean) {
    SectionCard(title = stringResource(R.string.hyb_capture)) {
        Text(stringResource(if (toyota) R.string.hyb_capture_text else R.string.hv_capture_text), style = MaterialTheme.typography.bodySmall)
        ReportButton(app, toyota)
    }
}

@Composable
private fun ReportButton(app: AppServices, toyota: Boolean) =
    DevReportButton(app, if (toyota) "Toyota / Lexus hybrid report" else "Battery report", app.obd.canReadHybrid) {
        if (toyota) app.obd.captureToyota(it) else app.obd.captureHv(it)
    }
