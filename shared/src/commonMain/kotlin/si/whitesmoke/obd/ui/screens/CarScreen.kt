package si.whitesmoke.obd.ui.screens

import si.whitesmoke.obd.ui.components.LocalDetails
import si.whitesmoke.obd.ui.components.Detail
import si.whitesmoke.obd.obd.car.CarExplain
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import si.whitesmoke.obd.AppServices
import si.whitesmoke.obd.data.FuelType
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.stringResource
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.obd.car.CarChecks
import si.whitesmoke.obd.obd.car.CarData
import si.whitesmoke.obd.obd.car.CarFamily
import si.whitesmoke.obd.obd.car.CarSection
import si.whitesmoke.obd.obd.car.CarItem
import si.whitesmoke.obd.obd.car.Odometer
import si.whitesmoke.obd.sim.DemoCar
import si.whitesmoke.obd.ui.components.Basis
import si.whitesmoke.obd.ui.components.Button
import si.whitesmoke.obd.ui.components.DevReportButton
import si.whitesmoke.obd.ui.components.Fmt
import si.whitesmoke.obd.ui.components.KeyValue
import si.whitesmoke.obd.ui.components.LocalVehicle
import si.whitesmoke.obd.ui.components.Notice
import si.whitesmoke.obd.ui.components.NoticeKind
import si.whitesmoke.obd.ui.components.SectionCard
import si.whitesmoke.obd.ui.components.AppIcons
import si.whitesmoke.obd.ui.theme.LocalStatus
import si.whitesmoke.obd.ui.theme.Overline

/** Znamka za podatke krmilnikov: VIN, sicer profil vozila. Sporoči jo tudi plasti OBD. */
@Composable
fun rememberCarFamily(app: AppServices): CarFamily? {
    val state by app.obd.state.collectAsStateWithLifecycle()
    val vin by app.obd.vehicle.collectAsStateWithLifecycle()
    val vehicle = LocalVehicle.current
    val family = if ((state as? ConnectionState.Connected)?.demo == true && app.obd.demoCar == DemoCar.MIXED) CarFamily.FORD else CarFamily.of(vin?.make) ?: CarFamily.of(vehicle?.make)
    DisposableEffect(family) { app.obd.setCarFamily(family); onDispose { } }
    rememberRawFamily(app)
    return family
}

/** Zaslon se ponudi šele, ko je vozilo poslalo vsaj eno vrednost (FS-UI-15). */
fun CarData?.usable(family: CarFamily?): Boolean = this != null && this.family == family && !silent && (seen.isNotEmpty() || odometers.isNotEmpty())

internal fun CarItem.show(v: Double) = Fmt.num(v, decimals) + if (unit.isEmpty()) "" else " $unit"

internal val CarSection.title get() = when (this) {
    CarSection.WHEELS -> R.string.sec_wheels
    CarSection.SERVICE -> R.string.sec_service
    CarSection.ENGINE -> R.string.sec_engine
    CarSection.GEARBOX -> R.string.sec_gearbox
    CarSection.AUX -> R.string.sec_aux
    CarSection.CLIMATE -> R.string.sec_climate
}
internal val CarSection.icon get() = when (this) {
    CarSection.WHEELS -> AppIcons.Wheel
    CarSection.SERVICE -> AppIcons.Road
    CarSection.ENGINE -> AppIcons.Engine
    CarSection.GEARBOX -> AppIcons.Gears
    CarSection.AUX -> AppIcons.CarBattery
    CarSection.CLIMATE -> AppIcons.Snowflake
}
internal val CarSection.Verdict.word get() = when (this) {
    CarSection.Verdict.OK -> R.string.sec_ok
    CarSection.Verdict.MATCH -> R.string.sec_match
    CarSection.Verdict.LOW_TYRE -> R.string.sec_low
    CarSection.Verdict.KM_DIFFER -> R.string.sec_differ
    CarSection.Verdict.OIL_SOON -> R.string.sec_oil
    CarSection.Verdict.BATTERY_LOW -> R.string.sec_battery
}

/** koliko vrstic pokaže odprt sklop na prvi strani; vse ostalo je en dotik stran */
private const val HOME_ROWS = 8

