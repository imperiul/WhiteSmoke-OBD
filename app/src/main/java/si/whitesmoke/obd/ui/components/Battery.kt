package si.whitesmoke.obd.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import si.whitesmoke.obd.R
import si.whitesmoke.obd.WhiteSmokeApp
import si.whitesmoke.obd.health.BatteryMonitor.Charging
import si.whitesmoke.obd.health.BatteryMonitor.Crank
import si.whitesmoke.obd.health.BatteryMonitor.Rest
import si.whitesmoke.obd.obd.pid.PidCatalog
import si.whitesmoke.obd.obd.pid.PidKeys
import si.whitesmoke.obd.ui.theme.LocalStatus

/**
 * Akumulator in polnjenje (FS-AKU-01): trenutna napetost, ali alternator polni in s kakšno napetostjo, napetost v
 * mirovanju z oceno napolnjenosti, najnižja napetost ob zagonu in graf napetosti. Dokler je kartica na zaslonu, se
 * bereta napetost in vrtljaji.
 */
@Composable
fun BatteryCard(app: WhiteSmokeApp, compact: Boolean = false) {
    DisposableEffect(Unit) {
        val id = "battery-" + System.identityHashCode(app) + "-" + compact
        app.obd.setDemand(id, app.battery.keys)
        onDispose { app.obd.setDemand(id, emptySet()) }
    }
    val s by app.battery.state.collectAsStateWithLifecycle()
    val values by app.obd.values.collectAsStateWithLifecycle()
    val st = LocalStatus.current
    val v = s.volts

    Text(stringResource(R.string.bat_title), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
    Text(if (v != null) "${Fmt.num(v, 1)} V" else "– V", fontSize = if (compact) 32.sp else 44.sp, fontWeight = FontWeight.Bold)

    // glavno stanje: polnjenje (motor teče) ali stanje akumulatorja (motor miruje)
    when {
        v == null -> Text(stringResource(R.string.no_value_yet), style = MaterialTheme.typography.bodySmall)
        s.engineRunning -> when (s.charging) {
            Charging.OK -> Status(st.ok, st.okSoft, Icons.Filled.CheckCircle, stringResource(R.string.bat_charging_ok, Fmt.num(s.chargingV ?: v, 1)))
            Charging.SMART_LOW -> Status(st.info, st.infoSoft, Icons.Filled.Info, stringResource(R.string.bat_charging_smart, Fmt.num(s.chargingV ?: v, 1)))
            Charging.LOW -> Status(st.danger, st.dangerSoft, Icons.Filled.Warning, stringResource(R.string.bat_charging_low, Fmt.num(s.chargingV ?: v, 1)))
            Charging.HIGH -> Status(st.danger, st.dangerSoft, Icons.Filled.Warning, stringResource(R.string.bat_charging_high, Fmt.num(s.chargingV ?: v, 1)))
            Charging.NOT_RUNNING -> Status(st.info, st.infoSoft, Icons.Filled.Info, stringResource(R.string.bat_starting))
        }
        else -> {
            val (fg, bg, icon) = when (s.rest) {
                Rest.FULL, Rest.GOOD -> Triple(st.ok, st.okSoft, Icons.Filled.CheckCircle)
                Rest.HALF -> Triple(st.warn, st.warnSoft, Icons.Filled.Warning)
                else -> Triple(st.danger, st.dangerSoft, Icons.Filled.Warning)
            }
            Status(fg, bg, icon, stringResource(R.string.bat_resting, s.socPercent ?: 0))
        }
    }

    KeyValue(stringResource(R.string.bat_charging_v), s.chargingV?.let { "${Fmt.num(it, 2)} V" } ?: stringResource(R.string.bat_engine_off))
    KeyValue(stringResource(R.string.bat_resting_v), s.restingV?.let { "${Fmt.num(it, 2)} V · ~${s.socPercent} %" } ?: "–")
    KeyValue(stringResource(R.string.bat_crank_v), s.crankMinV?.let {
        "${Fmt.num(it, 1)} V · " + stringResource(when (s.crank) { Crank.OK -> R.string.bat_crank_ok; Crank.WEAK -> R.string.bat_crank_weak; else -> R.string.bat_crank_bad })
    } ?: "–")
    if (!compact) {
        PidCatalog[PidKeys.ADAPTER_VOLTAGE]?.let { def ->
            val samples = remember(values[PidKeys.ADAPTER_VOLTAGE]) { app.obd.history(PidKeys.ADAPTER_VOLTAGE, 60_000.0) }
            if (samples.size >= 2) LiveChart(def, samples, 60_000.0, height = 90.dp)
        }
        Text(stringResource(R.string.bat_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun Status(fg: Color, bg: Color, icon: ImageVector, text: String) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(bg).padding(10.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(icon, null, tint = fg, modifier = Modifier.size(22.dp))
        Column { Text(text, color = fg, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium) }
    }
}
