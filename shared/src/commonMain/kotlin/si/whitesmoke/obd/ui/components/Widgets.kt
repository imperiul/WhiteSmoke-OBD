package si.whitesmoke.obd.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import si.whitesmoke.obd.i18n.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.AppLanguage
import si.whitesmoke.obd.i18n.Lang
import si.whitesmoke.obd.obd.LiveValue
import si.whitesmoke.obd.obd.Sample
import si.whitesmoke.obd.obd.pid.PidDef
import si.whitesmoke.obd.obd.pid.RangeStatus
import si.whitesmoke.obd.obd.pid.TypicalRanges
import si.whitesmoke.obd.obd.pid.Zone
import si.whitesmoke.obd.data.Vehicle
import androidx.compose.runtime.staticCompositionLocalOf
import si.whitesmoke.obd.ui.theme.LocalStatus
import kotlin.math.max
import kotlin.math.min

/** Številke v lokalnem zapisu (GR-UX-10): 1.234,5 v slovenščini. */
object Fmt {
    fun num(v: Double, decimals: Int): String = si.whitesmoke.obd.platform.formatLocalized(v, decimals, Lang.current.code)
    fun value(def: PidDef, v: Double?) = if (v == null) "–" else num(v, def.decimals)
}

/** Stanje = barva + ikona + besedilo (nikoli samo barva, GR-UX-02). */
@Composable
fun ZoneChip(zone: Zone?) {
    if (zone == null) return
    val (fg, bg) = LocalStatus.current.of(zone)
    val icon = when (zone) {
        Zone.NORMAL -> Icons.Filled.CheckCircle
        Zone.COLD, Zone.LOW -> Icons.Filled.Info
        else -> Icons.Filled.Warning
    }
    Row(
        Modifier.clip(RoundedCornerShape(50)).background(bg).padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = fg, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(4.dp))
        Text(zone.label.get(), color = fg, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
fun BigValue(def: PidDef, live: LiveValue?, size: Int = 44) {
    Row(verticalAlignment = Alignment.Bottom) {
        Text(
            Fmt.value(def, live?.value),
            fontSize = size.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.03 * size).sp,
            style = androidx.compose.ui.text.TextStyle(fontFeatureSettings = si.whitesmoke.obd.ui.theme.TABULAR),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.semantics { contentDescription = "${def.name.get()} ${Fmt.value(def, live?.value)} ${def.unit}" },
        )
        if (def.unit.isNotEmpty()) {
            Spacer(Modifier.width(6.dp))
            Text(def.unit, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 8.dp))
        }
    }
}

/**
 * Opozorilo, da se vrednost že nekaj časa ni osvežila (FS-ELM-07): prikazana številka je zadnja prejeta, ne trenutna.
 * Stanje = barva + ikona + besedilo (GR-UX). Prag [STALE_AFTER_MS] je dovolj velik tudi za počasne klone.
 */
@Composable
fun StaleNote(live: LiveValue?) {
    if (live == null) return
    val now by produceState(si.whitesmoke.obd.platform.nanoTime() / 1e6, live) {
        while (true) { kotlinx.coroutines.delay(1_000); value = si.whitesmoke.obd.platform.nanoTime() / 1e6 }
    }
    val ageS = ((now - live.timeMs) / 1000).toInt()
    if (now - live.timeMs < STALE_AFTER_MS) return
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Filled.Warning, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.error)
        Text(
            stringResource(R.string.value_stale, ageS), Modifier.padding(start = 4.dp),
            style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error,
        )
    }
}

const val STALE_AFTER_MS = 10_000.0