/** povzetek sklopa: le počasni podatki, ki jih ni treba brati ves čas */
internal fun CarSection.brief(d: CarData) = first.filter { it in d.seen && !it.fast && !(this == CarSection.WHEELS) }.take(2)

/**
 * Šest sklopov s podatki krmilnikov (FS-KRM-08): ikona, povzetek v eni vrstici in ocena z besedo; dotik odpre vrstice.
 * Sklop s težavo je prvi in odprt. [onAll] = prva stran (kratek seznam in gumb do vseh); null = zaslon z vsem.
 */
@Composable
fun CarSections(app: AppServices, onAll: (() -> Unit)?, first: CarSection? = null) {
    val data by app.obd.car.collectAsStateWithLifecycle()
    val values by app.obd.values.collectAsStateWithLifecycle()
    val d = data ?: return
    val km = CarChecks.all(d, values[CarChecks.ODOMETER_PID]?.value)
    // električno vozilo motorja z izpuhom nima, tudi če bi se kak zapis po naključju ujemal
    val electric = rememberFuel(app) == FuelType.ELECTRIC
    // sklop, ki ga je uporabnik odprl s ploščico, je prvi
    val list = CarSection.ordered(d, km).filter { !(electric && it == CarSection.ENGINE) }.sortedByDescending { it == first }
    if (list.isEmpty()) return
    // »+IME« odprl uporabnik, »-IME« zaprl; brez zapisa je odprt sklop s težavo
    var choice by rememberSaveable(first) { mutableStateOf(first?.let { "+" + it.name } ?: "") }
    fun open(s: CarSection) = if ("+" + s.name in choice) true else if ("-" + s.name in choice) false else s.verdict(d, km)?.problem == true
    val focus = if (onAll == null) emptySet() else list.flatMap { s -> s.brief(d) + if (open(s)) s.items(d).take(if (s == CarSection.WHEELS) 2 * HOME_ROWS else HOME_ROWS) else emptyList() }.toSet()
    DisposableEffect(focus) {
        app.obd.setCarFocus("sections", focus)
        onDispose { app.obd.setCarFocus("sections", emptySet()) }
    }
    SectionCard(title = stringResource(R.string.sec_title), aside = stringResource(R.string.sec_tap), flush = true) {
        Column {
            list.forEach { s ->
                val shown = open(s)
                SectionHead(s, d, km, shown) { choice = choice.replace("+" + s.name, "").replace("-" + s.name, "") + (if (shown) "-" else "+") + s.name }
                if (shown) Column(Modifier.background(MaterialTheme.colorScheme.background.copy(alpha = 0.5f))) { SectionRows(s, d, km, onAll == null) }
            }
            if (onAll != null) Row(Modifier.fillMaxWidth().topLine().padding(start = 16.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.hyb_experimental_title), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                TextButton(onClick = onAll) { Text(stringResource(R.string.sec_all)); Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null) }
            }
        }
    }
}

@Composable
private fun Modifier.topLine(): Modifier {
    val c = MaterialTheme.colorScheme.outlineVariant
    return drawBehind { drawLine(c, Offset(0f, 0f), Offset(size.width, 0f), 1.dp.toPx()) }
}

/** Povzetek sklopa v eni vrstici. */
@Composable
internal fun CarSection.summary(d: CarData, km: List<Odometer>): String {
    val s = this
    val parts = when (s) {
        CarSection.WHEELS -> CarItem.PRESSURES.mapNotNull { d.values[it] }.takeIf { it.isNotEmpty() }?.let { p -> listOf(p.joinToString(" · ") { Fmt.num(it, 1) } + " bar") }.orEmpty()
        CarSection.SERVICE -> listOfNotNull(CarChecks.mileage(km).referenceKm?.let { Fmt.num(it, 0) + " km" }, d.values[CarItem.OIL_LIFE]?.let { stringResource(R.string.pic_oil) + " " + Fmt.num(it, 0) + " %" })
        CarSection.ENGINE -> listOfNotNull(d.values[CarItem.DPF_SOOT]?.let { stringResource(R.string.pic_soot) + " " + Fmt.num(it, 0) + " %" })
        CarSection.CLIMATE -> listOfNotNull(d.values[CarItem.CABIN_T]?.let { stringResource(R.string.pic_cabin) + " " + CarItem.CABIN_T.show(it) }, d.values[CarItem.OUT_T]?.let { stringResource(R.string.pic_outside) + " " + Fmt.num(it, 0) + " °C" })
        else -> s.brief(d).mapNotNull { i -> d.values[i]?.let { i.show(it) } }
    }
    return parts.joinToString(" · ").ifEmpty { stringResource(R.string.sec_count, s.items(d).size) }
}

