package si.whitesmoke.obd.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.stringResource
import si.whitesmoke.obd.ui.theme.LocalStatus

/*
 * Pogleda »Kolesa« in »Temperature« iste risbe avta (FS-DSH-19, slike potrdil lastnik 25. 12. 2026). Nariše se samo, kar
 * avto pošlje, vsaka številka na svojem mestu.
 */

/** Kolesa in zavore; hitrosti v istem vrstnem redu kot [WheelLabels]. */
class ChassisParts(val speeds: List<Double?>, val steerDeg: Double?, val brake: Pair<String, String>?)

@Composable
fun WheelsDiagram(p: ChassisParts, wheels: WheelLabels?, desc: String, modifier: Modifier = Modifier, tap: PicTap = PicTap()) {
    val steering = stringResource(R.string.pic_steering)
    val brakes = stringResource(R.string.pic_brakes)
    val spots = tap.spots(Triple(PicPart.STEERING, 212f to 110f, steering), Triple(PicPart.BRAKES, (if (p.steerDeg != null) 148f else 200f) to 102f, brakes))
    Sheet(desc, 0f, modifier, wheels, tap, spots) {
        // os je prekinjena, kjer stoji hitrost kolesa
        val speeds = p.speeds.any { it != null }
        for (x in listOf(AX_R, AX_F)) scope.drawLine(k.hair, o(x, if (speeds) 78f else 36f), o(x, if (speeds) 153f else 195f), 3f * u)
        listOf(AX_F to true, AX_F to false, AX_R to true, AX_R to false).forEachIndexed { i, (x, top) ->
            // zavorni kolut
            scope.drawRect(k.muted, o(x - 13f, if (top) 29f else 196f), Size(26f * u, 6f * u))
            val v = p.speeds.getOrNull(i) ?: return@forEachIndexed
            text(Fmt.num(v, 1), x, if (top) 52f else 180f, 16f, k.text, 50f, spacing = 0f)
            text("km/h", x, if (top) 67f else 164f, 10.5f, k.muted, 40f, bold = false, spacing = 0f)
        }
        p.steerDeg?.let {
            // smer predznaka je pri znamkah različna, zato volan ni zasukan in kot je brez besede levo/desno
            scope.drawCircle(k.line, 25f * u, o(212f, 98f), style = Stroke(4f * u))
            scope.drawLine(k.line, o(188f, 98f), o(236f, 98f), 3f * u); scope.drawLine(k.line, o(212f, 98f), o(212f, 122f), 3f * u)
            scope.drawCircle(k.line, 7f * u, o(212f, 98f))
            caption(steering, Fmt.num(kotlin.math.abs(it), 0) + "°", "", 212f, 137f)
        }
        p.brake?.let { caption(brakes, it.first, it.second, if (p.steerDeg != null) 148f else 200f, 96f, maxW = 72f) }
    }
}

/** Ena temperatura; barva pove stanje, null = brez sodbe (meje ne poznamo). */
class Heat(val label: String, val c: Double, val color: Color? = null, val decimals: Int = 0, val detail: Detail? = null)

/** Temperature po mestih v avtu; null = avto je ne pošlje. */
class HeatParts(
    val coolant: Heat? = null, val oil: Heat? = null, val gearbox: Heat? = null, val exhaust: Heat? = null, val air: Heat? = null,
    val cabin: Heat? = null, val outside: Heat? = null, val battery: Heat? = null, val motor: Heat? = null, val inverter: Heat? = null,
) {
    val all = listOfNotNull(coolant, oil, gearbox, exhaust, air, cabin, outside, battery, motor, inverter)
}

