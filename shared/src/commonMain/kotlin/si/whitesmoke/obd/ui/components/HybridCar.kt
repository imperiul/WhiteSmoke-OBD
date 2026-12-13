package si.whitesmoke.obd.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.stringResource
import si.whitesmoke.obd.obd.toyota.HybridData
import si.whitesmoke.obd.obd.toyota.HybridMode
import si.whitesmoke.obd.ui.theme.LocalStatus
import si.whitesmoke.obd.ui.theme.TABULAR
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/** Barve pretoka energije: motor z notranjim izgorevanjem = signalno oranžna, elektrika = petrol, polnjenje = zelena. */
internal data class FlowColors(val engine: Color, val electric: Color, val regen: Color, val idle: Color, val ink: Color, val muted: Color)

@Composable
internal fun flowColors(): FlowColors {
    val st = LocalStatus.current
    val cs = MaterialTheme.colorScheme
    return FlowColors(st.accent, cs.primary, st.ok, cs.outlineVariant, cs.onSurface, cs.onSurfaceVariant)
}

internal fun FlowColors.of(mode: HybridMode): Color = when (mode) {
    HybridMode.STOPPED -> muted
    HybridMode.EV -> electric
    HybridMode.ENGINE, HybridMode.ENGINE_AND_MOTOR -> engine
    HybridMode.REGEN, HybridMode.CHARGING -> regen
}

@Composable
internal fun modeText(mode: HybridMode, electric: Boolean = false) = stringResource(when (mode) {
    HybridMode.STOPPED -> R.string.hyb_mode_stopped
    HybridMode.EV -> if (electric) R.string.ev_mode_drive else R.string.hyb_mode_ev
    HybridMode.ENGINE -> R.string.hyb_mode_engine
    HybridMode.ENGINE_AND_MOTOR -> R.string.hyb_mode_both
    HybridMode.REGEN -> R.string.hyb_mode_regen
    HybridMode.CHARGING -> if (electric) R.string.ev_mode_charging else R.string.hyb_mode_charging
})

// Risba je v enotah 340 × 184; avto je narisan od zgoraj in vozi v desno.
private const val UW = 340f
private const val UH = 184f
private const val CY = 92f
private const val AXLE_F = 250f
private const val AXLE_R = 80f

/**
 * Hibridni sklop v avtu, pogled od zgoraj (FS-TOY-01, prenova 12. 12. 2026 na željo lastnika): zadaj baterija z
 * napolnjenostjo, spredaj elektromotor in štirivaljni motor, vmes poti energije. Puščice tečejo v smeri pretoka in
 * hitreje pri večji moči; kolesa in cesta se premikajo s hitrostjo vozila. Smer pove puščica, ne le barva.
 */
