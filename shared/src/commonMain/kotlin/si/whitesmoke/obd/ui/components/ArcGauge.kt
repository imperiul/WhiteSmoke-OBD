package si.whitesmoke.obd.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import si.whitesmoke.obd.obd.Sample
import si.whitesmoke.obd.platform.nanoTime
import si.whitesmoke.obd.ui.theme.LocalStatus
import si.whitesmoke.obd.ui.theme.TABULAR
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Merilnik videza »Kokpit« (FS-DSH-15): lok 240° z veliko številko. [limit] = modri zunanji lok do priporočene meje
 * (hladen motor), [redFrom] = začetek rdečega polja. [tickStep] doda lestvico s številkami, deljenimi s [tickDiv].
 */
@Composable
fun ArcGauge(
    value: Double?, min: Double, max: Double, text: String, unit: String, color: Color, modifier: Modifier = Modifier,
    big: Boolean = false, limit: Double? = null, redFrom: Double? = null, tickStep: Double? = null, tickDiv: Double = 1.0, maxWidth: Dp = 360.dp,
) {
    val st = LocalStatus.current
    val cs = MaterialTheme.colorScheme
    val measurer = rememberTextMeasurer()
    val span = (max - min).takeIf { it > 0 } ?: 1.0
    fun frac(v: Double) = ((v - min) / span).coerceIn(0.0, 1.0).toFloat()
    val shown by animateFloatAsState(value?.let(::frac) ?: 0f, tween(350), label = "arc")
    Box(modifier.widthIn(max = maxWidth).fillMaxWidth().aspectRatio(1.2f), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = size.width * (if (big) 0.042f else 0.065f)
            val outer = if (big) stroke * 1.1f else 0f
            // lok 240° je visok 0,75 premera
            val d = minOf(size.width - stroke - outer * 2, (size.height - stroke - outer) / 0.75f)
            val tl = Offset((size.width - d) / 2, stroke / 2 + outer)
            val c = Offset(tl.x + d / 2, tl.y + d / 2)
            val arc = Size(d, d)
            fun at(f: Float, r: Float): Offset {
                val a = (150 + 240 * f) * PI / 180
                return Offset(c.x + (r * cos(a)).toFloat(), c.y + (r * sin(a)).toFloat())
            }
            drawArc(cs.outlineVariant, 150f, 240f, false, tl, arc, style = Stroke(stroke, cap = StrokeCap.Round))
            redFrom?.takeIf { it < max }?.let {
                val f = frac(it)
                drawArc(st.danger, 150f + 240f * f, 240f * (1 - f), false, tl, arc, style = Stroke(stroke, cap = StrokeCap.Round))
            }
            if (value != null && shown > 0.002f) {
                drawArc(color.copy(alpha = 0.20f), 150f, 240f * shown, false, tl, arc, style = Stroke(stroke * 1.8f, cap = StrokeCap.Round))
                drawArc(color, 150f, 240f * shown, false, tl, arc, style = Stroke(stroke, cap = StrokeCap.Round))
                drawCircle(cs.surface, stroke * 0.26f, at(shown, d / 2))
            }
            limit?.let {
                val o = stroke * 1.0f
                val f = frac(it)
                drawArc(st.info, 150f, 240f * f, false, Offset(tl.x - o, tl.y - o), Size(d + 2 * o, d + 2 * o), style = Stroke(3.dp.toPx(), cap = StrokeCap.Round))
                drawCircle(st.info, 5.dp.toPx(), at(f, d / 2 + o))
            }
            if (tickStep != null) {
                var v = min
                while (v <= max + 1e-6) {
                    val r = d / 2 - stroke
                    drawLine(cs.onSurfaceVariant, at(frac(v), r), at(frac(v), r - stroke * 0.45f), 2.dp.toPx(), StrokeCap.Round)
                    val t = measurer.measure(Fmt.num(v / tickDiv, 0), TextStyle(fontSize = 13.sp, color = cs.onSurfaceVariant, fontWeight = FontWeight.Medium))
                    val p = at(frac(v), r - stroke * 1.3f)
                    drawText(t, topLeft = Offset(p.x - t.size.width / 2f, p.y - t.size.height / 2f))
                    val half = v + tickStep / 2
                    if (half < max) drawLine(cs.onSurfaceVariant.copy(alpha = 0.5f), at(frac(half), r), at(frac(half), r - stroke * 0.28f), 1.dp.toPx())
                    v += tickStep
                }
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text, fontSize = if (big) 58.sp else 26.sp, fontWeight = FontWeight.Bold, maxLines = 1, letterSpacing = (-0.5).sp, color = cs.onSurface,
                style = TextStyle(fontFeatureSettings = TABULAR))
            Text(unit, style = if (big) MaterialTheme.typography.titleMedium else MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant, maxLines = 1)
        }
    }
}

/** Majhen potek brez osi za ploščico; vrzeli so povezane, zelo majhne spremembe ostanejo skoraj ravna črta. */
@Composable
fun Sparkline(samples: List<Sample>, windowMs: Double, minSpan: Double, color: Color, modifier: Modifier = Modifier) {
    val track = MaterialTheme.colorScheme.outlineVariant
    Canvas(modifier) {
        val now = maxOf(nanoTime() / 1e6, samples.lastOrNull()?.timeMs ?: 0.0)
        val pts = samples.filter { it.timeMs >= now - windowMs }
        if (pts.size < 2) {
            drawLine(track, Offset(0f, size.height / 2), Offset(size.width, size.height / 2), 2.dp.toPx(), StrokeCap.Round)
            return@Canvas
        }
        val low = pts.minOf { it.value }
        val high = pts.maxOf { it.value }
        val pad = ((minSpan - (high - low)) / 2).coerceAtLeast(0.0)
        val lo = low - pad
        val range = (high + pad - lo).coerceAtLeast(1e-9)
        // prve minute po povezavi se potek raztegne čez celo ploščico
        val from = maxOf(now - windowMs, pts.first().timeMs)
        val inset = 2.dp.toPx()
        fun x(t: Double) = ((t - from) / (now - from).coerceAtLeast(1.0) * size.width).toFloat()
        fun y(v: Double) = (inset + (1 - (v - lo) / range) * (size.height - 2 * inset)).toFloat()
        val path = Path()
        pts.forEachIndexed { i, s -> if (i == 0) path.moveTo(x(s.timeMs), y(s.value)) else path.lineTo(x(s.timeMs), y(s.value)) }
        path.lineTo(size.width, y(pts.last().value))
        val area = Path().apply { addPath(path); lineTo(size.width, size.height); lineTo(x(pts.first().timeMs), size.height); close() }
        drawPath(area, Brush.verticalGradient(listOf(color.copy(alpha = 0.22f), Color.Transparent)))
        drawPath(path, color, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}
