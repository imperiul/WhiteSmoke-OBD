package si.whitesmoke.obd.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import si.whitesmoke.obd.AppServices
import si.whitesmoke.obd.data.newId
import si.whitesmoke.obd.health.HealthKeys
import si.whitesmoke.obd.i18n.LocalAppLanguage
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.stringResource
import si.whitesmoke.obd.obd.pid.PidKeys
import si.whitesmoke.obd.platform.currentTimeMillis
import si.whitesmoke.obd.platform.fixed
import si.whitesmoke.obd.service.CarLog
import si.whitesmoke.obd.service.Days
import si.whitesmoke.obd.service.DpfEnd
import si.whitesmoke.obd.service.Due
import si.whitesmoke.obd.service.DueLevel
import si.whitesmoke.obd.service.ServiceItem
import si.whitesmoke.obd.service.ServiceType
import si.whitesmoke.obd.ui.components.Basis
import si.whitesmoke.obd.ui.components.Button
import si.whitesmoke.obd.ui.components.Fmt
import si.whitesmoke.obd.ui.components.KeyValue
import si.whitesmoke.obd.ui.components.Notice
import si.whitesmoke.obd.ui.components.NumberField
import si.whitesmoke.obd.ui.components.OutlinedButton
import si.whitesmoke.obd.ui.components.SectionCard
import si.whitesmoke.obd.ui.components.parseNumber
import si.whitesmoke.obd.ui.theme.LocalStatus

private const val MAX_KM = 5_000_000.0

@Composable
private fun itemName(type: ServiceType, name: String) = name.ifBlank { stringResource(type.label) }

/** Povzetek v zavihku Vozilo: najbolj nujno vzdrževanje in vstop v servisno knjižico. */
@Composable
internal fun ServiceSummaryCard(app: AppServices, open: () -> Unit) {
    val log by app.settings.carLog.collectAsStateWithLifecycle()
    val today = Days.of(currentTimeMillis())
    SectionCard(title = stringResource(R.string.srv_title)) {
        if (log.items.isEmpty()) Text(stringResource(R.string.srv_empty), style = MaterialTheme.typography.bodySmall)
        log.items.map { it to log.due(it, today) }.sortedByDescending { it.second.level }.take(3).forEach { (i, d) -> DueRow(itemName(i.type, i.name), d) }
        OutlinedButton(onClick = open) { Text(stringResource(R.string.srv_open)) }
    }
}

/** Stanje = barva + ikona + besedilo (GR-UX-02). */
@Composable
private fun DueRow(name: String, d: Due) {
    val st = LocalStatus.current
    val (color, icon, word) = when (d.level) {
        DueLevel.DUE -> Triple(st.danger, Icons.Filled.Warning, R.string.srv_due)
        DueLevel.SOON -> Triple(st.warn, Icons.Filled.Info, R.string.srv_soon)
        DueLevel.OK -> Triple(st.ok, Icons.Filled.CheckCircle, R.string.srv_ok)
    }
    val left = listOfNotNull(
        d.km?.let { if (it > 0) stringResource(R.string.srv_left_km, Fmt.num(it, 0)) else stringResource(R.string.srv_over_km, Fmt.num(-it, 0)) },
        d.days?.let { if (it > 0) stringResource(R.string.srv_left_days, it) else stringResource(R.string.srv_over_days, -it) },
    ).joinToString(" · ")
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Icon(icon, null, tint = color, modifier = Modifier.size(22.dp))
        Column(Modifier.weight(1f)) {
            Text(name, fontWeight = FontWeight.Bold)
            Text(stringResource(word) + if (left.isNotEmpty()) " – $left" else "", style = MaterialTheme.typography.bodySmall, color = color)
        }
    }
}

private sealed interface SrvDialog {
    data object Odo : SrvDialog
    data class Edit(val item: ServiceItem?) : SrvDialog
    data class Done(val item: ServiceItem) : SrvDialog
}