@Composable
fun HybridCar(d: HybridData, mode: HybridMode, engineRpm: Double?, kmh: Double?, modifier: Modifier = Modifier, electric: Boolean = false, rearMotor: Boolean = false) {
    val c = flowColors()
    val cs = MaterialTheme.colorScheme
    val measurer = rememberTextMeasurer()
    val power = d.powerKw
    val engineOn = (engineRpm ?: 0.0) > 400
    val speed = kmh ?: 0.0
    val soc by animateFloatAsState(((d.socShown ?: 0.0) / 100).toFloat().coerceIn(0f, 1f), tween(600), label = "soc")
    val glow by animateFloatAsState(if (mode == HybridMode.STOPPED) 0f else 1f, tween(500), label = "glow")

    // lastna ura namesto ponavljajoče animacije: hitrost se spreminja brez skokov
    var flow by remember { mutableFloatStateOf(0f) }
    var road by remember { mutableFloatStateOf(0f) }
    var spin by remember { mutableFloatStateOf(0f) }
    val flowSpeed by rememberUpdatedState(if (mode == HybridMode.STOPPED) 0f else 14f + abs(power ?: 0.0).toFloat().coerceAtMost(40f) * 1.1f)
    val roadSpeed by rememberUpdatedState((speed * 1.6).toFloat().coerceAtMost(220f))
    val spinSpeed by rememberUpdatedState(abs(d.motorRpm ?: (speed * 60)).toFloat().coerceAtMost(9000f) / 9000f * 900f + if (speed > 1) 90f else 0f)
    LaunchedEffect(Unit) {
        var last = 0L
        while (true) withFrameNanos { now ->
            val dt = if (last == 0L) 0f else ((now - last) / 1e9f).coerceAtMost(0.1f)
            last = now
            if (flowSpeed > 0) flow = (flow + dt * flowSpeed) % 1320f
            if (roadSpeed > 0.5f) road = (road + dt * roadSpeed) % 1320f
            if (spinSpeed > 0.5f) spin = (spin + dt * spinSpeed) % 360f
        }
    }

    val names = Triple(stringResource(R.string.hyb_battery), stringResource(R.string.hyb_motor), stringResource(R.string.hyb_engine))
    val socText = d.socShown?.let { Fmt.num(it, 0) + " %" } ?: "–"
    val powerText = power?.let { Fmt.num(abs(it), 1) + " kW" }
    val desc = modeText(mode, electric) + ". " + names.first + " " + socText + (powerText?.let { ", $it" } ?: "")

    Canvas(modifier.fillMaxWidth().widthIn(max = 560.dp).aspectRatio(UW / UH).semantics { contentDescription = desc }) {
        val u = size.width / UW
        fun o(x: Float, y: Float) = Offset(x * u, y * u)

        // cesta: rob in prekinjena črta, ki teče nazaj
        listOf(9f, UH - 9f).forEach { y ->
            var x = -(road % 33f)
            while (x < UW) {
                val fade = (minOf(x + 9f, UW - x - 9f) / 60f).coerceIn(0f, 1f)
                drawLine(c.idle.copy(alpha = c.idle.alpha * fade), o(x, y), o(x + 18f, y), 2.4f * u, StrokeCap.Round)
                x += 33f
            }
        }
        // sij v barvi načina pod avtom
        if (glow > 0f) scale(1f, 0.54f, o(UW / 2, CY)) {
            drawCircle(Brush.radialGradient(0f to c.of(mode).copy(alpha = 0.36f * glow), 0.6f to c.of(mode).copy(alpha = 0.20f * glow), 1f to Color.Transparent,
                center = o(UW / 2, CY), radius = 170f * u), 170f * u, o(UW / 2, CY))
        }

        val plugged = electric && mode == HybridMode.CHARGING
        wheels(u, c, cs.surface, road, if (mode == HybridMode.STOPPED || plugged) null else c.of(mode), if (electric && rearMotor) AXLE_R else AXLE_F)
        body(u, cs.surfaceVariant, cs.surface, cs.outline, c.electric)

        if (electric) {
            electricDrive(u, c, cs.surface, soc, mode, flow, spin, rearMotor, speed > 1)
            val x0 = if (rearMotor) PACK_REAR else PACK_FRONT
            val mid = x0 + PACK_W / 2
            label(measurer, socText, o(mid, 74f), 25f * u, c.ink, (PACK_W - 14) * u, FontWeight.Bold)
            if (powerText != null) label(measurer, powerText, o(mid, 94f), 13f * u, if (mode == HybridMode.STOPPED) c.muted else c.of(mode), (PACK_W - 14) * u, FontWeight.Bold)
            label(measurer, names.second, o(if (rearMotor) AXLE_R - 43f else AXLE_F + 48f, CY), 10.5f * u, c.muted, (if (rearMotor) 38f else 46f) * u)
            return@Canvas
        }

        // --- poti energije ---
        val cable = Path().apply { moveTo(124f * u, CY * u); lineTo(228f * u, CY * u) }
        val link = Path().apply { moveTo(286f * u, CY * u); lineTo(272f * u, CY * u) }
        fun shaft(x: Float, up: Boolean) = Path().apply {
            moveTo(x * u, (if (up) 71f else 113f) * u); lineTo(x * u, (if (up) 40f else 144f) * u)
        }
        fun engineShaft(up: Boolean) = Path().apply {
            val s = if (up) 1f else -1f
            moveTo(286f * u, (CY - s * 21f) * u)
            lineTo(266f * u, (CY - s * 21f) * u)
            quadraticTo(257f * u, (CY - s * 21f) * u, 257f * u, (CY - s * 30f) * u)
            lineTo(257f * u, (CY - s * 52f) * u)
        }
        listOf(cable, link, shaft(AXLE_F, true), shaft(AXLE_F, false)).forEach { drawPath(it, c.idle, style = Stroke(5f * u, cap = StrokeCap.Round)) }
        val turning = speed > 1
        when (mode) {
            HybridMode.EV -> {
                energy(cable, c.electric, flow, u, true)
                if (turning) listOf(true, false).forEach { energy(shaft(AXLE_F, it), c.electric, flow, u, true) }
            }
            HybridMode.ENGINE -> listOf(true, false).forEach { energy(engineShaft(it), c.engine, flow, u, true) }
            HybridMode.ENGINE_AND_MOTOR -> {
                energy(cable, c.electric, flow, u, true)
                listOf(true, false).forEach {
                    energy(shaft(244f, it), c.electric, flow, u, true)
                    energy(engineShaft(it), c.engine, flow, u, true)
                }
            }
            HybridMode.REGEN -> {
                listOf(true, false).forEach { energy(shaft(AXLE_F, it), c.regen, flow, u, false) }
                energy(cable, c.regen, flow, u, false)
            }
            HybridMode.CHARGING -> {
                energy(link, c.engine, flow, u, true)
                energy(cable, c.regen, flow, u, false)
                if (turning) listOf(true, false).forEach { energy(engineShaft(it), c.engine, flow, u, true) }
            }
            HybridMode.STOPPED -> Unit
        }

        battery(u, c, cs.surface, soc, mode, flow)
        motor(u, c, cs.surface, spin, mode)
        engine(u, c, cs.surface, engineOn, flow)

        // --- napisi ---
        label(measurer, socText, o(80f, 78f), 21f * u, c.ink, 76f * u, FontWeight.Bold)
        if (powerText != null && (mode != HybridMode.STOPPED || abs(power) >= 0.5)) label(measurer, powerText, o(175f, 76f), 17f * u, c.of(if (mode == HybridMode.ENGINE || mode == HybridMode.ENGINE_AND_MOTOR) HybridMode.EV else mode), 92f * u, FontWeight.Bold)
        label(measurer, names.first, o(80f, 132f), 10.5f * u, c.muted, 84f * u)
        label(measurer, names.second, o(202f, 118f), 10.5f * u, c.muted, 76f * u)
        label(measurer, names.third, o(294f, 130f), 10.5f * u, c.muted, 44f * u)
    }
}

