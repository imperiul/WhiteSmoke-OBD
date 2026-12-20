package si.whitesmoke.obd.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import kotlin.math.roundToInt
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.stringResource
import si.whitesmoke.obd.obd.toyota.HybridData
import si.whitesmoke.obd.obd.toyota.HybridMode
import si.whitesmoke.obd.ui.theme.LocalStatus
import si.whitesmoke.obd.ui.theme.Numerals

/*
 * Shema pogona v obrisu avta (podoba »servisna risba«, odločitev lastnika 20. 12. 2026): avto od zgoraj, spredaj je
 * desno, sestavni deli kot na risbi iz servisnega priročnika. Energija teče po črtkani obarvani črti (rjavo gorivo,
 * modro elektrika, zeleno polnjenje); obarva se tudi gnana os. Narisano je le, kar vozilo ima in pošilja.
 * Risba je v enotah 400 × 230.
 */
private const val W = 400f
private const val H = 230f
private const val AX_R = 90f
private const val AX_F = 310f

/** Podatki za shemo motorja z notranjim izgorevanjem; null = vozilo tega ne pošilja (del se ne nariše ali ostane brez številke). */
class CombustionParts(
    val engineOn: Boolean,
    val moving: Boolean,
    val rpm: Double?,
    /** turbo se nariše le, če ga avto ima (podatek vozila ali tipala turba) */
    val turbo: Boolean,
    val boostBar: Double?,
    val dpf: Boolean,
    val dpfKpa: Double?,
    val catC: Double?,
    val fuelPct: Double?,
    val volts: Double?,
)

private class Ink(val line: Color, val text: Color, val muted: Color, val hair: Color, val fill: Color, val tyre: Color, val track: Color)

@Composable
private fun ink(): Ink {
    val cs = MaterialTheme.colorScheme
    return Ink(cs.onSurface, cs.onSurface, cs.onSurfaceVariant, cs.outlineVariant, cs.surface, lerp(cs.outline, Color.Black, 0.35f), cs.surfaceVariant)
}

/** Faza črtkanja: črte se premikajo v smeri pretoka, hitreje pri večji moči. */
@Composable
private fun rememberPhase(speed: Float): Float {
    var phase by remember { mutableFloatStateOf(0f) }
    val s by rememberUpdatedState(speed)
    LaunchedEffect(Unit) {
        var last = 0L
        while (true) withFrameNanos { now ->
            val dt = if (last == 0L) 0f else ((now - last) / 1e9f).coerceAtMost(0.1f)
            last = now
            if (s > 0f) phase = (phase + dt * s) % 1200f
        }
    }
    return phase
}

private class Pen(val scope: DrawScope, val u: Float, val m: TextMeasurer, val k: Ink, val phase: Float) {
    fun o(x: Float, y: Float) = Offset(x * u, y * u)
    fun path(vararg pts: Pair<Float, Float>) = Path().apply { pts.forEachIndexed { i, (x, y) -> if (i == 0) moveTo(x * u, y * u) else lineTo(x * u, y * u) } }

