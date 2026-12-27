package si.whitesmoke.obd.ui.screens

import si.whitesmoke.obd.ui.components.LocalDetails
import si.whitesmoke.obd.ui.components.Detail
import si.whitesmoke.obd.ui.components.Basis
import si.whitesmoke.obd.ui.components.BasisTag
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import si.whitesmoke.obd.AppServices
import si.whitesmoke.obd.data.DashboardItem
import si.whitesmoke.obd.data.DisplayMode
import si.whitesmoke.obd.data.PINNED
import si.whitesmoke.obd.data.TileSize
import si.whitesmoke.obd.data.WidgetKind
import si.whitesmoke.obd.data.dashboardRows
import si.whitesmoke.obd.data.resolve
import si.whitesmoke.obd.health.InsightKind
import si.whitesmoke.obd.health.Severity
import si.whitesmoke.obd.i18n.Lang
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.stringResource
import si.whitesmoke.obd.measure.G
import si.whitesmoke.obd.measure.Records
import si.whitesmoke.obd.measure.RunSpec
import si.whitesmoke.obd.measure.parse
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.obd.LiveValue
import si.whitesmoke.obd.obd.pid.PidCatalog
import si.whitesmoke.obd.obd.pid.PidDef
import si.whitesmoke.obd.obd.pid.PidKeys
import si.whitesmoke.obd.ui.components.AppIcons
import si.whitesmoke.obd.ui.components.BarIndicator
import si.whitesmoke.obd.ui.components.BigValue
import si.whitesmoke.obd.ui.components.Button
import si.whitesmoke.obd.ui.components.CompassView
import si.whitesmoke.obd.ui.components.EmptyState
import si.whitesmoke.obd.ui.components.EstimatedRangesNotice
import si.whitesmoke.obd.ui.components.Fmt
import si.whitesmoke.obd.ui.components.Gauge
import si.whitesmoke.obd.ui.components.GpsPermissionNotice
import si.whitesmoke.obd.ui.components.HudDialog
import si.whitesmoke.obd.ui.components.KeyBarsCard
import si.whitesmoke.obd.ui.components.MinMaxRow
import si.whitesmoke.obd.ui.components.moved
import si.whitesmoke.obd.ui.components.rememberReorder
import si.whitesmoke.obd.ui.components.reorderContainer
import si.whitesmoke.obd.ui.components.reorderItem
import si.whitesmoke.obd.ui.components.stepped
import si.whitesmoke.obd.ui.components.SectionCard
import si.whitesmoke.obd.ui.components.SensorGraph
import si.whitesmoke.obd.ui.components.SensorInfoButton
import si.whitesmoke.obd.ui.components.StaleNote
import si.whitesmoke.obd.ui.components.TripCard
import si.whitesmoke.obd.ui.components.WindowPicker
import si.whitesmoke.obd.ui.components.ZoneChip
import si.whitesmoke.obd.ui.theme.LocalStatus