/** Napis s središčem v [at]; če je predolg za [maxW], se pomanjša (8 jezikov). */
private fun DrawScope.label(m: TextMeasurer, text: String, at: Offset, px: Float, color: Color, maxW: Float, weight: FontWeight = FontWeight.Medium) {
    fun style(p: Float) = TextStyle(fontSize = (p / density / fontScale).sp, color = color, fontWeight = weight, fontFeatureSettings = TABULAR)
    var tl = m.measure(text, style(px), maxLines = 1, softWrap = false)
    if (tl.size.width > maxW) tl = m.measure(text, style(px * maxW / tl.size.width), maxLines = 1, softWrap = false)
    drawText(tl, topLeft = Offset(at.x - tl.size.width / 2f, at.y - tl.size.height / 2f))
}

/** Tekoče puščice vzdolž poti; [forward] = v smeri risanja poti. */
private fun DrawScope.energy(p: Path, color: Color, phase: Float, u: Float, forward: Boolean) {
    drawPath(p, color.copy(alpha = 0.16f), style = Stroke(13f * u, cap = StrokeCap.Round))
    drawPath(p, color.copy(alpha = 0.34f), style = Stroke(6f * u, cap = StrokeCap.Round))
    val pm = PathMeasure().apply { setPath(p, false) }
    val len = pm.length
    if (len <= 0f) return
    val step = 11f * u
    var s = (phase * u) % step
    while (s < len) {
        val at = if (forward) s else len - s
        val pos = pm.getPosition(at)
        val t = pm.getTangent(at).let { if (forward) it else Offset(-it.x, -it.y) }
        val n = Offset(-t.y, t.x)
        // na koncih poti puščice zbledijo, da ne »poskočijo«
        val fade = (minOf(s, len - s) / (5f * u)).coerceIn(0f, 1f)
        val a = 3.1f * u
        val tip = pos + t * a
        val chevron = Path().apply {
            moveTo((pos - t * (a * 0.4f) + n * a).x, (pos - t * (a * 0.4f) + n * a).y)
            lineTo(tip.x, tip.y)
            lineTo((pos - t * (a * 0.4f) - n * a).x, (pos - t * (a * 0.4f) - n * a).y)
        }
        drawPath(chevron, color.copy(alpha = fade), style = Stroke(2.3f * u, cap = StrokeCap.Round, join = StrokeJoin.Round))
        s += step
    }
}

