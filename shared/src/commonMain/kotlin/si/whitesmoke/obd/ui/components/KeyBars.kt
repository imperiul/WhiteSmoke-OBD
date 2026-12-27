package si.whitesmoke.obd.ui.components

import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import si.whitesmoke.obd.AppServices
import si.whitesmoke.obd.data.FuelType
import si.whitesmoke.obd.data.Vehicle
import si.whitesmoke.obd.health.WarmUp
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.stringResource
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.obd.pid.PidCatalog
import si.whitesmoke.obd.obd.pid.PidDef
import si.whitesmoke.obd.obd.pid.PidKeys
import si.whitesmoke.obd.obd.pid.RangeStatus
import si.whitesmoke.obd.obd.pid.TypicalRanges
import si.whitesmoke.obd.obd.pid.Zone
import si.whitesmoke.obd.ui.theme.LocalStatus
import si.whitesmoke.obd.ui.theme.Overline
import si.whitesmoke.obd.ui.theme.StatusColors

/**
 * Ključne vrednosti v ležečih stolpcih (FS-DSH-10, zahteva lastnika 7. 12. 2026): do 6 najpomembnejših vrednosti
 * (pri hibridih najprej visokonapetostna baterija), vsaka kot vodoraven stolpec. Svetlo zeleni pas je običajno
 * območje; stolpec je obarvan po stanju (zeleno = v mejah, oranžno = pod/nad mejo, rdeče = visoko) z ikono in
 * besedilom (GR-UX-02 – stanje nikoli samo z barvo).
 */
object KeyBars {
    /** vrstni red pomembnosti; prikaže se prvih [MAX] razpoložljivih */
    fun candidates(hybrid: Boolean, electric: Boolean = false): List<Int> = if (electric) listOf(0x5B, PidKeys.ADAPTER_VOLTAGE, 0x46, 0x0F) else buildList {
        if (hybrid) add(0x5B)
        addAll(listOf(0x5C, PidKeys.COOLANT, PidKeys.ADAPTER_VOLTAGE, PidKeys.sub(0x70, 1), 0x0B, 0x0F, 0x2F, PidKeys.ENGINE_LOAD))
        if (!hybrid) add(0x5B)
    }

    const val MAX = 6

    /** Izbor vrednosti: [supported] = PID-i, ki jih vozilo podpira (prazno = še ni znano → privzeti nabor). */
    fun pick(hybrid: Boolean, supported: Set<Int>, max: Int = MAX, electric: Boolean = false, unavailable: Set<Int> = emptySet()): List<Int> {
        val all = candidates(hybrid, electric)
        if (supported.isEmpty()) return all.filter { it != 0x0B && (hybrid || electric || it != 0x5B) }.take(max)
        val ok = all.filter { PidCatalog.available(it, supported, unavailable) }
        // tlak polnjenja: raje pravi turbo (0x70), sicer tlak v kolektorju
        val noDup = if (PidKeys.sub(0x70, 1) in ok) ok - 0x0B else ok
        return noDup.take(max)
    }
}

@Composable
fun KeyBarsCard(app: AppServices) {
    val supported by app.obd.supported.collectAsStateWithLifecycle()
    val unavailable by app.obd.unavailable.collectAsStateWithLifecycle()
    val live by app.obd.values.collectAsStateWithLifecycle()
    val state by app.obd.state.collectAsStateWithLifecycle()
    // po prekinjeni povezavi stare številke niso več podatek
    val values = if (state is ConnectionState.Connected) live else emptyMap()
    val vehicle = LocalVehicle.current
    val fuel = si.whitesmoke.obd.ui.screens.rememberFuel(app, vehicle)
    val hybrid = fuel == FuelType.HYBRID || (0x5B in supported && fuel == FuelType.UNKNOWN)
    val electric = fuel == FuelType.ELECTRIC
    val keys = remember(supported, unavailable, hybrid, electric) { KeyBars.pick(hybrid, supported, electric = electric, unavailable = unavailable) }
    val token = remember { Any() }
    DisposableEffect(keys) {
        val id = "keybars-" + keys.toString().hashCode() + "-" + token.hashCode()
        app.obd.setDemand(id, keys.toSet() + if (electric) emptySet() else setOf(PidKeys.RPM))
        onDispose { app.obd.setDemand(id, emptySet()) }
    }
    Text(stringResource(R.string.bars_title).uppercase(), style = Overline, color = MaterialTheme.colorScheme.primary)
    if (electric) Text(stringResource(R.string.ev_notice), style = MaterialTheme.typography.bodySmall)
    WarmUp.of(values[0x5C]?.value, values[PidKeys.COOLANT]?.value, fuel)?.let { WarmUpBanner(it, values[PidKeys.RPM]?.value) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        keys.mapNotNull { PidCatalog[it] }.forEach { def -> KeyBar(def, values[def.key]?.value, vehicle) }
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(R.string.bars_legend), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
        BasisTag(Basis.RANGE, stringResource(R.string.bars_title))
    }
}

