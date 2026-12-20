package si.whitesmoke.obd.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.stringResource
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.obd.EcuDtc
import si.whitesmoke.obd.obd.ObdManager.ClearResult
import si.whitesmoke.obd.obd.dtc.DtcLibrary
import si.whitesmoke.obd.obd.toyota.ToyotaEcu
import si.whitesmoke.obd.ui.ProtectFromOverlays
import si.whitesmoke.obd.ui.components.Button
import si.whitesmoke.obd.ui.components.Notice
import si.whitesmoke.obd.ui.components.NoticeKind
import si.whitesmoke.obd.ui.components.OutlinedButton
import si.whitesmoke.obd.ui.components.SectionCard
import si.whitesmoke.obd.ui.theme.LocalStatus

/**
 * Napake drugih krmilnikov – Toyota / Lexus (FS-TOY-05, odločitev lastnika 8. 12. 2026): ABS/VSC, zračne blazine,
 * hibrid, baterija, instrumentna plošča, klima. Samo branje; brisanje je v zavihku Brisanje napak.
 */
@Composable
fun EcuCodesSection(app: AppServices) {
    val state by app.obd.state.collectAsStateWithLifecycle()
    val codes by app.obd.ecuCodes.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var reading by remember { mutableStateOf<ToyotaEcu?>(null) }
    var busy by remember { mutableStateOf(false) }
    val connected = state is ConnectionState.Connected
    SectionCard(title = stringResource(R.string.ecux_title)) {
        Text(stringResource(R.string.ecux_text), style = MaterialTheme.typography.bodySmall)
        OutlinedButton(enabled = connected && !busy, onClick = {
            busy = true
            scope.launch { app.obd.readEcuCodes { reading = it }; reading = null; busy = false }
        }) { Text(stringResource(R.string.ecux_read)) }
        reading?.let { Text(stringResource(R.string.ecux_reading, it.label.get()), style = MaterialTheme.typography.bodySmall) }
        codes.forEach { (ecu, r) -> if (r is EcuDtc.Codes) EcuRow(ecu, r) }
        codes.filter { it.value is EcuDtc.NoResponse }.keys.takeIf { it.isNotEmpty() }?.let { none ->
            Text(stringResource(R.string.ecux_no_response, none.map { it.label.get() }.joinToString(", ")), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun EcuRow(ecu: ToyotaEcu, r: EcuDtc.Codes) {
    val st = LocalStatus.current
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    val (color, icon, status) = if (r.codes.isEmpty()) Triple(st.ok, Icons.Filled.CheckCircle, stringResource(R.string.ecux_none))
        else Triple(st.warn, Icons.Filled.Warning, stringResource(R.string.ecux_codes, r.codes.size))
    Row(verticalAlignment = Alignment.Top, modifier = Modifier.padding(vertical = 4.dp)) {
        Icon(icon, null, tint = color, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(ecu.label.get(), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
            Text(status, color = color, style = MaterialTheme.typography.bodySmall)
            r.codes.forEach { code ->
                val info = DtcLibrary.explain(code.substringBefore('-'), "Toyota")
                Text("$code – ${info.title.get()}", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

/**
 * Brisanje napak drugih krmilnikov (odločitev lastnika 8. 12. 2026): enako kot Mode 04 – opozorilo, posledice in
 * dvojna potrditev. Le ABS/VSC, instrumentna plošča in klima; zračnih blazin, hibrida in baterije se ne briše.
 */
@Composable
fun EcuClearSection(app: AppServices, moving: Boolean) {
    val codes by app.obd.ecuCodes.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var target by remember { mutableStateOf<ToyotaEcu?>(null) }
    var step by remember { mutableStateOf(0) }
    var understood by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<Pair<ToyotaEcu, ClearResult>?>(null) }
    val st = LocalStatus.current
    // prebrano, a se ni odzval noben krmilnik, ki se sme brisati
    if (codes.isNotEmpty() && codes.none { it.key.clearAllowed && it.value is EcuDtc.Codes }) return

    SectionCard(title = stringResource(R.string.clr_ecu_title)) {
        Text(stringResource(R.string.clr_ecu_text), style = MaterialTheme.typography.bodySmall)
        if (codes.isEmpty()) {
            Text(stringResource(R.string.clr_ecu_read_first), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        ToyotaEcu.entries.filter { it.clearAllowed }.forEach { ecu ->
            val r = codes[ecu] as? EcuDtc.Codes ?: return@forEach
            Text(ecu.label.get() + ": " + (r.codes.joinToString(", ").ifEmpty { stringResource(R.string.ecux_none) }), style = MaterialTheme.typography.bodySmall)
            if (r.codes.isNotEmpty()) Button(
                onClick = { target = ecu; understood = false; step = 1 }, enabled = !busy, modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = st.danger, contentColor = MaterialTheme.colorScheme.onError),
            ) { Text(stringResource(R.string.clr_ecu_button, ecu.label.get())) }
        }
        result?.let { (ecu, r) ->
            when (r) {
                ClearResult.Cleared -> Notice(stringResource(R.string.clr_ecu_done, ecu.label.get()), NoticeKind.OK)
                is ClearResult.Refused -> Notice(stringResource(R.string.clr_refused, r.nrc), NoticeKind.WARN)
                is ClearResult.Failed -> Notice(stringResource(R.string.clr_failed, r.reason), NoticeKind.WARN)
                ClearResult.NotConnected -> Notice(stringResource(R.string.health_connect_first), NoticeKind.WARN)
            }
        }
    }

    val ecu = target ?: return
    if (step == 1) AlertDialog(
        onDismissRequest = { step = 0 },
        title = { Text(stringResource(R.string.clr_confirm1_title)) },
        text = {
            ProtectFromOverlays()
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(ecu.label.get(), fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.clr_ecu_effects), style = MaterialTheme.typography.bodySmall)
                Row(
                    Modifier.fillMaxWidth().toggleable(understood, role = Role.Checkbox, onValueChange = { understood = it }),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(understood, onCheckedChange = null)
                    Text(stringResource(R.string.clr_understand), style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(start = 8.dp))
                }
            }
        },
        confirmButton = { TextButton(onClick = { step = 2 }, enabled = understood) { Text(stringResource(R.string.clr_continue)) } },
        dismissButton = { TextButton(onClick = { step = 0 }) { Text(stringResource(R.string.cancel)) } },
    )
    if (step == 2) AlertDialog(
        onDismissRequest = { step = 0 },
        title = { Text(stringResource(R.string.clr_confirm2_title)) },
        text = {
            ProtectFromOverlays()
            Text(stringResource(R.string.clr_ecu_confirm2, ecu.label.get()) + if (moving) "\n\n" + stringResource(R.string.clr_driving) else "")
        },
        confirmButton = {
            Button(
                onClick = {
                    step = 0
                    scope.launch { busy = true; result = ecu to app.obd.clearEcuCodes(ecu); busy = false }
                },
                colors = ButtonDefaults.buttonColors(containerColor = st.danger, contentColor = MaterialTheme.colorScheme.onError),
            ) { Text(stringResource(R.string.clr_now)) }
        },
        dismissButton = { TextButton(onClick = { step = 0 }) { Text(stringResource(R.string.cancel)) } },
    )
}