// Električno vozilo: baterija v podu med osema (začetek odvisen od tega, na kateri osi je motor)
private const val PACK_W = 112f
private const val PACK_FRONT = 98f
private const val PACK_REAR = 122f

/** Električni pogon: baterija v podu, elektromotor na gnani osi, polnilna vtičnica zadaj (FS-EV-05). */
private fun DrawScope.electricDrive(u: Float, c: FlowColors, fill: Color, soc: Float, mode: HybridMode, flow: Float, spin: Float, rear: Boolean, turning: Boolean) {
    val axle = if (rear) AXLE_R else AXLE_F
    val x0 = if (rear) PACK_REAR else PACK_FRONT
    val charging = mode == HybridMode.CHARGING
    val cable = Path().apply {
        if (rear) { moveTo((x0 - 1) * u, CY * u); lineTo((axle + 23f) * u, CY * u) } else { moveTo((x0 + PACK_W + 1) * u, CY * u); lineTo((axle - 23f) * u, CY * u) }
    }
    fun shaft(up: Boolean) = Path().apply { moveTo(axle * u, (if (up) 69f else 115f) * u); lineTo(axle * u, (if (up) 38f else 146f) * u) }
    // vtičnica v levem zadnjem blatniku (pri motorju zadaj v sprednjem), napeljava do baterije in zunanji kabel
    val px = if (rear) 284f else 46f
    val inner = Path().apply { moveTo(px * u, 42f * u); quadraticTo(px * u, 62f * u, (if (rear) px - 22f else px + 22f) * u, 62f * u); lineTo((if (rear) x0 + PACK_W + 1 else x0 - 1) * u, 62f * u) }
    val outer = Path().apply { moveTo((if (rear) UW - 2f else 2f) * u, 6f * u); quadraticTo((if (rear) px + 8f else px - 8f) * u, 4f * u, px * u, 28f * u) }
    listOf(cable, shaft(true), shaft(false), inner).forEach { drawPath(it, c.idle, style = Stroke(5f * u, cap = StrokeCap.Round)) }
    when (mode) {
        HybridMode.REGEN -> { listOf(true, false).forEach { energy(shaft(it), c.regen, flow, u, false) }; energy(cable, c.regen, flow, u, false) }
        HybridMode.CHARGING -> {
            drawPath(outer, lerp(c.ink, c.regen, 0.35f), style = Stroke(4.5f * u, cap = StrokeCap.Round))
            energy(outer, c.regen, flow, u, true)
            energy(inner, c.regen, flow, u, true)
        }
        HybridMode.STOPPED -> Unit
        else -> { energy(cable, c.electric, flow, u, true); if (turning) listOf(true, false).forEach { energy(shaft(it), c.electric, flow, u, true) } }
    }
    // vtičnica s strelo
    val port = Offset(px * u, 37f * u)
    val pc = if (charging) c.regen else c.muted
    drawCircle(fill, 8.5f * u, port); drawCircle(pc.copy(alpha = if (charging) 0.25f else 0.08f), 8.5f * u, port)
    drawCircle(pc, 8.5f * u, port, style = Stroke(2f * u))
    val bolt = Path().apply {
        fun p(x: Float, y: Float) = Offset(port.x + x * u, port.y + y * u)
        moveTo(p(1.6f, -5.2f).x, p(1.6f, -5.2f).y)
        listOf(-3f to 1f, -0.2f to 1f, -1.6f to 5.2f, 3f to -1f, 0.2f to -1f).forEach { (x, y) -> lineTo(p(x, y).x, p(x, y).y) }
        close()
    }
    drawPath(bolt, pc)

    // baterija v podu
    val color = when { soc < 0.15f -> c.engine; mode == HybridMode.REGEN || charging -> c.regen; else -> c.electric }
    val tl = Offset(x0 * u, 50f * u)
    val s = Size(PACK_W * u, 84f * u)
    drawRoundRect(fill, tl, s, CornerRadius(11f * u))
    drawRoundRect(Brush.verticalGradient(listOf(color.copy(alpha = 0.16f), color.copy(alpha = 0.05f)), tl.y, tl.y + s.height), tl, s, CornerRadius(11f * u))
    drawRoundRect(color, tl, s, CornerRadius(11f * u), style = Stroke(2.2f * u))
    // ohišje s pritrdilnimi ušesi ob pragovih
    for (k in 0 until 4) for (y in listOf(47f, 134f)) drawRoundRect(color.copy(alpha = 0.7f), Offset((x0 + 14f + k * 25f) * u, y * u), Size(9f * u, 3f * u), CornerRadius(1.5f * u))
    drawRoundRect(color, Offset((if (rear) x0 - 4f else x0 + PACK_W - 1f) * u, 85f * u), Size(5f * u, 14f * u), CornerRadius(2f * u))
    // 2 × 8 modulov; polnijo se od zadaj naprej, pri polnjenju zadnji prižgani utripa
    val cols = 8
    val lit = soc * cols
    val pulse = 0.35f + 0.65f * (0.5f + 0.5f * sin(flow / 14f))
    val mw = (PACK_W - 16f - (cols - 1) * 2f) / cols
    for (k in 0 until cols) for (r in 0 until 2) {
        val x = x0 + 8f + k * (mw + 2f)
        val y = 105f + r * 12f
        val part = (lit - k).coerceIn(0f, 1f)
        drawRoundRect(c.idle, Offset(x * u, y * u), Size(mw * u, 10f * u), CornerRadius(2f * u))
        if (part > 0f) {
            val lastOne = (charging || mode == HybridMode.REGEN) && k == lit.toInt().coerceAtMost(cols - 1)
            drawRoundRect(color.copy(alpha = if (lastOne) pulse else 1f), Offset(x * u, y * u), Size(mw * part * u, 10f * u), CornerRadius(2f * u))
        }
    }
    motor(u, c, fill, spin, if (charging) HybridMode.STOPPED else mode, axle)
}

