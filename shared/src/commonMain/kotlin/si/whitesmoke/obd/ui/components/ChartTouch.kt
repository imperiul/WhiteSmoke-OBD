package si.whitesmoke.obd.ui.components

import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlinx.coroutines.delay

/**
 * Prst na grafu (FS-GRF-07, zahteva lastnika 27. 12. 2026): vodoraven poteg pokaže odčitane vrednosti pod prstom, dotik
 * postavi ali umakne kazalec – ali odpre podrobnosti, kadar je graf del seznama ([chartTouch] z onTap). Kazalec po 8 s izgine.
 */
@Stable
class ChartCursor internal constructor(internal val measurer: TextMeasurer, internal val style: TextStyle, internal val ink: Color, internal val paper: Color) {
    /** lega prsta 0..1 po širini; null = kazalca ni */
    var at by mutableStateOf<Float?>(null)
        internal set
}

/** Ena prebrana vrednost: barva krivulje, besedilo in točka na grafu. */
class CursorMark(val text: String, val color: Color, val point: Offset?)

@Composable
fun rememberChartCursor(): ChartCursor {
    val m = rememberTextMeasurer()
    val style = MaterialTheme.typography.labelMedium
    val cs = MaterialTheme.colorScheme
    val c = remember(style, cs.onSurface, cs.surface) { ChartCursor(m, style, cs.onSurface, cs.surface) }
    LaunchedEffect(c.at) { if (c.at != null) { delay(8_000); c.at = null } }
    return c
}

@Composable
fun Modifier.chartTouch(c: ChartCursor, onTap: (() -> Unit)? = null): Modifier {
    val tap by rememberUpdatedState(onTap)
    return pointerInput(c) {
        detectTapGestures { p ->
            val x = (p.x / size.width).coerceIn(0f, 1f)
            tap?.invoke() ?: run { c.at = if (c.at?.let { abs(it - x) < 0.04f } == true) null else x }
        }
    }.pointerInput(c) {
        detectHorizontalDragGestures(onDragStart = { c.at = (it.x / size.width).coerceIn(0f, 1f) }) { change, _ ->
            c.at = (change.position.x / size.width).coerceIn(0f, 1f)
            change.consume()
        }
    }
}

/** Najbližja izmerjena točka; null, če je v bližini ni (vrzel) – vrednosti se ne izmišljajo. */
internal fun nearest(p: List<Pair<Double, Double>>, x: Double, within: Double): Pair<Double, Double>? =
    p.minByOrNull { abs(it.first - x) }?.takeIf { abs(it.first - x) <= within }

/** Navpična črta pri [x], pike na krivuljah in okvirček z naslovom in vrednostmi; vedno v celoti v grafu. */
internal fun DrawScope.drawCursor(c: ChartCursor, x: Float, title: String, marks: List<CursorMark>) {
    drawLine(c.ink, Offset(x, 0f), Offset(x, size.height), 1.5.dp.toPx())
    marks.forEach { m -> m.point?.let { drawCircle(c.paper, 6.dp.toPx(), it); drawCircle(m.color, 4.5.dp.toPx(), it) } }
    val room = (size.width - 20.dp.toPx()).toInt().coerceAtLeast(1)
    fun line(t: String, color: Color, bold: Boolean) = c.measurer.measure(t, c.style.copy(color = color, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal), maxLines = 1,
        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, constraints = androidx.compose.ui.unit.Constraints(maxWidth = room))
    val lines = listOf(line(title, c.ink, false)) + marks.map { line(it.text, c.ink, true) }
    val pad = 6.dp.toPx(); val dot = 12.dp.toPx()
    val w = lines.maxOf { it.size.width } + 2 * pad + dot
    val h = lines.sumOf { it.size.height } + 2 * pad
    val gap = 8.dp.toPx()
    val left = (if (x + gap + w <= size.width) x + gap else x - gap - w).coerceIn(0f, (size.width - w).coerceAtLeast(0f))
    drawRoundRect(c.paper, Offset(left, 0f), Size(w, h), CornerRadius(3.dp.toPx()))
    drawRoundRect(c.ink, Offset(left, 0f), Size(w, h), CornerRadius(3.dp.toPx()), style = Stroke(1.dp.toPx()))
    var y = pad
    lines.forEachIndexed { i, l ->
        if (i > 0) drawCircle(marks[i - 1].color, 3.5.dp.toPx(), Offset(left + pad + 4.dp.toPx(), y + l.size.height / 2f))
        drawText(l, topLeft = Offset(left + pad + if (i > 0) dot else 0f, y))
        y += l.size.height
    }
}
