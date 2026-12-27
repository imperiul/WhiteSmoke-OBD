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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import kotlin.math.abs
import kotlin.math.hypot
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
 * Od 25. 12. 2026 (slike potrdil lastnik) ima avto stekla in luči, ob kolesih pa so vrednosti; pogleda »Kolesa« in
 * »Temperature« sta v CarViews.kt. Risba je široka 400 enot, višina je odvisna od napisov ob kolesih.
 */
private const val W = 400f
internal const val AX_R = 93f
internal const val AX_F = 311f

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
    val gear: Int? = null,
    /** zasedenost filtra delcev (%), kot jo sporoča avto */
    val sootPct: Double? = null,
)

/** Vrednosti ob kolesih; vrstni red: spredaj levo, spredaj desno, zadaj levo, zadaj desno. null = tega kolesa avto ne pošlje. */
class WheelLabels(val values: List<String?>, val unit: String, val low: List<Boolean> = List(4) { false }, val second: List<String?> = emptyList())

/** Deli slike avta, ki se jih je mogoče dotakniti (FS-DSH-20). */
enum class PicPart { ENGINE, TURBO, GEARBOX, EXHAUST, FUEL, BATTERY_12V, HV_BATTERY, HV_POWER, MOTOR, GENERATOR, INVERTER, STEERING, BRAKES }

/** Dotakljivo mesto na risbi v njenih enotah, z imenom za bralnik zaslona. */
class Spot(val x: Float, val y: Float, val name: String, val detail: Detail)

/** Kaj se odpre ob dotiku: deli, kolesa (vrstni red kot [WheelLabels]) in [other] za prazen prostor. */
class PicTap(val parts: Map<PicPart, Detail> = emptyMap(), val wheels: List<Detail?> = emptyList(), val other: (() -> Unit)? = null) {
    internal fun spots(vararg at: Triple<PicPart, Pair<Float, Float>, String>) = at.mapNotNull { (p, xy, name) -> parts[p]?.let { Spot(xy.first, xy.second, name, it) } }
}

/** največja razdalja prsta od dela, da dotik še velja zanj */
private const val REACH = 46f

internal class Ink(val line: Color, val text: Color, val muted: Color, val hair: Color, val fill: Color, val tyre: Color, val track: Color, val glass: Color, val bad: Color)