private fun DrawScope.wheels(u: Float, c: FlowColors, rim: Color, road: Float, active: Color?, driven: Float = AXLE_F) {
    for (x in listOf(AXLE_R, AXLE_F)) for (y in listOf(25f, UH - 25f)) {
        val r = Rect(Offset((x - 22f) * u, (y - 8f) * u), Size(44f * u, 16f * u))
        val shape = Path().apply { addRoundRect(RoundRect(r, CornerRadius(5f * u))) }
        val front = x == driven
        drawPath(shape, lerp(c.muted, Color.Black, 0.62f))
        clipPath(shape) {
            // profil pnevmatike se premika s cesto
            var k = -((road * 0.7f) % 7f)
            while (k < 51f) {
                drawLine(rim.copy(alpha = 0.28f), Offset(r.left + k * u, r.top), Offset(r.left + (k - 4f) * u, r.bottom), 1.6f * u)
                k += 7f
            }
        }
        drawPath(shape, if (front && active != null) active else c.muted.copy(alpha = 0.7f), style = Stroke((if (front && active != null) 2f else 1f) * u))
    }
}

private fun DrawScope.body(u: Float, top: Color, mid: Color, edge: Color, light: Color) {
    fun p(block: Path.() -> Unit) = Path().apply(block)
    val shell = p {
        moveTo(44f * u, 31f * u)
        cubicTo(120f * u, 26f * u, 210f * u, 26f * u, 278f * u, 31f * u)
        cubicTo(312f * u, 35f * u, 328f * u, 56f * u, 329f * u, 92f * u)
        cubicTo(328f * u, 128f * u, 312f * u, 149f * u, 278f * u, 153f * u)
        cubicTo(210f * u, 158f * u, 120f * u, 158f * u, 44f * u, 153f * u)
        cubicTo(20f * u, 149f * u, 12f * u, 128f * u, 12f * u, 92f * u)
        cubicTo(12f * u, 56f * u, 20f * u, 35f * u, 44f * u, 31f * u)
        close()
    }
    // ogledali
    listOf(1f, -1f).forEach { s ->
        val m = p {
            moveTo(214f * u, (CY - s * 63f) * u)
            lineTo(206f * u, (CY - s * 75f) * u)
            lineTo(200f * u, (CY - s * 74f) * u)
            lineTo(203f * u, (CY - s * 63f) * u)
            close()
        }
        drawPath(m, top); drawPath(m, edge, style = Stroke(1.2f * u, join = StrokeJoin.Round))
    }
    drawPath(shell, Brush.verticalGradient(0f to top, 0.22f to mid, 0.78f to mid, 1f to top, startY = 28f * u, endY = 156f * u), alpha = 0.94f)
    // stekla in streha: le nakazani, da ostane notranjost berljiva
    val glass = light.copy(alpha = 0.10f)
    val line = edge.copy(alpha = 0.45f)
    val shield = p {
        moveTo(199f * u, 46f * u); quadraticTo(206f * u, 92f * u, 199f * u, 138f * u)
        lineTo(222f * u, 146f * u); quadraticTo(236f * u, 92f * u, 222f * u, 38f * u); close()
    }
    drawPath(shield, glass); drawPath(shield, line, style = Stroke(1f * u, join = StrokeJoin.Round))
    val rear = p {
        moveTo(30f * u, 50f * u); quadraticTo(20f * u, 92f * u, 30f * u, 134f * u)
        lineTo(35f * u, 128f * u); quadraticTo(28f * u, 92f * u, 35f * u, 56f * u); close()
    }
    drawPath(rear, glass); drawPath(rear, line, style = Stroke(1f * u, join = StrokeJoin.Round))
    listOf(1f, -1f).forEach { s ->
        val side = p {
            moveTo(60f * u, (CY - s * 57f) * u); lineTo(212f * u, (CY - s * 57f) * u); lineTo(197f * u, (CY - s * 50f) * u); lineTo(70f * u, (CY - s * 50f) * u); close()
        }
        drawPath(side, glass); drawPath(side, line, style = Stroke(1f * u, join = StrokeJoin.Round))
        // žarometa
        drawArc(light.copy(alpha = 0.75f), if (s > 0) -58f else 36f, 22f, false, Offset(252f * u, 34f * u), Size(74f * u, 116f * u), style = Stroke(3.4f * u, cap = StrokeCap.Round))
    }
    drawPath(shell, edge, style = Stroke(1.8f * u))
}

