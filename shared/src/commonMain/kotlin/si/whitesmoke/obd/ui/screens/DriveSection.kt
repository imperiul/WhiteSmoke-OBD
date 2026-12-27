package si.whitesmoke.obd.ui.screens

import si.whitesmoke.obd.ui.components.PicPart
import si.whitesmoke.obd.ui.components.PicTap
import si.whitesmoke.obd.ui.components.HybridValue
import si.whitesmoke.obd.ui.components.Detail
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import si.whitesmoke.obd.AppServices
import si.whitesmoke.obd.data.FuelType
import si.whitesmoke.obd.data.SpecFromCar
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.stringResource
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.obd.LiveValue
import si.whitesmoke.obd.health.WarmUp
import si.whitesmoke.obd.obd.car.CarChecks
import si.whitesmoke.obd.obd.car.CarData
import si.whitesmoke.obd.obd.car.CarItem
import si.whitesmoke.obd.obd.pid.PidCatalog
import si.whitesmoke.obd.obd.pid.PidKeys
import si.whitesmoke.obd.obd.toyota.HybridData
import si.whitesmoke.obd.obd.toyota.HybridFlow
import si.whitesmoke.obd.ui.components.ChassisParts
import si.whitesmoke.obd.ui.components.CombustionDiagram
import si.whitesmoke.obd.ui.components.CombustionParts
import si.whitesmoke.obd.ui.components.ElectricDiagram
import si.whitesmoke.obd.ui.components.Fmt
import si.whitesmoke.obd.ui.components.Heat
import si.whitesmoke.obd.ui.components.HeatDiagram
import si.whitesmoke.obd.ui.components.HeatParts
import si.whitesmoke.obd.ui.components.HybridDiagram
import si.whitesmoke.obd.ui.components.LocalVehicle
import si.whitesmoke.obd.ui.components.ModeTitle
import si.whitesmoke.obd.ui.components.Notice
import si.whitesmoke.obd.ui.components.NoticeKind
import si.whitesmoke.obd.ui.components.SectionCard
import si.whitesmoke.obd.ui.components.ValueState
import si.whitesmoke.obd.ui.components.ViewPicker
import si.whitesmoke.obd.ui.components.WheelLabels
import si.whitesmoke.obd.ui.components.WheelsDiagram
import si.whitesmoke.obd.ui.components.valueState
import si.whitesmoke.obd.ui.theme.Overline

/** PID-i sheme motorja z notranjim izgorevanjem (berejo se le, če jih vozilo podpira) */
private val CombustionKeys = listOf(PidKeys.RPM, PidKeys.SPEED, PidKeys.ENGINE_LOAD, 0x0B, 0x33, 0x2F, 0x3C, PidKeys.sub(0x7A, 0), PidKeys.ADAPTER_VOLTAGE)

/** Pogledi iste slike avta (FS-DSH-19); pogled brez podatkov se ne ponudi. */
private enum class CarView(val label: Int) { OVERVIEW(R.string.view_overview), WHEELS(R.string.view_wheels), TEMPS(R.string.view_temps) }

/** Kar je skupno vsem karticam s sliko avta: izbira pogleda, vrednosti ob kolesih in opozorilo pod risbo. */
class PictureFrame(val wheels: WheelLabels? = null, val wheelDetails: List<Detail?> = emptyList(), val picker: @Composable () -> Unit = {}, val alert: @Composable () -> Unit = {})