@Composable
internal fun ink(): Ink {
    val cs = MaterialTheme.colorScheme
    return Ink(cs.onSurface, cs.onSurface, cs.onSurfaceVariant, cs.outlineVariant, cs.surface, lerp(cs.outline, Color.Black, 0.35f), cs.surfaceVariant,
        lerp(cs.surface, cs.primary, 0.12f), LocalStatus.current.danger)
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

internal class Pen(val scope: DrawScope, val u: Float, val m: TextMeasurer, val k: Ink, val phase: Float, val dy: Float) {
    fun o(x: Float, y: Float) = Offset(x * u, (y + dy) * u)
    fun path(vararg pts: Pair<Float, Float>) = Path().apply { pts.forEachIndexed { i, (x, y) -> if (i == 0) moveTo(x * u, (y + dy) * u) else lineTo(x * u, (y + dy) * u) } }
    fun Path.move(x: Float, y: Float) = moveTo(x * u, (y + dy) * u)
    fun Path.line(x: Float, y: Float) = lineTo(x * u, (y + dy) * u)
    fun Path.quad(x: Float, y: Float, x2: Float, y2: Float) = quadraticTo(x * u, (y + dy) * u, x2 * u, (y2 + dy) * u)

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
        drawText(tl, topLeft = Offset(x * u - tl.size.width / 2f, (y + dy) * u - tl.size.height / 2f))
    }

    /** številka z manjšo enoto; skupaj s središčem v (x, y) */
    fun value(v: String, unit: String, x: Float, y: Float, px: Float, color: Color, maxW: Float = 90f, unitColor: Color = k.muted) = with(scope) {
        fun measured(p: Float) = m.measure(buildAnnotatedString {
            append(v)
            if (unit.isNotEmpty()) withStyle(SpanStyle(fontSize = (maxOf(p * 0.62f, 9.5f) * u / density / fontScale).sp, fontWeight = FontWeight.Normal, color = unitColor)) { append(" $unit") }
        }, Numerals.copy(fontSize = (p * u / density / fontScale).sp, color = color, fontWeight = FontWeight.Bold), maxLines = 1, softWrap = false)
        var tl = measured(px)
        if (tl.size.width > maxW * u) tl = measured(px * maxW * u / tl.size.width)
        drawText(tl, topLeft = Offset(x * u - tl.size.width / 2f, (y + dy) * u - tl.size.height / 2f))
    }

    /** drobno ime in pod njim vrednost */
    fun caption(label: String, v: String, unit: String, x: Float, y: Float, color: Color = k.text, maxW: Float = 76f, px: Float = 16f) {
        text(label.uppercase(), x, y, 9.5f, k.muted, maxW)
        value(v, unit, x, y + 14f, px, color, maxW)
    }

    /** posoda, napolnjena do [pct] (rezervoar, filter delcev) */
    fun tank(x: Float, y: Float, w: Float, h: Float, pct: Double, fill: Color, label: String) = with(scope) {
        box(x, y, w, h)
        drawRect(fill.copy(alpha = 0.3f), o(x + 3f, y + 3f), Size((w - 6f) * (pct / 100).toFloat().coerceIn(0f, 1f) * u, (h - 6f) * u))
        value(Fmt.num(pct, 0), "%", x + w / 2, y + h / 2, if (h > 34f) 17f else 15f, k.text, w - 8f, k.text)
        text(label.uppercase(), x + w / 2, y + h + 10f, 9.5f, k.muted, w + 16f)
    }

    fun machine(x: Float, y: Float, r: Float, t: String, active: Boolean, color: Color) = with(scope) {
        drawCircle(k.fill, r * u, o(x, y))
        drawCircle(k.hair, (r - 7f) * u, o(x, y), style = Stroke(4f * u, pathEffect = PathEffect.dashPathEffect(floatArrayOf(2f * u, 2f * u))))
        drawCircle(if (active) color else k.line, r * u, o(x, y), style = Stroke(1.8f * u))
        text(t, x, y, 11f, if (active) color else k.text, r * 1.7f, spacing = 0.4f)
    }

    fun battery(x: Float, y: Float, w: Float, h: Float, n: Int, level: Float, color: Color, label: String, terminalRight: Boolean, soc: Double?) = with(scope) {
        box(x, y, w, h)
        drawRect(k.line, o(if (terminalRight) x + w else x - 4f, y + h / 2 - 8f), Size(4f * u, 16f * u))
        val bw = (w - 8f) / n
        val lit = (level * n).roundToInt()
        for (i in 0 until n) drawRect(if (i < lit) color else k.track, o(x + 4f + i * bw + 1f, y + 4f), Size((bw - 2f) * u, (h - 8f) * u))
        if (soc != null) {
            drawRect(k.fill, o(x + w / 2 - 21f, y + h / 2 - 11f), Size(42f * u, 22f * u))
            value(Fmt.num(soc, 0), "%", x + w / 2, y + h / 2, 17f, k.text, 40f, k.text)
        }
        text(label.uppercase(), x + w / 2, y + h + 10f, 9.5f, k.muted, w + 16f)
    }

    /** akumulator 12 V z napetostjo; brez podatka ostane le ime */
    fun twelveVolt(volts: Double?) = with(scope) {
        for (x in listOf(334f, 359f)) drawRect(k.line, o(x, 134f), Size(7f * u, 4f * u), style = Stroke(1.5f * u))
        box(328f, 138f, 44f, 26f)
        if (volts != null) value(Fmt.num(volts, 1), "V", 350f, 151f, 14f, k.text, 40f, k.text) else text("12 V", 350f, 151f, 11f, k.muted, 38f)
        if (volts != null) text("12 V", 350f, 173f, 9.5f, k.muted, 40f)
    }
}