private fun DrawScope.battery(u: Float, c: FlowColors, fill: Color, soc: Float, mode: HybridMode, flow: Float) {
    val color = when {
        soc < 0.35f -> c.engine
        mode == HybridMode.REGEN || mode == HybridMode.CHARGING -> c.regen
        else -> c.electric
    }
    val tl = Offset(38f * u, 60f * u)
    val s = Size(84f * u, 62f * u)
    drawRoundRect(fill, tl, s, CornerRadius(9f * u))
    drawRoundRect(color.copy(alpha = 0.10f), tl, s, CornerRadius(9f * u))
    drawRoundRect(color, tl, s, CornerRadius(9f * u), style = Stroke(2.2f * u))
    // priključek proti kablu
    drawRoundRect(color, Offset(122f * u, 85f * u), Size(5f * u, 14f * u), CornerRadius(2f * u))
    // deset modulov; pri polnjenju zadnji prižgani utripa
    val n = 10
    val lit = soc * n
    val charging = mode == HybridMode.REGEN || mode == HybridMode.CHARGING
    val pulse = 0.35f + 0.65f * (0.5f + 0.5f * sin(flow / 14f))
    for (k in 0 until n) {
        val x = 45f + k * 7.1f
        val part = (lit - k).coerceIn(0f, 1f)
        drawRoundRect(c.idle, Offset(x * u, 94f * u), Size(5.4f * u, 20f * u), CornerRadius(1.6f * u))
        if (part > 0f) {
            val last = charging && k == lit.toInt().coerceAtMost(n - 1)
            drawRoundRect(color.copy(alpha = if (last) pulse else 1f), Offset(x * u, (94f + 20f * (1 - part)) * u), Size(5.4f * u, 20f * part * u), CornerRadius(1.6f * u))
        }
    }
}