@Composable
internal fun PictureCard(frame: PictureFrame, title: String, modifier: Modifier = Modifier, aside: String? = null, content: @Composable ColumnScope.() -> Unit) = SectionCard(modifier) {
    frame.picker()
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(title.uppercase(), style = Overline, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
        if (aside != null) Text(aside, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    content()
    frame.alert()
}

private val WheelSpeeds = CarItem.WHEELS.toSet()
private val HeatItems = CarItem.TYRE_TEMPS.toSet() + setOf(CarItem.OIL_T, CarItem.OIL_SUMP, CarItem.GEAR_T, CarItem.CLU_T, CarItem.CLU1_T, CarItem.EGT, CarItem.EGT_1, CarItem.DPF_TI, CarItem.CAT_T1,
    CarItem.CHARGE_T, CarItem.CABIN_T, CarItem.OUT_T, CarItem.HV_T, CarItem.MOT_T, CarItem.INV_T)
private val HeatPids = listOf(PidKeys.COOLANT, 0x5C, PidKeys.sub(0x78, 0), 0x3C, 0x46, 0x0F)

/**
 * Slika vozila in pogona na prvi strani (FS-DSH-16, -19): vedno prikazana, v vseh treh videzih (zahteva lastnika
 * 24. 12. 2026). Brez povezave ali podatka ostane risba s črticami namesto številk.
 */
@Composable
fun DriveSection(app: AppServices, goHybrid: () -> Unit) {
    val state by app.obd.state.collectAsStateWithLifecycle()
    val supported by app.obd.supported.collectAsStateWithLifecycle()
    val unavailable by app.obd.unavailable.collectAsStateWithLifecycle()
    val battery by app.obd.hybrid.collectAsStateWithLifecycle()
    val car by app.obd.car.collectAsStateWithLifecycle()
    val hv = rememberHvChoice(app)
    val fuel = rememberFuel(app, LocalVehicle.current)
    val connected = state is ConnectionState.Connected
    val electric = fuel == FuelType.ELECTRIC || hv?.electric == true
    if (!connected) {
        if (electric || hv != null || fuel == FuelType.HYBRID) IdleDrive(electric, false, PictureFrame()) else CombustionCard(app, false, fuel == FuelType.DIESEL, PictureFrame(), null)
        return
    }
    val d = car
    val seen = d?.seen.orEmpty()
    val heatPids = HeatPids.filter { supported.isNotEmpty() && PidCatalog.available(it, supported, unavailable) }.toSet()
    val hvTemps = battery?.takeIf { it.responding }?.let { listOfNotNull(it.hottest, it.motorT, it.motorInverterT) }.orEmpty()
    val views = CarView.entries.filter { v ->
        when (v) {
            CarView.OVERVIEW -> true
            CarView.WHEELS -> seen.any { it in WheelSpeeds || it.pressure || it == CarItem.STEER || it == CarItem.BRK_P || it == CarItem.BRK_POS }
            CarView.TEMPS -> heatPids.size + seen.count { it in HeatItems } + hvTemps.size >= 2
        }
    }
    var chosen by rememberSaveable { mutableStateOf(CarView.OVERVIEW.name) }
    val view = views.firstOrNull { it.name == chosen } ?: CarView.OVERVIEW
    // bere se le, kar je v izbranem pogledu
    DisposableEffect(view) {
        app.obd.setCarFocus("picture", CarItem.PRESSURES.toSet() + when (view) {
            CarView.OVERVIEW -> setOf(CarItem.GEAR, CarItem.DPF_SOOT)
            CarView.WHEELS -> CarItem.TYRE_TEMPS + WheelSpeeds + setOf(CarItem.STEER, CarItem.BRK_P, CarItem.BRK_POS)
            CarView.TEMPS -> HeatItems
        })
        onDispose { app.obd.setCarFocus("picture", emptySet()) }
    }
    val low = d?.let { CarChecks.lowTyres(it.values) }.orEmpty()
    fun labels(items: List<CarItem>, unit: String, second: List<String?> = emptyList(), marked: Boolean = true) = d?.let { x ->
        items.map { i -> x.values[i]?.let { Fmt.num(it, i.decimals) } }.takeIf { l -> l.any { it != null } }?.let { WheelLabels(it, unit, CarItem.PRESSURES.map { p -> marked && p in low }, second) }
    }
    val picker: @Composable () -> Unit = {
        if (views.size > 1) ViewPicker(views.map { stringResource(it.label) }, views.indexOf(view)) { chosen = views[it].name }
    }
    val alert: @Composable () -> Unit = { if (d != null && low.isNotEmpty()) TyreAlert(d, low) }
    fun taps(items: List<CarItem>) = items.map { i -> i.takeIf { it in seen }?.let { Detail.Car(it) } }
    val frame = PictureFrame(labels(CarItem.PRESSURES, "bar"), taps(CarItem.PRESSURES), picker, alert)
    when (view) {
        CarView.WHEELS -> {
            WheelsCard(app, d!!, labels(CarItem.PRESSURES, "bar", CarItem.TYRE_TEMPS.map { t -> d.values[t]?.let { Fmt.num(it, 0) + " °C" } }), frame)
            return
        }
        CarView.TEMPS -> {
            HeatCard(app, d, battery?.takeIf { it.responding }, heatPids, hv != null, fuel, labels(CarItem.TYRE_TEMPS, "°C", marked = false), frame)
            return
        }
        CarView.OVERVIEW -> {}
    }
    val readable = hv != null && app.obd.canReadHybrid && battery?.silent != true
    if (hv != null) HybridMiniCard(app, hv, goHybrid, frame)
    when {
        // napredni podatki se še berejo: risba brez številk, dokler se krmilnik ne oglasi
        readable -> if (battery?.responding != true) IdleDrive(electric, true, frame)
        // brez naprednih podatkov povemo, zakaj je pri električnem vozilu malo vrednosti
        electric -> { IdleDrive(true, true, frame); SectionCard { Text(stringResource(R.string.ev_notice), style = MaterialTheme.typography.bodySmall) } }
        supported.isEmpty() || PidKeys.RPM in supported -> CombustionCard(app, true, fuel == FuelType.DIESEL, frame, d)
        low.isNotEmpty() -> SectionCard { alert() }
    }
}

/** Nizek tlak pod risbo: katero kolo, koliko in kaj storiti. */
@Composable
private fun TyreAlert(d: CarData, low: List<CarItem>) {
    val names = low.map { stringResource(wheelName(it)) }.joinToString(", ")
    val text = stringResource(R.string.wheel_low_text, low.joinToString(" · ") { Fmt.num(d.values.getValue(it), 1) })
    val rear = d.sideUnsure && (CarItem.TP_RL in low || CarItem.TP_RR in low)
    Notice(text + if (rear) " " + stringResource(R.string.car_tyre_side) else "", NoticeKind.DANGER, stringResource(R.string.wheel_low, names))
}

internal fun wheelName(i: CarItem): Int = when (i) {
    CarItem.TP_FL, CarItem.WS_FL, CarItem.TT_FL -> R.string.wheel_fl
    CarItem.TP_FR, CarItem.WS_FR, CarItem.TT_FR -> R.string.wheel_fr
    CarItem.TP_RL, CarItem.WS_RL, CarItem.TT_RL -> R.string.wheel_rl
    else -> R.string.wheel_rr
}

@Composable
private fun WheelsCard(app: AppServices, d: CarData, wheels: WheelLabels?, frame: PictureFrame) {
    val values by app.obd.values.collectAsStateWithLifecycle()
    DisposableEffect(Unit) {
        app.obd.setDemand("picture", setOf(PidKeys.SPEED))
        onDispose { app.obd.setDemand("picture", emptySet()) }
    }
    PictureCard(frame, stringResource(R.string.view_wheels), aside = stringResource(R.string.state_live)) {
        ModeTitle(stringResource(R.string.sec_wheels), values[PidKeys.SPEED]?.value?.let { Fmt.num(it, 0) + " km/h" })
        val brake = d.values[CarItem.BRK_P]?.let { Fmt.num(it.coerceAtLeast(0.0), 0) to "bar" } ?: d.values[CarItem.BRK_POS]?.let { Fmt.num(it, 0) to "%" }
        WheelsDiagram(ChassisParts(CarItem.WHEELS.map { d.values[it] }, d.values[CarItem.STEER], brake), wheels, stringResource(R.string.sec_wheels), tap = PicTap(
            listOfNotNull(CarItem.STEER.takeIf { it in d.values }?.let { PicPart.STEERING to Detail.Car(it) },
                (if (CarItem.BRK_P in d.values) CarItem.BRK_P else CarItem.BRK_POS.takeIf { it in d.values })?.let { PicPart.BRAKES to Detail.Car(it) }).toMap(),
            // kolo brez tlaka pokaže svojo hitrost
            CarItem.PRESSURES.mapIndexed { i, p -> (if (p in d.seen) p else CarItem.WHEELS[i].takeIf { it in d.seen })?.let { Detail.Car(it) } }))
    }
}

/** Temperature na svojih mestih. Barvo stanja dobijo le vrednosti, za katere poznamo običajno območje. */
@Composable
private fun HeatCard(app: AppServices, d: CarData?, hybrid: HybridData?, pids: Set<Int>, hv: Boolean, fuel: FuelType, wheels: WheelLabels?, frame: PictureFrame) {
    val values by app.obd.values.collectAsStateWithLifecycle()
    DisposableEffect(pids, hv) {
        app.obd.setDemand("picture", pids + PidKeys.RPM)
        if (hv) app.obd.setHybridDemand("picture", true)
        onDispose { app.obd.setDemand("picture", emptySet()); app.obd.setHybridDemand("picture", false) }
    }
    val on = (values[PidKeys.RPM]?.value ?: 0.0) > 400
    fun pid(k: Int) = values[k]?.value?.takeIf { k in pids }
    fun car(vararg i: CarItem) = i.firstNotNullOfOrNull { d?.values?.get(it) }
    /** podrobnosti istega vira, iz katerega je prikazana številka */
    fun from(vararg i: CarItem): Detail? = i.firstOrNull { d?.values?.containsKey(it) == true }?.let { Detail.Car(it) }
    fun src(k: Int): Detail? = if (pid(k) != null) Detail.pid(k) else null
    val states = mutableListOf<ValueState>()
    @Composable fun judged(label: Int, key: Int, v: Double?, detail: Detail?, judge: Boolean = true): Heat? {
        if (v == null) return null
        val s = PidCatalog[key]?.takeIf { judge }?.let { valueState(it, v, on) }?.takeIf { it.icon != null }
        if (s != null) states += s
        return Heat(stringResource(label), v, s?.color, detail = detail)
    }
    @Composable fun plain(label: Int, v: Double?, detail: Detail?, decimals: Int = 0) = v?.let { Heat(stringResource(label), it, decimals = decimals, detail = detail) }
    val oil = pid(0x5C) ?: car(CarItem.OIL_T, CarItem.OIL_SUMP)
    val coolant = pid(PidKeys.COOLANT)
    val egt = pid(PidKeys.sub(0x78, 0))
    val parts = HeatParts(
        coolant = judged(R.string.pic_coolant, PidKeys.COOLANT, coolant, src(PidKeys.COOLANT)),
        oil = judged(R.string.pic_oil, 0x5C, oil, src(0x5C) ?: from(CarItem.OIL_T, CarItem.OIL_SUMP)),
        gearbox = plain(R.string.drv_gearbox, car(CarItem.GEAR_T, CarItem.CLU_T, CarItem.CLU1_T), from(CarItem.GEAR_T, CarItem.CLU_T, CarItem.CLU1_T)),
        exhaust = plain(R.string.pic_exhaust, egt ?: pid(0x3C) ?: car(CarItem.EGT, CarItem.EGT_1, CarItem.DPF_TI, CarItem.CAT_T1),
            src(PidKeys.sub(0x78, 0)) ?: src(0x3C) ?: from(CarItem.EGT, CarItem.EGT_1, CarItem.DPF_TI, CarItem.CAT_T1)),
        air = car(CarItem.CHARGE_T)?.let { plain(R.string.pic_charge_air, it, Detail.Car(CarItem.CHARGE_T)) } ?: plain(R.string.pic_intake_air, pid(0x0F), src(0x0F)),
        cabin = plain(R.string.pic_cabin, car(CarItem.CABIN_T), Detail.Car(CarItem.CABIN_T), 1),
        outside = plain(R.string.pic_outside, pid(0x46) ?: car(CarItem.OUT_T), src(0x46) ?: Detail.Car(CarItem.OUT_T)),
        battery = plain(R.string.drv_hv, hybrid?.hottest ?: car(CarItem.HV_T), if (hybrid?.hottest != null) Detail.Hybrid(HybridValue.BATTERY_T) else Detail.Car(CarItem.HV_T)),
        motor = plain(R.string.hyb_motor, hybrid?.motorT ?: car(CarItem.MOT_T), if (hybrid?.motorT != null) Detail.Hybrid(HybridValue.MOTOR_T) else Detail.Car(CarItem.MOT_T)),
        inverter = plain(R.string.drv_inverter, hybrid?.motorInverterT ?: car(CarItem.INV_T), if (hybrid?.motorInverterT != null) Detail.Hybrid(HybridValue.INV_MOTOR_T) else Detail.Car(CarItem.INV_T)),
    )
    val warm = WarmUp.of(oil, coolant, fuel)
    val title = stringResource(when (warm?.phase) {
        WarmUp.Phase.COLD -> R.string.warm_cold
        WarmUp.Phase.WARMING -> R.string.warm_warming
        WarmUp.Phase.READY -> R.string.warm_ready
        null -> R.string.pic_temps_none
    })
    PictureCard(frame, stringResource(R.string.view_temps), aside = stringResource(R.string.state_live)) {
        ModeTitle(title, null)
        HeatDiagram(parts, wheels, tap = PicTap(wheels = CarItem.TYRE_TEMPS.map { i -> i.takeIf { d?.values?.containsKey(it) == true }?.let { Detail.Car(it) } }))
        val legend = states.distinctBy { it.label }
        if (legend.isNotEmpty()) FlowRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            legend.forEach { s ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    s.icon?.let { Icon(it, null, Modifier.size(15.dp), tint = s.color) }
                    Text(" " + s.label, style = MaterialTheme.typography.labelMedium, color = s.color)
                }
            }
        }
    }
}

