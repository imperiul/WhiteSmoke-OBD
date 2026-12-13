package si.whitesmoke.obd.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import si.whitesmoke.obd.AppServices
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.stringResource
import si.whitesmoke.obd.measure.Records
import si.whitesmoke.obd.ui.components.Fmt
import si.whitesmoke.obd.ui.components.GroupHeader
import si.whitesmoke.obd.ui.components.Notice
import si.whitesmoke.obd.ui.components.SectionCard
import si.whitesmoke.obd.ui.theme.LocalStatus

/**
 * Rekordi (FS-MER-09, zahteva lastnika 7. 12. 2026): za vsako vozilo, ki je bilo kdaj merjeno, najboljši pospešek
 * (najkrajši čas) in najkrajša zavorna pot po vrsti meritve; na vrhu najboljše med vsemi vozili. Demo se ne šteje.
 */
@Composable
fun RecordsSection(app: AppServices) {
    val vehicles by app.settings.vehicles.collectAsStateWithLifecycle()
    val accel by app.settings.accelResults.collectAsStateWithLifecycle()
    val brakes by app.settings.brakeEvents.collectAsStateWithLifecycle()
    // ponovno izračunaj ob vsaki novi meritvi aktivnega vozila
    val perVehicle = remember(vehicles, accel, brakes) {
        vehicles.map { v -> val (a, b) = app.settings.resultsOf(v.id); Triple(v, Records.bestAccel(a), Records.bestBrake(b)) }
            .filter { it.second.isNotEmpty() || it.third.isNotEmpty() }
    }
    Notice(stringResource(R.string.records_intro))
    if (perVehicle.isEmpty()) {
        SectionCard { Text(stringResource(R.string.records_none)) }
        return
    }
    val star = LocalStatus.current.accent
    // najboljše med vsemi vozili
    val allAccel = perVehicle.flatMap { (v, a, _) -> a.map { v to it } }.groupBy { it.second.spec.id }.values.map { l -> l.minBy { it.second.timeS } }
    val allBrake = perVehicle.flatMap { (v, _, b) -> b.map { v to it } }.groupBy { it.second.spec!!.id }.values.map { l -> l.minBy { it.second.distanceM } }
    if (perVehicle.size > 1) SectionCard(title = stringResource(R.string.records_overall)) {
        allAccel.forEach { (v, r) -> RecordRow(runLabel(r.spec.id), "${Fmt.num(r.timeS, 2)} s", v.name + " · " + formatDate(r.timestampMs), star) }
        allBrake.forEach { (v, e) -> RecordRow(brakeLabel(e.spec!!), "${Fmt.num(e.distanceM, 1)} m", v.name + " · " + formatDate(e.timestampMs), star) }
    }
    perVehicle.forEach { (v, a, b) ->
        SectionCard(title = v.name) {
            if (a.isNotEmpty()) GroupHeader(stringResource(R.string.records_accel))
            a.forEach { r -> RecordRow(runLabel(r.spec.id), "${Fmt.num(r.timeS, 2)} s", formatDate(r.timestampMs), star) }
            if (b.isNotEmpty()) GroupHeader(stringResource(R.string.records_brake))
            b.forEach { e -> RecordRow(brakeLabel(e.spec!!), "${Fmt.num(e.distanceM, 1)} m",
                formatDate(e.timestampMs) + " · " + Fmt.num(e.avgDecel, 1) + " m/s²", star) }
        }
    }
}

@Composable
private fun RecordRow(label: String, value: String, sub: String, star: Color) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Filled.Star, null, tint = star)
        Column(Modifier.weight(1f).padding(start = 8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(label, fontWeight = FontWeight.Bold)
            Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    }
}