private fun DrawScope.motor(u: Float, c: FlowColors, fill: Color, angle: Float, mode: HybridMode, axle: Float = AXLE_F) {
    val color = when (mode) {
        HybridMode.REGEN, HybridMode.CHARGING -> c.regen
        HybridMode.STOPPED, HybridMode.ENGINE -> c.muted
        else -> c.electric
    }
    val o = Offset(axle * u, CY * u)
    val r = 21f * u
    drawCircle(fill, r, o)
    drawCircle(Brush.radialGradient(listOf(color.copy(alpha = 0.34f), color.copy(alpha = 0.06f)), o, r), r, o)
    // navitja statorja
    for (k in 0 until 12) {
        val a = k * 30 * PI / 180
        fun at(q: Float) = Offset(o.x + (cos(a) * r * q).toFloat(), o.y + (sin(a) * r * q).toFloat())
        drawLine(color.copy(alpha = 0.75f), at(0.70f), at(0.86f), 3f * u, StrokeCap.Round)
    }
    drawCircle(color, r, o, style = Stroke(2.4f * u))
    rotate(angle, o) {
        for (k in 0 until 3) {
            val a = (k * 120 - 90) * PI / 180
            drawLine(color, o, Offset(o.x + (cos(a) * r * 0.46f).toFloat(), o.y + (sin(a) * r * 0.46f).toFloat()), 4f * u, StrokeCap.Round)
        }
    }
    drawCircle(fill, 2.4f * u, o)
}

