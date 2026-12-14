package si.whitesmoke.obd.ui.screens

import si.whitesmoke.obd.ui.components.Basis
import si.whitesmoke.obd.ui.components.BasisTag
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlin.math.ceil
import kotlinx.coroutines.delay
import si.whitesmoke.obd.AppServices
import si.whitesmoke.obd.data.FuelType
import si.whitesmoke.obd.data.HomeTiles
import si.whitesmoke.obd.health.Insight
import si.whitesmoke.obd.health.Severity
import si.whitesmoke.obd.health.WarmUp
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.stringResource
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.obd.LiveValue
import si.whitesmoke.obd.obd.pid.PidCatalog
import si.whitesmoke.obd.obd.pid.PidDef
import si.whitesmoke.obd.obd.pid.PidKeys
import si.whitesmoke.obd.ui.components.AppIcons
import si.whitesmoke.obd.ui.components.ArcGauge
import si.whitesmoke.obd.ui.components.Button
import si.whitesmoke.obd.ui.components.CompassView
import si.whitesmoke.obd.ui.components.EmptyState
import si.whitesmoke.obd.ui.components.Fmt
import si.whitesmoke.obd.ui.components.HudDialog
import si.whitesmoke.obd.ui.components.LocalVehicle
import si.whitesmoke.obd.ui.components.SectionCard
import si.whitesmoke.obd.ui.components.SensorDetailDialog
import si.whitesmoke.obd.ui.components.Sparkline
import si.whitesmoke.obd.ui.components.valueState
import si.whitesmoke.obd.ui.theme.LocalStatus
import si.whitesmoke.obd.ui.theme.Numerals

private const val SPARK_MS = 300_000.0

/**
 * Prva stran v videzu »Jasno stanje« ali »Kokpit« (FS-DSH-13 … 15, odločitev lastnika 12. 12. 2026). Vsebina sledi
 * pogonu vozila; dotik ploščice odpre razlago senzorja, gumb spodaj zamenja ploščice.
 */