/** Avto od zgoraj: kolesa z vrednostmi, ogledali, karoserija, stekla in luči. */
private fun Pen.frame(w: WheelLabels?) = with(scope) {
    listOf(AX_F to 5f, AX_F to 209f, AX_R to 5f, AX_R to 209f).forEachIndexed { i, (x, y) ->
        val low = w?.low?.getOrNull(i) == true
        drawRoundRect(if (low) k.bad else k.tyre, o(x - 21f, y), Size(42f * u, 17f * u), CornerRadius(5f * u))
        for (n in 1..5) drawLine(k.fill.copy(alpha = 0.35f), o(x - 21f + n * 7f, y + 3f), o(x - 21f + n * 7f, y + 14f), 0.8f * u)
        val v = w?.values?.getOrNull(i) ?: return@forEachIndexed
        val top = y < 100f
        // znižan tlak: barva, puščica in opozorilo pod risbo
        value((if (low) "↓ " else "") + v, w.unit, x, if (top) -9f else 239f, 19f, if (low) k.bad else k.text, 110f, if (low) k.bad else k.muted)
        w.second.getOrNull(i)?.let { text(it, x, if (top) -26f else 256f, 12f, k.muted, 90f, bold = false, spacing = 0f) }
    }
    for (m in listOf(
        Path().apply { move(252f, 22f); line(258f, 9f); quad(266f, 6f, 270f, 10f); line(267f, 23f) },
        Path().apply { move(252f, 209f); line(258f, 222f); quad(266f, 225f, 270f, 221f); line(267f, 208f) },
    )) { drawPath(m, k.fill); drawPath(m, k.line, style = Stroke(1.3f * u)) }
    val shell = Path().apply {
        move(58f, 23f); quad(190f, 16f, 322f, 23f); quad(374f, 27f, 385f, 70f); quad(390f, 116f, 385f, 161f)
        quad(374f, 204f, 322f, 208f); quad(190f, 215f, 58f, 208f); quad(20f, 203f, 14f, 166f); quad(9f, 116f, 14f, 65f); quad(20f, 28f, 58f, 23f); close()
    }
    drawPath(shell, k.fill)
    for (g in listOf(
        Path().apply { move(246f, 38f); quad(278f, 54f, 280f, 115f); quad(278f, 176f, 246f, 193f); quad(258f, 116f, 246f, 38f); close() },
        Path().apply { move(72f, 46f); quad(58f, 116f, 72f, 185f); line(98f, 177f); quad(88f, 116f, 98f, 54f); close() },
        Path().apply { move(108f, 35f); quad(170f, 30f, 236f, 35f); line(230f, 43f); quad(170f, 39f, 114f, 43f); close() },
        Path().apply { move(108f, 196f); quad(170f, 201f, 236f, 196f); line(230f, 188f); quad(170f, 192f, 114f, 188f); close() },
    )) drawPath(g, k.glass)
    for (h in listOf(Path().apply { move(284f, 44f); quad(330f, 50f, 372f, 74f) }, Path().apply { move(284f, 187f); quad(330f, 181f, 372f, 157f) }))
        drawPath(h, k.hair, style = Stroke(1.3f * u))
    for (l in listOf(Path().apply { move(350f, 35f); quad(376f, 44f, 380f, 70f); quad(362f, 58f, 350f, 35f); close() },
        Path().apply { move(350f, 196f); quad(376f, 187f, 380f, 161f); quad(362f, 173f, 350f, 196f); close() })) drawPath(l, k.hair)
    for (l in listOf(Path().apply { move(22f, 42f); quad(16f, 54f, 16f, 70f); line(22f, 68f); quad(24f, 54f, 30f, 42f); close() },
        Path().apply { move(22f, 189f); quad(16f, 177f, 16f, 161f); line(22f, 163f); quad(24f, 177f, 30f, 189f); close() })) drawPath(l, k.bad.copy(alpha = 0.55f))
    drawPath(shell, k.line, style = Stroke(1.8f * u))
}

