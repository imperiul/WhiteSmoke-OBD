package si.whitesmoke.obd.ui.screens

import si.whitesmoke.obd.ui.components.shown
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import si.whitesmoke.obd.AppServices
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.stringResource
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.obd.discover.CompareStage
import si.whitesmoke.obd.obd.discover.Discovery
import si.whitesmoke.obd.obd.discover.DiscoveryData
import si.whitesmoke.obd.obd.discover.DiscoveryStep
import si.whitesmoke.obd.obd.discover.DiscoveryStop
import si.whitesmoke.obd.obd.discover.DiscoveryUnit
import si.whitesmoke.obd.obd.discover.FoundChange
import si.whitesmoke.obd.obd.discover.NamedFind
import si.whitesmoke.obd.service.DiscoveryWatch
import si.whitesmoke.obd.ui.components.Button
import si.whitesmoke.obd.ui.components.Detail
import si.whitesmoke.obd.ui.components.LocalDetails
import si.whitesmoke.obd.ui.components.DevReportButton
import si.whitesmoke.obd.ui.components.LocalVehicle
import si.whitesmoke.obd.ui.components.Notice
import si.whitesmoke.obd.ui.components.NoticeKind
import si.whitesmoke.obd.ui.components.OutlinedButton
import si.whitesmoke.obd.ui.components.SectionCard
import si.whitesmoke.obd.ui.theme.LocalStatus

/** Vstop z zaslona »Vsi podatki avta«. */
@Composable
fun DiscoveryCard(onOpen: () -> Unit) = SectionCard(Modifier.clickable(role = Role.Button, onClick = onOpen)) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.disc_title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(stringResource(R.string.disc_card), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null)
    }
}

/**
 * Iskanje neobjavljenih podatkov (FS-ISK, odločitev lastnika 27. 12. 2026) v treh korakih: krmilniki → kaj obstaja → primerjava,
 * ki pove, kaj kateri podatek pomeni. Samo branje; najdeno poimenuje uporabnik sam.
 */
@Composable
fun DiscoveryScreen(app: AppServices) {
    val state by app.obd.state.collectAsStateWithLifecycle()
    val vin by app.obd.vehicle.collectAsStateWithLifecycle()
    val vehicle = LocalVehicle.current
    val make = vin?.make ?: vehicle?.make
    val connected = state as? ConnectionState.Connected
    val demo = connected?.demo == true
    DisposableEffect(vehicle?.id, make, demo) {
        DiscoveryWatch.open(app.obd, app.settings)
        app.obd.setDiscoveryLive(true)
        onDispose { app.obd.setDiscoveryLive(false) }
    }
    val d by app.obd.discovery.shown()
    // odkljukani krmilniki; privzeto so izbrani vsi
    var off by remember { mutableStateOf(emptySet<String>()) }
    var naming by remember { mutableStateOf<FoundChange?>(null) }
    val chosen = d.units.map { it.key }.filter { it !in off }.toSet()
    val ready = connected != null && app.obd.canReadBody && !d.running

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(R.string.disc_text), style = MaterialTheme.typography.bodyMedium)
        Notice(stringResource(R.string.disc_safety), NoticeKind.INFO)
        when {
            connected == null -> Notice(stringResource(R.string.health_connect_first), NoticeKind.INFO)
            !app.obd.canReadBody -> Notice(stringResource(R.string.car_not_can), NoticeKind.WARN)
        }
        if (d.running) Progress(app, d)
        else if (d.pending != null) SectionCard(title = stringResource(R.string.disc_pending)) {
            Text(stringResource(R.string.disc_pending_text), style = MaterialTheme.typography.bodySmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { app.obd.resumeDiscovery() }, enabled = ready) { Text(stringResource(R.string.disc_continue)) }
                OutlinedButton(onClick = { app.obd.stopDiscovery() }) { Text(stringResource(R.string.disc_end)) }
            }
        }
        when (d.stopped) {
            DiscoveryStop.LOW_VOLTAGE -> Notice(stringResource(R.string.disc_low_voltage), NoticeKind.WARN)
            DiscoveryStop.SILENT -> Notice(stringResource(R.string.disc_silent), NoticeKind.WARN)
            else -> Unit
        }

        SectionCard(title = stringResource(R.string.disc_step1)) {
            if (d.units.isEmpty()) Text(stringResource(if (d.unitsSearched && !d.running) R.string.disc_no_units else R.string.disc_step1_text), style = MaterialTheme.typography.bodySmall)
            else Text(stringResource(R.string.disc_units, d.units.size), style = MaterialTheme.typography.bodySmall)
            val again = d.units.isNotEmpty()
            if (again) OutlinedButton(onClick = { app.obd.findUnits() }, enabled = ready) { Text(stringResource(R.string.raw_again)) }
            else Button(onClick = { app.obd.findUnits() }, enabled = ready, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.disc_find_units)) }
        }

        if (d.units.isNotEmpty()) SectionCard(title = stringResource(R.string.disc_step2)) {
            Text(stringResource(R.string.disc_step2_text), style = MaterialTheme.typography.bodySmall)
            if (d.fromOthers > 0) Text(stringResource(R.string.disc_from_others, d.fromOthers), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
            d.units.forEach { u -> UnitRow(u, u.key in chosen, !d.running) { on -> off = if (on) off - u.key else off + u.key } }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { app.obd.startDiscovery(chosen, false) }, enabled = ready && chosen.isNotEmpty()) { Text(stringResource(R.string.disc_quick)) }
                OutlinedButton(onClick = { app.obd.startDiscovery(chosen, true) }, enabled = ready && chosen.isNotEmpty()) { Text(stringResource(R.string.disc_full)) }
            }
            Text(stringResource(R.string.disc_full_note), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Toggle(d.driveAll, stringResource(R.string.disc_drive_all), stringResource(R.string.disc_drive_all_text)) { app.obd.setDiscoveryWhileDriving(it) }
        }

        if (d.foundCount > 0) SectionCard(title = stringResource(R.string.disc_step3)) { Compare(app, d, chosen, ready) { naming = it } }

        if (d.named.isNotEmpty()) SectionCard(title = stringResource(R.string.disc_mine)) {
            Text(stringResource(R.string.disc_mine_text), style = MaterialTheme.typography.bodySmall)
            d.named.forEach { n -> NamedRow(n, d.live[n.change.key].takeIf { connected != null }) { naming = n.change } }
        }

        if (d.foundCount > 0) SectionCard(title = stringResource(R.string.disc_send)) {
            Text(stringResource(R.string.disc_send_text), style = MaterialTheme.typography.bodySmall)
            DevReportButton(app, "Discovered data" + (make?.let { " – $it" } ?: ""), !d.running) { app.obd.discoveryReport() }
        }
    }
    naming?.let { c -> FoundNameDialog(d.named.firstOrNull { it.change.key == c.key }?.name.orEmpty(), { naming = null }) { app.obd.nameDiscovery(c, it); naming = null } }
}