@Composable
fun MinMaxRow(def: PidDef, live: LiveValue?) {
    Text(
        stringResource(R.string.min_max, Fmt.value(def, live?.min), Fmt.value(def, live?.max), def.unit),
        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    TypicalRow(def, live?.value)
}

/** Aktivno vozilo (FS-VOZ-04): iz njegovih podatkov se prilagodijo običajne meje. */
val LocalVehicle = staticCompositionLocalOf<Vehicle?> { null }

/**
 * Običajne meje za orientacijo (FS-PID-06, prilagojene vozilu – FS-VOZ-04), npr. »Običajno: 85–105 °C«, in ob živi
 * vrednosti oznaka stanja (FS-PID-07): v mejah / pod mejo / nad mejo – barva + ikona + besedilo.
 */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun TypicalRow(def: PidDef, value: Double? = null) {
    val v = LocalVehicle.current
    val r = TypicalRanges.of(def, v?.spec, v?.year) ?: return
    val adapted = TypicalRanges.isAdapted(def, v?.spec, v?.year)
    // FlowRow: v ozkih (kompaktnih) karticah gre oznaka stanja v novo vrstico namesto stiskanja besedila
    androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            stringResource(
                when {
                    adapted && v?.spec?.hasEngineData == true -> R.string.typical_range_vehicle
                    adapted -> R.string.typical_range_fuel
                    else -> R.string.typical_range
                },
                Fmt.value(def, r.start), Fmt.value(def, r.endInclusive), def.unit).trim(),
            style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.align(Alignment.CenterVertically),
        )
        if (value != null) {
            val st = TypicalRanges.status(value, r)
            // hladen motor takoj po zagonu ni napaka: modra oznaka »se ogreva« namesto opozorila »pod mejo«
            val warming = st == RangeStatus.BELOW && (def.key == 0x5C || def.key == si.whitesmoke.obd.obd.pid.PidKeys.COOLANT)
            RangeChip(st, if (warming) stringResource(R.string.state_warming) else null)
        }
    }
}

@Composable
fun RangeChip(status: RangeStatus, calm: String? = null) {
    val s = LocalStatus.current
    val (fg, bg) = if (calm != null) s.info to s.infoSoft else if (status == RangeStatus.IN) s.ok to s.okSoft else s.warn to s.warnSoft
    val text = calm ?: stringResource(when (status) {
        RangeStatus.IN -> R.string.range_in
        RangeStatus.BELOW -> R.string.range_below
        RangeStatus.ABOVE -> R.string.range_above
    })
    Row(
        Modifier.clip(RoundedCornerShape(50)).background(bg).padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(if (calm != null) AppIcons.Snowflake else if (status == RangeStatus.IN) Icons.Filled.CheckCircle else Icons.Filled.Warning, null, tint = fg, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(4.dp))
        Text(text, color = fg, style = MaterialTheme.typography.labelMedium, maxLines = 1)
    }
}