@Composable
internal fun Sheet(desc: String, speed: Float, modifier: Modifier, wheels: WheelLabels? = null, tap: PicTap = PicTap(), spots: List<Spot> = emptyList(), draw: Pen.() -> Unit) {
    val k = ink()
    val m = rememberTextMeasurer()
    val phase = rememberPhase(speed)
    val labels = wheels?.takeIf { w -> w.values.any { it != null } }
    val second = labels?.second?.any { it != null } == true
    val dy = if (labels == null) 2f else if (second) 36f else 22f
    val height = dy + if (labels == null) 229f else if (second) 266f else 252f
    val names = listOf(R.string.wheel_fl, R.string.wheel_fr, R.string.wheel_rl, R.string.wheel_rr).map { stringResource(it) }
    val spoken = desc + labels?.values.orEmpty().mapIndexedNotNull { i, v -> v?.let { ". " + names[i] + " " + it + " " + labels!!.unit } }.joinToString("")
    val open = LocalDetails.current
    val wheelSpots = listOf(AX_F to 14f, AX_F to 217f, AX_R to 14f, AX_R to 217f).mapIndexedNotNull { i, (x, y) -> tap.wheels.getOrNull(i)?.let { Spot(x, y, names[i], it) } }
    val all by rememberUpdatedState(spots + wheelSpots)
    val other by rememberUpdatedState(tap.other)
    val touch = if (all.isEmpty() && other == null) Modifier else Modifier.pointerInput(dy) {
        detectTapGestures { p ->
            val u = size.width / W
            val hit = all.map { it to hypot(p.x / u - it.x, p.y / u - dy - it.y) }.filter { it.second <= REACH }.minByOrNull { it.second }?.first
            if (hit != null) open(hit.detail) else other?.invoke()
        }
    }
    Canvas(modifier.fillMaxWidth().widthIn(max = 560.dp).aspectRatio(W / height).then(touch).semantics {
        contentDescription = spoken
        // bralnik zaslona: vsak del kot dejanje, ker ga prst na risbi ne najde
        customActions = all.map { s -> CustomAccessibilityAction(s.name) { open(s.detail); true } }
    }) {
        Pen(this, size.width / W, m, k, phase, dy).apply { frame(labels); draw() }
    }
}

internal fun flowSpeed(kw: Double?, on: Boolean) = if (!on) 0f else 14f + abs(kw ?: 0.0).toFloat().coerceAtMost(60f) * 0.8f

/**
 * Hibrid (FS-TOY-01): motor – MG1 – delilnik moči – MG2 – prednja os; pretvornik in HV baterija pod zadnjo klopjo.
 * MG1 in MG2 sta oznaki iz servisnih priročnikov in se ne prevajata; ob njiju piše, kaj sta (generator, elektromotor).
 */