@Composable
fun HomeScreen(app: AppServices, cockpit: Boolean, goConnect: () -> Unit, goDiagnosis: () -> Unit, goHybrid: () -> Unit, goBody: () -> Unit) {
    val state by app.obd.state.collectAsStateWithLifecycle()
    val values by app.obd.values.collectAsStateWithLifecycle()
    val supported by app.obd.supported.collectAsStateWithLifecycle()
    val unavailable by app.obd.unavailable.collectAsStateWithLifecycle()
    val chosen by app.settings.homeTiles.collectAsStateWithLifecycle()
    val insights by app.health.insights.collectAsStateWithLifecycle()
    val hv = rememberHvChoice(app)
    val bodyFamily = rememberBodyFamily(app)
    val body by app.obd.body.collectAsStateWithLifecycle()
    val battery by app.obd.hybrid.collectAsStateWithLifecycle()
    val vehicle = LocalVehicle.current
    val set = vehicle?.spec?.fuel ?: FuelType.UNKNOWN
    val fuel = if (set == FuelType.UNKNOWN && hv != null) (if (hv.electric) FuelType.ELECTRIC else FuelType.HYBRID) else set
    val electric = fuel == FuelType.ELECTRIC
    val connected = state is ConnectionState.Connected
    val auto = remember(fuel, supported, unavailable, cockpit) { HomeTiles.auto(fuel, supported, unavailable, cockpit) }
    // izbrane ploščice, ki jih povezano vozilo ne pošilja, se ne pokažejo (FS-UI-15)
    val keys = chosen?.let { c -> if (connected) c.filter { PidCatalog.available(it, supported, unavailable) } else c } ?: auto
    val tiles = keys.mapNotNull { PidCatalog[it] }
    val main = if (electric) PidKeys.SPEED else PidKeys.RPM

    DisposableEffect(keys, main) {
        app.obd.setDemand("home", keys.toSet() + if (electric) setOf(main) else setOf(main, PidKeys.COOLANT, 0x5C))
        onDispose { app.obd.setDemand("home", emptySet()) }
    }
    // potek na ploščicah teče naprej tudi, ko je odprt drug zaslon
    LaunchedEffect(keys) { app.obd.setCharted(keys.filterNot(PidKeys::isGps).toSet()) }

    var detail by remember { mutableStateOf<PidDef?>(null) }
    var editing by remember { mutableStateOf(false) }
    var hud by remember { mutableStateOf(false) }
    val rpm = values[PidKeys.RPM]?.value
    val engineOn = (rpm ?: 0.0) > 400
    val warm = WarmUp.of(values[0x5C]?.value, values[PidKeys.COOLANT]?.value, fuel)

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val columns = if (maxWidth >= 600.dp) 4 else 2
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (!connected) {
                SectionCard {
                    EmptyState(Icons.Filled.Info, stringResource(R.string.dash_empty_title), stringResource(R.string.dash_empty_text)) {
                        Button(onClick = goConnect) { Text(stringResource(R.string.connect_adapter)) }
                    }
                }
            } else {
                if (cockpit) {
                    MainGauge(main, values[main], warm, vehicle?.spec?.redlineRpm, fuel == FuelType.DIESEL) { detail = PidCatalog[main] }
                    // hladen motor je označen na števcu; pasica se pokaže le ob opozorilu
                    insights.filter { it.severity >= Severity.WARN }.maxByOrNull { it.severity }?.let { StatusCard(listOf(it), null, rpm, goDiagnosis) }
                } else StatusCard(insights, warm, rpm, goDiagnosis)
                if (hv != null) HybridMiniCard(app, hv, goHybrid)
                // brez naprednih podatkov povemo, zakaj je pri električnem vozilu malo vrednosti
                if (electric && (hv == null || battery?.silent == true)) SectionCard { Text(stringResource(R.string.ev_notice), style = MaterialTheme.typography.bodySmall) }
                tiles.chunked(columns).forEach { row ->
                    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        row.forEach { def ->
                            val m = Modifier.weight(1f).fillMaxHeight()
                            when {
                                def.key == PidKeys.GPS_LAT || def.key == PidKeys.GPS_LON || def.key == PidKeys.GPS_BEARING ->
                                    SectionCard(m) { CompassView(app, compact = true) }
                                cockpit -> GaugeTile(m, def, values[def.key], engineOn) { detail = def }
                                else -> ValueTile(m, app, def, values[def.key], engineOn) { detail = def }
                            }
                        }
                        repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
                if (body.usable(bodyFamily)) BodyEntryCard(goBody)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = { hud = true }) { Text(stringResource(R.string.hud_open)) }
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = { editing = true }) {
                        Icon(Icons.Filled.Edit, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.home_edit))
                    }
                }
            }
        }
    }
    detail?.let { SensorDetailDialog(app, it) { detail = null } }
    if (hud) HudDialog(app) { hud = false }
    if (editing) TilePicker(app, keys, onAuto = { app.settings.setHomeTiles(null); editing = false }, onDismiss = { editing = false }) {
        app.settings.setHomeTiles(it)
        editing = false
    }
}

/** Ena ugotovitev v enem stavku: najprej nevarnost, nato opozorilo, hladen motor in šele na koncu »vse v redu«. */
@Composable
private fun StatusCard(insights: List<Insight>, warm: WarmUp.State?, rpm: Double?, goDiagnosis: () -> Unit) {
    val st = LocalStatus.current
    val worst = insights.filter { it.severity >= Severity.WARN }.maxByOrNull { it.severity }
    val maxRpm = warm?.maxRpm
    val over = maxRpm != null && rpm != null && rpm > maxRpm
    val source = warm?.let { stringResource(if (it.fromOil) R.string.warm_oil else R.string.warm_coolant, Fmt.num(it.tempC, 0)) }
    val limit = maxRpm?.let { stringResource(R.string.warm_limit, Fmt.num(it.toDouble(), 0)) }
    val warmText = listOfNotNull(source, limit).joinToString(" ")
    when {
        worst?.severity == Severity.DANGER -> Status(st.danger, st.dangerSoft, Icons.Filled.Warning, worst.title.get(), worst.text.get(), Basis.of(worst), goDiagnosis)
        over -> Status(st.danger, st.dangerSoft, Icons.Filled.Warning, stringResource(R.string.warm_overrev), warmText, Basis.WARM_UP)
        worst != null -> Status(st.warn, st.warnSoft, Icons.Filled.Warning, worst.title.get(), worst.text.get(), Basis.of(worst), goDiagnosis)
        warm?.phase == WarmUp.Phase.COLD -> Status(st.info, st.infoSoft, AppIcons.Snowflake, stringResource(R.string.warm_cold), warmText, Basis.WARM_UP)
        warm?.phase == WarmUp.Phase.WARMING -> Status(st.warn, st.warnSoft, AppIcons.Snowflake, stringResource(R.string.warm_warming), warmText, Basis.WARM_UP)
        insights.isEmpty() -> Status(st.info, st.infoSoft, Icons.Filled.Info, stringResource(R.string.home_wait_title), stringResource(R.string.home_wait_text))
        else -> Status(st.ok, st.okSoft, Icons.Filled.CheckCircle, stringResource(R.string.home_ok_title),
            stringResource(if (warm != null) R.string.home_ok_warm else R.string.home_ok_text), null, goDiagnosis)
    }
}

