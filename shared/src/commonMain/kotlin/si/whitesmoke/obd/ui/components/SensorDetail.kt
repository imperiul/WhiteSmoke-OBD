package si.whitesmoke.obd.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import si.whitesmoke.obd.AppServices
import si.whitesmoke.obd.data.DashboardItem
import si.whitesmoke.obd.data.HomeStyle
import si.whitesmoke.obd.health.WarmUp
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.stringResource
import si.whitesmoke.obd.obd.pid.PidCatalog
import si.whitesmoke.obd.obd.pid.PidDef
import si.whitesmoke.obd.obd.pid.PidKeys
import si.whitesmoke.obd.obd.pid.PlainExplain
import si.whitesmoke.obd.obd.pid.SensorCare
import si.whitesmoke.obd.obd.pid.TypicalRanges
import si.whitesmoke.obd.ui.theme.Numerals

/** Storitve aplikacije za gumbe »i« globoko v seznamih. */
val LocalApp = staticCompositionLocalOf<AppServices?> { null }

/** Stran senzorja (FS-SEN-06): vrednost, graf z izbiro obdobja in odgovori kaj, koliko, zakaj, kdaj in kako. */
@Composable
fun SensorDetailDialog(app: AppServices, def: PidDef, onDismiss: () -> Unit) {
    val values by app.obd.values.collectAsStateWithLifecycle()
    val s by app.settings.settings.collectAsStateWithLifecycle()
    val live = values[def.key]
    val vehicle = LocalVehicle.current
    // olje in hladilna tekočina: zeleni pas se začne šele pri ogretem motorju, da se ujema z oznako »se ogreva«
    val ready = when (def.key) { 0x5C -> WarmUp.OIL_READY; PidKeys.COOLANT -> WarmUp.COOLANT_READY; else -> null }
    val range = TypicalRanges.of(def, vehicle?.spec, vehicle?.year)?.let { r -> if (ready != null) maxOf(r.start, ready)..maxOf(r.endInclusive, ready) else r }
    DisposableEffect(def.key) {
        app.obd.setDemand("detail", setOf(def.key))
        onDispose { app.obd.setDemand("detail", emptySet()) }
    }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onDismiss) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back)) }
                    Text(def.name.get(), style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                }
                SectionCard {
                    val st = valueState(def, live?.value, (values[PidKeys.RPM]?.value ?: 0.0) > 400)
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(Fmt.value(def, live?.value), fontSize = 50.sp, style = Numerals,
                            color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
                        Text(" " + def.unit, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 8.dp))
                        Row(Modifier.weight(1f).padding(start = 8.dp), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.Bottom) {
                            st.icon?.let { Icon(it, null, tint = st.color, modifier = Modifier.padding(bottom = 10.dp).size(18.dp)); Spacer(Modifier.width(4.dp)) }
                            Text(st.label, color = st.color, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(bottom = 9.dp))
                        }
                    }
                    when (def.key) {
                        PidKeys.GPS_LAT, PidKeys.GPS_LON, PidKeys.GPS_BEARING -> CompassView(app)
                        PidKeys.GPS_ACC -> Unit
                        else -> {
                            WindowPicker(s.chartWindowS) { w -> app.settings.update { it.copy(chartWindowS = w) } }
                            SensorGraph(app, def, live, s.chartWindowS, null, 190.dp, range)
                            val shown = remember(live, s.chartWindowS) { app.obd.chartHistory(def.key, s.chartWindowS * 1000.0) }
                            if (shown.size >= 2 && !PidKeys.isStatic(def.key)) Text(stringResource(R.string.det_stats, Fmt.value(def, shown.minOf { it.value }), Fmt.value(def, shown.map { it.value }.average()), Fmt.value(def, shown.maxOf { it.value }), def.unit),
                                style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                            Text(stringResource(if (range != null) R.string.chart_band_hint else R.string.chart_gap_hint) + " " + stringResource(R.string.chart_touch),
                                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                val plain = PlainExplain.plain(def.key)
                val care = SensorCare.of(def.key)
                SectionCard {
                    Answer(stringResource(R.string.q_what), plain?.get() ?: def.description.get())
                    Answer(stringResource(R.string.q_from), stringResource(when {
                        PidKeys.isGps(def.key) -> R.string.src_phone
                        def.key == PidKeys.ADAPTER_VOLTAGE -> R.string.src_adapter
                        PidKeys.isCalculatedByCar(def.key) -> R.string.src_car_calc
                        PidKeys.isDerived(def.key) -> R.string.src_app_calc
                        else -> R.string.src_car
                    }))
                    range?.let {
                        val own = TypicalRanges.isAdapted(def, vehicle?.spec, vehicle?.year)
                        Answer(stringResource(R.string.q_much), stringResource(if (own) R.string.q_much_own else R.string.q_much_general,
                            Fmt.value(def, it.start), Fmt.value(def, it.endInclusive), def.unit))
                        BasisTag(Basis.RANGE, stringResource(R.string.q_much) + ": " + def.name.get(), Modifier.padding(start = 84.dp))
                    }
                    Answer(stringResource(R.string.q_why), PlainExplain.why(def.category).get())
                    if (def.key == 0x5C || def.key == PidKeys.COOLANT) BasisTag(Basis.WARM_UP, stringResource(R.string.warm_warming), Modifier.padding(start = 84.dp))
                    care?.let {
                        Answer(stringResource(R.string.q_when), it.whenToAct.get())
                        Answer(stringResource(R.string.q_how), it.how.get())
                    }
                }
                // sorodni senzorji iste skupine, ki jih ta avto pošilja; povezava velja le ob povezavi z avtom
                val open = LocalDetails.current
                val supported by app.obd.supported.collectAsStateWithLifecycle()
                val unavailable by app.obd.unavailable.collectAsStateWithLifecycle()
                if (supported.isNotEmpty()) Related(PidCatalog.displayable(supported).filter { it.category == def.category && it.key != def.key && it.key !in unavailable }
                    .map { d -> d.name.get() + (values[d.key]?.let { "  " + Fmt.value(d, it.value) + " " + d.unit } ?: "") to { open(Detail.Sensor(d)) } })
                val dash by app.settings.dashboard.collectAsStateWithLifecycle()
                val onDash = dash.any { it.pid == def.key }
                if (s.homeStyle == HomeStyle.CARDS) OutlinedButton(enabled = !onDash, onClick = { app.settings.setDashboard(dash + DashboardItem(pid = def.key)) }) {
                    Text(stringResource(if (onDash) R.string.on_dashboard else R.string.add_to_dashboard))
                }
                SectionCard {
                    if (plain != null) Text(def.description.get(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(stringResource(R.string.info_group, def.category.label.get(), def.command), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
internal fun Answer(question: String, text: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
        Text(question, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, modifier = Modifier.width(88.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
    }
}
