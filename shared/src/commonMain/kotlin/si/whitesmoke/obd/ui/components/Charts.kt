package si.whitesmoke.obd.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.pow
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.stringResource
import si.whitesmoke.obd.measure.PerfChartType
import si.whitesmoke.obd.measure.PerfMath
import si.whitesmoke.obd.measure.TracePoint
import si.whitesmoke.obd.obd.Sample
import si.whitesmoke.obd.obd.pid.PidDef
import si.whitesmoke.obd.ui.theme.LocalStatus

/** Barvna pika na krivulji z napisom (vmesna hitrost pri primerjavi, FS-MER-13). */
class ChartDot(val x: Double, val y: Double, val color: Color, val label: String)

/**
 * Graf vrednosti skozi čas (FS-GRF-01, zahteva lastnika 7. 12. 2026): os x = čas v sekundah, os y = vrednost
 * z enoto. Oznake na obeh oseh, mreža na »okroglih« vrednostih. Vrzel v podatkih (> [gapS]) je povezana s tanko
 * črtkano črto, zato je graf vedno sklenjen, a pošteno pokaže, kje meritve ni bilo (FS-GRF-03).
 *
 * [points] so pari (čas v s, vrednost); [xMin]..[xMax] je razpon osi x.
 */
@Composable
fun TimeChart(
    points: List<Pair<Double, Double>>,
    xMin: Double,
    xMax: Double,
    yMin: Double,
    yMax: Double,
    unit: String,
    decimals: Int,
    modifier: Modifier = Modifier,
    height: Dp = 140.dp,
    xLabel: (Double) -> String = { Fmt.num(it, 0) },
    markY: Double? = null,
    gapS: Double = 3.0,
    color: Color = MaterialTheme.colorScheme.primary,
    /** dodatne krivulje (primerjava meritev, FS-MER-12) */
    extra: List<Pair<List<Pair<Double, Double>>, Color>> = emptyList(),
    /** zapolni površino pod glavno krivuljo */
    fill: Boolean = false,
    /** oznake na krivulji (x, y, besedilo) – npr. vmesni časi */
    markers: List<Triple<Double, Double, String>> = emptyList(),
    /** napis osi x (privzeto »čas (s)«) */
    xAxisLabel: String? = null,
    /** razmik oznak osi x; null = samodejno okrogle vrednosti (pri minutah bi bile »−3,3«) */
    xStep: Double? = null,
    /** pas običajnih vrednosti (FS-GRF-04) */
    band: ClosedFloatingPointRange<Double>? = null,
    /** barvne pike na krivuljah; napis se izpusti, če bi prekril drugega (vse vrednosti so v tabeli) */
    dots: List<ChartDot> = emptyList(),
    /** vodoravne črte vmesnih hitrosti z napisom na levi */
    guides: List<Double> = emptyList(),
    /** kako se pod prstom prebere os x (FS-GRF-07) */
    xRead: (Double) -> String = { Fmt.num(it, 1) + " s" },
    /** dotik grafa v seznamu odpre podrobnosti; null = dotik postavi kazalec */
    onTap: (() -> Unit)? = null,
) {
    val cursor = rememberChartCursor()
    val measurer = androidx.compose.ui.text.rememberTextMeasurer()
    val markerStyle = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurface)
    val grid = MaterialTheme.colorScheme.outlineVariant
    val surface = MaterialTheme.colorScheme.surface
    // ciljna hitrost: nevtralna črtkana črta (ne tekmuje z barvami krivulj pri primerjavi)
    val mark = MaterialTheme.colorScheme.onSurfaceVariant
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val small = MaterialTheme.typography.labelSmall
    val bandColor = LocalStatus.current.ok.copy(alpha = 0.16f)
    val yTicks = niceTicks(yMin, yMax, 4)
    val lo = yTicks.first().coerceAtMost(yMin)
    val hi = yTicks.last().coerceAtLeast(yMax)
    val xTicks = (if (xStep != null) generateSequence(xMax) { it - xStep }.takeWhile { it >= xMin - 1e-6 }.toList().asReversed() else niceTicks(xMin, xMax, 5)).filter { it >= xMin - 1e-9 && it <= xMax + 1e-9 }
    val span = (xMax - xMin).takeIf { it > 0 } ?: 1.0
    val yDec = if (yTicks.size > 1 && abs(yTicks[1] - yTicks[0]) < 1) max(1, decimals) else 0
    val desc = stringResource(R.string.cd_chart, unit, points.lastOrNull()?.second?.let { Fmt.num(it, decimals) } ?: "–")

    Column(modifier.semantics { contentDescription = desc }) {
        Text(unit.ifEmpty { " " }, style = small, color = labelColor)
        Row(Modifier.fillMaxWidth().height(height)) {
            // oznake osi y (vrednosti)
            Column(Modifier.width(44.dp).fillMaxHeight().padding(end = 4.dp), verticalArrangement = Arrangement.SpaceBetween) {
                listOf(hi, (hi + lo) / 2, lo).forEach {
                    Text(Fmt.num(it, yDec), style = small, color = labelColor, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
                }
            }
            Canvas(Modifier.weight(1f).fillMaxHeight().chartTouch(cursor, onTap)) {
                fun yOf(v: Double) = (size.height - (v - lo) / (hi - lo) * size.height).toFloat()
                fun xOf(t: Double) = ((t - xMin) / span * size.width).toFloat()
                band?.let {
                    val b1 = it.start.coerceIn(lo, hi); val b2 = it.endInclusive.coerceIn(lo, hi)
                    if (b2 > b1) drawRect(bandColor, Offset(0f, yOf(b2)), Size(size.width, yOf(b1) - yOf(b2)))
                }
                // mreža: vodoravno na oznakah y, navpično na oznakah časa
                listOf(hi, (hi + lo) / 2, lo).forEach { drawLine(grid, Offset(0f, yOf(it)), Offset(size.width, yOf(it)), 1f) }
                xTicks.forEach { drawLine(grid, Offset(xOf(it), 0f), Offset(xOf(it), size.height), 1f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))) }
                markY?.takeIf { it in lo..hi }?.let { drawLine(mark, Offset(0f, yOf(it)), Offset(size.width, yOf(it)), 1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 5.dp.toPx()))) }
                fun line(pts: List<Pair<Double, Double>>, c: Color, area: Boolean) {
                    if (pts.size < 2) return
                    val path = Path()
                    val bridges = Path()
                    pts.forEachIndexed { i, (t, v) ->
                        val x = xOf(t); val y = yOf(v.coerceIn(lo, hi))
                        val gap = i > 0 && t - pts[i - 1].first > gapS
                        if (gap) {
                            val (pt, pv) = pts[i - 1]
                            bridges.moveTo(xOf(pt), yOf(pv.coerceIn(lo, hi))); bridges.lineTo(x, y)
                        }
                        if (i == 0 || gap) path.moveTo(x, y) else path.lineTo(x, y)
                    }
                    drawPath(bridges, c.copy(alpha = 0.65f), style = Stroke(1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx()))))
                    if (area) {
                        val a = Path().apply { addPath(path); lineTo(xOf(pts.last().first), yOf(lo)); lineTo(xOf(pts.first().first), yOf(lo)); close() }
                        drawPath(a, c.copy(alpha = 0.22f))
                    }
                    drawPath(path, c, style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round))
                }
                val taken = mutableListOf<Rect>()
                guides.filter { it in lo..hi }.forEach { g ->
                    drawLine(mark.copy(alpha = 0.45f), Offset(0f, yOf(g)), Offset(size.width, yOf(g)), 1f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(3f, 6f)))
                    val tl = measurer.measure(Fmt.num(g, 0), small.copy(color = labelColor))
                    val at = Offset(2.dp.toPx(), yOf(g) - tl.size.height)
                    drawText(tl, topLeft = at)
                    taken += Rect(at, Size(tl.size.width.toFloat(), tl.size.height.toFloat()))
                }
                clipRect {
                    extra.forEach { (pts, c) -> line(pts, c, false) }
                    line(points, color, fill)
                }
                dots.forEach { p ->
                    val c = Offset(xOf(p.x), yOf(p.y.coerceIn(lo, hi)))
                    drawCircle(surface, 5.dp.toPx(), c)
                    drawCircle(p.color, 3.5.dp.toPx(), c)
                }
                fun text(d: ChartDot, label: String) = measurer.measure(label, markerStyle.copy(color = d.color, fontWeight = FontWeight.Bold))
                val gap = 8.dp.toPx()
                // ista vmesna hitrost: vrednosti vseh krivulj druga ob drugi desno od zadnje pike ali levo od prve
                guides.forEach { g ->
                    val row = dots.filter { it.y == g }
                    if (row.isEmpty()) return@forEach
                    val texts = row.mapIndexed { i, d -> text(d, if (i < row.lastIndex) d.label.substringBefore(' ') else d.label) }
                    val w = texts.sumOf { it.size.width } + gap * (texts.size - 1)
                    val h = texts[0].size.height
                    val right = row.maxOf { xOf(it.x) } + gap; val left = row.minOf { xOf(it.x) } - gap - w
                    val free = taken.maxOfOrNull { it.right }?.plus(gap) ?: 0f
                    var x = if (right + w <= size.width) right else if (left >= free) left else return@forEach
                    drawRect(surface.copy(alpha = 0.85f), Offset(x - 2.dp.toPx(), yOf(g) - h / 2f), Size(w + 4.dp.toPx(), h.toFloat()))
                    texts.forEach { drawText(it, topLeft = Offset(x, yOf(g) - h / 2f)); x += it.size.width + gap }
                }
                // brez skupnih hitrosti na osi y (razdalja–čas): napis ob vsaki piki, kjer je prostor
                if (guides.isEmpty()) {
                    dots.forEach { d -> taken += Rect(Offset(xOf(d.x), yOf(d.y)), 4.dp.toPx()) }
                    dots.forEach { d ->
                        val tl = text(d, d.label)
                        val w = tl.size.width.toFloat(); val h = tl.size.height.toFloat(); val x = xOf(d.x); val y = yOf(d.y)
                        val spot = listOf(Offset(x + gap, y), Offset(x - gap - w, y - h))
                            .map { Rect(it, Size(w, h)) }
                            .firstOrNull { r -> r.left >= 0 && r.top >= 0 && r.right <= size.width && r.bottom <= size.height && taken.none { it.overlaps(r) } }
                        if (spot != null) { drawText(tl, topLeft = spot.topLeft); taken += spot }
                    }
                }
                // vmesni časi: pika na krivulji, navpična črtkana črta in kratka oznaka
                markers.forEach { (t, v, label) ->
                    val x = xOf(t); val y = yOf(v.coerceIn(lo, hi))
                    drawLine(mark, Offset(x, y), Offset(x, size.height), 1.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 5f)))
                    drawCircle(mark, 4.dp.toPx(), Offset(x, y))
                    val tl = measurer.measure(label, markerStyle)
                    val lx = (x - tl.size.width / 2f).coerceIn(0f, (size.width - tl.size.width).coerceAtLeast(0f))
                    val ly = (y - tl.size.height - 6.dp.toPx()).coerceAtLeast(0f)
                    drawText(tl, topLeft = Offset(lx, ly))
                }
                cursor.at?.let { f ->
                    // kazalec skoči na najbližjo izmerjeno točko glavne krivulje; v vrzeli ostane pod prstom, brez vrednosti
                    val near = maxOf(span * 0.03, gapS)
                    val x = nearest(points, xMin + f * span, near)?.first ?: (xMin + f * span)
                    val marks = (listOf(points to color) + extra).mapNotNull { (p, c) ->
                        val v = nearest(p, x, near) ?: return@mapNotNull null
                        CursorMark(Fmt.num(v.second, decimals) + if (unit.isEmpty()) "" else " $unit", c, Offset(xOf(v.first), yOf(v.second.coerceIn(lo, hi))))
                    }
                    drawCursor(cursor, xOf(x), xRead(x), marks.ifEmpty { listOf(CursorMark("–", mark, null)) })
                }
            }
        }
        // oznake osi x (čas)
        Box(Modifier.fillMaxWidth().padding(start = 44.dp).height(16.dp)) {
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val w = maxWidth
                val lw = 40.dp
                // v ozkih karticah se oznake ne smejo prekrivati: izpusti oznako, ki je preblizu prejšnji
                var lastStart = w + 100.dp
                xTicks.asReversed().forEach { t ->
                    val frac = ((t - xMin) / span).toFloat()
                    val off = (w * frac - lw / 2).coerceIn(0.dp, (w - lw).coerceAtLeast(0.dp))
                    if (off + lw > lastStart - 4.dp) return@forEach // od desne proti levi – »zdaj« ostane
                    lastStart = off
                    Text(xLabel(t), style = small, color = labelColor, textAlign = TextAlign.Center,
                        modifier = Modifier.padding(start = off).width(lw))
                }
            }
        }
        Text(xAxisLabel ?: stringResource(R.string.chart_time_axis), style = small, color = labelColor, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
    }
}

