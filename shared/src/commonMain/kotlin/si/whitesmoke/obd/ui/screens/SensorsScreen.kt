package si.whitesmoke.obd.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import si.whitesmoke.obd.AppServices
import si.whitesmoke.obd.data.DashboardItem
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.stringResource
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.obd.LiveValue
import si.whitesmoke.obd.obd.pid.PidCatalog
import si.whitesmoke.obd.obd.pid.PidCategory
import si.whitesmoke.obd.obd.pid.PidDef
import si.whitesmoke.obd.obd.pid.PidKeys
import si.whitesmoke.obd.ui.components.AppIcons
import si.whitesmoke.obd.ui.components.Button
import si.whitesmoke.obd.ui.components.CompassView
import si.whitesmoke.obd.ui.components.EstimatedRangesNotice
import si.whitesmoke.obd.ui.components.Fmt
import si.whitesmoke.obd.ui.components.GpsPermissionNotice
import si.whitesmoke.obd.ui.components.Notice
import si.whitesmoke.obd.ui.components.OutlinedButton
import si.whitesmoke.obd.ui.components.SectionCard
import si.whitesmoke.obd.ui.components.SensorGraph
import si.whitesmoke.obd.ui.components.SensorInfoButton
import si.whitesmoke.obd.ui.components.StaleNote
import si.whitesmoke.obd.ui.components.TripCard
import si.whitesmoke.obd.ui.components.TypicalRow
import si.whitesmoke.obd.ui.components.WindowPicker
import si.whitesmoke.obd.ui.components.ZoneChip
import si.whitesmoke.obd.ui.theme.LocalStatus