@Composable
private fun SectionHead(s: CarSection, d: CarData, km: List<Odometer>, open: Boolean, onClick: () -> Unit) {
    val st = LocalStatus.current
    val verdict = s.verdict(d, km)
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val sub = s.summary(d, km)
    Row(
        Modifier.fillMaxWidth().topLine().clickable(role = Role.Button, onClick = onClick).padding(horizontal = 16.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(s.icon, null, Modifier.size(24.dp), tint = MaterialTheme.colorScheme.primary)
        Column(Modifier.weight(1f)) {
            Text(stringResource(s.title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(sub, style = MaterialTheme.typography.bodySmall, color = muted)
        }
        if (verdict != null) Row(verticalAlignment = Alignment.CenterVertically) {
            val c = if (verdict.problem) (if (verdict == CarSection.Verdict.LOW_TYRE) st.danger else st.warn) else st.ok
            Icon(if (verdict.problem) Icons.Filled.Warning else Icons.Filled.Check, null, Modifier.size(16.dp), tint = c)
            Text(" " + stringResource(verdict.word), style = MaterialTheme.typography.labelLarge, color = c, fontWeight = FontWeight.Bold)
        }
        Icon(if (open) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown, null, tint = muted)
    }
}

@Composable
private fun DataRow(label: String, value: String, color: Color = MaterialTheme.colorScheme.onSurface, onClick: (() -> Unit)? = null) = Row(
    Modifier.fillMaxWidth().topLine().then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier).padding(start = 52.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
) {
    Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
    Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = color)
}

@Composable
private fun SectionRows(s: CarSection, d: CarData, km: List<Odometer>, full: Boolean) {
    val low = CarChecks.lowTyres(d.values)
    val open = LocalDetails.current
    val side = Modifier.padding(start = 52.dp, end = 16.dp, top = 8.dp, bottom = 8.dp)
    if (s == CarSection.SERVICE) {
        val kmText = stringResource(R.string.car_km_note)
        km.forEach { o -> DataRow(o.source.get(), Fmt.num(o.km, 0) + " km") { open(Detail.Other(o.source.get(), CarExplain.of(CarItem.ODO).get(), kmText, word = { Fmt.num(o.km, 0) + " km" })) } }
        val m = CarChecks.mileage(km)
        when (m.state) {
            CarChecks.Mileage.DIFFERENT -> Column(side) { Notice(stringResource(R.string.car_km_diff_text, Fmt.num(m.differenceKm, 0)), NoticeKind.WARN, stringResource(R.string.car_km_diff)) }
            CarChecks.Mileage.UNITS -> Column(side) { Notice(stringResource(R.string.car_km_units), NoticeKind.INFO) }
            CarChecks.Mileage.ONE -> if (full) Text(stringResource(R.string.car_km_one), side, style = MaterialTheme.typography.bodySmall)
            else -> {}
        }
        if (full && km.isNotEmpty()) Text(stringResource(R.string.car_km_note), side, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (full) CarChecks.averageSpeed(m.referenceKm.takeIf { m.state == CarChecks.Mileage.MATCH || m.state == CarChecks.Mileage.ONE }, d.values[CarItem.HOURS])?.let {
            Column(side) { KeyValue(stringResource(R.string.car_avg_speed), Fmt.num(it, 0) + " km/h", Basis.LIFETIME_SPEED) }
        }
    }
    val all = s.items(d)
    // temperatura pnevmatike in hitrost kolesa sta v isti vrstici kot tlak
    val extra = CarItem.PRESSURES.withIndex().filter { it.value in all }.associate { it.value to listOf(CarItem.TYRE_TEMPS[it.index], CarItem.WHEELS[it.index]) }
    val joined = extra.values.flatten()
    val items = all.filter { it !in joined }
    @Composable fun row(i: CarItem) {
        val v = d.values[i]?.let { i.show(it) } ?: "–"
        val t = extra[i].orEmpty().mapNotNull { x -> d.values[x]?.let { " · " + x.show(it) } }.joinToString("")
        val name = if (i in CarItem.PRESSURES || i in CarItem.WHEELS) stringResource(wheelName(i)) else i.label.get()
        DataRow(name, (if (i in low) "↓ " else "") + v + t, if (i in low) LocalStatus.current.danger else MaterialTheme.colorScheme.onSurface) { open(Detail.Car(i)) }
    }
    if (!full) items.take(HOME_ROWS).forEach { row(it) }
    else s.groups.forEach { g ->
        val l = items.filter { it.group == g }
        if (l.isNotEmpty()) {
            if (s.groups.size > 1) Text(g.label.get().uppercase(), side, style = Overline, color = MaterialTheme.colorScheme.onSurfaceVariant)
            l.forEach { row(it) }
        }
    }
    if (d.sideUnsure && s == CarSection.WHEELS) Text(stringResource(R.string.car_tyre_side), side, style = MaterialTheme.typography.bodySmall)
}

/** Za servisno knjižico: olje, servis in filter delcev, kot jih šteje avto. */
@Composable
fun CarServiceCard(app: AppServices) {
    val d = app.obd.car.collectAsStateWithLifecycle().value ?: return
    val items = listOf(CarItem.OIL_LIFE, CarItem.OIL_KM, CarItem.SERV_KM, CarItem.DPF_SOOT, CarItem.DPF_KM).filter { it in d.values }
    if (items.isEmpty()) return
    SectionCard(title = stringResource(R.string.car_from_car)) { items.forEach { KeyValue(it.group.label.get() + " – " + it.label.get().lowercase(), it.show(d.values.getValue(it))) } }
}

/** Podatki več krmilnikov (FS-KRM-03). Celoten nabor se bere le, dokler je zaslon odprt; česar avto ne pošlje, ni na zaslonu. */
@Composable
fun CarScreen(app: AppServices, first: CarSection? = null, onAll: () -> Unit) {
    val state by app.obd.state.collectAsStateWithLifecycle()
    val data by app.obd.car.collectAsStateWithLifecycle()
    val vin by app.obd.vehicle.collectAsStateWithLifecycle()
    val connected = state is ConnectionState.Connected
    val make = vin?.make ?: LocalVehicle.current?.make
    val family = rememberCarFamily(app)
    DisposableEffect(family, connected) {
        app.obd.setCarDemand(true)
        onDispose { app.obd.setCarDemand(false) }
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (!connected) { Text(stringResource(R.string.health_connect_first)); return@Column }
        if (!app.obd.canReadBody) { Notice(stringResource(R.string.car_not_can), NoticeKind.WARN); return@Column }
        val d = data?.takeIf { it.family == family }
        when {
            family == null -> Notice(if (make == null) stringResource(R.string.car_unknown_make) else stringResource(R.string.car_no_make, make), NoticeKind.WARN)
            d == null -> { Text(stringResource(R.string.body_waiting)); LinearProgressIndicator(Modifier.fillMaxWidth()) }
            d.silent -> {
                Notice(stringResource(R.string.body_silent, family.label), NoticeKind.WARN)
                Button(onClick = { app.obd.resetCar() }) { Text(stringResource(R.string.body_retry)) }
            }
            else -> {
                if (d.searching) { Text(stringResource(R.string.car_searching), style = MaterialTheme.typography.bodySmall); LinearProgressIndicator(Modifier.fillMaxWidth()) }
                CarSections(app, null, first)
                Text(stringResource(R.string.car_missing_text), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        AllDataCard(app, onAll)
        Notice(stringResource(R.string.car_experimental), NoticeKind.INFO, stringResource(R.string.hyb_experimental_title))
        if (family != null) SectionCard(title = stringResource(R.string.hyb_capture)) {
            Text(stringResource(R.string.car_report_text), style = MaterialTheme.typography.bodySmall)
            DevReportButton(app, "Control unit data report", enabled = true) { app.obd.captureCar(it) }
        }
    }
}