@Composable
fun HybridDiagram(d: HybridData, mode: HybridMode, engineRpm: Double?, kmh: Double?, fuelPct: Double? = null, wheels: WheelLabels? = null, modifier: Modifier = Modifier, tap: PicTap = PicTap()) {
    val c = flowColors()
    val soc by animateFloatAsState(((d.socShown ?: 0.0) / 100).toFloat().coerceIn(0f, 1f), tween(600), label = "soc")
    val engineOn = (engineRpm ?: 0.0) > 400
    val moving = (kmh ?: 0.0) > 1
    val charge = mode == HybridMode.REGEN || mode == HybridMode.CHARGING
    val ev = if (charge) c.regen else c.electric
    val names = listOf(stringResource(R.string.hyb_engine), stringResource(R.string.drv_inverter), stringResource(R.string.drv_hv),
        stringResource(R.string.pic_generator), stringResource(R.string.hyb_motor))
    val kw = d.powerKw
    val motorKw = d.motorKw
    val st = LocalStatus.current
    val fuelName = stringResource(R.string.drv_fuel)
    val desc = modeText(mode) + ". " + names[2] + " " + (d.socShown?.let { Fmt.num(it, 0) + " %" } ?: "–")
    val spots = tap.spots(Triple(PicPart.ENGINE, 156f to 78f, names[0]), Triple(PicPart.GENERATOR, 214f to 78f, names[3]), Triple(PicPart.MOTOR, 277f to 70f, names[4]),
        Triple(PicPart.INVERTER, 265f to 158f, names[1]), Triple(PicPart.HV_BATTERY, 74f to 152f, names[2]), Triple(PicPart.HV_POWER, 164f to 148f, stringResource(R.string.hyb_power)), Triple(PicPart.FUEL, 66f to 74f, fuelName))
    Sheet(desc, flowSpeed(kw, mode != HybridMode.STOPPED), modifier, wheels, tap, spots) {
        val drive = mode == HybridMode.EV || mode == HybridMode.ENGINE_AND_MOTOR
        val engine = mode == HybridMode.ENGINE || mode == HybridMode.ENGINE_AND_MOTOR || mode == HybridMode.CHARGING
        val battery = mode == HybridMode.EV || mode == HybridMode.ENGINE_AND_MOTOR || charge
        val rolling = moving && mode != HybridMode.STOPPED
        // gnana os: v pogonu modra ali rjava, pri zaviranju zelena (energija teče od koles nazaj)
        val axle = if (mode == HybridMode.REGEN) c.regen else if (drive) c.electric else c.engine
        link(rolling, axle, mode == HybridMode.REGEN, AX_F to 26f, AX_F to 204f)
        link(rolling, axle, mode == HybridMode.REGEN, 293f to 78f, AX_F to 78f)
        link(engine, c.engine, false, 186f to 78f, 198f to 78f)
        link(engine && moving, c.engine, false, 230f to 78f, 261f to 78f)
        link(drive || mode == HybridMode.REGEN, ev, mode != HybridMode.REGEN, 277f to 94f, 277f to 140f)
        link(engine && charge, c.engine, false, 214f to 94f, 214f to 147f, 236f to 147f)
        link(battery, ev, !charge, 236f to 156f, 116f to 156f)
        // motor z notranjim izgorevanjem: štirje valji
        val eCol = if (engineOn) c.engine else k.line
        box(126f, 54f, 60f, 50f, eCol)
        for (i in 0 until 4) scope.drawCircle(if (engineOn) eCol else k.muted, 4.8f * u, o(136.5f + i * 13f, 67f), style = Stroke(1.3f * u))
        if (engineRpm != null) value(Fmt.num(engineRpm, 0), "/min", 156f, 90f, 14f, if (engineOn) k.text else k.muted, 56f) else text("–", 156f, 90f, 14f, k.muted)
        text(names[0].uppercase(), 156f, 113f, 9.5f, k.muted, 64f)
        machine(214f, 78f, 16f, "MG1", engine && charge, c.engine)
        machine(277f, 78f, 16f, "MG2", drive || mode == HybridMode.REGEN, ev)
        // oba sta električna stroja: MG1 predvsem generator, MG2 poganja kolesa. Moč pošlje vozilo le za MG2.
        text(names[3].uppercase(), 212f, 53f, 9.5f, k.muted, 50f, spacing = 0.3f)
        text(names[4].uppercase(), 272f, if (motorKw != null) 40f else 53f, 9.5f, k.muted, 64f, spacing = 0.3f)
        if (motorKw != null) { val on = abs(motorKw) >= 0.5; value(Fmt.num(abs(motorKw), 1), "kW", 275f, 53f, 14f, if (on) ev else k.muted, 62f, if (on) ev else k.muted) }
        box(236f, 140f, 58f, 26f)
        text("DC/AC", 265f, 153f, 11f, k.text, 52f, spacing = 0.2f)
        text(names[1].uppercase(), 265f, 176f, 9.5f, k.muted, 72f)
        battery(36f, 126f, 76f, 48f, 6, soc, if (soc < 0.35f) c.engine else ev, names[2], terminalRight = true, soc = d.socShown)
        // brez predznaka: smer povesta barva (zelena = polnjenje) in puščica na lestvici pod risbo
        if (kw != null && abs(kw) >= 0.5 && battery) value(Fmt.num(abs(kw), 1), "kW", 164f, 142f, 17f, ev, 84f, ev)
        // rezervoar (PID 2F), le če ga vozilo pošilja
        fuelPct?.let { tank(36f, 54f, 60f, 40f, it, st.info, fuelName) }
    }
}

