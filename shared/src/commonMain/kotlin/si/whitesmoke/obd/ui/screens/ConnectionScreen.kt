package si.whitesmoke.obd.ui.screens

import si.whitesmoke.obd.ui.components.shown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import si.whitesmoke.obd.AppServices
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.stringResource
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.obd.modules.ModuleFamily
import si.whitesmoke.obd.obd.PollingProfile
import si.whitesmoke.obd.obd.pid.PidKeys
import si.whitesmoke.obd.ui.components.AppIcons
import si.whitesmoke.obd.ui.components.Fmt
import si.whitesmoke.obd.ui.components.HighlightCard
import si.whitesmoke.obd.ui.components.KeyValue
import si.whitesmoke.obd.ui.components.MenuGroup
import si.whitesmoke.obd.ui.components.MenuRow
import si.whitesmoke.obd.ui.components.Notice
import si.whitesmoke.obd.ui.components.NoticeKind
import si.whitesmoke.obd.ui.components.OutlinedButton
import si.whitesmoke.obd.ui.components.SectionCard

/** Vozila in povezava (FS-POV): adapter, profili vozil in vstop v podrobnosti povezave. */
@Composable
fun ConnectionScreen(app: AppServices, openLink: () -> Unit) {
    val state by app.obd.state.collectAsStateWithLifecycle()
    val vehicles by app.settings.vehicles.collectAsStateWithLifecycle()
    val activeId by app.settings.activeId.collectAsStateWithLifecycle()
    val active = vehicles.firstOrNull { it.id == activeId } ?: vehicles.first()

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        HighlightCard(stringResource(R.string.conn_title), AppIcons.Bluetooth) {
            when (val s = state) {
                is ConnectionState.Connected -> Text(if (s.demo) stringResource(R.string.status_demo) else stringResource(R.string.status_connected, s.label), fontWeight = FontWeight.Bold)
                is ConnectionState.Connecting -> Text(stringResource(R.string.status_connecting, s.step))
                is ConnectionState.Failed -> Notice(s.message + "\n" + stringResource(R.string.conn_failed_hint), NoticeKind.WARN, stringResource(R.string.status_failed))
                ConnectionState.Disconnected -> Text(stringResource(R.string.status_disconnected))
            }
            // izbira adapterja je na vsakem telefonu drugačna (Android: Bluetooth; iPhone: BLE ali Wi-Fi)
            app.ui.AdapterControls(app, active) {
                if (state is ConnectionState.Connected || state is ConnectionState.Connecting) {
                    OutlinedButton(onClick = { disconnect(app) }) { Text(stringResource(R.string.disconnect)) }
                }
            }
        }

        VehiclesCard(app, vehicles, active)
        MenuGroup { MenuRow(AppIcons.Bluetooth, stringResource(R.string.nav_link), stringResource(R.string.nav_link_text), onClick = openLink) }
    }
}

/** Podrobnosti povezave (FS-DIA): odzivnost, protokol, zmožnosti adapterja in dnevnik. */
@Composable
fun LinkScreen(app: AppServices) {
    val state by app.obd.state.collectAsStateWithLifecycle()
    val diag by app.obd.diagnostics.shown()
    val log by app.obd.log.shown()
    val settings by app.settings.settings.collectAsStateWithLifecycle()
    // živa diagnostika: med ogledom tega zaslona se berejo hitrost, vrtljaji in napetost (lahki ukazi)
    DisposableEffect(Unit) {
        app.obd.setDemand("connection", setOf(PidKeys.SPEED, PidKeys.RPM, PidKeys.ADAPTER_VOLTAGE))
        onDispose { app.obd.setDemand("connection", emptySet()) }
    }
    val active = si.whitesmoke.obd.ui.components.LocalVehicle.current
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SectionCard(title = stringResource(R.string.diag_title)) {
            KeyValue(stringResource(R.string.diag_elm), diag.elmVersion ?: "–")
            KeyValue(stringResource(R.string.diag_protocol), diag.protocol ?: "–")
            KeyValue(stringResource(R.string.diag_avg), if (diag.avgResponseMs > 0) "${Fmt.num(diag.avgResponseMs, 0)} ms" else "–")
            KeyValue(stringResource(R.string.diag_ok), Fmt.num(diag.ok.toDouble(), 0))
            KeyValue(stringResource(R.string.diag_failed), Fmt.num(diag.failed.toDouble(), 0))
            KeyValue(stringResource(R.string.diag_supported), Fmt.num(diag.supportedCount.toDouble(), 0))
            KeyValue(stringResource(R.string.diag_speed_rate), if (diag.speedHz > 0) "${Fmt.num(diag.speedHz, 1)} Hz" else "–")
            KeyValue(stringResource(R.string.diag_profile), (if (diag.capable) PollingProfile.FAST else settings.profile).title.get())
            if (diag.capable) {
                // vodilo MS-CAN imata le Ford in Mazda (FS-MOD-04)
                val fordOrMazda = ModuleFamily.of(app.obd.vehicle.value?.make ?: active?.make) == ModuleFamily.FORD_MAZDA
                val ms = if (!fordOrMazda || state !is ConnectionState.Connected) null else stringResource(if (app.obd.msCanCapable == false) R.string.adapter_ms_no else R.string.adapter_ms_yes)
                Notice(listOfNotNull(stringResource(R.string.adapter_capable), ms).joinToString("\n\n"), NoticeKind.OK, stringResource(R.string.adapter_capable_title))
            }
            if (diag.skippedCommands.isNotEmpty()) KeyValue(stringResource(R.string.diag_skipped), diag.skippedCommands.joinToString(", "))
            diag.lastProblem?.let { Notice(it, NoticeKind.WARN) }
        }

        SectionCard(title = stringResource(R.string.log_title)) {
            if (log.isEmpty()) Text("–")
            log.takeLast(25).reversed().forEach {
                Text(it, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}
