package si.whitesmoke.obd.ui.screens

import si.whitesmoke.obd.ui.components.shown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import si.whitesmoke.obd.AppServices
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.stringResource
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.ui.Tab
import si.whitesmoke.obd.ui.components.AppIcons
import si.whitesmoke.obd.ui.components.Fmt
import si.whitesmoke.obd.ui.components.KeyValue
import si.whitesmoke.obd.ui.components.MenuGroup
import si.whitesmoke.obd.ui.components.MenuLine
import si.whitesmoke.obd.ui.components.MenuRow
import si.whitesmoke.obd.ui.components.Notice
import si.whitesmoke.obd.ui.components.NoticeKind
import si.whitesmoke.obd.ui.components.OutlinedButton

/** Povezava z vsakega zaslona (FS-NVG-05): dotik vrstice s stanjem povezave odpre adapter in izbiro vozila. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConnectionSheet(app: AppServices, onClose: () -> Unit, open: Open) {
    val state by app.obd.state.collectAsStateWithLifecycle()
    val diag by app.obd.diagnostics.shown()
    val vehicles by app.settings.vehicles.collectAsStateWithLifecycle()
    val activeId by app.settings.activeId.collectAsStateWithLifecycle()
    val active = vehicles.firstOrNull { it.id == activeId } ?: vehicles.first()
    var pick by remember { mutableStateOf(false) }
    ModalBottomSheet(onDismissRequest = onClose, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(start = 12.dp, end = 12.dp, bottom = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.nav_connection), style = MaterialTheme.typography.titleLarge)
            when (val s = state) {
                is ConnectionState.Connected -> KeyValue(if (s.demo) stringResource(R.string.status_demo) else s.label, if (diag.avgResponseMs > 0) "${Fmt.num(diag.avgResponseMs, 0)} ms" else "")
                is ConnectionState.Connecting -> Text(stringResource(R.string.status_connecting, s.step))
                is ConnectionState.Failed -> Notice(s.message + "\n" + stringResource(R.string.conn_failed_hint), NoticeKind.WARN, stringResource(R.string.status_failed))
                ConnectionState.Disconnected -> Text(stringResource(R.string.status_disconnected))
            }
            val busy = state is ConnectionState.Connected || state is ConnectionState.Connecting
            if (!busy) app.ui.AdapterControls(app, active) {}
            MenuGroup {
                MenuRow(AppIcons.Car, active.name, stringResource(R.string.nav_selected), stringResource(R.string.nav_change)) { if (vehicles.size > 1) pick = !pick else { onClose(); open(Tab.CONNECTION, 0) } }
                if (pick) Column(Modifier.padding(horizontal = 16.dp)) {
                    vehicles.forEach { v -> Choice(v.id == active.id, v.name) { app.settings.selectVehicle(v.id); pick = false } }
                }
                MenuLine()
                MenuRow(AppIcons.Tune, stringResource(R.string.nav_vehicles), stringResource(R.string.nav_vehicles_text)) { onClose(); open(Tab.CONNECTION, 0) }
                MenuLine()
                MenuRow(AppIcons.Bluetooth, stringResource(R.string.nav_link), stringResource(R.string.nav_link_text)) { onClose(); open(Tab.LINK, 0) }
            }
            if (busy) OutlinedButton(modifier = Modifier.fillMaxWidth(), onClick = { disconnect(app) }) { Text(stringResource(R.string.disconnect)) }
        }
    }
}

internal fun disconnect(app: AppServices) {
    app.measurements.cancel(); app.measurements.setBrakeWatching(false); app.obd.disconnect()
}