/**
 * Ali motor že prenese višje vrtljaje (FS-DSH-12): vrednost je lahko »v mejah«, olje pa še hladno. Barva + ikona +
 * besedilo + priporočena meja vrtljajev.
 */
@Composable
private fun WarmUpBanner(s: WarmUp.State, rpm: Double?) {
    val st = LocalStatus.current
    val open = LocalDetails.current
    // previsoki vrtljaji pri hladnem olju: najpomembnejše opozorilo za voznika
    val over = WarmUp.isOver(rpm, s.maxRpm)
    val (fg, bg) = if (over) st.danger to st.dangerSoft else when (s.phase) {
        WarmUp.Phase.COLD -> st.info to st.infoSoft
        WarmUp.Phase.WARMING -> st.warn to st.warnSoft
        WarmUp.Phase.READY -> st.ok to st.okSoft
    }
    val source = stringResource(if (s.fromOil) R.string.warm_oil else R.string.warm_coolant, Fmt.num(s.tempC, 0))
    Row(
        Modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium).background(bg).clickable(role = Role.Button) { Detail.pid(if (s.fromOil) 0x5C else PidKeys.COOLANT)?.let(open) }.padding(10.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(if (over) Icons.Filled.Warning else if (s.phase == WarmUp.Phase.READY) Icons.Filled.CheckCircle else AppIcons.Snowflake, null, tint = fg, modifier = Modifier.size(24.dp))
        Column(Modifier.weight(1f)) {
            Text(stringResource(if (over) R.string.warm_overrev else when (s.phase) {
                WarmUp.Phase.COLD -> R.string.warm_cold
                WarmUp.Phase.WARMING -> R.string.warm_warming
                WarmUp.Phase.READY -> R.string.warm_ready
            }), color = fg, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(source + (s.maxRpm?.let { " " + stringResource(R.string.warm_limit, Fmt.num(it.toDouble(), 0)) } ?: ""), style = MaterialTheme.typography.bodySmall)
        }
        BasisTag(Basis.WARM_UP, stringResource(R.string.warm_warming))
    }
}

/** Stanje vrednosti z barvo, besedo in ikono – enako na stolpcih, ploščicah in merilnikih. */
class ValueState(val color: Color, val label: String, val icon: ImageVector?, val quiet: Boolean = false)

/** vrednosti, ki se med vožnjo stalno spreminjajo: meja »pod/nad« bi voznika le begala */
private val LIVE_KEYS = setOf(PidKeys.RPM, PidKeys.SPEED, PidKeys.ENGINE_LOAD, 0x0B, 0x10, 0x11, 0x0E, 0x5E, 0x46, PidKeys.sub(0x70, 1), PidKeys.GPS_SPEED)

@Composable
fun valueState(def: PidDef, value: Double?, engineOn: Boolean): ValueState {
    val st = LocalStatus.current
    val vehicle = LocalVehicle.current
    if (value == null) return ValueState(st.muted, stringResource(R.string.no_value_yet), null)
    keyHint(def, value, st)?.let { return ValueState(it.first, it.second, it.third) }
    val zone = def.zoneOf(value)
    if (def.key == PidKeys.RPM && value < 400) return ValueState(st.muted, stringResource(R.string.state_engine_off), null)
    if (zone == Zone.HIGH) return ValueState(st.danger, stringResource(R.string.range_above), Icons.Filled.Warning)
    if (def.key in LIVE_KEYS) return ValueState(MaterialTheme.colorScheme.primary, stringResource(R.string.state_live), null, quiet = true)
    if (def.key == PidKeys.ADAPTER_VOLTAGE && engineOn && value in 13.2..14.9) return ValueState(st.ok, stringResource(R.string.state_charging), Icons.Filled.CheckCircle, quiet = true)
    // pri delujočem motorju je napetost pod 13,2 V znak, da alternator ne polni (enako pravilo kot opozorilo »charging«)
    if ((def.key == PidKeys.ADAPTER_VOLTAGE || def.key == 0x42) && engineOn && value < 13.2) return ValueState(if (value < 12.8) st.danger else st.warn, stringResource(R.string.state_not_charging), Icons.Filled.Warning)
    val range = TypicalRanges.of(def, vehicle?.spec, vehicle?.year)
    return when (range?.let { TypicalRanges.status(value, it) }) {
        RangeStatus.IN -> ValueState(st.ok, stringResource(R.string.range_in), Icons.Filled.CheckCircle, quiet = true)
        RangeStatus.BELOW -> ValueState(st.warn, stringResource(R.string.range_below), Icons.Filled.Info)
        RangeStatus.ABOVE -> ValueState(st.warn, stringResource(R.string.range_above), Icons.Filled.Warning)
        null -> if (zone == Zone.NORMAL) ValueState(st.ok, stringResource(R.string.range_in), Icons.Filled.CheckCircle, quiet = true)
            else ValueState(MaterialTheme.colorScheme.primary, stringResource(R.string.state_live), null, quiet = true)
    }
}

/** Posebno stanje vrednosti, ki je sicer lahko »v mejah«: hladno / ogrevanje (olje, hladilna tekočina), rezerva goriva. */
@Composable
private fun keyHint(def: PidDef, value: Double?, st: StatusColors): Triple<Color, String, ImageVector>? {
    if (value == null) return null
    val phase = when (def.key) { 0x5C -> WarmUp.oilPhase(value); PidKeys.COOLANT -> WarmUp.coolantPhase(value); else -> null }
    return when {
        phase == WarmUp.Phase.COLD -> Triple(st.info, stringResource(R.string.state_cold), AppIcons.Snowflake)
        phase == WarmUp.Phase.WARMING -> Triple(st.warn, stringResource(R.string.state_warming), AppIcons.Snowflake)
        def.key == 0x2F && value < 12 -> Triple(st.warn, stringResource(R.string.state_reserve), Icons.Filled.Warning)
        else -> null
    }
}

@Composable
private fun KeyBar(def: PidDef, value: Double?, vehicle: Vehicle?) {
    val st = LocalStatus.current
    val range = TypicalRanges.of(def, vehicle?.spec, vehicle?.year)
    val zone = value?.let { def.zoneOf(it) }
    val status = if (value != null && range != null) TypicalRanges.status(value, range) else null
    val danger = zone == Zone.HIGH
    val (fg, label, icon) = keyHint(def, value, st) ?: when {
        value == null -> Triple(st.muted, stringResource(R.string.no_value_yet), Icons.Filled.Info)
        danger -> Triple(st.danger, stringResource(R.string.range_above), Icons.Filled.Warning)
        status == RangeStatus.IN || (status == null && zone == Zone.NORMAL) -> Triple(st.ok, stringResource(R.string.range_in), Icons.Filled.CheckCircle)
        status == RangeStatus.BELOW -> Triple(st.warn, stringResource(R.string.range_below), Icons.Filled.Info)
        status == RangeStatus.ABOVE -> Triple(st.warn, stringResource(R.string.range_above), Icons.Filled.Warning)
        else -> Triple(st.info, "", Icons.Filled.Info)
    }
    // prikazano območje: običajne meje ± 60 % širine, omejeno na fizične meje senzorja
    val (lo, hi) = if (range != null) {
        val span = (range.endInclusive - range.start).coerceAtLeast((def.max - def.min) * 0.05)
        maxOf(def.min, range.start - span * 0.6) to minOf(def.max, range.endInclusive + span * 0.6)
    } else def.min to def.max
    val track = MaterialTheme.colorScheme.surfaceVariant
    val band = st.ok.copy(alpha = 0.22f)
    val tick = MaterialTheme.colorScheme.onSurfaceVariant
    val needle = MaterialTheme.colorScheme.onSurface
    val desc = "${def.name.get()} ${Fmt.value(def, value)} ${def.unit} $label"
    val open = LocalDetails.current
    Column(Modifier.fillMaxWidth().clickable(role = Role.Button) { open(Detail.Sensor(def)) }.semantics { contentDescription = desc }) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(def.name.get(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1,
                overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            // stanje tudi z besedo, ne le z barvo in ikono
            if (value != null && label.isNotEmpty()) Text("$label ", style = MaterialTheme.typography.labelMedium, color = fg, maxLines = 1)
            Icon(icon, null, tint = fg, modifier = Modifier.size(14.dp))
            Text(" " + Fmt.value(def, value), style = MaterialTheme.typography.titleMedium, color = fg)
            Text(" " + def.unit, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        // linearni merilnik: tanka lestvica, normalno območje kot pas z oklepajema, vrednost kot polnilo in kazalec
        Canvas(Modifier.fillMaxWidth().height(16.dp)) {
            fun x(v: Double) = (((v - lo) / (hi - lo)).coerceIn(0.0, 1.0) * size.width).toFloat()
            val th = 6.dp.toPx()
            val top = (size.height - th) / 2
            val r = CornerRadius(2.dp.toPx())
            drawRoundRect(track, Offset(0f, top), Size(size.width, th), cornerRadius = r)
            range?.let { drawRect(band, Offset(x(it.start), 0f), Size(x(it.endInclusive) - x(it.start), size.height)) }
            if (value != null) drawRoundRect(fg, Offset(0f, top), Size(x(value).coerceAtLeast(th), th), cornerRadius = r)
            range?.let {
                listOf(it.start, it.endInclusive).forEach { m -> drawLine(tick, Offset(x(m), 0f), Offset(x(m), size.height), 1.5.dp.toPx()) }
            }
            if (value != null) {
                val vx = x(value).coerceIn(1.5.dp.toPx(), size.width - 1.5.dp.toPx())
                drawLine(needle, Offset(vx, 0f), Offset(vx, size.height), 3.dp.toPx())
            }
        }
    }
}