/** Merilnik (gauge) – lok 240° z barvnimi območji in kazalcem. */
@Composable
fun Gauge(def: PidDef, live: LiveValue?, modifier: Modifier = Modifier, scale: Float = 1f, showNumber: Boolean = true) {
    val status = LocalStatus.current
    val track = MaterialTheme.colorScheme.outlineVariant
    val primary = MaterialTheme.colorScheme.primary
    val needle = status.accent
    val tick = MaterialTheme.colorScheme.onSurfaceVariant
    val hub = MaterialTheme.colorScheme.onSurface
    Box(modifier.fillMaxWidth().height((170 * scale).dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size((200 * scale).dp, (170 * scale).dp)) {
            val stroke = (16 * scale).dp.toPx()
            val d = min(size.width, size.height * 1.25f) - stroke * 1.7f
            val topLeft = Offset((size.width - d) / 2, stroke / 2 + 4.dp.toPx())
            val arcSize = Size(d, d)
            val c = Offset(topLeft.x + d / 2, topLeft.y + d / 2)
            // lestvica kot na armaturi: tanka podlaga, glavne in vmesne oznake
            drawArc(track, 150f, 240f, false, topLeft, arcSize, style = Stroke(stroke * 0.5f))
            for (i in 0..40) {
                val major = i % 5 == 0
                val a = ((150 + 240.0 * i / 40) * kotlin.math.PI / 180.0)
                val r1 = d / 2 - stroke * 0.55f
                val r2 = r1 - (if (major) stroke * 0.85f else stroke * 0.4f)
                drawLine(
                    tick.copy(alpha = if (major) 0.9f else 0.45f),
                    Offset(c.x + (r1 * kotlin.math.cos(a)).toFloat(), c.y + (r1 * kotlin.math.sin(a)).toFloat()),
                    Offset(c.x + (r2 * kotlin.math.cos(a)).toFloat(), c.y + (r2 * kotlin.math.sin(a)).toFloat()),
                    if (major) 2.dp.toPx() * scale else 1.dp.toPx() * scale,
                )
            }
            // območja
            var from = def.min
            for (z in def.zones) {
                val to = min(z.below, def.max)
                if (to > from) {
                    val s = ((from - def.min) / (def.max - def.min) * 240).toFloat()
                    val e = ((to - def.min) / (def.max - def.min) * 240).toFloat()
                    // barvna območja kot tanek obroč zunaj lestvice (normalno območje ostane nevtralno – poudarjeni so robovi)
                    if (z.zone != si.whitesmoke.obd.obd.pid.Zone.NORMAL) {
                        val o = stroke * 0.45f
                        drawArc(status.of(z.zone).first.copy(alpha = 0.8f), 150f + s, e - s, false,
                            Offset(topLeft.x - o, topLeft.y - o), Size(d + 2 * o, d + 2 * o), style = Stroke(stroke * 0.22f))
                    }
                }
                from = max(from, to)
            }
            live?.let {
                val frac = ((it.value - def.min) / (def.max - def.min)).coerceIn(0.0, 1.0).toFloat()
                drawArc(primary, 150f, 240f * frac, false, topLeft, arcSize, style = Stroke(stroke * 0.5f))
                val ang = ((150 + 240 * frac).toDouble() * kotlin.math.PI / 180.0)
                val r = d / 2 - stroke * 0.3f
                val back = stroke * 0.9f
                drawLine(
                    needle,
                    Offset(c.x - (back * kotlin.math.cos(ang)).toFloat(), c.y - (back * kotlin.math.sin(ang)).toFloat()),
                    Offset(c.x + (r * kotlin.math.cos(ang)).toFloat(), c.y + (r * kotlin.math.sin(ang)).toFloat()),
                    3.dp.toPx() * scale, StrokeCap.Round,
                )
                drawCircle(hub, 7.dp.toPx() * scale, c)
                drawCircle(needle, 3.dp.toPx() * scale, c)
            }
        }
        if (showNumber) {
            Column(Modifier.padding(top = (96 * scale).dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(Fmt.value(def, live?.value), fontSize = (30 * scale).sp, fontWeight = FontWeight.SemiBold,
                    style = androidx.compose.ui.text.TextStyle(fontFeatureSettings = si.whitesmoke.obd.ui.theme.TABULAR), letterSpacing = (-0.5).sp)
                Text(def.unit, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            // analogni prikaz: samo kazalec, spodaj meje lestvice in enota
            Row(
                Modifier.width((220 * scale).dp).padding(top = (146 * scale).dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(Fmt.num(def.min, 0), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(def.unit, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(Fmt.num(def.max, 0), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

/** Vrstični indikator vrednosti znotraj razpona. */
@Composable
fun BarIndicator(def: PidDef, live: LiveValue?) {
    val status = LocalStatus.current
    val track = MaterialTheme.colorScheme.surfaceVariant
    val fg = status.of(live?.let { def.zoneOf(it.value) }).first.takeIf { live != null } ?: MaterialTheme.colorScheme.primary
    Column {
        BigValue(def, live, 34)
        Canvas(Modifier.fillMaxWidth().height(18.dp)) {
            drawRoundRect(track, cornerRadius = CornerRadius(9.dp.toPx()))
            live?.let {
                val f = ((it.value - def.min) / (def.max - def.min)).coerceIn(0.0, 1.0).toFloat()
                drawRoundRect(fg, size = Size(size.width * f, size.height), cornerRadius = CornerRadius(9.dp.toPx()))
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(Fmt.num(def.min, 0), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(Fmt.num(def.max, 0), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** Vodoravni sestavljeni stolpec za reakcijsko + zavorno pot. */
@Composable
fun StackedBar(parts: List<Pair<Double, Color>>, modifier: Modifier = Modifier) {
    val total = parts.sumOf { it.first }.takeIf { it > 0 } ?: 1.0
    Canvas(modifier.fillMaxWidth().height(22.dp)) {
        var x = 0f
        parts.forEach { (v, c) ->
            val w = (v / total * size.width).toFloat()
            drawRect(c, Offset(x, 0f), Size(w, size.height))
            x += w
        }
    }
}

/**
 * Opozorilo, da so meje določene »na pamet« (zahteva lastnika 7. 12. 2026): prikaže se, ko za izbrano vozilo ni
 * podatkov o motorju (niti s spleta niti ročno vpisanih).
 */
@Composable
fun EstimatedRangesNotice() {
    val spec = LocalVehicle.current?.spec
    // električno vozilo nima motorja, katerega podatki bi manjkali
    if (spec?.hasEngineData == true || spec?.fuel == si.whitesmoke.obd.data.FuelType.ELECTRIC) return
    Notice(stringResource(R.string.est_notice), NoticeKind.INFO, stringResource(R.string.est_notice_title))
}