/** »Okrogle« oznake osi (1, 2, 5 × 10^n) med [a] in [b]. */
fun niceTicks(a: Double, b: Double, count: Int): List<Double> {
    val lo = minOf(a, b); val hi = maxOf(a, b)
    val range = (hi - lo).takeIf { it > 1e-9 } ?: 1.0
    val raw = range / max(1, count - 1)
    val mag = 10.0.pow(floor(log10(raw)))
    val step = listOf(1.0, 2.0, 2.5, 5.0, 10.0).first { it * mag >= raw } * mag
    val start = floor(lo / step) * step
    val end = ceil(hi / step) * step
    val out = mutableListOf<Double>()
    var v = start
    while (v <= end + step * 1e-6) { out += if (abs(v) < step * 1e-9) 0.0 else v; v += step }
    return out
}

/** Graf v realnem času za zadnjih [windowMs]: os x od »−60 s« do »zdaj«. */
@Composable
fun LiveChart(def: PidDef, samples: List<Sample>, windowMs: Double, modifier: Modifier = Modifier, height: Dp = 130.dp, band: ClosedFloatingPointRange<Double>? = null, onTap: (() -> Unit)? = null) =
    LiveChart(samples, windowMs, def.unit, def.decimals, def.min, def.max, modifier, height, band, onTap)