/** Servisna knjižica in dnevnik čiščenja filtra DPF (FS-SRV-01, FS-DPF-01). V avto se ne zapiše ničesar. */
@Composable
fun ServiceScreen(app: AppServices) {
    val log by app.settings.carLog.collectAsStateWithLifecycle()
    val values by app.obd.values.collectAsStateWithLifecycle()
    val lang = LocalAppLanguage.current
    val today = Days.of(currentTimeMillis())
    var dialog by remember { mutableStateOf<SrvDialog?>(null) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Notice(stringResource(R.string.srv_intro))
        SectionCard(title = stringResource(R.string.srv_odo)) {
            KeyValue(app.settings.activeVehicle.name, log.odoKm?.let { Fmt.num(it, 0) + " km" } ?: "–", if (log.odoKm != null && !log.odoMeasured) Basis.ODOMETER else null)
            Text(stringResource(if (log.odoMeasured) R.string.srv_odo_car else R.string.srv_odo_user), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (!log.odoMeasured) OutlinedButton(onClick = { dialog = SrvDialog.Odo }) { Text(stringResource(R.string.srv_odo_set)) }
        }
        CarServiceCard(app)
        SectionCard(title = stringResource(R.string.srv_items)) {
            if (log.items.isEmpty()) Text(stringResource(R.string.srv_empty), style = MaterialTheme.typography.bodyMedium)
            log.items.sortedByDescending { log.due(it, today).level }.forEachIndexed { n, i ->
                if (n > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                DueRow(itemName(i.type, i.name), log.due(i, today))
                Text(stringResource(R.string.srv_last, listOfNotNull(Days.text(i.lastDay, lang), i.lastKm?.let { Fmt.num(it, 0) + " km" }).joinToString(" · ")), style = MaterialTheme.typography.bodySmall)
                if (i.everyKm != null && (i.lastKm == null || log.odoKm == null)) Text(stringResource(R.string.srv_need_odo), style = MaterialTheme.typography.bodySmall)
                Row {
                    TextButton(onClick = { dialog = SrvDialog.Done(i) }) { Text(stringResource(R.string.srv_done)) }
                    TextButton(onClick = { dialog = SrvDialog.Edit(i) }) { Text(stringResource(R.string.srv_edit)) }
                }
            }
            Button(onClick = { dialog = SrvDialog.Edit(null) }) { Text(stringResource(R.string.srv_add)) }
        }
        if (log.history.isNotEmpty()) SectionCard(title = stringResource(R.string.srv_history)) {
            log.history.forEach { e ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(itemName(e.type, e.name), fontWeight = FontWeight.Medium)
                        Text(listOfNotNull(Days.text(e.day, lang), e.km?.let { Fmt.num(it, 0) + " km" }, e.cost?.let { Fmt.num(it, 2) + " " + log.currency }).joinToString(" · "), style = MaterialTheme.typography.bodySmall)
                    }
                    TextButton(onClick = { app.settings.updateCarLog { l -> l.copy(history = l.history.filter { it.id != e.id }) } }) { Text(stringResource(R.string.srv_delete)) }
                }
            }
            val total = log.history.mapNotNull { it.cost }.sum()
            if (total > 0) KeyValue(stringResource(R.string.srv_total), Fmt.num(total, 2) + " " + log.currency)
        }
        // dnevnik DPF le za vozila, ki stanje čiščenja pošiljajo (FS-UI-15)
        val regen = values[HealthKeys.DPF_REGEN]?.value
        if (log.dpf.isNotEmpty() || regen != null) DpfCard(app, log, regen, values[PidKeys.sub(0x8B, 1)]?.value, values[PidKeys.sub(0x8B, 2)]?.value)
    }
    when (val d = dialog) {
        SrvDialog.Odo -> OdoDialog(log.odoKm, { dialog = null }) { km -> app.settings.updateCarLog { it.copy(odoKm = km, odoMeasured = false) }; dialog = null }
        is SrvDialog.Edit -> ItemDialog(d.item, log, today, { dialog = null },
            onDelete = { app.settings.updateCarLog { l -> l.copy(items = l.items.filter { it.id != d.item?.id }) }; dialog = null }) { n ->
            app.settings.updateCarLog { l -> l.copy(items = if (l.items.any { it.id == n.id }) l.items.map { if (it.id == n.id) n else it } else l.items + n) }
            dialog = null
        }
        is SrvDialog.Done -> DoneDialog(itemName(d.item.type, d.item.name), log, today, { dialog = null }) { day, km, cost ->
            app.settings.updateCarLog { it.done(d.item, day, km, cost, newId()) }; dialog = null
        }
        null -> Unit
    }
}