/** Vsi senzorji – seznam podprtih parametrov z iskalnikom in "+ Na prvo stran" (FS-SEN-01 … -03). */
@Composable
fun SensorsScreen(app: AppServices, onAll: () -> Unit) {
    val supported by app.obd.supported.collectAsStateWithLifecycle()
    val values by app.obd.values.collectAsStateWithLifecycle()
    val state by app.obd.state.collectAsStateWithLifecycle()
    val dashboard by app.settings.dashboard.collectAsStateWithLifecycle()
    val unavailable by app.obd.unavailable.collectAsStateWithLifecycle()
    val s by app.settings.settings.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf<String?>(null) }
    var expanded by remember { mutableStateOf<Int?>(null) }
    val hasTorque = si.whitesmoke.obd.ui.components.rememberHasTorque(app)
    val connected = state is ConnectionState.Connected
    // podprte v vozilu (brez senzorjev, ki jih odgovor ne vsebuje), razvrščene po skupinah
    val available = (if (connected) PidCatalog.displayable(supported).filter { it.key !in unavailable } else PidCatalog.all)
        .sortedBy { it.category.ordinal }
    val categories = available.map { it.category }.distinct()
    val defs = available.filter {
        (category == null || it.category.name == category) &&
            (query.isBlank() || it.name.get().contains(query, true) || it.description.get().contains(query, true) ||
                it.category.label.get().contains(query, true))
    }
    val list = rememberLazyListState()

    LaunchedEffect(defs, list) {
        snapshotFlow { list.layoutInfo.visibleItemsInfo.flatMap { (it.key as? String)?.split(',')?.mapNotNull(String::toIntOrNull).orEmpty() } }.collect { keys ->
            app.obd.setDemand("sensors", keys.toSet())
        }
    }
    DisposableEffect(Unit) { onDispose { app.obd.setDemand("sensors", emptySet()) } }

    LazyColumn(state = list, modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item(key = "search") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = query, onValueChange = { query = it }, singleLine = true,
                    leadingIcon = { Icon(Icons.Filled.Search, null) },
                    label = { Text(stringResource(R.string.search_sensors)) }, modifier = Modifier.fillMaxWidth(),
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item { FilterChip(selected = category == null, onClick = { category = null }, label = { Text(stringResource(R.string.category_all)) }) }
                    items(categories) { c: PidCategory ->
                        FilterChip(selected = category == c.name, onClick = { category = if (category == c.name) null else c.name },
                            label = { Text(c.label.get()) })
                    }
                }
                if (connected) RecordRow(app)
                // obdobje velja za vse grafe na tem zaslonu
                if (connected) Text(stringResource(R.string.chart_range), style = MaterialTheme.typography.labelMedium)
                if (connected) WindowPicker(s.chartWindowS) { w -> app.settings.update { it.copy(chartWindowS = w) } }
                Text(
                    if (connected) stringResource(R.string.sensors_supported_count, available.count { !PidKeys.isGps(it.key) }) else stringResource(R.string.sensors_not_connected),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (connected && category == null && query.isBlank()) item(key = "all") { AllDataCard(app, onAll) }
        if (connected && category == null && query.isBlank()) item(key = "battery") { SectionCard { si.whitesmoke.obd.ui.components.BatteryCard(app) } }
        if (connected && category == null && query.isBlank()) item(key = "trip") { SectionCard { TripCard(app) } }
        // navor in moč v živo (FS-NAV-01, FS-NAV-04) – le, če vozilo pošlje navor motorja ali podatke elektromotorja
        if (connected && category == null && query.isBlank() && hasTorque)
            item(key = "torque") { SectionCard { si.whitesmoke.obd.ui.components.TorquePowerCard(app) } }
        // sestavljeni graf: poljubni senzorji skupaj (FS-GRF-05)
        if (connected && category == null && query.isBlank()) item(key = "combined") { SectionCard { si.whitesmoke.obd.ui.components.CombinedChartCard(app) } }
        item(key = "estimated") { EstimatedRangesNotice() }
        if (defs.any { PidKeys.isGps(it.key) }) item(key = "gps") { GpsPermissionNotice(app) }
        if (s.compact) {
            // kompakten prikaz (FS-UI-10): dva senzorja v vrstici
            items(defs.chunked(2), key = { row -> row.joinToString(",") { it.key.toString() } }) { row ->
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { def ->
                        SensorTile(Modifier.weight(1f).fillMaxHeight(), app, def, values[def.key], dashboard.any { it.pid == def.key }) {
                            app.settings.setDashboard(dashboard + DashboardItem(pid = def.key))
                        }
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        } else items(defs, key = { it.key.toString() }) { def ->
            val live = values[def.key]
            val onDash = dashboard.any { it.pid == def.key }
            SectionCard(Modifier.clickable { expanded = if (expanded == def.key) null else def.key }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(def.name.get(), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(def.category.label.get(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("${Fmt.value(def, live?.value)} ${def.unit}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        ZoneChip(live?.let { def.zoneOf(it.value) })
                    }
                    SensorInfoButton(def)
                }
                // čez celo širino: ob vrednosti bi dolgo opozorilo stisnilo ime senzorja v stolpec širok eno črko
                StaleNote(live)
                TypicalRow(def, live?.value)
                // graf zadnje minute pri vsakem senzorju: os x čas, os y vrednost (FS-GRF-01, FS-SEN-05)
                if (def.key == PidKeys.GPS_LAT) CompassView(app)
                else if (!isPosition(def.key)) SensorChart(app, def, live, 90.dp)
                if (expanded == def.key) {
                    Text(def.description.get(), style = MaterialTheme.typography.bodyMedium)
                    Text(stringResource(R.string.sensor_code, def.command), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    Text(def.description.get(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = { app.settings.setDashboard(dashboard + DashboardItem(pid = def.key)) },
                    enabled = !onDash,
                ) {
                    Icon(if (onDash) Icons.Filled.Check else Icons.Filled.Add, null)
                    Text(stringResource(if (onDash) R.string.on_dashboard else R.string.add_to_dashboard), Modifier.padding(start = 6.dp))
                }
            }
        }
        if (!connected) item(key = "hint") { Notice(stringResource(R.string.sensors_demo_hint)) }
    }
}

/** Kompaktna kartica senzorja (pol širine): ime, vrednost, stanje, »i« in dodajanje na prvo stran. */
@Composable
private fun SensorTile(modifier: Modifier, app: AppServices, def: PidDef, live: LiveValue?, onDash: Boolean, onAdd: () -> Unit) {
    SectionCard(modifier) {
        Row(verticalAlignment = Alignment.Top) {
            Text(def.name.get(), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 3,
                overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f).padding(top = 12.dp))
            SensorInfoButton(def)
        }
        Text("${Fmt.value(def, live?.value)} ${def.unit}".trim(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        ZoneChip(live?.let { def.zoneOf(it.value) })
        StaleNote(live)
        if (!isPosition(def.key)) SensorChart(app, def, live, 64.dp)
        Spacer(Modifier.weight(1f))
        IconButton(onClick = onAdd, enabled = !onDash) {
            Icon(if (onDash) Icons.Filled.Check else Icons.Filled.Add,
                stringResource(if (onDash) R.string.on_dashboard else R.string.add_to_dashboard))
        }
    }
}

/** Graf zadnje minute za senzor; dokler ni vsaj dveh vzorcev, kratko obvestilo. */
@Composable
private fun SensorChart(app: AppServices, def: PidDef, live: LiveValue?, height: Dp) {
    val s by app.settings.settings.collectAsStateWithLifecycle()
    SensorGraph(app, def, live, s.chartWindowS, null, height)
}

/** Koordinate, smer in natančnost nimajo smiselnega grafa – prikaže jih kompas (FS-GPS-03). */
private fun isPosition(key: Int) = key == PidKeys.GPS_LAT || key == PidKeys.GPS_LON || key == PidKeys.GPS_BEARING || key == PidKeys.GPS_ACC

/** Snemanje v CSV (FS-SNE-01): zapišejo se vrednosti senzorjev, ki so na zaslonu; ob ustavitvi okno za deljenje. */
@Composable
private fun RecordRow(app: AppServices) {
    val rows by app.recorder.rows.collectAsStateWithLifecycle()
    val st = LocalStatus.current
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (rows == null) {
            OutlinedButton(onClick = { app.recorder.start() }) {
                Icon(AppIcons.Pulse, null)
                Text(stringResource(R.string.rec_start), Modifier.padding(start = 6.dp))
            }
        } else {
            Button(onClick = { app.recorder.stopAndShare() }) {
                Icon(Icons.Filled.Check, null)
                Text(stringResource(R.string.rec_stop), Modifier.padding(start = 6.dp))
            }
            Text(stringResource(R.string.rec_rows, rows ?: 0), color = st.danger, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
        }
    }
    if (rows == null) Text(stringResource(R.string.rec_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}