    /** povezava: dejavna = debela črtkana v barvi, ki teče ([reverse] = proti smeri risanja); nedejavna = tanka siva */
    fun link(active: Boolean, color: Color, reverse: Boolean, vararg pts: Pair<Float, Float>) = with(scope) {
        val p = path(*pts)
        if (active) drawPath(p, color, style = Stroke(3.2f * u, cap = StrokeCap.Round,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(7f * u, 5f * u), (if (reverse) phase else -phase) * u)))
        else drawPath(p, k.muted.copy(alpha = 0.55f), style = Stroke(1.3f * u, cap = StrokeCap.Round))
    }

    fun box(x: Float, y: Float, w: Float, h: Float, color: Color = k.line) = with(scope) {
        drawRect(k.fill, o(x, y), Size(w * u, h * u))
        drawRect(color, o(x, y), Size(w * u, h * u), style = Stroke(1.6f * u))
    }

    /** napis s središčem v (x, y); predolg se pomanjša na [maxW] (8 jezikov) */
    fun text(t: String, x: Float, y: Float, px: Float, color: Color, maxW: Float = 120f, bold: Boolean = true, spacing: Float = 0.8f) = with(scope) {
        fun style(p: Float) = Numerals.copy(fontSize = (p * u / density / fontScale).sp, color = color,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal, letterSpacing = (spacing * u / density / fontScale).sp)
        var tl = m.measure(t, style(px), maxLines = 1, softWrap = false)
        if (tl.size.width > maxW * u) tl = m.measure(t, style(px * maxW * u / tl.size.width), maxLines = 1, softWrap = false)
        drawText(tl, topLeft = Offset(x * u - tl.size.width / 2f, y * u - tl.size.height / 2f))
    }

    fun machine(x: Float, y: Float, r: Float, t: String, active: Boolean, color: Color) = with(scope) {
        drawCircle(k.fill, r * u, o(x, y))
        drawCircle(k.hair, (r - 7f) * u, o(x, y), style = Stroke(4f * u, pathEffect = PathEffect.dashPathEffect(floatArrayOf(2f * u, 2f * u))))
        drawCircle(if (active) color else k.line, r * u, o(x, y), style = Stroke(1.8f * u))
        text(t, x, y, 11f, if (active) color else k.text, r * 1.7f, spacing = 0.4f)
    }

    fun battery(x: Float, y: Float, w: Float, h: Float, n: Int, level: Float, color: Color, label: String, terminalRight: Boolean) = with(scope) {
        box(x, y, w, h)
        drawRect(k.line, o(if (terminalRight) x + w else x - 4f, y + h / 2 - 8f), Size(4f * u, 16f * u))
        val bw = (w - 8f) / n
        val lit = (level * n).roundToInt()
        for (i in 0 until n) drawRect(if (i < lit) color else k.track, o(x + 4f + i * bw + 1f, y + 4f), Size((bw - 2f) * u, (h - 20f) * u))
        text(label.uppercase(), x + w / 2, y + h - 8f, 10f, k.muted, w - 8f)
    }

    fun twelveVolt(volts: Double?) {
        box(334f, 146f, 38f, 24f)
        text("12 V", 353f, 158f, 10.5f, k.text, 34f)
        if (volts != null) text(Fmt.num(volts, 1) + " V", 353f, 184f, 11f, k.text, 50f, bold = false, spacing = 0f)
    }
}

/** Obris avta od zgoraj: kolesa, ogledali, karoserija, nakazana kabina in osi. */
private fun Pen.frame() = with(scope) {
    for ((a, b) in listOf(70f to 110f, 290f to 330f)) for (y in listOf(13f, 199f)) drawRoundRect(k.tyre, o(a, y), Size((b - a) * u, 18f * u), CornerRadius(4f * u))
    listOf(path(250f to 29f, 257f to 19f, 268f to 19f, 267f to 29f), path(250f to 201f, 257f to 211f, 268f to 211f, 267f to 201f)).forEach {
        it.close(); drawPath(it, k.fill); drawPath(it, k.line, style = Stroke(1.4f * u))
    }
    val shell = Path().apply {
        moveTo(62f * u, 28f * u); lineTo(326f * u, 28f * u)
        quadraticTo(384f * u, 32f * u, 388f * u, 84f * u); lineTo(388f * u, 146f * u)
        quadraticTo(384f * u, 198f * u, 326f * u, 202f * u); lineTo(62f * u, 202f * u)
        quadraticTo(16f * u, 200f * u, 12f * u, 156f * u); lineTo(12f * u, 74f * u)
        quadraticTo(16f * u, 30f * u, 62f * u, 28f * u); close()
    }
    drawPath(shell, k.fill)
    drawPath(shell, k.line, style = Stroke(1.7f * u))
    val cabin = Path().apply {
        moveTo(124f * u, 42f * u); lineTo(258f * u, 42f * u); quadraticTo(284f * u, 115f * u, 258f * u, 188f * u)
        lineTo(124f * u, 188f * u); quadraticTo(106f * u, 115f * u, 124f * u, 42f * u); close()
    }
    drawPath(cabin, k.hair, style = Stroke(1.5f * u))
    drawPath(Path().apply { moveTo(258f * u, 42f * u); quadraticTo(234f * u, 115f * u, 258f * u, 188f * u) }, k.hair, style = Stroke(1f * u))
    drawPath(Path().apply { moveTo(124f * u, 42f * u); quadraticTo(140f * u, 115f * u, 124f * u, 188f * u) }, k.hair, style = Stroke(1f * u))
    for (x in listOf(AX_R, AX_F)) drawLine(k.hair, o(x, 30f), o(x, 200f), 2f * u)
}

