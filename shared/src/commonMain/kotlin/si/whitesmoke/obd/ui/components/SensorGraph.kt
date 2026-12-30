package si.whitesmoke.obd.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import si.whitesmoke.obd.AppServices
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.stringResource
import si.whitesmoke.obd.obd.LiveValue
import si.whitesmoke.obd.obd.pid.PidDef

/** Obdobja grafov (FS-GRF-02, zahteva lastnika 12. 12. 2026), v sekundah. */
val CHART_WINDOWS = listOf(60, 300, 900, 1800, 3600)

@Composable
fun windowLabel(seconds: Int): String = stringResource(when (seconds) {
    300 -> R.string.window_300
    900 -> R.string.window_900
    1800 -> R.string.window_1800
    3600 -> R.string.window_3600
    else -> R.string.window_60
})

/** Živ graf senzorja z izbiro obdobja; osveži se ob novi vrednosti in vsako sekundo, tudi če vrednosti ni. */
@Composable
fun SensorGraph(app: AppServices, def: PidDef, live: LiveValue?, windowS: Int, onWindow: ((Int) -> Unit)?, height: Dp = 130.dp, band: ClosedFloatingPointRange<Double>? = null, onTap: (() -> Unit)? = null) {
    // nespremenljiva vrednost (vrsta goriva, referenčni navor …): graf ravne črte nima smisla
    if (si.whitesmoke.obd.obd.pid.PidKeys.isStatic(def.key)) return
    val tick by rememberSeconds(def.key)
    // daljša obdobja: ena sekunda je na njih manj kot slikovna pika, zato zadošča sekundni utrip
    val samples = remember(live.takeIf { windowS <= 60 }, live == null, tick, windowS) { app.obd.chartHistory(def.key, windowS * 1000.0) }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        if (samples.isNotEmpty()) LiveChart(def, samples, windowS * 1000.0, height = height, band = band, onTap = onTap)
        else Text(stringResource(R.string.chart_collecting), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (onWindow != null) WindowPicker(windowS, onWindow)
    }
}

@Composable
fun WindowPicker(windowS: Int, onWindow: (Int) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        CHART_WINDOWS.forEach { w ->
            FilterChip(selected = windowS == w, onClick = { onWindow(w) }, label = { Text(windowLabel(w), style = MaterialTheme.typography.labelMedium) })
        }
    }
}