@Composable
private fun DpfCard(app: AppServices, log: CarLog, active: Double?, load: Double?, avgKm: Double?) {
    SectionCard(title = stringResource(R.string.dpf_title)) {
        if (active != null) KeyValue(stringResource(R.string.dpf_now), stringResource(if (active > 0.5) R.string.dpf_running else R.string.dpf_idle))
        if (load != null) KeyValue(stringResource(R.string.dpf_load), Fmt.num(load, 0) + " %")
        if (avgKm != null) KeyValue(stringResource(R.string.dpf_avg), Fmt.num(avgKm, 0) + " km")
        KeyValue(stringResource(R.string.dpf_logged), log.dpf.size.toString(), Basis.DPF_LOG)
        if (log.dpf.isEmpty()) Text(stringResource(R.string.dpf_none), style = MaterialTheme.typography.bodySmall)
        log.dpf.take(20).forEachIndexed { i, e ->
            val min = Fmt.num(e.minutes, 0) + " min"
            Column {
                Text(formatDate(e.startMs) + " · " + if (e.fromStart) min else stringResource(R.string.dpf_at_least, min), fontWeight = FontWeight.Medium)
                Text(listOfNotNull(
                    stringResource(when (e.end) { DpfEnd.DONE -> R.string.dpf_done; DpfEnd.ENGINE_OFF -> R.string.dpf_stopped; DpfEnd.UNKNOWN -> R.string.dpf_unknown }),
                    log.kmSincePrevious(i)?.let { stringResource(R.string.dpf_since, Fmt.num(it, 0)) },
                ).joinToString(" · "), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (log.dpf.isNotEmpty()) TextButton(onClick = { app.settings.updateCarLog { it.copy(dpf = emptyList()) } }) { Text(stringResource(R.string.dpf_clear)) }
    }
}

@Composable
private fun OdoDialog(current: Double?, onDismiss: () -> Unit, onSave: (Double) -> Unit) {
    var t by remember { mutableStateOf(current?.fixed(0) ?: "") }
    AlertDialog(
        onDismissRequest = onDismiss, title = { Text(stringResource(R.string.srv_odo_set)) },
        text = { NumberField(t, stringResource(R.string.srv_odo) + " (km)") { t = it } },
        confirmButton = { TextButton(enabled = parseNumber(t, MAX_KM) != null, onClick = { parseNumber(t, MAX_KM)?.let(onSave) }) { Text(stringResource(R.string.save)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

/** Gumb z datumom, ki odpre koledar; prihodnji dan se skrajša na današnjega. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateRow(day: Int, today: Int, onPick: (Int) -> Unit) {
    var open by remember { mutableStateOf(false) }
    OutlinedButton(onClick = { open = true }) { Text(stringResource(R.string.srv_date, Days.text(day, LocalAppLanguage.current))) }
    if (open) {
        val state = rememberDatePickerState(initialSelectedDateMillis = day * Days.MS)
        DatePickerDialog(
            onDismissRequest = { open = false },
            confirmButton = { TextButton(onClick = { state.selectedDateMillis?.let { onPick(minOf(Days.of(it), today)) }; open = false }) { Text(stringResource(R.string.ok)) } },
            dismissButton = { TextButton(onClick = { open = false }) { Text(stringResource(R.string.cancel)) } },
        ) { DatePicker(state) }
    }
}

@Composable
private fun ItemDialog(item: ServiceItem?, log: CarLog, today: Int, onDismiss: () -> Unit, onDelete: () -> Unit, onSave: (ServiceItem) -> Unit) {
    var type by remember { mutableStateOf(item?.type ?: ServiceType.OIL) }
    var name by remember { mutableStateOf(item?.name ?: "") }
    var day by remember { mutableStateOf(item?.lastDay ?: today) }
    var km by remember { mutableStateOf(item?.lastKm?.fixed(0) ?: "") }
    var everyKm by remember { mutableStateOf(item?.everyKm?.toString() ?: "") }
    var everyMo by remember { mutableStateOf(item?.everyMonths?.toString() ?: "") }
    val ek = parseNumber(everyKm, 1_000_000.0)?.toInt()?.takeIf { it > 0 }
    val em = parseNumber(everyMo, 600.0)?.toInt()?.takeIf { it > 0 }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (item == null) R.string.srv_add else R.string.srv_edit)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ServiceType.entries.forEach { t -> FilterChip(type == t, { type = t }, { Text(stringResource(t.label)) }) }
                }
                OutlinedTextField(name, { name = it.take(60) }, Modifier.fillMaxWidth(), singleLine = true, label = { Text(stringResource(R.string.srv_name)) })
                Text(stringResource(R.string.srv_last_done), fontWeight = FontWeight.Bold)
                DateRow(day, today) { day = it }
                NumberField(km, stringResource(R.string.srv_at_km)) { km = it }
                Text(stringResource(R.string.srv_interval), fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.srv_interval_text), style = MaterialTheme.typography.bodySmall)
                NumberField(everyKm, stringResource(R.string.srv_every_km)) { everyKm = it }
                NumberField(everyMo, stringResource(R.string.srv_every_months)) { everyMo = it }
                if (item != null) TextButton(onClick = onDelete) { Text(stringResource(R.string.srv_delete_item)) }
            }
        },
        confirmButton = {
            TextButton(enabled = ek != null || em != null, onClick = {
                onSave(ServiceItem(item?.id ?: newId(), type, name.trim(), day, parseNumber(km, MAX_KM), ek, em))
            }) { Text(stringResource(R.string.save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

@Composable
private fun DoneDialog(name: String, log: CarLog, today: Int, onDismiss: () -> Unit, onSave: (Int, Double?, Double?) -> Unit) {
    var day by remember { mutableStateOf(today) }
    var km by remember { mutableStateOf(log.odoKm?.fixed(0) ?: "") }
    var cost by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss, title = { Text(name) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                DateRow(day, today) { day = it }
                NumberField(km, stringResource(R.string.srv_at_km)) { km = it }
                NumberField(cost, stringResource(R.string.srv_cost, log.currency), decimals = true) { cost = it }
            }
        },
        confirmButton = { TextButton(onClick = { onSave(day, parseNumber(km, MAX_KM), parseNumber(cost, 10_000_000.0)) }) { Text(stringResource(R.string.save)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}
