package si.whitesmoke.obd.ui.screens

import androidx.compose.foundation.layout.heightIn
import si.whitesmoke.obd.ui.components.drawCursor
import si.whitesmoke.obd.ui.components.chartTouch
import si.whitesmoke.obd.ui.components.rememberChartCursor
import si.whitesmoke.obd.ui.components.CursorMark
import si.whitesmoke.obd.ui.components.PicPart
import si.whitesmoke.obd.ui.components.PicTap
import si.whitesmoke.obd.ui.components.HybridValue
import si.whitesmoke.obd.ui.components.LocalDetails
import si.whitesmoke.obd.ui.components.Detail
import androidx.compose.ui.semantics.Role
import si.whitesmoke.obd.sim.DemoCar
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
import si.whitesmoke.obd.obd.toyota.BatteryTest
import si.whitesmoke.obd.ui.components.Button
import si.whitesmoke.obd.obd.toyota.HybridData
import si.whitesmoke.obd.obd.toyota.HybridFlow
import si.whitesmoke.obd.obd.toyota.HybridHealth
import si.whitesmoke.obd.ui.components.DevReportButton
import si.whitesmoke.obd.ui.components.Fmt
import si.whitesmoke.obd.ui.components.ElectricDiagram
import si.whitesmoke.obd.ui.components.HybridDiagram
import si.whitesmoke.obd.ui.components.ModeTitle
import si.whitesmoke.obd.ui.components.PanelShape
import si.whitesmoke.obd.ui.components.PowerScale
import si.whitesmoke.obd.ui.components.WheelLabels
import si.whitesmoke.obd.ui.components.modeText
import si.whitesmoke.obd.obd.toyota.HybridMode
import si.whitesmoke.obd.ui.theme.Numerals
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.RowScope
import androidx.compose.ui.text.style.TextAlign
import kotlin.math.ceil
import si.whitesmoke.obd.ui.components.KeyValue
import si.whitesmoke.obd.ui.components.LocalVehicle
import si.whitesmoke.obd.ui.components.Notice
import si.whitesmoke.obd.ui.components.NoticeKind
import si.whitesmoke.obd.ui.components.OutlinedButton
import si.whitesmoke.obd.ui.components.SectionCard
import si.whitesmoke.obd.ui.components.flowColors
import si.whitesmoke.obd.ui.theme.LocalStatus
import si.whitesmoke.obd.ui.theme.Overline

/**
 * Gorivo aktivnega vozila: vpisano v profil, sicer kot ga sporoči krmilnik (PID 0x51 ali vrsta motorja iz PID 0x01).
 * Tako dizel brez vpisanih podatkov dobi dizelsko prvo stran in meje že ob prvi povezavi.
 */
@Composable
fun rememberFuel(app: AppServices, vehicle: Vehicle? = LocalVehicle.current): FuelType {
    val engine by app.obd.engine.collectAsStateWithLifecycle()
    return FuelType.resolve(vehicle?.spec?.fuel ?: FuelType.UNKNOWN, FuelType.reported(engine.fuelCode, engine.diesel))
}

