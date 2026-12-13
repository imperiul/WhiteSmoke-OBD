package si.whitesmoke.obd.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import si.whitesmoke.obd.AppServices
import si.whitesmoke.obd.gps.GeoMath
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.stringResource
import si.whitesmoke.obd.obd.pid.PidKeys
import si.whitesmoke.obd.platform.fixed
import si.whitesmoke.obd.ui.LocalPlatform
import si.whitesmoke.obd.ui.theme.LocalStatus
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Kompas z avtom (FS-GPS-03, zahteva lastnika 12. 12. 2026) namesto grafa koordinat. Avto vedno gleda navzgor, vrtita
 * se kompas in prevožena sled. Riše se samo iz podatkov telefona – nobena lokacija ne zapusti aplikacije. Zemljevid se
 * odpre v brskalniku šele na pritisk gumba.
 */
@Composable
fun CompassView(app: AppServices, compact: Boolean = false) {
    val values by app.obd.values.collectAsStateWithLifecycle()
    val trail by app.gps.trail.collectAsStateWithLifecycle()
    val token = remember { Any() }
    DisposableEffect(Unit) {
        val id = "compass-" + token.hashCode()
        app.obd.setDemand(id, setOf(PidKeys.GPS_LAT, PidKeys.GPS_LON, PidKeys.GPS_BEARING, PidKeys.GPS_SPEED, PidKeys.GPS_ALT, PidKeys.GPS_ACC))
        onDispose { app.obd.setDemand(id, emptySet()) }
    }
    val lat = values[PidKeys.GPS_LAT]?.value
    val lon = values[PidKeys.GPS_LON]?.value
    val bearing = values[PidKeys.GPS_BEARING]?.value
    // najkrajša pot vrtenja (iz 359° na 1° se ne zavrti za cel krog)
    var target by remember { mutableStateOf(bearing?.toFloat() ?: 0f) }
    LaunchedEffect(bearing) { if (bearing != null) target += GeoMath.turn(target.toDouble(), bearing).toFloat() }
    val shown by animateFloatAsState(target, tween(700), label = "compass")
    val dirs = stringResource(R.string.compass_dirs).split(',')
    val heading = bearing?.let { dirs[GeoMath.octant(it)] + " · " + Fmt.num(it, 0) + "°" }
    val measurer = rememberTextMeasurer()
    val label = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
    val c = MaterialTheme.colorScheme
    val st = LocalStatus.current
    val platform = LocalPlatform.current
    val desc = stringResource(R.string.compass_title) + " " + (heading ?: "")

    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Canvas(Modifier.fillMaxWidth().height(if (compact) 150.dp else 240.dp).semantics { contentDescription = desc }) {
            val r = min(size.width, size.height) / 2 - 2.dp.toPx()
            val o = Offset(size.width / 2, size.height / 2)
            fun at(deg: Double, radius: Float) = ((deg - 90) * PI / 180).let { Offset(o.x + radius * cos(it).toFloat(), o.y + radius * sin(it).toFloat()) }
            drawCircle(c.surfaceVariant, r, o)
            drawCircle(c.outline, r, o, style = Stroke(1.5.dp.toPx()))
            for (deg in 0 until 360 step 15) {
                val major = deg % 90 == 0
                drawLine(if (major) c.onSurface else c.outline, at(deg - shown.toDouble(), r),
                    at(deg - shown.toDouble(), r - (if (major) 10 else 5).dp.toPx()), (if (major) 2.5f else 1.2f).dp.toPx())
            }
            // prevožena sled; merilo se prilagodi (50 m … 5 km do roba)
            if (lat != null && lon != null && trail.size > 1) {
                val pts = trail.map { GeoMath.offsetM(lat, lon, it.first, it.second) }
                val inner = r - 36.dp.toPx()
                val far = pts.maxOf { sqrt(it.first * it.first + it.second * it.second) }.coerceIn(50.0, 5_000.0)
                val a = -shown * PI / 180
                val path = Path()
                pts.forEachIndexed { i, (east, north) ->
                    val x = o.x + ((east * cos(a) + north * sin(a)) / far * inner).toFloat()
                    val y = o.y + ((east * sin(a) - north * cos(a)) / far * inner).toFloat()
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                path.lineTo(o.x, o.y)
                val clip = Path().apply { addOval(Rect(o, inner + 8.dp.toPx())) }
                clipPath(clip) { drawPath(path, c.primary, style = Stroke(4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)) }
            }
            listOf(0, 2, 4, 6).forEach { i ->
                val t = measurer.measure(dirs[i], label.copy(color = if (i == 0) st.danger else c.onSurface))
                val p = at(i * 45.0 - shown, r - 22.dp.toPx())
                drawText(t, topLeft = Offset(p.x - t.size.width / 2f, p.y - t.size.height / 2f))
            }
            drawCar(o, r * 0.2f, st.accent, c.surface, c.onSurface)
        }
        Text(heading ?: stringResource(R.string.compass_wait), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        if (lat != null && lon != null) {
            Text("${Fmt.num(lat, 5)}°  ${Fmt.num(lon, 5)}°", style = MaterialTheme.typography.bodyMedium)
            Text(listOfNotNull(
                values[PidKeys.GPS_SPEED]?.let { Fmt.num(it.value, 0) + " km/h" },
                values[PidKeys.GPS_ALT]?.let { "▲ " + Fmt.num(it.value, 0) + " m" },
                values[PidKeys.GPS_ACC]?.let { "± " + Fmt.num(it.value, 0) + " m" },
            ).joinToString("  ·  "), style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant)
            if (!compact) {
                OutlinedButton(onClick = {
                    // izrecno dejanje uporabnika: brskalnik dobi trenutno lego
                    platform.openUrl("https://www.openstreetmap.org/?mlat=${lat.fixed(5)}&mlon=${lon.fixed(5)}#map=16/${lat.fixed(5)}/${lon.fixed(5)}")
                }) { Text(stringResource(R.string.compass_open_map)) }
                Text(stringResource(R.string.compass_hint), style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant)
            }
        }
    }
}

/** Avto od zgoraj, obrnjen navzgor. */
private fun DrawScope.drawCar(o: Offset, h: Float, body: Color, glass: Color, ink: Color) {
    val w = h * 0.95f
    val top = o.y - h
    fun rect(x: Float, y: Float, rw: Float, rh: Float, color: Color, cr: Float) =
        drawRoundRect(color, Offset(o.x + x * w - rw * w / 2, top + y * 2 * h), Size(rw * w, rh * 2 * h), CornerRadius(cr * w))
    for (x in listOf(-0.5f, 0.5f)) { rect(x, 0.14f, 0.16f, 0.2f, ink, 0.06f); rect(x, 0.68f, 0.16f, 0.2f, ink, 0.06f) }
    rect(0f, 0f, 1f, 1f, body, 0.34f)
    rect(0f, 0.27f, 0.76f, 0.15f, glass, 0.12f)
    rect(0f, 0.78f, 0.7f, 0.1f, glass, 0.1f)
    for (x in listOf(-0.3f, 0.3f)) rect(x, 0.025f, 0.2f, 0.04f, glass, 0.05f)
}
