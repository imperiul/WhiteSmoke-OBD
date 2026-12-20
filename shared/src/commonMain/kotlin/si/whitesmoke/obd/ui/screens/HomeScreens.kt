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
import si.whitesmoke.obd.ui.components.CombustionDiagram
import si.whitesmoke.obd.ui.components.CombustionParts
import si.whitesmoke.obd.ui.components.ModeTitle
import si.whitesmoke.obd.ui.components.PanelShape
import si.whitesmoke.obd.data.SpecFromCar
import si.whitesmoke.obd.obd.pid.TypicalRanges
import si.whitesmoke.obd.ui.theme.Overline
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import si.whitesmoke.obd.ui.components.valueState
import si.whitesmoke.obd.ui.theme.LocalStatus
import si.whitesmoke.obd.ui.theme.Numerals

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
    val set = rememberFuel(app, vehicle)
    val fuel = if (set == FuelType.UNKNOWN && hv != null) (if (hv.electric) FuelType.ELECTRIC else FuelType.HYBRID) else set
    val electric = fuel == FuelType.ELECTRIC
    val connected = state is ConnectionState.Connected
    val auto = remember(fuel, supported, unavailable, cockpit) { HomeTiles.auto(fuel, supported, unavailable, cockpit) }
    // izbrane ploščice, ki jih povezano vozilo ne pošilja, se ne pokažejo (FS-UI-15)
    val keys = chosen?.let { c -> if (connected) c.filter { PidCatalog.available(it, supported, unavailable) } else c } ?: auto
    val tiles = keys.mapNotNull { PidCatalog[it] }
    val main = if (electric) PidKeys.SPEED else PidKeys.RPM

    // shema motorja z notranjim izgorevanjem, dokler ni (ali ni mogoče dobiti) naprednih podatkov hibrida
    val hvPending = hv != null && app.obd.canReadHybrid && battery?.silent != true
    val combustion = connected && !electric && !hvPending && PidCatalog.available(PidKeys.RPM, supported, unavailable)
    val drive = if (combustion && !cockpit) CombustionKeys.filter { PidCatalog.available(it, supported, unavailable) }.toSet() else emptySet()
    DisposableEffect(keys, main, drive) {
        app.obd.setDemand("home", keys.toSet() + drive + if (electric) setOf(main) else setOf(main, PidKeys.COOLANT, 0x5C))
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
        // »Jasno stanje« sega od roba do roba (servisna risba); »Kokpit« ostane z merilniki v okvirjih
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = if (cockpit) 12.dp else 0.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(if (cockpit) 10.dp else 12.dp),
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
                    insights.filter { it.severity >= Severity.WARN }.maxByOrNull(::urgency)?.let { StatusCard(listOf(it), null, rpm, goDiagnosis) }
                } else StatusCard(insights, warm, rpm, goDiagnosis)
                if (hv != null) HybridMiniCard(app, hv, goHybrid)
                if (combustion && !cockpit) CombustionCard(app, values, supported, unavailable, vehicle?.spec?.turbo == true, fuel == FuelType.DIESEL)
                // brez naprednih podatkov povemo, zakaj je pri električnem vozilu malo vrednosti
                if (electric && (hv == null || battery?.silent == true)) SectionCard { Text(stringResource(R.string.ev_notice), style = MaterialTheme.typography.bodySmall) }
                val hair = MaterialTheme.colorScheme.outlineVariant
                if (!cockpit) SectionCard(title = stringResource(R.string.bars_title), aside = stringResource(R.string.home_band), flush = true) {
                    Column {
                        tiles.chunked(columns).forEach { row ->
                            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min).hairline(hair, top = true)) {
                                row.forEachIndexed { i, def ->
                                    val m = Modifier.weight(1f).fillMaxHeight().hairline(hair, end = i < columns - 1)
                                    if (PidKeys.isGps(def.key) && def.key != PidKeys.GPS_SPEED && def.key != PidKeys.GPS_ALT && def.key != PidKeys.GPS_ACC)
                                        Box(m.padding(8.dp)) { CompassView(app, compact = true) }
                                    else ValueCell(m, def, values[def.key], engineOn) { detail = def }
                                }
                                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                    }
                }
                if (cockpit) tiles.chunked(columns).forEach { row ->
                    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        row.forEach { def ->
                            val m = Modifier.weight(1f).fillMaxHeight()
                            when {
                                def.key == PidKeys.GPS_LAT || def.key == PidKeys.GPS_LON || def.key == PidKeys.GPS_BEARING ->
                                    SectionCard(m) { CompassView(app, compact = true) }
                                else -> GaugeTile(m, def, values[def.key], engineOn) { detail = def }
                            }
                        }
                        repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
                if (body.usable(bodyFamily)) BodyEntryCard(goBody)
                Row(Modifier.padding(horizontal = if (cockpit) 0.dp else 4.dp), verticalAlignment = Alignment.CenterVertically) {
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

/** pri enaki resnosti ima prednost, kar zahteva ukrep zdaj (regeneracija filtra: ne ugašaj motorja) */
private fun urgency(i: Insight): Int = i.severity.ordinal * 2 + if (i.id == "dpf-regen") 1 else 0

/** Ena ugotovitev v enem stavku: najprej nevarnost, nato opozorilo, hladen motor in šele na koncu »vse v redu«. */
@Composable
private fun StatusCard(insights: List<Insight>, warm: WarmUp.State?, rpm: Double?, goDiagnosis: () -> Unit) {
    val st = LocalStatus.current
    val worst = insights.filter { it.severity >= Severity.WARN }.maxByOrNull(::urgency)
    val maxRpm = warm?.maxRpm
    val over = WarmUp.isOver(rpm, maxRpm)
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
    // ena vrstica stanja (»servisna risba«): ploskev z barvnim pasom ob levem robu, beseda in ikona v barvi stanja
    Row(
        Modifier.fillMaxWidth().height(IntrinsicSize.Min).clip(PanelShape).background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, PanelShape)
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.width(4.dp).fillMaxHeight().background(fg))
        Spacer(Modifier.width(12.dp))
        Icon(icon, null, tint = fg, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f).padding(vertical = 12.dp)) {
            Text(title, color = fg, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
            if (basis != null) BasisTag(basis, title)
        }
        if (onClick != null) Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, stringResource(R.string.tab_diagnosis), tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(end = 8.dp))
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

/** tanka črta ob robu celice (mreža vrednosti kot tabela na risbi) */
private fun Modifier.hairline(c: Color, top: Boolean = false, end: Boolean = false): Modifier = if (!top && !end) this else drawBehind {
    val w = 1.dp.toPx()
    if (top) drawLine(c, Offset(0f, w / 2), Offset(size.width, w / 2), w)
    if (end) drawLine(c, Offset(size.width - w / 2, 0f), Offset(size.width - w / 2, size.height), w)
}

/**
 * Celica »Jasno stanje« (FS-DSH-14, prenova 20. 12. 2026): ime, velika vrednost in lestvica z zelenim pasom običajnih
 * vrednosti in oranžnim kazalcem. Stanje se izpiše le, ko ni običajno; potek je en dotik stran (razlaga senzorja).
 */
@Composable
private fun ValueCell(modifier: Modifier, def: PidDef, live: LiveValue?, engineOn: Boolean, onClick: () -> Unit) {
    val s = valueState(def, live?.value, engineOn)
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Column(modifier.clickable(role = Role.Button, onClick = onClick).padding(start = 16.dp, end = 12.dp, top = 10.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(def.name.get().uppercase(), style = Overline.copy(fontSize = 12.sp), color = muted, maxLines = 2, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.weight(1f))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(Fmt.value(def, live?.value), fontSize = 34.sp, style = Numerals, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
            Text(" " + def.unit, style = MaterialTheme.typography.bodyMedium, color = muted, modifier = Modifier.padding(bottom = 4.dp), maxLines = 1)
        }
        ValueScale(def, live?.value)
        if (!s.quiet) StateWord(def, live, engineOn)
    }
}

/** Lestvica kot na merilniku: kljukice, običajno območje kot zelen pas, vrednost kot oranžen kazalec. */
@Composable
private fun ValueScale(def: PidDef, value: Double?) {
    val vehicle = LocalVehicle.current
    val st = LocalStatus.current
    val track = MaterialTheme.colorScheme.surfaceVariant
    val tick = MaterialTheme.colorScheme.onSurfaceVariant
    val range = TypicalRanges.of(def, vehicle?.spec, vehicle?.year)
    val (lo, hi) = if (range != null) {
        val span = (range.endInclusive - range.start).coerceAtLeast((def.max - def.min) * 0.05)
        maxOf(def.min, range.start - span * 0.6) to minOf(def.max, range.endInclusive + span * 0.6)
    } else scaleOf(def)
    Canvas(Modifier.fillMaxWidth().height(20.dp)) {
        fun x(v: Double) = (((v - lo) / (hi - lo)).coerceIn(0.0, 1.0) * size.width).toFloat()
        val y = 8.dp.toPx()
        drawRect(track, Offset(0f, y), Size(size.width, 3.dp.toPx()))
        range?.let { drawRect(st.ok.copy(alpha = 0.55f), Offset(x(it.start), y - 1.dp.toPx()), Size(x(it.endInclusive) - x(it.start), 5.dp.toPx())) }
        for (i in 0..10) {
            val tx = size.width * i / 10f
            drawLine(tick, Offset(tx, y + 4.dp.toPx()), Offset(tx, y + (if (i % 5 == 0) 10 else 7).dp.toPx()), 1.dp.toPx())
        }
        if (value != null) {
            val vx = x(value)
            drawPath(Path().apply { moveTo(vx, y + 4.dp.toPx()); lineTo(vx - 5.dp.toPx(), y - 7.dp.toPx()); lineTo(vx + 5.dp.toPx(), y - 7.dp.toPx()); close() }, st.accent)
        }
    }
}

/** PID-i sheme motorja z notranjim izgorevanjem (berejo se le, če jih vozilo podpira) */
private val CombustionKeys = listOf(PidKeys.ENGINE_LOAD, 0x0B, 0x33, 0x2F, 0x3C, PidKeys.sub(0x7A, 0), PidKeys.ADAPTER_VOLTAGE)

/** Razdelek »Motor in pogon«: shema v obrisu avta z živimi vrednostmi (FS-DSH-16). */
@Composable
private fun CombustionCard(app: AppServices, values: Map<Int, LiveValue>, supported: Set<Int>, unavailable: Set<Int>, turboSpec: Boolean, diesel: Boolean) {
    fun v(k: Int) = values[k]?.value?.takeIf { PidCatalog.available(k, supported, unavailable) }
    val rpm = v(PidKeys.RPM)
    val kmh = v(PidKeys.SPEED)
    val load = v(PidKeys.ENGINE_LOAD)
    val on = (rpm ?: 0.0) > 400
    val turbo = turboSpec || supported.any { it in SpecFromCar.TURBO_PIDS }
    val boost = if (turbo) v(0x0B)?.let { ((it - (v(0x33) ?: 101.0)) / 100).coerceAtLeast(0.0) } else null
    val dpfKey = PidKeys.sub(0x7A, 0)
    val parts = CombustionParts(
        engineOn = on, moving = (kmh ?: 0.0) > 1, rpm = rpm, turbo = turbo, boostBar = boost,
        dpf = diesel && PidCatalog.available(dpfKey, supported, unavailable), dpfKpa = v(dpfKey), catC = v(0x3C),
        fuelPct = v(0x2F), volts = values[PidKeys.ADAPTER_VOLTAGE]?.value ?: v(0x42),
    )
    val mode = stringResource(when {
        !on -> R.string.state_engine_off
        (kmh ?: 0.0) < 2 -> R.string.drv_idle
        load != null && load < 12 -> R.string.drv_coast
        load != null && load > 60 -> R.string.drv_load
        else -> R.string.drv_drive
    }).replaceFirstChar { it.uppercase() }
    SectionCard(title = stringResource(R.string.drv_ice_title)) {
        ModeTitle(mode, kmh?.takeIf { on }?.let { Fmt.num(it, 0) + " km/h" + (load?.let { l -> " · " + Fmt.num(l, 0) + " %" } ?: "") })
        CombustionDiagram(parts)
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
    val over = WarmUp.isOver(v, limit)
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