@Composable
private fun Sheet(desc: String, speed: Float, modifier: Modifier, draw: Pen.() -> Unit) {
    val k = ink()
    val m = rememberTextMeasurer()
    val phase = rememberPhase(speed)
    Canvas(modifier.fillMaxWidth().widthIn(max = 560.dp).aspectRatio(W / H).semantics { contentDescription = desc }) {
        Pen(this, size.width / W, m, k, phase).apply { frame(); draw() }
    }
}

private fun flowSpeed(kw: Double?, on: Boolean) = if (!on) 0f else 14f + abs(kw ?: 0.0).toFloat().coerceAtMost(60f) * 0.8f

/**
 * Hibrid (FS-TOY-01): motor – MG1 – delilnik moči – MG2 – prednja os; pretvornik in HV baterija pod zadnjo klopjo.
 * MG1 in MG2 sta oznaki iz servisnih priročnikov in se ne prevajata.
 */
@Composable
fun HybridDiagram(d: HybridData, mode: HybridMode, engineRpm: Double?, kmh: Double?, fuelPct: Double? = null, modifier: Modifier = Modifier) {
    val c = flowColors()
    val soc by animateFloatAsState(((d.socShown ?: 0.0) / 100).toFloat().coerceIn(0f, 1f), tween(600), label = "soc")
    val engineOn = (engineRpm ?: 0.0) > 400
    val moving = (kmh ?: 0.0) > 1
    val charge = mode == HybridMode.REGEN || mode == HybridMode.CHARGING
    val ev = if (charge) c.regen else c.electric
    val names = listOf(stringResource(R.string.hyb_engine), stringResource(R.string.drv_inverter), stringResource(R.string.drv_hv))
    val kw = d.powerKw
    val st = LocalStatus.current
    val fuelName = stringResource(R.string.drv_fuel).uppercase()
    val desc = modeText(mode) + ". " + names[2] + " " + (d.socShown?.let { Fmt.num(it, 0) + " %" } ?: "–")
    Sheet(desc, flowSpeed(kw, mode != HybridMode.STOPPED), modifier) {
        val drive = mode == HybridMode.EV || mode == HybridMode.ENGINE_AND_MOTOR
        val engine = mode == HybridMode.ENGINE || mode == HybridMode.ENGINE_AND_MOTOR || mode == HybridMode.CHARGING
        val battery = mode == HybridMode.EV || mode == HybridMode.ENGINE_AND_MOTOR || charge
        val wheels = moving && mode != HybridMode.STOPPED
        // gnana os: v pogonu modra ali rjava, pri zaviranju zelena (energija teče od koles nazaj)
        val axle = if (mode == HybridMode.REGEN) c.regen else if (drive) c.electric else c.engine
        link(wheels, axle, mode == HybridMode.REGEN, AX_F to 31f, AX_F to 199f)
        link(wheels && mode != HybridMode.ENGINE, axle, mode == HybridMode.REGEN, 277f to 77f, AX_F to 77f)
        link(engine, c.engine, false, 176f to 77f, 181f to 77f)
        link(engine, c.engine, false, 211f to 77f, 216f to 77f)
        link(drive || (engine && moving), if (drive) c.electric else c.engine, false, 238f to 77f, 247f to 77f)
        link(drive || mode == HybridMode.REGEN, ev, mode == HybridMode.REGEN, 262f to 92f, 262f to 132f)
        link(mode == HybridMode.CHARGING || (engine && charge), c.engine, false, 196f to 92f, 196f to 143f, 222f to 143f)
        link(battery, ev, !charge, 222f to 150f, 108f to 150f)
        // motor z notranjim izgorevanjem: štirje valji
        val eCol = if (engineOn) c.engine else k.line
        box(118f, 56f, 58f, 42f, eCol)
        for (i in 0 until 4) scope.drawCircle(eCol, 4.6f * u, o(128f + i * 12.7f, 69f), style = Stroke(1.3f * u))
        text(names[0].uppercase(), 147f, 89f, 10f, eCol, 54f)
        text(if (engineRpm != null) Fmt.num(engineRpm, 0) + " /min" else "–", 147f, 112f, 11f, k.muted, 70f, bold = false, spacing = 0f)
        machine(196f, 77f, 15f, "MG1", engine && charge, c.engine)
        box(216f, 66f, 22f, 22f)
        scope.drawLine(k.muted, o(220f, 77f), o(234f, 77f), 1.2f * u); scope.drawLine(k.muted, o(227f, 70f), o(227f, 84f), 1.2f * u)
        machine(262f, 77f, 15f, "MG2", drive || mode == HybridMode.REGEN, ev)
        box(222f, 132f, 44f, 22f)
        text("DC/AC", 244f, 143f, 10f, k.text, 40f, spacing = 0.2f)
        text(names[1].uppercase(), 244f, 166f, 9.5f, k.muted, 80f)
        battery(34f, 126f, 70f, 44f, 6, soc, if (soc < 0.35f) c.engine else ev, names[2], terminalRight = true)
        // brez predznaka: smer povesta barva (zelena = polnjenje) in puščica na lestvici pod risbo
        if (kw != null && abs(kw) >= 0.5 && battery) text(Fmt.num(abs(kw), 1) + " kW", 165f, 140f, 12.5f, ev, 80f, spacing = 0f)
        // rezervoar (PID 2F), le če ga vozilo pošilja
        fuelPct?.let { f ->
            box(28f, 54f, 52f, 34f)
            scope.drawRect(st.info.copy(alpha = 0.3f), o(31f, 57f), Size(46f * (f / 100).toFloat().coerceIn(0f, 1f) * u, 28f * u))
            text(Fmt.num(f, 0) + " %", 54f, 71f, 12f, k.text, 46f, spacing = 0f)
            text(fuelName, 54f, 100f, 9.5f, k.muted, 56f)
        }
    }
}