/** Ali se pokažejo napredni podatki Toyota (FS-TOY-02): nastavitev, proizvajalec iz VIN (Toyota/Lexus) ali demo. */
@Composable
fun rememberToyotaEnabled(app: AppServices): Boolean {
    val s by app.settings.settings.collectAsStateWithLifecycle()
    val vin by app.obd.vehicle.collectAsStateWithLifecycle()
    val state by app.obd.state.collectAsStateWithLifecycle()
    return s.toyotaHybrid || vin?.make == "Toyota" || vin?.make == "Lexus" || ((state as? ConnectionState.Connected)?.demo == true && app.obd.demoCar == DemoCar.MIXED)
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
    val fuel = rememberFuel(app, vehicle)
    val choice = HvChooser.choose(
        make = vin?.make ?: vehicle?.make, fuel = fuel, setting = vehicle?.hvSource,
        toyotaOn = s.toyotaHybrid, demo = (state as? ConnectionState.Connected)?.demo == true && app.obd.demoCar == DemoCar.MIXED, socPid = 0x5B in supported,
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
        app.obd.setDemand("hybrid-screen", setOf(PidKeys.RPM, PidKeys.SPEED, PidKeys.ADAPTER_VOLTAGE, 0x2F))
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
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        val side = Modifier.padding(horizontal = 16.dp)
        when {
            !connected -> { Text(stringResource(R.string.health_connect_first), side); return@Column }
            !app.obd.canReadHybrid -> { Notice(stringResource(R.string.hyb_not_can), NoticeKind.WARN); return@Column }
            d == null -> { Text(stringResource(if (toyota) R.string.hyb_waiting else R.string.hv_waiting), side); LinearProgressIndicator(side.fillMaxWidth()) }
            d.silent -> Notice(if (toyota) stringResource(R.string.hyb_no_response) else stringResource(R.string.hv_no_response, choice?.family?.label?.get() ?: ""), NoticeKind.WARN)
        }
        if (d != null && d.responding) {
            val mode = if (ev) HybridFlow.electric(d, kmh) else HybridFlow.mode(d, rpm, kmh)
            SectionCard(title = stringResource(R.string.hyb_flow_title), aside = stringResource(R.string.state_live)) {
                DriveFigure(d, mode, rpm, kmh, ev, HvChooser.rearMotor(variant, model), values[PidKeys.ADAPTER_VOLTAGE]?.value ?: values[0x42]?.value, values[0x2F]?.value)
                MotorPower(d)
            }
            BatteryCard(d, ev, kmh)
            if (d.hvCurrent != null && (d.comparable.isNotEmpty() || d.cellSpread != null)) CellHealthCard(d)
            if (d.soh != null) SohCard(d.soh)
            if (d.comparable.isNotEmpty() || d.cellSpread != null) CellsCard(d)
            if (d.hvCurrent != null && d.comparable.size >= 4) BatteryTestCard(app, d)
            HealthCard(d, ev)
            TemperatureCard(d, ev)
            ResistanceCard(d)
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
fun HybridMiniCard(app: AppServices, choice: HvChoice, onOpen: () -> Unit, frame: PictureFrame = PictureFrame()) {
    val hybrid by app.obd.hybrid.collectAsStateWithLifecycle()
    val values by app.obd.values.collectAsStateWithLifecycle()
    DisposableEffect(Unit) {
        app.obd.setHybridDemand("hybrid-card", true)
        app.obd.setDemand("hybrid-card", setOf(PidKeys.RPM, PidKeys.SPEED, PidKeys.ADAPTER_VOLTAGE, 0x2F))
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
        if (ev && choice.family == HvFamily.OTHER) SectionCard(Modifier.clickable(onClick = onOpen), title = stringResource(R.string.ev_title)) {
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
    PictureCard(frame, stringResource(if (ev) R.string.ev_title else R.string.hyb_title), Modifier.clickable(onClick = onOpen), stringResource(R.string.drv_tap)) {
        val mode = if (ev) HybridFlow.electric(d, kmh) else HybridFlow.mode(d, rpm, kmh)
        DriveFigure(d, mode, rpm, kmh, ev, HvChooser.rearMotor(variant, model), values[PidKeys.ADAPTER_VOLTAGE]?.value ?: values[0x42]?.value, values[0x2F]?.value, frame.wheels, frame.wheelDetails, onOpen)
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
    }
}

/** Način z besedo, shema pogona v obrisu avta in moč na lestvici z ničlo na sredini (prva stran in zaslon Hibrid). */
@Composable
private fun DriveFigure(d: HybridData, mode: HybridMode, rpm: Double?, kmh: Double?, ev: Boolean, rear: Boolean, volts: Double?, fuel: Double? = null, wheels: WheelLabels? = null, wheelDetails: List<Detail?> = emptyList(), onOther: (() -> Unit)? = null) {
    val sub = listOfNotNull(
        kmh?.let { Fmt.num(it, 0) + " km/h" },
        if (!ev && rpm != null && rpm > 400) stringResource(R.string.hyb_engine) + " " + Fmt.num(rpm, 0) + " /min" else null,
        if (ev) d.motorRpm?.let { stringResource(R.string.hyb_motor) + " " + Fmt.num(abs(it), 0) + " /min" } else null,
    ).joinToString(" · ").ifEmpty { null }
    ModeTitle(modeText(mode, ev), sub)
    fun hy(vararg v: HybridValue) = v.firstOrNull { it.read(d) != null }?.let { Detail.Hybrid(it) }
    val parts = listOf(
        PicPart.HV_BATTERY to hy(HybridValue.SOC), PicPart.HV_POWER to hy(HybridValue.POWER), PicPart.MOTOR to hy(HybridValue.MOTOR_POWER, HybridValue.MOTOR_RPM, HybridValue.MOTOR_T),
        PicPart.GENERATOR to hy(HybridValue.GEN_RPM, HybridValue.GEN_T, HybridValue.INV_GEN_T), PicPart.INVERTER to hy(HybridValue.INV_MOTOR_T, HybridValue.INV_COOLANT_T, HybridValue.BOOST_V),
        PicPart.ENGINE to rpm?.let { Detail.pid(PidKeys.RPM) }, PicPart.FUEL to fuel?.let { Detail.pid(0x2F) }, PicPart.BATTERY_12V to volts?.let { Detail.pid(PidKeys.ADAPTER_VOLTAGE) },
    ).mapNotNull { (p, x) -> x?.let { p to it } }.toMap()
    val tap = PicTap(parts, wheelDetails, onOther)
    if (ev) ElectricDiagram(d, mode, rear, volts, wheels, tap = tap) else HybridDiagram(d, mode, rpm, kmh, fuel, wheels, tap = tap)
    if (d.powerKw != null) PowerScale(d.powerKw, ev)
}

/** Mehanska moč elektromotorja (vrtljaji × navor) – le, če vozilo pošlje oboje (FS-TOY-09). */
@Composable
private fun MotorPower(d: HybridData) {
    val kw = d.motorKw ?: return
    val way = if (kw > 0.5) " · " + stringResource(R.string.hyb_bar_drive) else if (kw < -0.5) " · " + stringResource(R.string.hyb_bar_charge) else ""
    KeyValue(stringResource(R.string.hyb_motor_power), Fmt.num(abs(kw), 1) + " kW" + way, Basis.MOTOR_POWER, Detail.Hybrid(HybridValue.MOTOR_POWER))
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
            val color = gradeStyle(b.grade).first
            GradeScale(b.grade)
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
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    SectionCard(title = stringResource(R.string.hyb_battery_title)) {
        val soc by animateFloatAsState(((d.socShown ?: 0.0) / 100).toFloat().coerceIn(0f, 1f), label = "soc")
        val open = LocalDetails.current
        Row(Modifier.clickable(role = Role.Button) { open(Detail.Hybrid(HybridValue.SOC)) }, verticalAlignment = Alignment.Bottom) {
            Text(d.socShown?.let { Fmt.num(it, 0) } ?: "–", style = Numerals, fontSize = 56.sp, color = MaterialTheme.colorScheme.onSurface)
            Text(" %", style = Numerals.copy(fontWeight = FontWeight.Normal), fontSize = 22.sp, color = muted, modifier = Modifier.padding(bottom = 9.dp))
            Spacer(Modifier.weight(1f))
            Text(stringResource(R.string.hyb_soc), style = MaterialTheme.typography.labelSmall, color = muted, modifier = Modifier.padding(bottom = 10.dp))
        }
        // 20 segmentov; pod njimi oklepaj delovnega območja, če ga vozilo pošlje
        val fill = if (soc < if (ev) 0.15f else 0.35f) c.engine else c.electric
        Canvas(Modifier.fillMaxWidth().height(if (d.socWindow != null) 30.dp else 18.dp)) {
            val n = 20; val gap = 2.dp.toPx(); val w = (size.width - gap * (n - 1)) / n; val h = 16.dp.toPx()
            for (i in 0 until n) drawRect(if (i < (soc * n + 0.5f).toInt()) fill else c.idle, Offset(i * (w + gap), 0f), Size(w, h))
            d.socWindow?.let { (from, to) ->
                val a = size.width * (from / 100).toFloat(); val b = size.width * (to / 100).toFloat(); val y = h + 9.dp.toPx()
                drawLine(c.muted, Offset(a, y), Offset(b, y), 1.dp.toPx())
                drawLine(c.muted, Offset(a, y), Offset(a, y - 5.dp.toPx()), 1.dp.toPx()); drawLine(c.muted, Offset(b, y), Offset(b, y - 5.dp.toPx()), 1.dp.toPx())
            }
        }
        d.socWindow?.let { (lo, hi) -> Text(stringResource(R.string.hyb_soc_window, Fmt.num(lo, 0), Fmt.num(hi, 0)), style = MaterialTheme.typography.bodySmall, color = muted) }
        val p = d.powerKw
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
            Figure(stringResource(R.string.hyb_voltage), d.hvVoltage?.let { Fmt.num(it, 0) }, "V", HybridValue.VOLTAGE)
            Figure(stringResource(R.string.hyb_current), d.hvCurrent?.let { Fmt.num(abs(it), 1) }, "A", HybridValue.CURRENT)
            Figure(stringResource(R.string.hyb_power), p?.let { Fmt.num(abs(it), 1) }, "kW", HybridValue.POWER, Basis.HV_POWER,
                if (p != null && p < -0.5) st.ok else null)
        }
        if (p != null) Text(stringResource(if (p < -0.5) R.string.hyb_charging else if (p > 0.5) R.string.hyb_discharging else R.string.hyb_idle),
            style = MaterialTheme.typography.bodySmall)
        val kw = d.powerKw
        if (ev && kw != null && kmh != null && kmh > 10) KeyValue(stringResource(R.string.ev_consumption), Fmt.num(kw / kmh * 100, 1) + " kWh/100 km", Basis.HV_POWER)
        d.energyKwh?.let { KeyValue(stringResource(R.string.ev_energy), Fmt.num(it, 1) + " kWh", detail = Detail.Hybrid(HybridValue.ENERGY)) }
        d.capacityAh?.let { KeyValue(stringResource(R.string.ev_capacity), Fmt.num(it, 1) + " Ah", detail = Detail.Hybrid(HybridValue.CAPACITY)) }
        if (d.socDisplay != null && d.soc != null) KeyValue(stringResource(R.string.hv_soc_raw), Fmt.num(d.soc, 1) + " %", detail = Detail.Hybrid(HybridValue.SOC_RAW))
        val res = d.resistanceMilliOhm
        if (res != null) KeyValue(stringResource(R.string.hyb_resistance), "≈ " + Fmt.num(res, 0) + " mΩ", Basis.RESISTANCE, Detail.Hybrid(HybridValue.RESISTANCE))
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
        val open = LocalDetails.current
        Text(Fmt.num(soh, 1) + " %", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = color, modifier = Modifier.clickable { open(Detail.Hybrid(HybridValue.SOH)) })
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
            VoltageBars(units, color, blocks = true)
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
        VoltageBars(d.cells, weakColor, blocks = false)
        Text(
            stringResource(R.string.hyb_cells_summary, d.cells.size, Fmt.num(lo, 3), Fmt.num(hi, 3), Fmt.num(spread * 1000, 0)),
            style = MaterialTheme.typography.bodySmall,
        )
        Text(stringResource(R.string.hyb_weakest, weakest + 1), style = MaterialTheme.typography.bodySmall, color = weakColor, fontWeight = FontWeight.Bold)
    }
}

/**
 * Odmik vsake celice (ali bloka) od povprečja v mV (podoba »servisna risba«): ničla je povprečje, navzdol so šibkejše.
 * Najšibkejša je obarvana, zato izstopi takoj, tudi pri 100 celicah. Dotik ali poteg pokaže napetost izbrane celice.
 */
@Composable
private fun VoltageBars(v: List<Double>, weakColor: Color, blocks: Boolean) {
    val cursor = rememberChartCursor()
    val unitName = v.indices.map { stringResource(if (blocks) R.string.bt_block else R.string.bt_cell, it + 1) }
    val c = flowColors()
    val bar = MaterialTheme.colorScheme.primary
    val avg = v.average()
    val dev = v.map { (it - avg) * 1000 }
    val weakest = v.indexOf(v.min())
    val top = maxOf(ceil(dev.maxOf { abs(it) } * 1.15 / 10) * 10, 20.0)
    val small = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.sp)
    Row(Modifier.fillMaxWidth().height(120.dp)) {
        Column(Modifier.width(36.dp).fillMaxHeight(), verticalArrangement = Arrangement.SpaceBetween) {
            listOf("+" + Fmt.num(top, 0), "0", "−" + Fmt.num(top, 0)).forEach { Text(it, style = small, color = c.muted) }
        }
        Canvas(Modifier.weight(1f).fillMaxHeight().chartTouch(cursor)) {
            val mid = size.height / 2
            fun y(mv: Double) = (mid - mv / top * (size.height / 2 - 2.dp.toPx())).toFloat()
            listOf(y(top), y(-top)).forEach { drawLine(c.idle, Offset(0f, it), Offset(size.width, it), 1.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 3.dp.toPx()))) }
            drawLine(c.muted, Offset(0f, mid), Offset(size.width, mid), 1.dp.toPx())
            val slot = size.width / v.size
            dev.forEachIndexed { i, d ->
                val x = i * slot + slot / 2
                val weak = i == weakest
                drawLine(if (weak) weakColor else bar, Offset(x, mid), Offset(x, y(d)), (slot * if (weak) 0.8f else 0.6f).coerceIn(1.5.dp.toPx(), 10.dp.toPx()))
            }
            cursor.at?.let { f ->
                val i = (f * v.size).toInt().coerceIn(0, v.lastIndex)
                val x = i * slot + slot / 2
                drawCursor(cursor, x, unitName[i], listOf(CursorMark(Fmt.num(v[i], if (blocks) 2 else 3) + " V (" + (if (dev[i] >= 0) "+" else "−") + Fmt.num(abs(dev[i]), 0) + " mV)", if (i == weakest) weakColor else bar, Offset(x, y(dev[i])))))
            }
        }
    }
    Text(stringResource(R.string.drv_cells_dev), style = MaterialTheme.typography.bodySmall, color = c.muted)
}

/**
 * Test baterije (FS-TOY-10): med vožnjo zbere napetosti blokov ali celic pri različnih tokovih in za vsak blok izračuna
 * notranjo upornost. Izračun je primerjava blokov istega avta, ne tovarniški podatek (oznaka »izračun«).
 */
@Composable
private fun BatteryTestCard(app: AppServices, d: HybridData) {
    val test by app.obd.batteryTest.collectAsStateWithLifecycle()
    val t = test
    val st = LocalStatus.current
    val blocks = d.cells.size < 4 && d.blocks.isNotEmpty()
    SectionCard(title = stringResource(R.string.bt_title), basis = Basis.BATTERY_TEST) {
        Text(stringResource(R.string.bt_text), style = MaterialTheme.typography.bodySmall)
        when {
            t == null -> {
                Text(stringResource(R.string.bt_safety), style = MaterialTheme.typography.bodySmall, color = st.warn)
                Button(onClick = { app.obd.startBatteryTest() }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.bt_start)) }
            }
            t.running && t.result == null -> {
                Text(stringResource(R.string.bt_steps), style = MaterialTheme.typography.bodyMedium)
                LinearProgressIndicator(progress = { t.progress.toFloat() }, modifier = Modifier.fillMaxWidth())
                Text(stringResource(R.string.bt_progress, t.samples, BatteryTest.MIN_SAMPLES, Fmt.num(t.maxA - t.minA, 0), Fmt.num(BatteryTest.MIN_SPREAD_A, 0)),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedButton(onClick = { app.obd.stopBatteryTest() }) { Text(stringResource(R.string.bt_stop)) }
            }
            t.result == null -> {
                Notice(stringResource(R.string.bt_not_enough), NoticeKind.WARN)
                OutlinedButton(onClick = { app.obd.startBatteryTest() }) { Text(stringResource(R.string.bt_again)) }
            }
            else -> {
                val r = t.result
                GradeScale(CellBalance.Grade.valueOf(r.grade.name))
                BlockResistance(r, blocks)
                Text(stringResource(R.string.bt_median, Fmt.num(r.medianMilliOhm, if (r.medianMilliOhm < 10) 2 else 1)), style = MaterialTheme.typography.bodySmall)
                r.restSpreadMv?.let { Text(stringResource(R.string.bt_rest_spread, Fmt.num(it, 0)), style = MaterialTheme.typography.bodySmall) }
                r.loadSpreadMv?.let { Text(stringResource(R.string.bt_load_spread, Fmt.num(it, 0)), style = MaterialTheme.typography.bodySmall) }
                Text(stringResource(R.string.bt_basis, r.samples, Fmt.num(r.currentSpreadA, 0)), style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (t.running) OutlinedButton(onClick = { app.obd.stopBatteryTest() }) { Text(stringResource(R.string.bt_stop)) }
                    else OutlinedButton(onClick = { app.obd.startBatteryTest() }) { Text(stringResource(R.string.bt_again)) }
                }
            }
        }
    }
}

