package si.whitesmoke.obd.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import si.whitesmoke.obd.obd.car.CarSection
import si.whitesmoke.obd.obd.discover.DiscoveryData
import si.whitesmoke.obd.obd.pid.PidKeys
import si.whitesmoke.obd.ui.Tab
import si.whitesmoke.obd.ui.components.AppIcons
import si.whitesmoke.obd.ui.components.BatteryCard
import si.whitesmoke.obd.ui.components.Button
import si.whitesmoke.obd.ui.components.CombinedChartCard
import si.whitesmoke.obd.ui.components.Detail
import si.whitesmoke.obd.ui.components.Fmt
import si.whitesmoke.obd.ui.components.KeyValue
import si.whitesmoke.obd.ui.components.LocalVehicle
import si.whitesmoke.obd.ui.components.MenuGroup
import si.whitesmoke.obd.ui.components.MenuLine
import si.whitesmoke.obd.ui.components.MenuRow
import si.whitesmoke.obd.ui.components.Notice
import si.whitesmoke.obd.ui.components.NoticeKind
import si.whitesmoke.obd.ui.components.SectionCard
import si.whitesmoke.obd.ui.components.Segments
import si.whitesmoke.obd.ui.components.TorquePowerCard
import si.whitesmoke.obd.ui.components.TripCard
import si.whitesmoke.obd.ui.components.WindowPicker
import si.whitesmoke.obd.ui.components.rememberHasTorque
import si.whitesmoke.obd.ui.theme.LocalStatus

/** Koliko iskanja je opravljenega; null, dokler ne teče. */
internal val DiscoveryData.progress: String? get() = if (running && total > 0) "${done * 100 / total} %" else null

/** Podatki (FS-NVG-04): V živo, Iz avta, Grafi in Najdi – vse, kar avto pošilja, na enem zavihku. */
@Composable
fun DataScreen(app: AppServices, part: Int, setPart: (Int) -> Unit, open: Open) {
    val state by app.obd.state.collectAsStateWithLifecycle()
    // iskanje potrebuje vodilo CAN; pri avtu brez njega se ne ponudi (FS-UI-15)
    val find = state !is ConnectionState.Connected || app.obd.canReadBody
    val shown = if (part == 3 && !find) 0 else part
    Column(Modifier.fillMaxSize()) {
        Segments(listOfNotNull(0 to stringResource(R.string.nav_p_live), 1 to stringResource(R.string.nav_p_car), 2 to stringResource(R.string.nav_p_charts),
            (3 to stringResource(R.string.nav_p_find)).takeIf { find }), shown, setPart)
        when (shown) {
            0 -> SensorsScreen(app)
            1 -> FromCar(app, open) { setPart(3) }
            2 -> Charts(app)
            else -> DiscoveryScreen(app)
        }
    }
}

private class Tile(val icon: ImageVector, val title: String, val text: String, val problem: Boolean, val open: () -> Unit)