@Composable
private fun Progress(app: AppServices, d: DiscoveryData) = SectionCard {
    val what = when (d.step) { DiscoveryStep.UNITS -> R.string.disc_run_units; DiscoveryStep.SNAPSHOT -> R.string.disc_run_snapshot; else -> R.string.disc_run_search }
    Text(stringResource(what), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
    d.current?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
    LinearProgressIndicator({ if (d.total == 0) 0f else d.done.toFloat() / d.total }, Modifier.fillMaxWidth())
    Text(stringResource(R.string.disc_progress, d.done, d.total, d.foundCount), style = MaterialTheme.typography.bodySmall)
    d.remainingS?.let { Text(stringResource(R.string.disc_remaining, (it + 59) / 60), style = MaterialTheme.typography.bodySmall) }
    if (d.paused) Notice(stringResource(R.string.disc_paused), NoticeKind.WARN)
    OutlinedButton(onClick = { app.obd.stopDiscovery() }) { Text(stringResource(R.string.raw_stop)) }
}

@Composable
private fun UnitRow(u: DiscoveryUnit, on: Boolean, enabled: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().toggleable(value = on, enabled = enabled, role = Role.Checkbox, onValueChange = onChange).padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Checkbox(on, null, enabled = enabled)
        Column(Modifier.weight(1f).padding(start = 8.dp)) {
            Text(u.module.title.get(), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
            val seen = when {
                u.fullDone -> stringResource(R.string.disc_seen_full)
                u.quickDone -> stringResource(R.string.disc_seen_quick)
                u.percent > 0 -> stringResource(R.string.disc_seen_part, u.percent)
                else -> stringResource(R.string.disc_seen_none)
            }
            Text(listOfNotNull(stringResource(R.string.raw_found, u.found.size), seen, if (u.locked.isEmpty()) null else stringResource(R.string.disc_locked, u.locked.size)).joinToString(" · "),
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        val open = LocalDetails.current
        if (u.found.isNotEmpty()) TextButton(onClick = { open(Detail.FoundUnit(u.key)) }) { Text(stringResource(R.string.disc_show)) }
    }
}

/** Primerjava: izhodišče → sprememba → vrnitev. Vedno je viden le naslednji korak. */
@Composable
private fun Compare(app: AppServices, d: DiscoveryData, chosen: Set<String>, ready: Boolean, onName: (FoundChange) -> Unit) {
    val next = when (d.stage) { CompareStage.NONE -> CompareStage.BASE; CompareStage.BASE -> CompareStage.CHANGED; CompareStage.CHANGED -> CompareStage.BACK; CompareStage.BACK -> null }
    val text = when (d.stage) {
        CompareStage.NONE -> R.string.disc_cmp_start
        CompareStage.BASE -> R.string.disc_cmp_change
        CompareStage.CHANGED -> if (d.changes.isEmpty()) R.string.disc_cmp_nothing else R.string.disc_cmp_back
        CompareStage.BACK -> R.string.disc_cmp_done
    }
    Text(stringResource(text), style = MaterialTheme.typography.bodyMedium)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (next != null && !(d.stage == CompareStage.CHANGED && d.changes.isEmpty())) {
            val label = when (next) { CompareStage.BASE -> R.string.disc_btn_base; CompareStage.CHANGED -> R.string.disc_btn_changed; else -> R.string.disc_btn_back }
            // vsi koraki se berejo pri istih krmilnikih kot izhodišče
            Button(onClick = { app.obd.discoverySnapshot(next, if (next == CompareStage.BASE) chosen else d.units.map { it.key }.toSet()) }, enabled = ready && chosen.isNotEmpty()) { Text(stringResource(label)) }
        }
        if (d.stage != CompareStage.NONE) OutlinedButton(onClick = { app.obd.clearDiscoveryCompare() }, enabled = !d.running) { Text(stringResource(R.string.disc_btn_new)) }
    }
    if (d.changes.isNotEmpty()) {
        Text(stringResource(R.string.disc_changes, d.changes.size), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        d.changes.take(60).forEach { c -> ChangeRow(d, c) { onName(c) } }
    }
}

private fun bin(v: Int) = v.toString(2).padStart(8, '0')

@Composable
private fun ChangeRow(d: DiscoveryData, c: FoundChange, onName: () -> Unit) {
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Column(Modifier.weight(1f)) {
            Text(d.named.firstOrNull { it.change.key == c.key }?.name ?: (d.units.firstOrNull { it.key == c.unit }?.module?.title?.get() ?: c.unit), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
            Text(stringResource(R.string.disc_byte, c.cmd, c.byte + 1) + ": ${bin(c.a)} → ${bin(c.b)}", style = MaterialTheme.typography.bodySmall)
            when (c.returned) {
                true -> Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Check, null, tint = LocalStatus.current.ok)
                    Text(stringResource(R.string.disc_returned), style = MaterialTheme.typography.bodySmall)
                }
                false -> Text(stringResource(R.string.disc_not_returned), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                null -> Unit
            }
        }
        TextButton(onClick = onName) { Text(stringResource(R.string.disc_name)) }
    }
}

@Composable
private fun NamedRow(n: NamedFind, now: Int?, onEdit: () -> Unit) {
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    val c = n.change
    Row(Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onEdit).padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(n.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
            if (n.learned) Text(stringResource(R.string.disc_learned), style = MaterialTheme.typography.bodySmall)
            Text("[${c.unit}] " + stringResource(R.string.disc_byte, c.cmd, c.byte + 1), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        val shown = when {
            now == null -> "–"
            c.mask == 0 -> now.toString()
            now and c.mask == c.b and c.mask -> stringResource(R.string.disc_yes)
            now and c.mask == c.a and c.mask -> stringResource(R.string.disc_no)
            else -> now.toString()
        }
        Text(shown, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    }
}

@Composable
internal fun FoundNameDialog(old: String, onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var text by remember { mutableStateOf(old) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.disc_name)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.disc_name_text), style = MaterialTheme.typography.bodySmall)
                OutlinedTextField(text, { text = it.take(60) }, Modifier.fillMaxWidth(), singleLine = true)
            }
        },
        confirmButton = { Button(onClick = { onSave(text) }, enabled = text.isNotBlank()) { Text(stringResource(R.string.disc_save)) } },
        dismissButton = {
            if (old.isNotEmpty()) TextButton(onClick = { onSave("") }) { Text(stringResource(R.string.disc_remove)) }
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.close)) }
        },
    )
}