/** Risba hibrida ali električnega vozila brez podatkov. */
@Composable
private fun IdleDrive(electric: Boolean, connected: Boolean, frame: PictureFrame) {
    val d = HybridData()
    PictureCard(frame, stringResource(if (electric) R.string.ev_title else R.string.hyb_title)) {
        // brez podatkov se stanja vozila ne trdi
        ModeTitle(stringResource(if (connected) R.string.no_value_yet else R.string.dash_empty_title), null)
        if (electric) ElectricDiagram(d, HybridFlow.electric(d, null), false, null, frame.wheels) else HybridDiagram(d, HybridFlow.mode(d, null, null), null, null, wheels = frame.wheels)
    }
}

/** Razdelek »Motor in pogon«: shema v obrisu avta z živimi vrednostmi. */
@Composable
private fun CombustionCard(app: AppServices, connected: Boolean, diesel: Boolean, frame: PictureFrame, car: CarData?) {
    val supported by app.obd.supported.collectAsStateWithLifecycle()
    val unavailable by app.obd.unavailable.collectAsStateWithLifecycle()
    val live by app.obd.values.collectAsStateWithLifecycle()
    // po prekinjeni povezavi stare številke niso več podatek
    val values = if (connected) live else emptyMap<Int, LiveValue>()
    val keys = if (connected) CombustionKeys.filter { PidCatalog.available(it, supported, unavailable) }.toSet() else emptySet()
    DisposableEffect(keys) {
        app.obd.setDemand("drive", keys)
        onDispose { app.obd.setDemand("drive", emptySet()) }
    }
    fun v(k: Int) = values[k]?.value?.takeIf { PidCatalog.available(k, supported, unavailable) }
    val rpm = v(PidKeys.RPM)
    val kmh = v(PidKeys.SPEED)
    val load = v(PidKeys.ENGINE_LOAD)
    val on = (rpm ?: 0.0) > 400
    val turbo = LocalVehicle.current?.spec?.turbo == true || supported.any { it in SpecFromCar.TURBO_PIDS }
    val boost = if (turbo) v(0x0B)?.let { ((it - (v(0x33) ?: 101.0)) / 100).coerceAtLeast(0.0) } else null
    val dpfKey = PidKeys.sub(0x7A, 0)
    val parts = CombustionParts(
        engineOn = on, moving = (kmh ?: 0.0) > 1, rpm = rpm, turbo = turbo, boostBar = boost,
        dpf = diesel && supported.isNotEmpty() && PidCatalog.available(dpfKey, supported, unavailable), dpfKpa = v(dpfKey), catC = v(0x3C),
        fuelPct = v(0x2F), volts = values[PidKeys.ADAPTER_VOLTAGE]?.value ?: v(0x42),
        gear = car?.values?.get(CarItem.GEAR)?.toInt()?.takeIf { it in 1..10 && (kmh ?: 0.0) > 2 }, sootPct = car?.values?.get(CarItem.DPF_SOOT),
    )
    val mode = stringResource(when {
        !connected -> R.string.dash_empty_title
        rpm == null -> R.string.no_value_yet
        !on -> R.string.state_engine_off
        (kmh ?: 0.0) < 2 -> R.string.drv_idle
        load != null && load < 12 -> R.string.drv_coast
        load != null && load > 60 -> R.string.drv_load
        else -> R.string.drv_drive
    }).replaceFirstChar { it.uppercase() }
    PictureCard(frame, stringResource(R.string.drv_ice_title), aside = if (connected) stringResource(R.string.state_live) else null) {
        ModeTitle(mode, kmh?.takeIf { on }?.let { Fmt.num(it, 0) + " km/h" + (load?.let { l -> " · " + Fmt.num(l, 0) + " %" } ?: "") })
        val tap = PicTap(listOfNotNull(
            (PicPart.ENGINE to PidKeys.RPM).takeIf { rpm != null }, (PicPart.TURBO to 0x0B).takeIf { boost != null }, (PicPart.FUEL to 0x2F).takeIf { parts.fuelPct != null },
            (PicPart.BATTERY_12V to PidKeys.ADAPTER_VOLTAGE).takeIf { parts.volts != null }, (PicPart.EXHAUST to if (parts.dpf && parts.dpfKpa != null) dpfKey else 0x3C).takeIf { parts.dpfKpa != null || parts.catC != null },
        ).mapNotNull { (p, k) -> Detail.pid(k)?.let { p to it } }.toMap() + listOfNotNull(
            parts.gear?.let { PicPart.GEARBOX to Detail.Car(CarItem.GEAR) }, parts.sootPct?.let { PicPart.EXHAUST to Detail.Car(CarItem.DPF_SOOT) }), frame.wheelDetails)
        CombustionDiagram(parts, frame.wheels, tap = tap)
    }
}