/** Moj pogled – prilagodljiva prva stran (FS-DSH-01 … -05). */
@Composable
fun DashboardScreen(app: AppServices, goConnect: () -> Unit, goDiagnosis: () -> Unit = {}, goHybrid: () -> Unit = {}, goBody: () -> Unit = {}, goCar: () -> Unit = {}) {
    val bodyFamily = rememberBodyFamily(app)
    val carFamily = rememberCarFamily(app)
    val car by app.obd.car.collectAsStateWithLifecycle()
    val body by app.obd.body.collectAsStateWithLifecycle()
    val supported by app.obd.supported.collectAsStateWithLifecycle()
    val unavailable by app.obd.unavailable.collectAsStateWithLifecycle()
    val stored by app.settings.dashboard.collectAsStateWithLifecycle()
    // vrstni red med premikanjem s prstom (FS-DSH-17); shrani se, ko uporabnik prst dvigne
    var order by remember { mutableStateOf<List<DashboardItem>?>(null) }
    LaunchedEffect(stored) { order = null }
    val items = order ?: stored
    val values by app.obd.values.collectAsStateWithLifecycle()
    val state by app.obd.state.collectAsStateWithLifecycle()
    var editing by rememberSaveable { mutableStateOf(false) }
    val dashSettings by app.settings.settings.collectAsStateWithLifecycle()
    var adding by remember { mutableStateOf(false) }
    var hud by remember { mutableStateOf(false) }
    var undo by remember { mutableStateOf<List<DashboardItem>?>(null) }
    LaunchedEffect(undo) { if (undo != null) { kotlinx.coroutines.delay(6_000); undo = null } }
    val list = rememberLazyListState()
    // kartice, katerih vrednosti povezano vozilo ne pošilja, se skrijejo (FS-UI-15); pri urejanju so vidne vse
    val shown = if (state !is ConnectionState.Connected || editing) items
        else items.filter { i -> i.kind != WidgetKind.SENSOR || i.pid?.let { PidCatalog.available(it, supported, unavailable) } != false }

    // bere se samo, kar je trenutno vidno na zaslonu (FS-ELM-05)
    LaunchedEffect(items, list) {
        snapshotFlow { list.layoutInfo.visibleItemsInfo.flatMap { (it.key as? String)?.split(',').orEmpty() } }.collect { ids ->
            val visible = items.filter { it.id in ids && it.kind == WidgetKind.SENSOR }.mapNotNull { it.pid }.toSet()
            app.obd.setDemand("dashboard", visible)
        }
    }
    DisposableEffect(Unit) { onDispose { app.obd.setDemand("dashboard", emptySet()) } }
    // grafi kartic tečejo naprej tudi, ko kartica ni na zaslonu (FS-GRF-03)
    LaunchedEffect(items) { app.obd.setCharted(items.filter { it.kind == WidgetKind.SENSOR }.mapNotNull { it.pid }.filterNot(PidKeys::isGps).toSet()) }

    fun save(newList: List<DashboardItem>) = app.settings.setDashboard(newList)
    val reorder = rememberReorder(list, onMove = { a, b ->
        val from = items.firstOrNull { it.id == a }; val to = items.firstOrNull { it.id == b }
        if (from != null && to != null) {
            order = items.moved(from, to)
            // seznam ne sme slediti kartici, ki je bila prva na zaslonu
            list.requestScrollToItem(list.firstVisibleItemIndex, list.firstVisibleItemScrollOffset)
        }
    }, onDrop = { order?.let { if (it != stored) save(it) else order = null } })

    LazyColumn(
        state = list, modifier = Modifier.fillMaxSize().reorderContainer(reorder),
        contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "header") {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (editing) stringResource(R.string.dash_editing_hint) else stringResource(R.string.dash_hint),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                if (!editing && state is ConnectionState.Connected) TextButton(onClick = { hud = true }) { Text(stringResource(R.string.hud_open)) }
                if (editing) {
                    TextButton(onClick = { adding = true }) { Icon(Icons.Filled.Add, null); Text(stringResource(R.string.add)) }
                }
                IconButton(onClick = { editing = !editing }) {
                    Icon(if (editing) Icons.Filled.Check else Icons.Filled.Edit,
                        stringResource(if (editing) R.string.done else R.string.edit_dashboard))
                }
            }
        }
        if (state !is ConnectionState.Connected) {
            item(key = "empty") {
                SectionCard {
                    EmptyState(Icons.Filled.Info, stringResource(R.string.dash_empty_title), stringResource(R.string.dash_empty_text)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = goConnect) { Text(stringResource(R.string.connect_adapter)) }
                        }
                    }
                }
            }
        }
        undo?.let { before ->
            item(key = "undo") {
                Row(
                    Modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium).background(MaterialTheme.colorScheme.inverseSurface).padding(horizontal = 14.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(stringResource(R.string.card_removed), color = MaterialTheme.colorScheme.inverseOnSurface, modifier = Modifier.weight(1f))
                    TextButton(onClick = { save(before); undo = null }) { Text(stringResource(R.string.undo), color = MaterialTheme.colorScheme.inversePrimary) }
                }
            }
        }
        if (state is ConnectionState.Connected && !editing) item(key = "health") { HealthBanner(app, goDiagnosis) }
        if (state is ConnectionState.Connected && !editing && body.usable(bodyFamily)) item(key = "body") { BodyEntryCard(goBody) }
        item(key = "estimated") { EstimatedRangesNotice() }
        if (items.any { it.pid?.let(PidKeys::isGps) == true }) {
            item(key = "gps") { GpsPermissionNotice(app) }
        }
        // dve zaporedni kartici pol širine sta v isti vrstici (FS-DSH-06)
        items(dashboardRows(shown, dashSettings.compact), key = { row -> row.joinToString(",") { it.id } }) { row ->
            Row(Modifier.zIndex(if (row.any { it.id == reorder.dragging }) 1f else 0f).fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { item ->
                    DashboardCard(
                        Modifier.weight(1f).fillMaxHeight().reorderItem(reorder, item.id) { save(items.stepped(item, it)) },
                        app, item, goHybrid, values, editing, canUp = item != items.first(), canDown = item != items.last(),
                        onChange = { changed -> save(items.map { if (it.id == changed.id) changed else it }) },
                        onMove = { dir -> save(items.stepped(item, dir)) },
                        onRemove = { save(items - item) },
                        onQuickRemove = { undo = items; save(items - item) },
                    )
                }
                if (row.size == 1 && si.whitesmoke.obd.data.isHalf(row[0], dashSettings.compact)) Spacer(Modifier.weight(1f))
            }
        }
        if (state is ConnectionState.Connected && !editing && car.usable(carFamily)) item(key = "cardata") { CarSections(app, goCar) }
        if (!editing) item(key = "coffee") { si.whitesmoke.obd.ui.components.CoffeeCard(app) }
    }

    if (adding) AddWidgetDialog(app, items, onDismiss = { adding = false }) { save(items + it); adding = false }
    if (hud) HudDialog(app) { hud = false }
}

