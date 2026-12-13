package si.whitesmoke.obd.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import si.whitesmoke.obd.data.HomeStyle
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.stringResource
import si.whitesmoke.obd.ui.theme.LocalStatus

/** Izbira videza prve strani z majhno sličico vsakega (FS-DSH-13). */
@Composable
internal fun HomeStylePicker(selected: HomeStyle, onSelect: (HomeStyle) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(
            Triple(HomeStyle.CLEAR, R.string.home_clear, R.string.home_clear_text),
            Triple(HomeStyle.COCKPIT, R.string.home_cockpit, R.string.home_cockpit_text),
            Triple(HomeStyle.CARDS, R.string.home_cards, R.string.home_cards_text),
        ).forEach { (style, title, text) ->
            val on = style == selected
            val shape = MaterialTheme.shapes.medium
            Row(
                Modifier.fillMaxWidth().clip(shape).background(if (on) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)
                    .border(if (on) 2.dp else 1.dp, if (on) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant, shape)
                    .selectable(on, role = Role.RadioButton) { onSelect(style) }.padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Preview(style)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(stringResource(title), style = MaterialTheme.typography.titleSmall)
                    Text(stringResource(text), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                RadioButton(on, onClick = null)
            }
        }
    }
}

@Composable
private fun Preview(style: HomeStyle) {
    val st = LocalStatus.current
    val cs = MaterialTheme.colorScheme
    Canvas(Modifier.size(52.dp, 76.dp).clip(MaterialTheme.shapes.small).background(cs.background).border(1.dp, cs.outline, MaterialTheme.shapes.small)) {
        val g = 4.dp.toPx()
        val w = size.width - 2 * g
        val half = (w - g) / 2
        val r = CornerRadius(3.dp.toPx())
        fun box(x: Float, y: Float, bw: Float, bh: Float) {
            drawRoundRect(cs.surface, Offset(x, y), Size(bw, bh), r)
            drawRoundRect(cs.outlineVariant, Offset(x, y), Size(bw, bh), r, style = Stroke(1.dp.toPx()))
        }
        fun arc(cx: Float, cy: Float, rad: Float, sweep: Float, stroke: Float) {
            val tl = Offset(cx - rad, cy - rad)
            val s = Size(rad * 2, rad * 2)
            drawArc(cs.outlineVariant, 150f, 240f, false, tl, s, style = Stroke(stroke, cap = StrokeCap.Round))
            drawArc(if (stroke > 3.dp.toPx()) st.accent else cs.primary, 150f, sweep, false, tl, s, style = Stroke(stroke, cap = StrokeCap.Round))
        }
        fun wave(x: Float, y: Float, bw: Float) {
            drawLine(cs.primary, Offset(x, y + 4.dp.toPx()), Offset(x + bw / 2, y), 1.5.dp.toPx(), StrokeCap.Round)
            drawLine(cs.primary, Offset(x + bw / 2, y), Offset(x + bw, y + 3.dp.toPx()), 1.5.dp.toPx(), StrokeCap.Round)
        }
        when (style) {
            HomeStyle.CLEAR -> {
                drawRoundRect(st.okSoft, Offset(g, g), Size(w, 16.dp.toPx()), r)
                drawRoundRect(st.ok, Offset(g, g), Size(w, 16.dp.toPx()), r, style = Stroke(1.dp.toPx()))
                val th = (size.height - 16.dp.toPx() - 4 * g) / 2
                for (k in 0 until 4) {
                    val x = g + (k % 2) * (half + g); val y = 2 * g + 16.dp.toPx() + (k / 2) * (th + g)
                    box(x, y, half, th); wave(x + g, y + th / 2, half - 2 * g)
                }
            }
            HomeStyle.COCKPIT -> {
                box(g, g, w, 38.dp.toPx())
                arc(size.width / 2, g + 22.dp.toPx(), 14.dp.toPx(), 150f, 3.5.dp.toPx())
                val y = 2 * g + 38.dp.toPx(); val th = size.height - y - g
                for (k in 0 until 2) {
                    val x = g + k * (half + g)
                    box(x, y, half, th); arc(x + half / 2, y + th / 2 + 1.dp.toPx(), 6.5.dp.toPx(), 110f + 60 * k, 2.dp.toPx())
                }
            }
            HomeStyle.CARDS -> {
                val th = (size.height - 4 * g) / 3
                for (k in 0 until 3) box(g, g + k * (th + g), w, th)
                for (k in 0 until 3) drawRoundRect(listOf(st.ok, st.warn, cs.primary)[k], Offset(2 * g, g + k * (th + g) + th / 2 - 2.dp.toPx()), Size((w - 2 * g) * (0.8f - 0.2f * k), 4.dp.toPx()), CornerRadius(2.dp.toPx()))
            }
        }
    }
}