@Composable
internal fun Status(fg: Color, bg: Color, icon: ImageVector, title: String, text: String, basis: Basis? = null, onClick: (() -> Unit)? = null) {
    val shape = MaterialTheme.shapes.large
    Row(
        Modifier.fillMaxWidth().clip(shape).background(bg).border(1.dp, fg.copy(alpha = 0.7f), shape)
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = fg, modifier = Modifier.size(28.dp))
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = fg, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
            if (basis != null) BasisTag(basis, title)
        }
        if (onClick != null) Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, stringResource(R.string.tab_diagnosis), tint = fg)
    }
}

@Composable
private fun StateWord(def: PidDef, live: LiveValue?, engineOn: Boolean, center: Boolean = false) {
    val s = valueState(def, live?.value, engineOn)
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = if (center) Arrangement.Center else Arrangement.Start) {
        s.icon?.let { Icon(it, null, tint = s.color, modifier = Modifier.size(15.dp)); Spacer(Modifier.width(4.dp)) }
        Text(s.label, style = MaterialTheme.typography.labelLarge, color = s.color, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** Ploščica »Jasno stanje« (FS-DSH-14): ime, velika vrednost, potek zadnjih 5 minut in beseda o stanju. */
@Composable
private fun ValueTile(modifier: Modifier, app: AppServices, def: PidDef, live: LiveValue?, engineOn: Boolean, onClick: () -> Unit) {
    val s = valueState(def, live?.value, engineOn)
    val tick by produceState(0, def.key) { while (true) { delay(1_000); value++ } }
    val samples = remember(live, tick) { app.obd.chartHistory(def.key, SPARK_MS) }
    Tile(modifier, onClick) {
        Text(def.name.get(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.weight(1f))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(Fmt.value(def, live?.value), fontSize = 34.sp, style = Numerals,
                color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
            Text(" " + def.unit, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 4.dp), maxLines = 1)
        }
        Sparkline(samples, SPARK_MS, (def.max - def.min) * 0.04, s.color, Modifier.fillMaxWidth().height(30.dp))
        StateWord(def, live, engineOn)
    }
}

/** Ploščica »Kokpit« (FS-DSH-15): majhen merilnik, ime in stanje. */
@Composable
private fun GaugeTile(modifier: Modifier, def: PidDef, live: LiveValue?, engineOn: Boolean, onClick: () -> Unit) {
    val s = valueState(def, live?.value, engineOn)
    val (lo, hi) = scaleOf(def)
    Tile(modifier, onClick) {
        ArcGauge(live?.value, lo, hi, Fmt.value(def, live?.value), def.unit, s.color, Modifier.align(Alignment.CenterHorizontally), maxWidth = 190.dp)
        Text(def.name.get(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2,
            overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.weight(1f))
        StateWord(def, live, engineOn, center = true)
    }
}

@Composable
private fun Tile(modifier: Modifier, onClick: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    val shape = MaterialTheme.shapes.large
    Column(
        modifier.clip(shape).background(MaterialTheme.colorScheme.surface).border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
            .clickable(role = Role.Button, onClick = onClick).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp), content = content,
    )
}

/** Razpon merilnika, v katerem se sprememba res vidi (npr. 12 V akumulator 10–16 V). */
private fun scaleOf(def: PidDef): Pair<Double, Double> = when (def.key) {
    PidKeys.ADAPTER_VOLTAGE, 0x42 -> 10.0 to 16.0
    0x5C -> 0.0 to 150.0
    PidKeys.COOLANT -> 0.0 to 130.0
    0x46, 0x0F -> -20.0 to 60.0
    else -> def.min to def.max
}

/** Veliki števec: vrtljaji (pri električnem avtu hitrost) z modrim lokom do meje, dokler je motor hladen. */
@Composable
private fun MainGauge(key: Int, live: LiveValue?, warm: WarmUp.State?, redline: Double?, diesel: Boolean, onClick: () -> Unit) {
    val def = PidCatalog[key] ?: return
    val st = LocalStatus.current
    val isRpm = key == PidKeys.RPM
    val v = live?.value
    val limit = warm?.maxRpm?.takeIf { isRpm }
    val max = if (!isRpm) def.max else redline?.let { ceil((it + 400) / 1000) * 1000 } ?: if (diesel) 5000.0 else 7000.0
    val red = if (isRpm) redline ?: (if (diesel) 4500.0 else 6000.0) else null
    val over = limit != null && v != null && v > limit
    val color = if (over || (red != null && v != null && v >= red)) st.danger else st.accent
    Tile(Modifier.fillMaxWidth(), onClick) {
        ArcGauge(
            v, if (isRpm) 0.0 else def.min, max, Fmt.value(def, v), if (isRpm) stringResource(R.string.unit_rpm) else def.unit, color,
            Modifier.align(Alignment.CenterHorizontally), big = true, limit = limit?.toDouble(), redFrom = red,
            tickStep = if (isRpm) 1000.0 else 20.0, tickDiv = if (isRpm) 1000.0 else 1.0,
        )
        val note: Triple<String, Color, ImageVector>? = when {
            !isRpm -> null
            over -> Triple(stringResource(R.string.warm_overrev), st.danger, Icons.Filled.Warning)
            limit != null -> Triple(stringResource(R.string.cockpit_limit, Fmt.num(warm.tempC, 0), Fmt.num(limit.toDouble(), 0)), st.info, AppIcons.Snowflake)
            v != null && v < 400 -> Triple(stringResource(R.string.state_engine_off), st.muted, Icons.Filled.Info)
            warm != null -> Triple(stringResource(R.string.warm_ready), st.ok, Icons.Filled.CheckCircle)
            else -> null
        }
        if (note != null) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            Icon(note.third, null, tint = note.second, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(note.first, color = note.second, style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.Center, modifier = Modifier.weight(1f, fill = false))
            if (limit != null) BasisTag(Basis.WARM_UP, stringResource(R.string.warm_warming))
        }
        // začetek rdečega polja pozna le uporabnik; splošna vrednost mora biti označena kot ocena
        if (isRpm && redline == null) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.redline_general), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f, fill = false))
            BasisTag(Basis.REDLINE, stringResource(R.string.redline_general))
        }
    }
}