/** Upornost vsakega bloka kot vodoravni stolpec; odstopanje od srednje vrednosti z besedo in barvo. */
@Composable
private fun BlockResistance(r: BatteryTest.Result, blocks: Boolean) {
    val st = LocalStatus.current
    val max = r.units.mapNotNull { it.milliOhm }.maxOrNull() ?: return
    val track = MaterialTheme.colorScheme.surfaceVariant
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        r.units.forEach { u ->
            val color = when (u.grade) { BatteryTest.Grade.WEAK -> st.danger; BatteryTest.Grade.FAIR -> st.warn; else -> st.ok }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(if (blocks) R.string.bt_block else R.string.bt_cell, u.index + 1), style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.width(72.dp), maxLines = 1)
                Box(Modifier.weight(1f).height(10.dp).background(track)) {
                    val f = ((u.milliOhm ?: 0.0) / max).toFloat().coerceIn(0f, 1f)
                    if (u.milliOhm != null) Box(Modifier.fillMaxWidth(f).height(10.dp).background(color))
                }
                val text = u.milliOhm?.let { m ->
                    Fmt.num(m, if (m < 10) 2 else 1) + " mΩ" + (u.deviation?.takeIf { it >= BatteryTest.FAIR_FROM }?.let { "  +" + Fmt.num(it * 100, 0) + " %" } ?: "")
                } ?: "–"
                Text(text, style = MaterialTheme.typography.bodySmall, color = if ((u.grade ?: BatteryTest.Grade.GOOD) == BatteryTest.Grade.GOOD) MaterialTheme.colorScheme.onSurface else color,
                    modifier = Modifier.width(112.dp).padding(start = 8.dp), maxLines = 1)
            }
        }
    }
    r.weakest?.let { w ->
        val u = r.units[w]
        if (u.grade != null && u.grade != BatteryTest.Grade.GOOD) Text(
            stringResource(if (blocks) R.string.bt_weakest_block else R.string.bt_weakest_cell, w + 1, Fmt.num((u.deviation ?: 0.0) * 100, 0)),
            style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = if (u.grade == BatteryTest.Grade.WEAK) st.danger else st.warn,
        )
    }
}