/** Električno vozilo (FS-EV-05): HV baterija v podu – pretvornik – elektromotor na gnani osi; 12 V akumulator spredaj. */
@Composable
fun ElectricDiagram(d: HybridData, mode: HybridMode, rearMotor: Boolean, volts: Double?, modifier: Modifier = Modifier) {
    val c = flowColors()
    val soc by animateFloatAsState(((d.socShown ?: 0.0) / 100).toFloat().coerceIn(0f, 1f), tween(600), label = "soc")
    val charge = mode == HybridMode.REGEN || mode == HybridMode.CHARGING
    val col = if (charge) c.regen else c.electric
    val names = listOf(stringResource(R.string.drv_inverter), stringResource(R.string.drv_hv))
    val kw = d.powerKw
    val desc = modeText(mode, true) + ". " + names[1] + " " + (d.socShown?.let { Fmt.num(it, 0) + " %" } ?: "–")
    Sheet(desc, flowSpeed(kw, mode != HybridMode.STOPPED), modifier) {
        val active = mode != HybridMode.STOPPED
        val wheels = active && mode != HybridMode.CHARGING
        val back = mode == HybridMode.REGEN
        // motor na prednji ali zadnji osi; ostalo se zrcali
        val ax = if (rearMotor) AX_R else AX_F
        val mx = if (rearMotor) 118f else 282f
        val ix = if (rearMotor) 98f else 262f
        val bx = if (rearMotor) 150f else 70f
        link(wheels, col, back, ax to 31f, ax to 199f)
        link(wheels, col, back, (if (rearMotor) mx - 17f else mx + 17f) to 62f, ax to 62f)
        link(active, col, charge, (if (rearMotor) bx else bx + 178f) to 115f, (if (rearMotor) ix + 40f else ix) to 115f)
        link(wheels, col, back, mx to 104f, mx to 79f)
        machine(mx, 62f, 17f, "M", wheels, col)
        box(ix, 104f, 40f, 22f)
        text("DC/AC", ix + 20f, 115f, 10f, k.text, 36f, spacing = 0.2f)
        text(names[0].uppercase(), ix + 20f, 137f, 9.5f, k.muted, 70f)
        battery(bx, 82f, 178f, 66f, 12, soc, if (soc < 0.15f) c.engine else col, names[1], terminalRight = !rearMotor)
        if (kw != null && abs(kw) >= 0.5) text(Fmt.num(abs(kw), 1) + " kW", if (rearMotor) mx + 48f else mx - 48f, 62f, 12.5f, col, 60f, spacing = 0f)
        twelveVolt(volts)
    }
}