@Composable
private fun DashboardCard(
    modifier: Modifier,
    app: AppServices, item: DashboardItem, goHybrid: () -> Unit, values: Map<Int, LiveValue>, editing: Boolean, canUp: Boolean, canDown: Boolean,
    onChange: (DashboardItem) -> Unit, onMove: (Int) -> Unit, onRemove: () -> Unit, onQuickRemove: () -> Unit,
) {
    // hitra odstranitev (FS-DSH-11): majhen gumb × v kotu kartice, brez vstopa v urejanje; »Razveljavi« na vrhu
    Box(modifier) {
    if (item.kind == WidgetKind.DRIVETRAIN) Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        DriveSection(app, goHybrid)
        if (editing) EditPanel { MoveRow(canUp, canDown, onMove, null) }
    } else SectionCard(Modifier.fillMaxSize()) {
        when (item.kind) {
            WidgetKind.DRIVETRAIN -> Unit // ima svoj razdelek
            WidgetKind.SENSOR -> {
                val def = item.pid?.let { PidCatalog[it] } ?: return@SectionCard
                val open = LocalDetails.current
                Column(if (editing) Modifier else Modifier.clickable { open(Detail.Sensor(def)) }, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SensorWidget(app, def, values[def.key], item) { w -> onChange(item.copy(windowS = w)) }
                }
            }
            WidgetKind.BEST_ACCEL -> BestAccelWidget(app, item.specId ?: RunSpec.ZERO_100.id)
            WidgetKind.LAST_BRAKE -> LastBrakeWidget(app)
            WidgetKind.BATTERY -> si.whitesmoke.obd.ui.components.BatteryCard(app, compact = item.size == TileSize.HALF || (dashSettingsCompact(app) && item.size == TileSize.FULL))
            WidgetKind.TRIP -> TripCard(app, compact = item.size == TileSize.HALF || (dashSettingsCompact(app) && item.size == TileSize.FULL))
            WidgetKind.KEY_BARS -> KeyBarsCard(app)
            WidgetKind.COMBINED -> si.whitesmoke.obd.ui.components.CombinedChartCard(app)
            WidgetKind.TORQUE_POWER -> si.whitesmoke.obd.ui.components.TorquePowerCard(app)
        }
        if (editing) EditPanel {
            MoveRow(canUp, canDown, onMove, onRemove.takeIf { item.kind !in PINNED })
            Text(stringResource(R.string.edit_size), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TileSize.entries.forEach { s ->
                    FilterChip(selected = item.size == s, onClick = { onChange(item.copy(size = s)) },
                        label = { Text(stringResource(sizeLabel(s))) })
                }
            }
            if (item.kind == WidgetKind.SENSOR) {
                Text(stringResource(R.string.edit_display), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    DisplayMode.entries.forEach { m ->
                        FilterChip(selected = item.display == m, onClick = { onChange(item.copy(display = m)) },
                            label = { Text(stringResource(displayLabel(m))) })
                    }
                }
                if (item.display == DisplayMode.CHART) {
                    WindowPicker(item.windowS) { w -> onChange(item.copy(windowS = w)) }
                }
            }
        }
    }
    // stolpci in slika pogona sta na prvi strani vedno, zato nimata gumba ×
    if (!editing && item.kind !in PINNED) Box(
        Modifier.align(Alignment.TopEnd).padding(2.dp).size(30.dp).clip(CircleShape)
            .clickable(onClickLabel = stringResource(R.string.remove_from_view), onClick = onQuickRemove),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.size(20.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant)
                .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape),
            contentAlignment = Alignment.Center,
        ) { Icon(Icons.Filled.Close, stringResource(R.string.remove_from_view), Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
    }
}