/** Tri stopnje (dobro, zmerno, slabo) kot lestvica z besedami; dosežena je obarvana in ima ikono. */
@Composable
private fun GradeScale(grade: CellBalance.Grade) {
    val st = LocalStatus.current
    val outline = MaterialTheme.colorScheme.outlineVariant
    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min).border(1.dp, outline, PanelShape)) {
        listOf(CellBalance.Grade.GOOD, CellBalance.Grade.FAIR, CellBalance.Grade.WEAK).forEachIndexed { i, g ->
            val on = g == grade
            val (color, icon, word) = gradeStyle(g)
            val soft = when (g) { CellBalance.Grade.GOOD -> st.okSoft; CellBalance.Grade.FAIR -> st.warnSoft; CellBalance.Grade.WEAK -> st.dangerSoft }
            if (i > 0) Box(Modifier.width(1.dp).fillMaxHeight().background(outline))
            Row(Modifier.weight(1f).background(if (on) soft else Color.Transparent).padding(vertical = 8.dp), horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically) {
                if (on) { Icon(icon, null, tint = color, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(4.dp)) }
                Text(word, style = MaterialTheme.typography.labelLarge, color = if (on) color else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (on) FontWeight.Bold else FontWeight.Normal)
            }
        }
    }
}

/** Ena številka v vrsti treh (napetost, tok, moč): napis z velikimi črkami, vrednost, enota. */
@Composable
private fun RowScope.Figure(label: String, value: String?, unit: String, detail: HybridValue, basis: Basis? = null, color: Color? = null) {
    val open = LocalDetails.current
    Column(Modifier.weight(1f).clickable(role = Role.Button) { open(Detail.Hybrid(detail)) }) {
        Text(label.uppercase(), style = Overline.copy(fontSize = 11.sp), color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        Row(verticalAlignment = Alignment.Bottom) {
            Text(value ?: "–", style = Numerals, fontSize = 26.sp, color = color ?: MaterialTheme.colorScheme.onSurface, maxLines = 1)
            Text(" $unit", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 4.dp))
        }
        if (basis != null) BasisTag(basis, label)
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
    val open = LocalDetails.current
    // ime vrstice → podrobnosti
    val rows = d.batteryTemps.mapIndexed { i, v -> Triple(stringResource(R.string.hyb_bat_temp, i + 1), v, 60.0 to bat) } + listOfNotNull(
        d.tempMax?.takeIf { d.batteryTemps.isEmpty() }?.let { Triple(stringResource(R.string.hv_temp_max), it, 60.0 to bat) },
        d.tempMin?.takeIf { d.batteryTemps.isEmpty() }?.let { Triple(stringResource(R.string.hv_temp_min), it, 60.0 to bat) },
        d.tempAvg?.takeIf { d.batteryTemps.isEmpty() && d.tempMin == null }?.let { Triple(stringResource(R.string.hv_temp_avg), it, 60.0 to bat) },
        d.motorT?.let { Triple(stringResource(R.string.ev_motor_t), it, 150.0 to 120.0) },
        d.genT?.let { Triple(stringResource(R.string.hyb_gen_t), it, 150.0 to 120.0) },
        d.converterT?.let { Triple(stringResource(R.string.hyb_converter_t), it, 120.0 to HybridHealth.INVERTER_WARM) },
        d.motorInverterT?.let { Triple(stringResource(R.string.hyb_inv_motor), it, 120.0 to HybridHealth.INVERTER_WARM) },
        d.genInverterT?.let { Triple(stringResource(R.string.hyb_inv_gen), it, 120.0 to HybridHealth.INVERTER_WARM) },
        d.inverterCoolantT?.let { Triple(stringResource(R.string.hyb_inv_coolant), it, 120.0 to HybridHealth.INVERTER_WARM) },
    )
    if (rows.isEmpty()) return
    val details = listOf(HybridValue.BATTERY_T, HybridValue.BATTERY_T_MIN, HybridValue.BATTERY_T_AVG, HybridValue.MOTOR_T, HybridValue.GEN_T, HybridValue.CONVERTER_T, HybridValue.INV_MOTOR_T, HybridValue.INV_GEN_T, HybridValue.INV_COOLANT_T)
        .associateBy { stringResource(it.label) }
    // posamezno tipalo baterije kaže svoj potek, ne najtoplejšega
    val sensors = d.batteryTemps.indices.associate { i ->
        val title = stringResource(R.string.hyb_bat_temp, i + 1)
        title to Detail.Other(title, HybridValue.BATTERY_T_AVG.what.get(), unit = "°C", read = { a -> a.obd.hybrid.collectAsStateWithLifecycle().value?.batteryTemps?.getOrNull(i) })
    }
    val st = LocalStatus.current
    val track = MaterialTheme.colorScheme.surfaceVariant
    SectionCard(title = stringResource(R.string.hyb_temps_title), basis = Basis.FINDINGS) {
        val bar = MaterialTheme.colorScheme.primary
        rows.forEach { (name, v, limits) ->
            val (max, warm) = limits
            val odd = v >= warm || v < 5
            val color = if (v >= warm) st.warn else if (v < 5) st.info else st.ok
            Row(Modifier.clickable(role = Role.Button) { open(details[name]?.let { Detail.Hybrid(it) } ?: sensors.getValue(name)) }.heightIn(min = 40.dp).padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(name, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                // beseda le, ko vrednost ni običajna
                if (odd) Text(stringResource(if (v >= warm) R.string.range_above else R.string.state_cold) + "  ", style = MaterialTheme.typography.labelMedium, color = color)
                Canvas(Modifier.width(64.dp).height(10.dp)) {
                    val y = size.height / 2
                    drawRect(track, Offset(0f, y - 1.5.dp.toPx()), Size(size.width, 3.dp.toPx()))
                    drawRect(if (odd) color else bar, Offset(0f, y - 1.5.dp.toPx()), Size(size.width * (v / max).toFloat().coerceIn(0.02f, 1f), 3.dp.toPx()))
                    val wx = size.width * (warm / max).toFloat().coerceIn(0f, 1f)
                    drawLine(st.warn, Offset(wx, 0f), Offset(wx, size.height), 1.5.dp.toPx())
                }
                Spacer(Modifier.width(10.dp))
                Text(Fmt.num(v, 0) + " °C", style = MaterialTheme.typography.titleSmall, modifier = Modifier.width(52.dp), textAlign = TextAlign.End)
            }
        }
    }
}

@Composable
private fun DetailsCard(d: HybridData, toyota: Boolean) {
    if (!toyota) {
        // druge znamke pošljejo le vrtljaje elektromotorja
        d.motorRpm?.let { SectionCard(title = stringResource(R.string.hyb_motor)) { KeyValue(stringResource(R.string.hyb_motor_rpm), Fmt.num(abs(it), 0) + " min⁻¹", detail = Detail.Hybrid(HybridValue.MOTOR_RPM)) } }
        return
    }
    if (d.motorRpm == null && d.motorTorque == null && d.voltageAfterBoost == null && d.fanPercent == null) return
    SectionCard(title = stringResource(R.string.hyb_details_title)) {
        MotorPower(d)
        d.motorRpm?.let { KeyValue(stringResource(R.string.hyb_motor_rpm), Fmt.num(it, 0) + " min⁻¹", detail = Detail.Hybrid(HybridValue.MOTOR_RPM)) }
        d.motorTorque?.let { KeyValue(stringResource(R.string.hyb_motor_torque), Fmt.num(it, 0) + " Nm", detail = Detail.Hybrid(HybridValue.MOTOR_TORQUE)) }
        if (d.voltageBeforeBoost != null && d.voltageAfterBoost != null) KeyValue(stringResource(R.string.hyb_boost),
            Fmt.num(d.voltageBeforeBoost, 0) + " → " + Fmt.num(d.voltageAfterBoost, 0) + " V", detail = Detail.Hybrid(HybridValue.BOOST_V))
        d.genRpm?.let { KeyValue(stringResource(R.string.hyb_gen_rpm), Fmt.num(it, 0) + " min⁻¹", detail = Detail.Hybrid(HybridValue.GEN_RPM)) }
        d.genTorque?.let { KeyValue(stringResource(R.string.hyb_gen_torque), Fmt.num(it, 0) + " Nm", detail = Detail.Hybrid(HybridValue.GEN_TORQUE)) }
        d.fanPercent?.let { KeyValue(stringResource(R.string.hyb_fan), Fmt.num(it, 0) + " %", detail = Detail.Hybrid(HybridValue.FAN)) }
        if (d.motorKw != null) Text(stringResource(R.string.hyb_motor_power_help), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Notranja upornost posameznih blokov, kot jo izračuna krmilnik v avtu (starejši hibridi Toyota / Lexus, FS-TOY-11). */
@Composable
private fun ResistanceCard(d: HybridData) {
    val r = d.blockResistance
    if (r.size < 4) return
    val st = LocalStatus.current
    val typical = r.sorted()[r.size / 2]
    val top = r.max()
    SectionCard(title = stringResource(R.string.hyb_block_r_title)) {
        r.forEachIndexed { i, v ->
            // izstopa le blok, ki je občutno nad ostalimi istega avta – splošna meja ni objavljena
            val odd = v >= typical * 1.5 && v - typical >= 8
            Row(Modifier.padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.hyb_block_n, i + 1), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.width(72.dp))
                val color = if (odd) st.warn else MaterialTheme.colorScheme.primary
                Canvas(Modifier.weight(1f).height(8.dp)) { drawRect(color, Offset.Zero, Size(size.width * (v / top).toFloat(), size.height)) }
                Text((if (odd) "▲ " else "") + Fmt.num(v, 0) + " mΩ", style = MaterialTheme.typography.titleSmall, color = if (odd) st.warn else Color.Unspecified,
                    modifier = Modifier.width(84.dp), textAlign = TextAlign.End)
            }
        }
        Text(stringResource(R.string.hyb_block_r_help), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