/** Motor z notranjim izgorevanjem: rezervoar, turbo, motor, menjalnik, prednja os; izpuh s katalizatorjem (in DPF); 12 V. */
@Composable
fun CombustionDiagram(p: CombustionParts, modifier: Modifier = Modifier) {
    val c = flowColors()
    val st = LocalStatus.current
    val names = listOf(stringResource(R.string.hyb_engine), stringResource(R.string.drv_gearbox), stringResource(R.string.drv_turbo),
        stringResource(R.string.drv_cat), stringResource(R.string.drv_dpf), stringResource(R.string.drv_fuel))
    val desc = names[0] + (p.rpm?.let { " " + Fmt.num(it, 0) + " /min" } ?: "")
    val speed = if (p.engineOn) 10f + ((p.rpm ?: 800.0) / 120.0).toFloat().coerceAtMost(40f) else 0f
    Sheet(desc, speed, modifier) {
        val e = c.engine
        // izpuh (le nakazan) od motorja nazaj
        scope.drawPath(path(214f to 100f, 214f to 152f, 22f to 152f), k.muted, style = Stroke(1.5f * u,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(3f * u, 3f * u), if (p.engineOn) -phase * u * 0.5f else 0f)))
        link(p.engineOn && p.moving, e, false, AX_F to 31f, AX_F to 199f)
        link(p.engineOn && p.moving, e, false, 302f to 77f, AX_F to 77f)
        link(p.engineOn, e, false, 258f to 77f, 266f to 77f)
        if (p.turbo) {
            scope.drawLine(k.line, o(192f, 77f), o(196f, 77f), 1.6f * u)
            scope.drawCircle(k.fill, 12f * u, o(180f, 77f)); scope.drawCircle(k.line, 12f * u, o(180f, 77f), style = Stroke(1.6f * u))
            for (a in listOf(0f to 8f, 8f to 0f, 5.6f to 5.6f, 5.6f to -5.6f)) scope.drawLine(k.muted, o(180f - a.first, 77f - a.second), o(180f + a.first, 77f + a.second), 1f * u)
            text(names[2].uppercase(), 180f, 57f, 9.5f, k.muted, 40f)
            p.boostBar?.let { text(Fmt.num(it, 1) + " bar", 176f, 106f, 11f, k.text, 44f, spacing = 0f) }
        }
        val eCol = if (p.engineOn) e else k.line
        box(196f, 54f, 62f, 46f, eCol)
        for (i in 0 until 4) scope.drawCircle(eCol, 5f * u, o(207f + i * 13.3f, 68f), style = Stroke(1.3f * u))
        text(names[0].uppercase(), 227f, 91f, 10f, eCol, 56f)
        text(if (p.rpm != null) Fmt.num(p.rpm, 0) + " /min" else "–", 227f, 116f, 11f, k.text, 70f, spacing = 0f)
        // menjalnik: dva zobnika, napis pod njim
        box(266f, 60f, 36f, 34f)
        scope.drawCircle(k.muted, 7f * u, o(279f, 72f), style = Stroke(1.3f * u)); scope.drawCircle(k.muted, 5f * u, o(291f, 83f), style = Stroke(1.3f * u))
        text(names[1].uppercase(), 282f, 103f, 9.5f, k.muted, 42f)
        val ex = if (p.dpf) names[3] + " · " + names[4] else names[3]
        box(136f, 141f, 62f, 22f)
        text(ex.uppercase(), 167f, 152f, 10f, k.text, 58f)
        val exVal = if (p.dpf && p.dpfKpa != null) "Δp " + Fmt.num(p.dpfKpa, 0) + " kPa" else p.catC?.let { Fmt.num(it, 0) + " °C" }
        exVal?.let { text(it, 167f, 178f, 11f, k.muted, 70f, bold = false, spacing = 0f) }
        p.fuelPct?.let { f ->
            box(100f, 62f, 58f, 36f)
            scope.drawRect(st.info.copy(alpha = 0.3f), o(103f, 65f), Size(52f * (f / 100).toFloat().coerceIn(0f, 1f) * u, 30f * u))
            text(Fmt.num(f, 0) + " %", 129f, 80f, 12f, k.text, 50f, spacing = 0f)
            text(names[5].uppercase(), 129f, 111f, 9.5f, k.muted, 56f)
        }
        twelveVolt(p.volts)
    }
}

