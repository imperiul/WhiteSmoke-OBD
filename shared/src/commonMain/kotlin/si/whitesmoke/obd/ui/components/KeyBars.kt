package si.whitesmoke.obd.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import si.whitesmoke.obd.i18n.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.AppServices
import si.whitesmoke.obd.data.FuelType
import si.whitesmoke.obd.obd.pid.PidCatalog
import si.whitesmoke.obd.obd.pid.PidDef
import si.whitesmoke.obd.obd.pid.PidKeys
import si.whitesmoke.obd.obd.pid.RangeStatus
import si.whitesmoke.obd.obd.pid.TypicalRanges
import si.whitesmoke.obd.obd.pid.Zone

/**
 * Ključne vrednosti v ležečih stolpcih (FS-DSH-10, zahteva lastnika 7. 12. 2026): do 6 najpomembnejših vrednosti
 * (pri hibridih najprej visokonapetostna baterija), vsaka kot vodoraven stolpec. Svetlo zeleni pas je običajno
 * območje; stolpec je obarvan po stanju (zeleno = v mejah, oranžno = pod/nad mejo, rdeče = visoko) z ikono in
 * besedilom (GR-UX-02 – stanje nikoli samo z barvo).
 */
object KeyBars {
    /** vrstni red pomembnosti; prikaže se prvih [MAX] razpoložljivih */
    fun candidates(hybrid: Boolean): List<Int> = buildList {
        if (hybrid) add(0x5B)
        addAll(listOf(0x5C, PidKeys.COOLANT, PidKeys.ADAPTER_VOLTAGE, PidKeys.sub(0x70, 1), 0x0B, 0x0F, 0x2F, PidKeys.ENGINE_LOAD))
        if (!hybrid) add(0x5B)
    }

    const val MAX = 6

    /** Izbor vrednosti: [supported] = PID-i, ki jih vozilo podpira (prazno = še ni znano → privzeti nabor). */
    fun pick(hybrid: Boolean, supported: Set<Int>, max: Int = MAX): List<Int> {
        val all = candidates(hybrid)
        if (supported.isEmpty()) return all.filter { it != 0x0B && (hybrid || it != 0x5B) }.take(max)
        val ok = all.filter { k -> k == PidKeys.ADAPTER_VOLTAGE || PidCatalog[k]?.pid in supported }
        // tlak polnjenja: raje pravi turbo (0x70), sicer tlak v kolektorju
        val noDup = if (PidKeys.sub(0x70, 1) in ok) ok - 0x0B else ok
        return noDup.take(max)
    }
}

@Composable
fun KeyBarsCard(app: AppServices) {
    val supported by app.obd.supported.collectAsStateWithLifecycle()
    val values by app.obd.values.collectAsStateWithLifecycle()
    val vehicle = LocalVehicle.current
    val hybrid = vehicle?.spec?.fuel == FuelType.HYBRID || (0x5B in supported && (vehicle?.spec?.fuel ?: FuelType.UNKNOWN) == FuelType.UNKNOWN)
    val keys = remember(supported, hybrid) { KeyBars.pick(hybrid, supported) }
    val token = remember { Any() }
    DisposableEffect(keys) {
        val id = "keybars-" + keys.toString().hashCode() + "-" + token.hashCode()
        app.obd.setDemand(id, keys.toSet())
        onDispose { app.obd.setDemand(id, emptySet()) }
    }
    Text(stringResource(R.string.bars_title).uppercase(), style = si.whitesmoke.obd.ui.theme.Overline, color = MaterialTheme.colorScheme.primary)
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        keys.mapNotNull { PidCatalog[it] }.forEach { def -> KeyBar(def, values[def.key]?.value, vehicle) }
    }
    Text(stringResource(R.string.bars_legend), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun KeyBar(def: PidDef, value: Double?, vehicle: si.whitesmoke.obd.data.Vehicle?) {
    val st = si.whitesmoke.obd.ui.theme.LocalStatus.current
    val range = TypicalRanges.of(def, vehicle?.spec, vehicle?.year)
    val zone = value?.let { def.zoneOf(it) }
    val status = if (value != null && range != null) TypicalRanges.status(value, range) else null
    val danger = zone == Zone.HIGH
    val (fg, label, icon) = when {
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
    Column(Modifier.fillMaxWidth().semantics { contentDescription = desc }) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(def.name.get(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1,
                overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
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