/** Izbira ploščic: samodejno po pogonu ali do [HomeTiles.MAX] poljubnih senzorjev. */
@Composable
private fun TilePicker(app: AppServices, current: List<Int>, onAuto: () -> Unit, onDismiss: () -> Unit, onSave: (List<Int>) -> Unit) {
    val supported by app.obd.supported.collectAsStateWithLifecycle()
    val unavailable by app.obd.unavailable.collectAsStateWithLifecycle()
    var picked by remember { mutableStateOf(current) }
    // trenutno prikazani najprej, nato ostali po skupinah
    val all = remember(supported, unavailable) {
        current.mapNotNull { PidCatalog[it] } +
            PidCatalog.displayable(supported).filter { it.key !in unavailable && it.key !in current }.sortedBy { it.category.ordinal }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.home_edit)) },
        text = {
            Column {
                Text(stringResource(R.string.home_edit_text, HomeTiles.MAX), style = MaterialTheme.typography.bodySmall)
                TextButton(onClick = onAuto) { Text(stringResource(R.string.home_auto)) }
                LazyColumn(Modifier.heightIn(max = 380.dp)) {
                    items(all, key = { it.key }) { def ->
                        val on = def.key in picked
                        val enabled = on || picked.size < HomeTiles.MAX
                        Row(
                            Modifier.fillMaxWidth().clickable(enabled = enabled, role = Role.Checkbox) { picked = if (on) picked - def.key else picked + def.key }.padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Checkbox(on, onCheckedChange = null, enabled = enabled, modifier = Modifier.padding(8.dp))
                            Text(def.name.get() + if (def.unit.isNotEmpty()) " (${def.unit})" else "", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { onSave(picked) }, enabled = picked.isNotEmpty()) { Text(stringResource(R.string.done)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}