/** Isti graf za vrednosti, ki niso v katalogu PID (podatki krmilnikov, hibridni sklop). */
@Composable
fun LiveChart(
    samples: List<Sample>, windowMs: Double, unit: String, decimals: Int, min: Double, max: Double,
    modifier: Modifier = Modifier, height: Dp = 130.dp, band: ClosedFloatingPointRange<Double>? = null, onTap: (() -> Unit)? = null,
) {
    // desni rob je resnični »zdaj«; zadnja vrednost se do njega podaljša (črtkano, če je stara)
    val clock = si.whitesmoke.obd.platform.nanoTime() / 1e6
    val now = maxOf(clock, samples.lastOrNull()?.timeMs ?: clock)
    val lo = samples.minOfOrNull { it.value } ?: min
    val hi = samples.maxOfOrNull { it.value } ?: max
    val pad = maxOf((hi - lo) * 0.1, if (decimals > 0) 0.1 else 1.0)
    val yMin = maxOf(min, lo - pad)
    val yMax = (hi + pad).coerceAtMost(max).let { if (it > yMin) it else yMin + pad }
    val nowText = stringResource(R.string.chart_now)
    // redko brane vrednosti (npr. napetost na ~10 s) niso vrzel: meja je vsaj 2,5× običajni razmik med vzorci
    val typicalS = if (samples.size >= 2) (samples.last().timeMs - samples.first().timeMs) / 1000 / (samples.size - 1) else 0.0
    val long = windowMs > 120_000
    TimeChart(
        points = samples.map { (it.timeMs - now) / 1000 to it.value } + listOfNotNull(samples.lastOrNull()?.let { 0.0 to it.value }),
        xMin = -windowMs / 1000, xMax = 0.0, yMin = yMin, yMax = yMax, unit = unit, decimals = decimals,
        modifier = modifier, height = height, gapS = maxOf(6.0, typicalS * 4, windowMs / 1000 / 60), onTap = onTap,
        xRead = { t -> agoText(t, nowText) },
        xLabel = { t ->
            if (abs(t) < 0.5) nowText
            else if (long) Fmt.num(t / 60, 0)
            else Fmt.num(t, 0) + " s"
        },
        band = band,
        xAxisLabel = if (long) stringResource(R.string.chart_time_axis).replace("(s)", "(min)") else null,
        xStep = when {
            windowMs >= 3_600_000 -> 900.0
            windowMs >= 1_800_000 -> 600.0
            windowMs >= 900_000 -> 300.0
            windowMs >= 300_000 -> 60.0
            else -> 20.0
        },
    )
}