@Composable
private fun MoveRow(canUp: Boolean, canDown: Boolean, onMove: (Int) -> Unit, onRemove: (() -> Unit)?) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = { onMove(-1) }, enabled = canUp) { Icon(Icons.Filled.KeyboardArrowUp, stringResource(R.string.move_up)) }
        IconButton(onClick = { onMove(1) }, enabled = canDown) { Icon(Icons.Filled.KeyboardArrowDown, stringResource(R.string.move_down)) }
        Spacer(Modifier.weight(1f))
        if (onRemove != null) IconButton(onClick = onRemove) { Icon(Icons.Filled.Delete, stringResource(R.string.remove)) }
    }
}

/** Urejanje kartice: obrobljena plošča z oznako »Nastavitev kartice« – jasno ločena od meritve nad njo (FS-UI-09). */
@Composable
private fun EditPanel(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxWidth()
            .border(1.5.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.medium)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(stringResource(R.string.edit_card_settings).uppercase(), style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
        content()
    }
}

/** Pasica zdravja vozila na prvi strani (FS-HLT-05): število opozoril, dotik odpre Diagnozo. */
@Composable
private fun HealthBanner(app: AppServices, goDiagnosis: () -> Unit) {
    val insights by app.health.insights.collectAsStateWithLifecycle()
    if (insights.isEmpty()) return
    val st = LocalStatus.current
    val worst = insights.maxOf { it.severity }
    val warnings = insights.count { it.severity >= Severity.WARN }
    val forecasts = insights.count { it.kind == InsightKind.FORECAST && it.severity >= Severity.INFO }
    val (fg, bg) = when (worst) {
        Severity.DANGER -> st.danger to st.dangerSoft
        Severity.WARN -> st.warn to st.warnSoft
        Severity.INFO -> st.info to st.infoSoft
        Severity.OK -> st.ok to st.okSoft
    }
    Row(
        Modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium).background(bg).clickable(onClick = goDiagnosis).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(if (worst >= Severity.WARN) Icons.Filled.Warning else AppIcons.Pulse, null,
            tint = fg, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                if (warnings == 0) stringResource(R.string.health_banner_ok)
                else stringResource(R.string.health_banner_warn, warnings),
                color = fg, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                if (forecasts > 0) stringResource(R.string.health_banner_forecast, forecasts)
                else stringResource(R.string.health_banner_tap),
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface,
            )
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, stringResource(R.string.tab_diagnosis), tint = fg)
    }
}

fun sizeLabel(s: TileSize) = when (s) {
    TileSize.HALF -> R.string.size_half
    TileSize.FULL -> R.string.size_full
    TileSize.LARGE -> R.string.size_large
}

fun displayLabel(m: DisplayMode) = when (m) {
    DisplayMode.AUTO -> R.string.display_auto
    DisplayMode.NUMBER -> R.string.display_number
    DisplayMode.ANALOG -> R.string.display_analog
    DisplayMode.CHART -> R.string.display_chart
    DisplayMode.GAUGE -> R.string.display_gauge
    DisplayMode.BAR -> R.string.display_bar
}

