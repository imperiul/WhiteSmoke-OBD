package si.whitesmoke.obd.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import si.whitesmoke.obd.AppServices
import si.whitesmoke.obd.i18n.L
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.stringResource
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.obd.control.ControlFamily
import si.whitesmoke.obd.obd.control.ControlGroup
import si.whitesmoke.obd.obd.control.ControlResult
import si.whitesmoke.obd.ui.ProtectFromOverlays
import si.whitesmoke.obd.ui.components.Button
import si.whitesmoke.obd.ui.components.LocalVehicle
import si.whitesmoke.obd.ui.components.Notice
import si.whitesmoke.obd.ui.components.NoticeKind
import si.whitesmoke.obd.ui.components.OutlinedButton
import si.whitesmoke.obd.ui.components.SectionCard
import si.whitesmoke.obd.ui.theme.LocalStatus
import si.whitesmoke.obd.ui.theme.Overline

/** Znamka povezanega avta (VIN), sicer izbranega profila. */
@Composable
private fun rememberMake(app: AppServices): String? {
    val vin by app.obd.vehicle.collectAsStateWithLifecycle()
    return vin?.make ?: LocalVehicle.current?.make
}

/** Vstop na zavihku Vozilo; pri znamkah brez javno znanih ukazov se ne ponudi (FS-UI-15). */
@Composable
fun ControlEntryCard(app: AppServices, open: () -> Unit) {
    val family = ControlFamily.of(rememberMake(app)) ?: return
    SectionCard(Modifier.clickable(onClick = open)) {
        Text(stringResource(R.string.ctl_title).uppercase(), style = Overline, color = MaterialTheme.colorScheme.primary)
        Text(stringResource(if (family.actions.isEmpty()) R.string.ctl_settings else R.string.ctl_card_text), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun ControlGroup.title() = when (this) {
    ControlGroup.DOORS -> R.string.ctl_group_doors
    ControlGroup.WINDOWS -> R.string.ctl_group_windows
    ControlGroup.LIGHTS -> R.string.ctl_group_lights
    ControlGroup.SCREENS -> R.string.ctl_group_screens
    ControlGroup.COMFORT -> R.string.ctl_group_comfort
    ControlGroup.SEATS -> R.string.ctl_group_seats
}

/** Kar čaka na zadnjo potrditev. */
private class Pending(val title: String, val note: String?, val run: suspend () -> ControlResult)

/**
 * Upravljanje funkcij vozila (FS-UPR-01…06, zahteva lastnika 27. 12. 2026). Dve potrditvi: kljukica »razumem« ob vsakem odprtju zaslona
 * in okno pred vsakim ukazom. Zadnjo besedo ima ObdManager, ki sam prebere hitrost in znamko.
 */
@Composable
fun ControlScreen(app: AppServices) {
    val state by app.obd.state.collectAsStateWithLifecycle()
    val family = ControlFamily.of(rememberMake(app))
    val scope = rememberCoroutineScope()
    var understood by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var pending by remember { mutableStateOf<Pending?>(null) }
    var result by remember { mutableStateOf<Pair<String, ControlResult>?>(null) }
    val current = remember(family) { mutableStateMapOf<String, Int?>() }
    var codings by remember(family) { mutableStateOf<Map<String, Int>?>(null) }
    val connected = state as? ConnectionState.Connected

    suspend fun reload(f: ControlFamily) = f.settings.forEach { current[it.id] = app.obd.readSetting(it) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Notice(stringResource(R.string.ctl_warning_text), NoticeKind.DANGER, stringResource(R.string.ctl_warning_title))
        if (family == null) { Notice(stringResource(R.string.ctl_no_make), NoticeKind.WARN); return@Column }
        Notice(family.models.get(), NoticeKind.WARN, family.label)
        if (connected == null) { Text(stringResource(R.string.health_connect_first)); return@Column }
        Row(
            Modifier.fillMaxWidth().toggleable(understood, role = Role.Checkbox, onValueChange = { understood = it }).padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(understood, onCheckedChange = null)
            Text(stringResource(R.string.ctl_understand), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(start = 8.dp))
        }
        if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        result?.let { (what, r) -> ResultNotice(what, r) }

        for ((group, actions) in family.actions.groupBy { it.group }.entries.sortedBy { it.key }) SectionCard(title = stringResource(group.title())) {
            actions.forEach { a ->
                val title = a.label.get()
                OutlinedButton(
                    onClick = { pending = Pending(title, a.note?.get()) { app.obd.runAction(family, a) } },
                    enabled = understood && !busy, modifier = Modifier.fillMaxWidth(),
                ) { Text(title) }
            }
        }

        if (family.settings.isNotEmpty()) SectionCard(title = stringResource(R.string.ctl_settings)) {
            Text(stringResource(R.string.ctl_settings_text), style = MaterialTheme.typography.bodySmall)
            OutlinedButton(onClick = { scope.launch { busy = true; try { reload(family) } finally { busy = false } } }, enabled = !busy) { Text(stringResource(R.string.ctl_read)) }
            family.settings.filter { it.id in current }.forEach { s ->
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingRow(s.label, s.options, current[s.id], if (connected.demo) null else app.settings.controlOriginals()[s.id], understood && !busy) { value, title ->
                    pending = Pending(title, null) {
                        app.obd.writeSetting(family, s, value) { before -> if (!connected.demo) app.settings.saveControlOriginal(s.id, before) }
                            .also { current[s.id] = app.obd.readSetting(s) }
                    }
                }
            }
        }
        if (family.codings.isNotEmpty()) SectionCard(title = stringResource(R.string.ctl_settings)) {
            Text(stringResource(R.string.ctl_settings_text), style = MaterialTheme.typography.bodySmall)
            Text(stringResource(R.string.ctl_coding_text), style = MaterialTheme.typography.bodySmall)
            OutlinedButton(onClick = { scope.launch { busy = true; try { codings = app.obd.readCodings(family) } finally { busy = false } } }, enabled = !busy) { Text(stringResource(R.string.ctl_read)) }
            if (codings?.isEmpty() == true) Notice(stringResource(R.string.ctl_coding_none), NoticeKind.WARN)
            family.codings.forEach { c ->
                val now = codings?.get(c.id) ?: return@forEach
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingRow(c.label, c.options, now, if (connected.demo) null else app.settings.controlOriginals()[c.id], understood && !busy) { value, title ->
                    pending = Pending(title, c.note?.get()) {
                        app.obd.writeCoding(family, c, value) { before -> if (!connected.demo) app.settings.saveControlOriginal(c.id, before) }
                            .also { codings = app.obd.readCodings(family) }
                    }
                }
            }
        }
        if (family.actions.isNotEmpty()) Text(stringResource(R.string.ctl_no_start), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(stringResource(R.string.ctl_never), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }

    pending?.let { p ->
        AlertDialog(
            onDismissRequest = { pending = null },
            title = { Text(p.title) },
            text = {
                ProtectFromOverlays()
                Text(listOfNotNull(p.note, stringResource(R.string.ctl_confirm)).joinToString("\n\n"))
            },
            confirmButton = {
                Button(
                    onClick = {
                        pending = null
                        scope.launch { busy = true; result = null; try { result = p.title to p.run() } finally { busy = false } }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = LocalStatus.current.danger, contentColor = MaterialTheme.colorScheme.onError),
                ) { Text(stringResource(R.string.ctl_send)) }
            },
            dismissButton = { TextButton(onClick = { pending = null }) { Text(stringResource(R.string.cancel)) } },
        )
    }
}

/** Ena nastavitev: trenutna vrednost, gumb za drugo in – če je bila spremenjena – za prvotno. */
@Composable
private fun SettingRow(label: L, options: Map<Int, L>, value: Int?, original: Int?, enabled: Boolean, change: (Int, String) -> Unit) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        val name = label.get()
        Text(name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
        if (value == null) { Text(stringResource(R.string.ctl_unreadable), style = MaterialTheme.typography.bodySmall); return@Column }
        Text(stringResource(R.string.ctl_now, options.getValue(value).get()), style = MaterialTheme.typography.bodySmall)
        if (original != null && original != value) options[original]?.let { Text(stringResource(R.string.ctl_original, it.get()), style = MaterialTheme.typography.bodySmall) }
        options.filterKeys { it != value }.forEach { (v, l) ->
            val title = "$name: ${l.get()}"
            OutlinedButton(onClick = { change(v, title) }, enabled = enabled) { Text(stringResource(R.string.ctl_change, l.get())) }
        }
    }
}

@Composable
private fun ResultNotice(what: String, r: ControlResult) = when (r) {
    ControlResult.Accepted -> Notice(stringResource(R.string.ctl_accepted), NoticeKind.OK, what)
    is ControlResult.Refused -> Notice(stringResource(R.string.ctl_refused, r.nrc), NoticeKind.WARN, what)
    ControlResult.Unconfirmed -> Notice(stringResource(R.string.ctl_unconfirmed), NoticeKind.WARN, what)
    ControlResult.Silent -> Notice(stringResource(R.string.ctl_silent), NoticeKind.WARN, what)
    ControlResult.Moving -> Notice(stringResource(R.string.ctl_moving), NoticeKind.DANGER, what)
    ControlResult.SpeedUnknown -> Notice(stringResource(R.string.ctl_no_speed), NoticeKind.WARN, what)
    ControlResult.WrongMake -> Notice(stringResource(R.string.ctl_no_make), NoticeKind.WARN, what)
    ControlResult.Unreadable -> Notice(stringResource(R.string.ctl_unreadable), NoticeKind.WARN, what)
    ControlResult.NotConnected -> Notice(stringResource(R.string.health_connect_first), NoticeKind.WARN, what)
    ControlResult.EngineRunning -> Notice(stringResource(R.string.ctl_engine), NoticeKind.WARN, what)
    ControlResult.LowVoltage -> Notice(stringResource(R.string.ctl_low_voltage), NoticeKind.WARN, what)
    ControlResult.NeedsAdapter -> Notice(stringResource(R.string.ctl_needs_adapter), NoticeKind.WARN, what)
    ControlResult.Locked -> Notice(stringResource(R.string.ctl_locked), NoticeKind.WARN, what)
    is ControlResult.Failed -> Notice(stringResource(R.string.clr_failed, r.reason), NoticeKind.WARN, what)
}