/** Električno vozilo (FS-EV-05): HV baterija v podu – pretvornik – elektromotor na gnani osi; 12 V akumulator spredaj. */
@Composable
fun ElectricDiagram(d: HybridData, mode: HybridMode, rearMotor: Boolean, volts: Double?, wheels: WheelLabels? = null, modifier: Modifier = Modifier, tap: PicTap = PicTap()) {
    val c = flowColors()
    val soc by animateFloatAsState(((d.socShown ?: 0.0) / 100).toFloat().coerceIn(0f, 1f), tween(600), label = "soc")
    val charge = mode == HybridMode.REGEN || mode == HybridMode.CHARGING
    val col = if (charge) c.regen else c.electric
    val names = listOf(stringResource(R.string.drv_inverter), stringResource(R.string.drv_hv))
    val kw = d.powerKw
    val desc = modeText(mode, true) + ". " + names[1] + " " + (d.socShown?.let { Fmt.num(it, 0) + " %" } ?: "–")
    val spots = tap.spots(Triple(PicPart.MOTOR, (if (rearMotor) 118f else 282f) to 62f, stringResource(R.string.hyb_motor)), Triple(PicPart.INVERTER, (if (rearMotor) 118f else 282f) to 120f, names[0]),
        Triple(PicPart.HV_BATTERY, (if (rearMotor) 233f else 161f) to 115f, names[1]), Triple(PicPart.HV_POWER, (if (rearMotor) 170f else 230f) to 62f, stringResource(R.string.hyb_power)),
        Triple(PicPart.BATTERY_12V, 350f to 151f, "12 V"))
    Sheet(desc, flowSpeed(kw, mode != HybridMode.STOPPED), modifier, wheels, tap, spots) {
        val active = mode != HybridMode.STOPPED
        val rolling = active && mode != HybridMode.CHARGING
        val back = mode == HybridMode.REGEN
        // motor na prednji ali zadnji osi; ostalo se zrcali
        val ax = if (rearMotor) AX_R else AX_F
        val mx = if (rearMotor) 118f else 282f
        val ix = if (rearMotor) 98f else 262f
        val bx = if (rearMotor) 146f else 74f
        link(rolling, col, back, ax to 26f, ax to 204f)
        link(rolling, col, back, (if (rearMotor) mx - 17f else mx + 17f) to 62f, ax to 62f)
        link(active, col, charge, (if (rearMotor) bx else bx + 174f) to 115f, (if (rearMotor) ix + 40f else ix) to 115f)
        link(rolling, col, back, mx to 104f, mx to 79f)
        machine(mx, 62f, 17f, "M", rolling, col)
        box(ix, 104f, 40f, 22f)
        text("DC/AC", ix + 20f, 115f, 10f, k.text, 36f, spacing = 0.2f)
        text(names[0].uppercase(), ix + 20f, 137f, 9.5f, k.muted, 70f)
        battery(bx, 82f, 174f, 66f, 12, soc, if (soc < 0.15f) c.engine else col, names[1], terminalRight = !rearMotor, soc = d.socShown)
        if (kw != null && abs(kw) >= 0.5) value(Fmt.num(abs(kw), 1), "kW", if (rearMotor) mx + 52f else mx - 52f, 62f, 17f, col, 66f, col)
        twelveVolt(volts)
    }
}