/** Moč na lestvici z ničlo na sredini: levo polnjenje, desno pogon; oranžen kazalec kot na merilniku. */
@Composable
fun PowerScale(kw: Double?, electric: Boolean, modifier: Modifier = Modifier) {
    val c = flowColors()
    val st = LocalStatus.current
    val k = ink()
    val m = rememberTextMeasurer()
    val p by animateFloatAsState((kw ?: 0.0).toFloat(), tween(350), label = "kw")
    val max = if (electric) 150f else 60f
    val labels = Pair("← " + stringResource(R.string.hyb_bar_charge).uppercase() + " kW", stringResource(R.string.hyb_bar_drive).uppercase() + " kW →")
    val small = MaterialTheme.typography.labelSmall
    Column(modifier.fillMaxWidth()) {
        Canvas(Modifier.fillMaxWidth().height(40.dp)) {
            val pad = 8.dp.toPx()
            val w = size.width - 2 * pad
            fun x(v: Float) = pad + w / 2 + v / max * w / 2
            val y0 = 10.dp.toPx()
            drawRect(k.track, Offset(pad, y0), Size(w, 4.dp.toPx()))
            val vx = x(p.coerceIn(-max, max))
            drawRect(if (p < 0) c.regen else c.electric, Offset(minOf(vx, x(0f)), y0 - 1.dp.toPx()), Size(abs(vx - x(0f)), 6.dp.toPx()))
            val step = max / 6
            for (i in -6..6) {
                val major = i % 3 == 0
                drawLine(k.muted, Offset(x(i * step), y0 + 6.dp.toPx()), Offset(x(i * step), y0 + (if (major) 13 else 10).dp.toPx()), 1.dp.toPx())
                if (major) {
                    val tl = m.measure(Fmt.num(abs(i * step).toDouble(), 0), small.copy(color = k.muted))
                    drawText(tl, topLeft = Offset(x(i * step) - tl.size.width / 2f, y0 + 14.dp.toPx()))
                }
            }
            val needle = Path().apply {
                moveTo(vx, y0 + 5.dp.toPx()); lineTo(vx - 5.dp.toPx(), y0 - 6.dp.toPx()); lineTo(vx + 5.dp.toPx(), y0 - 6.dp.toPx()); close()
            }
            drawPath(needle, st.accent)
        }
        androidx.compose.foundation.layout.Row(Modifier.fillMaxWidth()) {
            Text(labels.first, style = MaterialTheme.typography.labelMedium, color = c.regen, modifier = Modifier.weight(1f))
            Text(labels.second, style = MaterialTheme.typography.labelMedium, color = c.electric)
        }
    }
}

/** Stanje pogona z besedo (velik napis) in pod njim drobna vrstica z živimi številkami. */
@Composable
fun ModeTitle(title: String, sub: String?) {
    Column {
        Text(title, style = MaterialTheme.typography.titleLarge.copy(fontSize = 21.sp), color = MaterialTheme.colorScheme.onSurface)
        if (sub != null) Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