@Composable
private fun FromCar(app: AppServices, open: Open, find: () -> Unit) {
    val state by app.obd.state.collectAsStateWithLifecycle()
    val values by app.obd.values.collectAsStateWithLifecycle()
    val car by app.obd.car.collectAsStateWithLifecycle()
    val body by app.obd.body.collectAsStateWithLifecycle()
    val raw by app.obd.raw.collectAsStateWithLifecycle()
    val discovery by app.obd.discovery.collectAsStateWithLifecycle()
    val carFamily = rememberCarFamily(app)
    val bodyFamily = rememberBodyFamily(app)
    val rawFamily = rememberRawFamily(app)
    val hv = rememberHvChoice(app, LocalVehicle.current)
    val electric = rememberFuel(app) == FuelType.ELECTRIC
    val d = car?.takeIf { it.usable(carFamily) }
    val sections = d?.let { c -> CarSection.ordered(c, CarChecks.all(c, values[CarChecks.ODOMETER_PID]?.value)).filter { !(electric && it == CarSection.ENGINE) } }.orEmpty()
    val focus = d?.let { c -> sections.flatMap { it.brief(c) }.toSet() }.orEmpty()
    DisposableEffect(focus) {
        app.obd.setCarFocus("tiles", focus)
        app.obd.setDemand("tiles", setOf(PidKeys.ADAPTER_VOLTAGE))
        onDispose { app.obd.setCarFocus("tiles", emptySet()); app.obd.setDemand("tiles", emptySet()) }
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 12.dp).padding(bottom = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (state !is ConnectionState.Connected) {
            Text(stringResource(R.string.health_connect_first))
            Button(onClick = { open(Tab.CONNECTION, 0) }) { Text(stringResource(R.string.connect_adapter)) }
            return@Column
        }
        val tiles = buildList {
            if (hv != null) add(Tile(AppIcons.CarBattery, stringResource(if (hv.electric) R.string.ev_title else R.string.hyb_title), stringResource(R.string.nav_hybrid_text), false) { open(Tab.HYBRID, 0) })
            if (d != null) {
                val km = CarChecks.all(d, values[CarChecks.ODOMETER_PID]?.value)
                // akumulator 12 V ima eno samo ploščico (spodaj)
                sections.filter { it != CarSection.AUX }.forEach { s ->
                    val verdict = s.verdict(d, km)
                    add(Tile(s.icon, stringResource(s.title), (verdict?.takeIf { it.problem }?.let { stringResource(it.word) + " · " } ?: "") + s.summary(d, km), verdict?.problem == true) { open(Tab.CARDATA, s.ordinal + 1) })
                }
            }
            val b = body
            if (b != null && b.usable(bodyFamily)) add(Tile(AppIcons.Car, stringResource(R.string.body_title), stringResource(R.string.sec_count, b.values.size.toString()), false) { open(Tab.BODY, 0) })
            val low = d != null && CarSection.AUX.verdict(d, emptyList())?.problem == true
            add(Tile(AppIcons.CarBattery, stringResource(R.string.bat_title), (if (low) stringResource(R.string.sec_battery) + " · " else "") + (values[PidKeys.ADAPTER_VOLTAGE]?.let { Fmt.num(it.value, 1) + " V" } ?: "–"), low) { open(Tab.BATTERY, 0) })
        }
        tiles.chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { t -> TileCard(t, Modifier.weight(1f).fillMaxHeight()) }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        if (!app.obd.canReadBody) { Notice(stringResource(R.string.car_not_can), NoticeKind.INFO); return@Column }
        if (carFamily != null && car == null) { Text(stringResource(R.string.body_waiting), style = MaterialTheme.typography.bodySmall); LinearProgressIndicator(Modifier.fillMaxWidth()) }
        MenuGroup(stringResource(R.string.nav_everything)) {
            if (rawFamily != null) {
                val n = raw?.takeIf { it.family == rawFamily }?.answers?.values?.sumOf { it.distinctSignals().size } ?: 0
                MenuRow(AppIcons.Chart, stringResource(R.string.raw_title), if (n > 0) stringResource(R.string.raw_found, n) else stringResource(R.string.raw_card)) { open(Tab.ALLDATA, 0) }
                MenuLine()
            }
            MenuRow(Icons.Filled.Search, stringResource(R.string.disc_title), stringResource(R.string.disc_card), discovery.progress, onClick = find)
        }
    }
}

@Composable
private fun TileCard(t: Tile, modifier: Modifier) = SectionCard(modifier.clickable(role = Role.Button, onClick = t.open)) {
    val warn = LocalStatus.current.warn
    val muted: Color = MaterialTheme.colorScheme.onSurfaceVariant
    Icon(t.icon, null, Modifier.size(24.dp), tint = if (t.problem) warn else MaterialTheme.colorScheme.primary)
    Text(t.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Text((if (t.problem) "⚠ " else "") + t.text, style = MaterialTheme.typography.bodySmall, color = if (t.problem) warn else muted)
}

@Composable
private fun Charts(app: AppServices) {
    val state by app.obd.state.collectAsStateWithLifecycle()
    val s by app.settings.settings.collectAsStateWithLifecycle()
    val torque = rememberHasTorque(app)
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 12.dp).padding(bottom = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (state !is ConnectionState.Connected) { Text(stringResource(R.string.health_connect_first)); return@Column }
        // obdobje velja za vse grafe v aplikaciji
        Text(stringResource(R.string.chart_range), style = MaterialTheme.typography.labelMedium)
        WindowPicker(s.chartWindowS) { w -> app.settings.update { it.copy(chartWindowS = w) } }
        SectionCard { CombinedChartCard(app) }
        if (torque) SectionCard { TorquePowerCard(app) }
        SectionCard { TripCard(app) }
    }
}

/** Akumulator 12 V na svoji strani (prej sredi seznama senzorjev): meritve adapterja in podatki, ki jih o njem pošlje avto. */
@Composable
fun BatteryScreen(app: AppServices) {
    val state by app.obd.state.collectAsStateWithLifecycle()
    val car by app.obd.car.collectAsStateWithLifecycle()
    val family = rememberCarFamily(app)
    val items = car?.takeIf { it.usable(family) }?.let { CarSection.AUX.items(it) }.orEmpty()
    DisposableEffect(items) {
        app.obd.setCarFocus("battery", items.toSet())
        onDispose { app.obd.setCarFocus("battery", emptySet()) }
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (state !is ConnectionState.Connected) { Text(stringResource(R.string.health_connect_first)); return@Column }
        SectionCard { BatteryCard(app) }
        if (items.isNotEmpty()) SectionCard(title = stringResource(R.string.car_from_car)) {
            items.forEach { i -> KeyValue(i.label.get(), car?.values?.get(i)?.let { i.show(it) } ?: "–", detail = Detail.Car(i)) }
        }
    }
}