/** »−12 s« ali »−3:20 min« pred zdaj */
internal fun agoText(t: Double, now: String): String = when {
    t > -0.5 -> now
    t > -120 -> Fmt.num(t, 0) + " s"
    else -> { val s = (-t).toLong(); "−" + s / 60 + ":" + (s % 60).toString().padStart(2, '0') + " min" }
}

/** Graf hitrosti skozi čas za meritev (os x: sekunde od začetka meritve). */
@Composable
fun TraceChart(points: List<Pair<Double, Double>>, modifier: Modifier = Modifier, markY: Double? = null) {
    val tMax = max(1.0, points.maxOfOrNull { it.first } ?: 1.0)
    val vMax = max(10.0, (points.maxOfOrNull { it.second } ?: 10.0) * 1.05)
    TimeChart(
        points = points, xMin = 0.0, xMax = tMax, yMin = 0.0, yMax = vMax, unit = "km/h", decimals = 0,
        modifier = modifier, markY = markY, gapS = 5.0,
        xLabel = { t -> Fmt.num(t, if (tMax < 6) 1 else 0) + " s" },
    )
}

/** Barve krivulj pri primerjavi (dobro ločljive v svetli in temni temi). */
val CompareColors = listOf(
    // petrol, signalno oranžna, slivova, olivno zelena, oker, malinova – vse ≥ 3 : 1 na beli in na grafitni podlagi
    Color(0xFF0F8295), Color(0xFFE0601F), Color(0xFF9B59C9), Color(0xFF4F8F2E), Color(0xFFA97A10), Color(0xFFD04A7A),
)