@Composable
fun SensorHeader(def: PidDef, live: LiveValue?, compact: Boolean = false) {
    if (compact) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
            Text(def.name.get(), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f).padding(top = 12.dp),
                maxLines = 3, overflow = TextOverflow.Ellipsis)
            SensorInfoButton(def)
        }
        ZoneChip(live?.let { def.zoneOf(it.value) })
        return
    }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(def.name.get(), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        }
        ZoneChip(live?.let { def.zoneOf(it.value) })
        SensorInfoButton(def)
    }
}

@Composable
private fun SensorWidget(app: AppServices, def: PidDef, live: LiveValue?, item: DashboardItem, onWindow: (Int) -> Unit) {
    val s by app.settings.settings.collectAsStateWithLifecycle()
    // v kompaktnem prikazu (FS-UI-10) je kartica cele širine pol širine
    val compact = item.size == TileSize.HALF || (s.compact && item.size == TileSize.FULL)
    val large = item.size == TileSize.LARGE
    // koordinate in smer: kompas z avtom namesto grafa (FS-GPS-03)
    if (def.key == PidKeys.GPS_LAT || def.key == PidKeys.GPS_LON || def.key == PidKeys.GPS_BEARING) {
        Text(stringResource(R.string.compass_title), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        CompassView(app, compact)
        return
    }
    SensorHeader(def, live, compact)
    val gaugeScale = if (compact) 0.75f else if (large) 1.4f else 1f
    when (item.display.resolve(s.gaugeStyle)) {
        DisplayMode.AUTO -> Unit // resolve() nikoli ne vrne AUTO
        DisplayMode.ANALOG -> { Gauge(def, live, scale = gaugeScale, showNumber = false); MinMaxRow(def, live) }
        DisplayMode.NUMBER -> {
            BigValue(def, live, if (compact) 32 else if (large) 96 else 44)
            MinMaxRow(def, live)
            if (!compact) Text(def.description.get(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        DisplayMode.CHART -> {
            Row(verticalAlignment = Alignment.CenterVertically) { BigValue(def, live, if (compact) 24 else if (large) 48 else 28) }
            val open = LocalDetails.current
            SensorGraph(app, def, live, item.windowS, onWindow.takeIf { !compact }) { open(Detail.Sensor(def)) }
        }
        DisplayMode.GAUGE -> { Gauge(def, live, scale = if (compact) 0.75f else if (large) 1.4f else 1f); MinMaxRow(def, live) }
        DisplayMode.BAR -> { BarIndicator(def, live); MinMaxRow(def, live) }
    }
    StaleNote(live)
    if (live == null) {
        Text(stringResource(R.string.no_value_yet), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun BestAccelWidget(app: AppServices, specId: String) {
    val results by app.settings.accelResults.collectAsStateWithLifecycle()
    val best = remember(results, specId) { RunSpec.parse(specId)?.let { Records.accelRuns(results, it).firstOrNull() } }
    Text(stringResource(R.string.widget_best, runLabel(specId)), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
    if (best == null) {
        Text(stringResource(R.string.no_results_yet), style = MaterialTheme.typography.bodySmall)
    } else {
        Text("${Fmt.num(best.timeS, 2)} s", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
        BasisTag(Basis.ACCELERATION, stringResource(R.string.widget_best, runLabel(specId)))
        Text(stringResource(R.string.result_end_speed, Fmt.num(best.endKmh, 0)) + " · " + formatDate(best.timestampMs) +
            (best.partOf?.let { " · " + stringResource(R.string.compare_part_of, runLabel(it)) } ?: "") +
            if (best.demo) " · " + stringResource(R.string.demo_tag) else "", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun LastBrakeWidget(app: AppServices) {
    val events by app.settings.brakeEvents.collectAsStateWithLifecycle()
    val e = events.firstOrNull()
    Text(stringResource(R.string.widget_last_brake), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
    if (e == null) Text(stringResource(R.string.no_results_yet), style = MaterialTheme.typography.bodySmall)
    else {
        Text("${Fmt.num(e.distanceM, 1)} m", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
        BasisTag(Basis.BRAKING, stringResource(R.string.widget_last_brake))
        Text(stringResource(R.string.brake_summary, Fmt.num(e.startKmh, 0), Fmt.num(e.endKmh, 0), Fmt.num(e.avgDecel, 1), Fmt.num(e.avgDecel / G, 2)),
            style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun AddWidgetDialog(app: AppServices, existing: List<DashboardItem>, onDismiss: () -> Unit, onAdd: (DashboardItem) -> Unit) {
    val supported by app.obd.supported.collectAsStateWithLifecycle()
    val state by app.obd.state.collectAsStateWithLifecycle()
    val unavailable by app.obd.unavailable.collectAsStateWithLifecycle()
    val hasTorque = si.whitesmoke.obd.ui.components.rememberHasTorque(app)
    val defs = (if (state is ConnectionState.Connected) PidCatalog.displayable(supported).filter { it.key !in unavailable } else PidCatalog.all)
        .sortedBy { it.category.ordinal }
    val used = existing.mapNotNull { it.pid }.toSet()
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.close)) } },
        title = { Text(stringResource(R.string.add_widget)) },
        text = {
            LazyColumn(Modifier.heightIn(max = 460.dp)) {
                item { Text(stringResource(R.string.add_measurement_cards), fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 6.dp)) }
                items(RunSpec.PRESETS) { spec ->
                    Text(stringResource(R.string.widget_best, runLabel(spec.id)),
                        Modifier.fillMaxWidth().clickable { onAdd(DashboardItem(kind = WidgetKind.BEST_ACCEL, specId = spec.id)) }.padding(vertical = 12.dp))
                }
                item {
                    Text(stringResource(R.string.widget_last_brake),
                        Modifier.fillMaxWidth().clickable { onAdd(DashboardItem(kind = WidgetKind.LAST_BRAKE)) }.padding(vertical = 12.dp))
                }
                if (existing.none { it.kind == WidgetKind.BATTERY }) item {
                    Text(stringResource(R.string.bat_title),
                        Modifier.fillMaxWidth().clickable { onAdd(DashboardItem(kind = WidgetKind.BATTERY)) }.padding(vertical = 12.dp))
                }
                if (existing.none { it.kind == WidgetKind.TRIP }) item {
                    Text(stringResource(R.string.trip_title),
                        Modifier.fillMaxWidth().clickable { onAdd(DashboardItem(kind = WidgetKind.TRIP)) }.padding(vertical = 12.dp))
                }
                if (existing.none { it.kind == WidgetKind.COMBINED }) item {
                    Text(stringResource(R.string.cc_title),
                        Modifier.fillMaxWidth().clickable { onAdd(DashboardItem(kind = WidgetKind.COMBINED)) }.padding(vertical = 12.dp))
                }
                if (existing.none { it.kind == WidgetKind.TORQUE_POWER } && hasTorque) item {
                    Text(stringResource(R.string.tp_title),
                        Modifier.fillMaxWidth().clickable { onAdd(DashboardItem(kind = WidgetKind.TORQUE_POWER)) }.padding(vertical = 12.dp))
                }
                item { Text(stringResource(R.string.add_sensors), fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 6.dp)) }
                items(defs.filter { it.key !in used }) { def ->
                    Text(def.category.label.get() + " · " + def.name.get() + if (def.unit.isNotEmpty()) " (${def.unit})" else "",
                        Modifier.fillMaxWidth().clickable { onAdd(DashboardItem(pid = def.key)) }.padding(vertical = 12.dp))
                }
            }
        },
    )
}

fun runLabel(id: String) = when {
    id.endsWith("m") -> id.removeSuffix("m").replace("-", "–") + " m"
    else -> id.replace("-", "–") + " km/h"
}

fun formatDate(ms: Long): String = si.whitesmoke.obd.platform.formatDateTimeShort(ms, Lang.current.code)

@Composable
private fun dashSettingsCompact(app: AppServices): Boolean = app.settings.settings.collectAsStateWithLifecycle().value.compact
