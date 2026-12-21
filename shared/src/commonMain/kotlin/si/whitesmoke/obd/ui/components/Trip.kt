package si.whitesmoke.obd.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import si.whitesmoke.obd.AppServices
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.formatString
import si.whitesmoke.obd.i18n.stringResource
import si.whitesmoke.obd.ui.theme.Numerals

/** Potovalni računalnik (FS-POT-01): trenutna in povprečna poraba, pot, čas, povprečna hitrost, porabljeno gorivo. */
@Composable
fun TripCard(app: AppServices, compact: Boolean = false) {
    DisposableEffect(Unit) {
        val id = "trip-" + compact
        app.obd.setDemand(id, app.trip.keys)
        onDispose { app.obd.setDemand(id, emptySet()) }
    }
    val s by app.trip.state.collectAsStateWithLifecycle()
    val log by app.settings.carLog.collectAsStateWithLifecycle()
    var askPrice by remember { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(R.string.trip_title), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        if (!compact) TextButton(onClick = { app.trip.reset() }) { Text(stringResource(R.string.trip_reset)) }
    }
    // velika številka: trenutna poraba (L/100 km med vožnjo, L/h pri mirovanju)
    // podatki o porabi se pokažejo le, če jih vozilo pošilja (FS-UI-15)
    val fuel = s.fuelL != null || s.instantLph != null
    val est = if (s.fuelEstimated) Basis.FUEL_FROM_AIR else null
    if (fuel) {
        val big = s.instantL100?.let { Fmt.num(it, 1) + " L/100 km" } ?: s.instantLph?.let { Fmt.num(it, 1) + " L/h" } ?: "–"
        Text(big, fontSize = if (compact) 26.sp else 36.sp, style = Numerals)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.trip_instant), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            BasisTag(if (s.fuelEstimated) Basis.FUEL_FROM_AIR else Basis.TRIP, stringResource(R.string.trip_instant))
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(Dp(0f))) {
        if (fuel) KeyValue(stringResource(R.string.trip_avg), s.avgL100?.let { Fmt.num(it, 1) + " L/100 km" } ?: "–", est)
        KeyValue(stringResource(R.string.trip_distance), Fmt.num(s.distanceKm, 1) + " km", if (s.fuelEstimated || !fuel) Basis.TRIP else null)
        if (!compact) {
            KeyValue(stringResource(R.string.trip_time), formatDuration(s.drivingS))
            KeyValue(stringResource(R.string.trip_avg_speed), s.avgKmh?.let { Fmt.num(it, 0) + " km/h" } ?: "–")
            if (fuel) KeyValue(stringResource(R.string.trip_fuel), s.fuelL?.let { Fmt.num(it, 2) + " L" } ?: "–", est)
            // strošek vožnje (FS-STR-01): le z vpisano ceno goriva
            if (fuel) log.fuelPrice?.let { price ->
                KeyValue(stringResource(R.string.cost_drive), s.fuelL?.let { Fmt.num(it * price, 2) + " " + log.currency } ?: "–", Basis.TRIP_COST)
                KeyValue(stringResource(R.string.cost_100), s.avgL100?.let { Fmt.num(it * price, 2) + " " + log.currency } ?: "–", Basis.TRIP_COST)
            }
            // hibrid: delež vožnje z ugasnjenim motorjem (le, če se je to zgodilo – pri navadnem motorju ostane skrito)
            if (s.evS > 0) KeyValue(stringResource(R.string.trip_ev), stringResource(R.string.trip_ev_value,
                s.evSharePct?.let { Fmt.num(it, 0) + " %" } ?: "–", Fmt.num(s.evKm, 1)), Basis.EV_SHARE)
        }
    }
    if (!compact && fuel) TextButton(onClick = { askPrice = true }) {
        Text(log.fuelPrice?.let { stringResource(R.string.cost_change, Fmt.num(it, 3) + " " + log.currency + "/L") } ?: stringResource(R.string.cost_enter))
    }
    if (askPrice) FuelPriceDialog(log.fuelPrice, log.currency, { askPrice = false }) { p, c ->
        app.settings.updateCarLog { it.copy(fuelPrice = p, currency = c) }; askPrice = false
    }
    if (!compact && fuel) Text(
        stringResource(if (s.fuelEstimated) R.string.trip_estimated else R.string.trip_note),
        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

fun formatDuration(s: Double): String {
    val t = s.toLong()
    return if (t >= 3600) formatString("%d h %02d min", t / 3600, t % 3600 / 60) else formatString("%d min %02d s", t / 60, t % 60)
}