/**
 * Graf meritve pospeška po izbrani vrsti (FS-MER-11): hitrost–čas, s površino, hitrost–razdalja, pospešek (g)–čas ali
 * razdalja–čas. [compare] = dodatne sledi (FS-MER-12), [splits] = vmesni časi kot oznake na krivulji.
 */
@Composable
fun PerfChart(
    trace: List<TracePoint>,
    type: PerfChartType,
    modifier: Modifier = Modifier,
    markKmh: Double? = null,
    splits: List<PerfMath.Split> = emptyList(),
    compare: List<Pair<List<TracePoint>, Color>> = emptyList(),
    color: Color = CompareColors[0],
    height: Dp = 160.dp,
    dots: List<ChartDot> = emptyList(),
    guides: List<Double> = emptyList(),
) {
    val main = type.points(trace)
    val others = compare.map { (t, c) -> type.points(t) to c }
    val all = main + others.flatMap { it.first }
    val xMax = max(if (type.xIsDistance) 10.0 else 1.0, all.maxOfOrNull { it.first } ?: 1.0)
    val yLo = if (type == PerfChartType.ACCEL_TIME) minOf(0.0, all.minOfOrNull { it.second } ?: 0.0) else 0.0
    val yHi = max(if (type == PerfChartType.ACCEL_TIME) 0.3 else 10.0, (all.maxOfOrNull { it.second } ?: 10.0) * 1.05)
    val speedY = type == PerfChartType.SPEED_TIME || type == PerfChartType.SPEED_AREA
    val markers = if (speedY) splits.map { Triple(it.timeS, it.kmh, Fmt.num(it.kmh, 0)) } else emptyList()
    TimeChart(
        points = main, xMin = 0.0, xMax = xMax, yMin = yLo, yMax = yHi, unit = type.yUnit, decimals = type.yDecimals,
        modifier = modifier, height = height, markY = if (speedY) markKmh else null, gapS = 5.0, color = color,
        extra = others, fill = type == PerfChartType.SPEED_AREA, markers = markers,
        dots = dots, guides = guides,
        xAxisLabel = if (type.xIsDistance) stringResource(R.string.chart_distance_axis) else null,
        xRead = { x -> if (type.xIsDistance) Fmt.num(x, 0) + " m" else Fmt.num(x, 2) + " s" },
        xLabel = { x -> if (type.xIsDistance) Fmt.num(x, 0) + " m" else Fmt.num(x, if (xMax < 6) 1 else 0) + " s" },
    )
}