/** Motor z notranjim izgorevanjem: rezervoar, turbo, motor, menjalnik, prednja os; izpuh s katalizatorjem (in DPF); 12 V. */
@Composable
fun CombustionDiagram(p: CombustionParts, wheels: WheelLabels? = null, modifier: Modifier = Modifier, tap: PicTap = PicTap()) {
    val c = flowColors()
    val st = LocalStatus.current
    val names = listOf(stringResource(R.string.hyb_engine), stringResource(R.string.drv_gearbox), stringResource(R.string.drv_turbo),
        stringResource(R.string.drv_cat), stringResource(R.string.drv_dpf), stringResource(R.string.drv_fuel))
    val gearName = stringResource(R.string.pic_gear)
    val desc = names[0] + (p.rpm?.let { " " + Fmt.num(it, 0) + " /min" } ?: "")
    val speed = if (p.engineOn) 10f + ((p.rpm ?: 800.0) / 120.0).toFloat().coerceAtMost(40f) else 0f
    val spots = tap.spots(Triple(PicPart.ENGINE, 232f to 79f, names[0]), Triple(PicPart.TURBO, 180f to 90f, names[2]), Triple(PicPart.GEARBOX, 282f to 80f, names[1]),
        Triple(PicPart.EXHAUST, 151f to 166f, if (p.dpf) names[4] else names[3]), Triple(PicPart.FUEL, 126f to 78f, names[5]), Triple(PicPart.BATTERY_12V, 350f to 155f, "12 V"))
    Sheet(desc, speed, modifier, wheels, tap, spots) {
        val e = c.engine
        // izpuh (le nakazan) od motorja nazaj
        scope.drawPath(path(232f to 104f, 232f to 160f, 20f to 160f), k.muted, style = Stroke(1.5f * u,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(3f * u, 3f * u), if (p.engineOn) -phase * u * 0.5f else 0f)))
        val drive = p.engineOn && p.moving
        link(drive, e, false, AX_F to 26f, AX_F to 204f)
        link(drive, e, false, 297f to 78f, AX_F to 78f)
        link(p.engineOn, e, false, 260f to 78f, 266f to 78f)
        if (p.turbo) {
            scope.drawLine(k.line, o(197f, 78f), o(204f, 78f), 1.5f * u)
            scope.drawCircle(k.fill, 13f * u, o(184f, 78f)); scope.drawCircle(k.line, 13f * u, o(184f, 78f), style = Stroke(1.5f * u))
            for (a in listOf(0f to 9f, 9f to 0f, 6.2f to 6.2f, 6.2f to -6.2f)) scope.drawLine(k.muted, o(184f - a.first, 78f - a.second), o(184f + a.first, 78f + a.second), 1f * u)
            text(names[2].uppercase(), 178f, 102f, 9.5f, k.muted, 44f)
            p.boostBar?.let { value(Fmt.num(it, 1), "bar", 178f, 116f, 15f, k.text, 46f) }
        }
        val eCol = if (p.engineOn) e else k.line
        box(204f, 54f, 56f, 50f, eCol)
        for (i in 0 until 4) scope.drawCircle(eCol, 4.8f * u, o(213.5f + i * 12.4f, 67f), style = Stroke(1.4f * u))
        if (p.rpm != null) {
            text(Fmt.num(p.rpm, 0), 232f, 84f, 15f, k.text, 50f, spacing = 0f)
            text("/min", 232f, 97f, 9.5f, k.muted, 40f, bold = false, spacing = 0f)
        } else text("–", 232f, 88f, 15f, k.muted)
        // menjalnik: prestava, če jo avto pošlje, sicer dva zobnika
        box(266f, 61f, 31f, 34f)
        if (p.gear != null) text(p.gear.toString(), 281.5f, 78f, 19f, k.text, 27f, spacing = 0f)
        else { scope.drawCircle(k.muted, 6.5f * u, o(277f, 73f), style = Stroke(1.3f * u)); scope.drawCircle(k.muted, 4.8f * u, o(287.5f, 84f), style = Stroke(1.3f * u)) }
        text((if (p.gear != null) gearName else names[1]).uppercase(), 284f, 105f, 9f, k.muted, 42f, spacing = 0.4f)
        if (p.sootPct != null) tank(112f, 146f, 76f, 28f, p.sootPct, e, names[4]) else {
            box(118f, 147f, 66f, 26f)
            text((if (p.dpf) names[3] + " · " + names[4] else names[3]).uppercase(), 151f, 160f, 10.5f, k.text, 60f)
            if (p.dpf && p.dpfKpa != null) value("Δp " + Fmt.num(p.dpfKpa, 0), "kPa", 151f, 183f, 13f, k.text, 74f)
            else p.catC?.let { value(Fmt.num(it, 0), "°C", 151f, 183f, 13f, k.text, 74f) }
        }
        p.fuelPct?.let { tank(96f, 58f, 60f, 40f, it, st.info, names[5]) }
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