/** Prečno vgrajen štirivaljnik od zgoraj: ob delovanju se valji prižigajo po vrstnem redu vžiga 1-3-4-2. */
private fun DrawScope.engine(u: Float, c: FlowColors, fill: Color, on: Boolean, flow: Float) {
    val color = if (on) c.engine else c.muted
    val tl = Offset(286f * u, 64f * u)
    val s = Size(34f * u, 56f * u)
    drawRoundRect(fill, tl, s, CornerRadius(7f * u))
    drawRoundRect(color.copy(alpha = if (on) 0.16f else 0.06f), tl, s, CornerRadius(7f * u))
    drawRoundRect(color, tl, s, CornerRadius(7f * u), style = Stroke(2.2f * u))
    val order = listOf(0, 3, 1, 2) // zaporedje, v katerem pride na vrsto valj k
    val firing = (flow / 9f) % 4f
    for (k in 0 until 4) {
        val o = Offset(303f * u, (71.5f + k * 13.6f) * u)
        var dist = abs(firing - order[k]); dist = minOf(dist, 4f - dist)
        val fire = if (on) (1f - dist).coerceIn(0f, 1f) else 0f
        drawCircle(color.copy(alpha = 0.18f + 0.72f * fire), 5f * u, o)
        drawCircle(color.copy(alpha = if (on) 1f else 0.6f), 5f * u, o, style = Stroke(1.3f * u))
    }
}

/** Stanje sklopa = barvna pika + besedilo v eni vrstici (pomanjšano, če je predolgo), da kartica ne poskakuje. */
@Composable
internal fun HybridModeLine(mode: HybridMode, electric: Boolean = false) {
    val c = flowColors()
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Box(Modifier.size(10.dp).background(c.of(mode), CircleShape))
        Spacer(Modifier.width(8.dp))
        val style = MaterialTheme.typography.titleSmall
        androidx.compose.foundation.text.BasicText(
            modeText(mode, electric), maxLines = 1, style = style.copy(color = c.ink),
            autoSize = androidx.compose.foundation.text.TextAutoSize.StepBased(minFontSize = 10.sp, maxFontSize = style.fontSize),
        )
    }
}

/** Moč baterije z ničlo na sredini: levo polnjenje (zelena), desno pogon (petrol). */
@Composable
internal fun HybridPowerBar(powerKw: Double?, engineRpm: Double?, electric: Boolean = false) {
    val c = flowColors()
    val p by animateFloatAsState((powerKw ?: 0.0).toFloat(), tween(350), label = "kw")
    val max = if (electric) 150f else 40f
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Canvas(Modifier.fillMaxWidth().height(12.dp).clip(CircleShape)) {
            val mid = size.width * 0.4f
            drawRect(c.idle)
            // levi del −27 … 0, desni 0 … +40 kW (električna −100 … +150) v istem merilu
            val x = (mid + p / max * (size.width - mid)).coerceIn(0f, size.width)
            if (p < 0) drawRect(Brush.horizontalGradient(listOf(c.regen, c.regen.copy(alpha = 0.55f)), x, mid), Offset(x, 0f), Size(mid - x, size.height))
            else drawRect(Brush.horizontalGradient(listOf(c.electric.copy(alpha = 0.55f), c.electric), mid, x.coerceAtLeast(mid + 1)), Offset(mid, 0f), Size(x - mid, size.height))
            drawRect(c.ink, Offset(mid - 1.dp.toPx(), 0f), Size(2.dp.toPx(), size.height))
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("← " + stringResource(R.string.hyb_bar_charge), style = MaterialTheme.typography.labelMedium, color = c.regen, modifier = Modifier.weight(1f))
            if (engineRpm != null && engineRpm > 400) Text(Fmt.num(engineRpm, 0) + " " + stringResource(R.string.unit_rpm),
                style = MaterialTheme.typography.labelMedium, color = c.engine)
            Text(stringResource(R.string.hyb_bar_drive) + " →", style = MaterialTheme.typography.labelMedium, color = c.electric, modifier = Modifier.weight(1f),
                textAlign = androidx.compose.ui.text.style.TextAlign.End)
        }
    }
}