@Composable
fun HeatDiagram(p: HeatParts, wheels: WheelLabels?, modifier: Modifier = Modifier, tap: PicTap = PicTap()) {
    // ista mesta kot spodaj v risbi
    val engine = if (p.coolant != null && p.oil != null) listOf(p.coolant to (232f to 58f), p.oil to (232f to 94f)) else listOf((p.coolant ?: p.oil) to (232f to 76f))
    val spots = (engine + listOf(
        (p.gearbox ?: p.motor) to (311f to 74f), p.motor.takeIf { p.gearbox != null } to (303f to 120f), p.exhaust to (150f to 160f),
        p.battery to (if (p.exhaust == null) 116f to 113f else 76f to 99f), p.inverter to (280f to 170f), p.air.takeIf { p.inverter == null } to (270f to 165f),
        p.cabin to (146f to 63f), p.outside to (360f to 115f),
    )).mapNotNull { (h, at) -> h?.detail?.let { Spot(at.first, at.second, h.label, it) } }
    val pipe = LocalStatus.current.fuel
    Sheet(p.all.joinToString(", ") { it.label + " " + Fmt.num(it.c, it.decimals) + " °C" }, 0f, modifier, wheels, tap, spots) {
        fun plate(h: Heat?, x: Float, y: Float, w: Float, ht: Float) {
            if (h == null) return
            val col = h.color ?: k.line
            scope.drawRect(if (h.color != null) lerp(k.fill, col, 0.13f) else k.fill, o(x, y), Size(w * u, ht * u))
            scope.drawRect(col, o(x, y), Size(w * u, ht * u), style = Stroke(1.6f * u))
            text(h.label.uppercase(), x + w / 2, y + ht / 2 - 8f, 9.5f, k.muted, w - 6f)
            value(Fmt.num(h.c, h.decimals), "°C", x + w / 2, y + ht / 2 + 7f, 16f, k.text, w - 6f)
        }
        scope.drawLine(k.hair, o(AX_F, 26f), o(AX_F, 205f), 3f * u)
        if (p.exhaust != null) scope.drawPath(path(232f to 100f, 232f to 160f, 20f to 160f), pipe.copy(alpha = 0.6f), style = Stroke(3f * u))
        // hladilna in olje sta skupaj motor; če je le eno, je na sredini
        if (p.coolant != null && p.oil != null) { plate(p.coolant, 196f, 40f, 72f, 36f); plate(p.oil, 196f, 76f, 72f, 36f) }
        else plate(p.coolant ?: p.oil, 196f, 56f, 72f, 40f)
        if (p.gearbox != null) plate(p.gearbox, 276f, 54f, 70f, 40f) else plate(p.motor, 276f, 54f, 70f, 40f)
        if (p.gearbox != null && p.motor != null) plate(p.motor, 272f, 100f, 62f, 40f)
        plate(p.exhaust, 104f, 140f, 92f, 40f)
        plate(p.battery, if (p.exhaust == null) 74f else 34f, if (p.exhaust == null) 92f else 78f, 84f, 42f)
        p.inverter?.let { plate(it, 244f, 150f, 72f, 40f) } ?: p.air?.let { caption(it.label, Fmt.num(it.c, it.decimals), "°C", 270f, 158f, it.color ?: k.text, 86f) }
        p.cabin?.let { caption(it.label, Fmt.num(it.c, it.decimals), "°C", 146f, 56f, it.color ?: k.text, 84f) }
        p.outside?.let { caption(it.label, Fmt.num(it.c, it.decimals), "°C", 360f, 108f, it.color ?: k.text, 46f) }
    }
}

/** Izbira pogleda: enako široki gumbi v enem okvirju, izbrani je poln. */
@Composable
fun ViewPicker(labels: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    val cs = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(4.dp)
    Row(Modifier.fillMaxWidth().height(48.dp).clip(shape).border(1.dp, cs.onSurface, shape).selectableGroup()) {
        labels.forEachIndexed { i, t ->
            if (i > 0) Box(Modifier.width(1.dp).fillMaxHeight().background(cs.onSurface))
            Box(
                Modifier.weight(1f).fillMaxHeight().background(if (i == selected) cs.onSurface else cs.surface)
                    .selectable(selected = i == selected, role = Role.Tab) { onSelect(i) }.padding(horizontal = 4.dp),
                contentAlignment = Alignment.Center,
            ) { CompositionLocalProvider(LocalContentColor provides if (i == selected) cs.surface else cs.onSurface) { FitText(t, MaterialTheme.typography.labelLarge) } }
        }
    }
}
