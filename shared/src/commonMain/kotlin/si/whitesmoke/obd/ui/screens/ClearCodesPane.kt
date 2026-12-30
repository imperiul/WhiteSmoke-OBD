package si.whitesmoke.obd.ui.screens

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
import si.whitesmoke.obd.ui.components.shown
import si.whitesmoke.obd.AppServices
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.stringResource
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.obd.DtcResult
import si.whitesmoke.obd.obd.ObdManager.ClearResult
import si.whitesmoke.obd.ui.ProtectFromOverlays
import si.whitesmoke.obd.ui.components.Button
import si.whitesmoke.obd.ui.components.Notice
import si.whitesmoke.obd.ui.components.NoticeKind
import si.whitesmoke.obd.ui.components.OutlinedButton
import si.whitesmoke.obd.ui.components.SectionCard
import si.whitesmoke.obd.ui.theme.LocalStatus

/**
 * Brisanje napak (FS-DTC-09, odločitev lastnika 7. 12. 2026): edino dejanje aplikacije, ki ni branje (Mode 04).
 * Stalno vidno opozorilo o posledicah in odgovornosti, nato dve zaporedni potrditvi: (1) posledice + obvezna
 * kljukica »razumem«, (2) zadnje vprašanje z rdečim gumbom. Dovoljeno tudi med vožnjo (krmilnik lahko zavrne).
 */
@Composable
fun ClearCodesPane(app: AppServices) {
    val state by app.obd.state.collectAsStateWithLifecycle()
    val dtc by app.obd.dtc.collectAsStateWithLifecycle()
    val values by app.obd.values.shown()
    val scope = rememberCoroutineScope()
    var step by remember { mutableStateOf(0) } // 0 = nič, 1 = prva potrditev, 2 = druga potrditev
    var understood by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<Pair<ClearResult, List<String>>?>(null) }
    val connected = state is ConnectionState.Connected
    val codes = (dtc as? DtcResult.Codes)?.codes.orEmpty()
    val moving = (values[si.whitesmoke.obd.obd.pid.PidKeys.SPEED]?.value ?: 0.0) > 2.0

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Notice(stringResource(R.string.clr_warning_text), NoticeKind.DANGER, stringResource(R.string.clr_warning_title))
        SectionCard {
            Text(stringResource(R.string.clr_effects_title), fontWeight = FontWeight.Bold)
            Text(stringResource(R.string.clr_effects), style = MaterialTheme.typography.bodySmall)
            Text(stringResource(R.string.clr_not_cleared), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (!connected) {
            Text(stringResource(R.string.health_connect_first), style = MaterialTheme.typography.bodyMedium)
            return@Column
        }
        SectionCard {
            Text(stringResource(R.string.clr_current), fontWeight = FontWeight.Bold)
            when {
                dtc == null -> Text(stringResource(R.string.clr_read_first), style = MaterialTheme.typography.bodySmall)
                codes.isEmpty() -> Text(stringResource(R.string.clr_none), style = MaterialTheme.typography.bodySmall)
                else -> Text(codes.joinToString(", "), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            OutlinedButton(onClick = { scope.launch { busy = true; app.obd.readCodes(); busy = false } }, enabled = !busy) {
                Text(stringResource(R.string.clr_read))
            }
        }
        if (moving) Notice(stringResource(R.string.clr_driving), NoticeKind.WARN)
        Button(
            onClick = { understood = false; step = 1 }, enabled = !busy, modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = LocalStatus.current.danger, contentColor = MaterialTheme.colorScheme.onError),
        ) { Text(stringResource(R.string.clr_button)) }

        // Toyota / Lexus: drugi krmilniki (odločitev lastnika 8. 12. 2026)
        if (rememberToyotaEnabled(app) && app.obd.canAddressEcus) EcuClearSection(app, moving)

        ServiceReminderCard()

        result?.let { (r, before) ->
            when (r) {
                ClearResult.Cleared -> Notice(
                    stringResource(R.string.clr_done_text, before.joinToString(", ").ifEmpty { "–" }), NoticeKind.OK, stringResource(R.string.clr_done_title),
                )
                is ClearResult.Refused -> Notice(stringResource(R.string.clr_refused, r.nrc), NoticeKind.WARN)
                is ClearResult.Failed -> Notice(stringResource(R.string.clr_failed, r.reason), NoticeKind.WARN)
                ClearResult.NotConnected -> Notice(stringResource(R.string.health_connect_first), NoticeKind.WARN)
            }
        }
    }

    if (step == 1) AlertDialog(
        onDismissRequest = { step = 0 },
        title = { Text(stringResource(R.string.clr_confirm1_title)) },
        text = {
            ProtectFromOverlays()
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.clr_effects), style = MaterialTheme.typography.bodySmall)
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
        text = { ProtectFromOverlays(); Text(stringResource(R.string.clr_confirm2_text) + if (moving) "\n\n" + stringResource(R.string.clr_driving) else "") },
        confirmButton = {
            Button(
                onClick = {
                    step = 0
                    val before = codes
                    scope.launch { busy = true; result = app.obd.clearCodes() to before; busy = false }
                },
                colors = ButtonDefaults.buttonColors(containerColor = LocalStatus.current.danger, contentColor = MaterialTheme.colorScheme.onError),
            ) { Text(stringResource(R.string.clr_now)) }
        },
        dismissButton = { TextButton(onClick = { step = 0 }) { Text(stringResource(R.string.cancel)) } },
    )
}

/**
 * Servisni opomnik (odločitev lastnika 20. 12. 2026): aplikacija ga ne ponastavi (to bi bilo pisanje v instrumentno
 * ploščo), ponudi le pojasnilo in iskanje uradnih navodil za izbrano vozilo – brez izmišljenih korakov po modelih.
 */
@Composable
private fun ServiceReminderCard() {
    val ctx = si.whitesmoke.obd.ui.LocalPlatform.current
    val car = si.whitesmoke.obd.ui.components.LocalVehicle.current
    val sl = si.whitesmoke.obd.i18n.Lang.current == si.whitesmoke.obd.i18n.AppLanguage.SL
    SectionCard {
        Text(stringResource(R.string.svc_title), fontWeight = FontWeight.Bold)
        Text(stringResource(R.string.svc_text), style = MaterialTheme.typography.bodySmall)
        OutlinedButton(onClick = { ctx.webSearch(serviceResetQuery(car?.make, car?.spec?.model, car?.year, sl)) }) {
            Text(stringResource(R.string.svc_search))
        }
    }
}

/** Iskalni niz za navodila (znamka, model, letnik – brez VIN). */
internal fun serviceResetQuery(make: String?, model: String?, year: Int?, slovenian: Boolean): String =
    (listOfNotNull(make, model, year?.toString()) + if (slovenian) listOf("ponastavitev servisnega opomnika") else listOf("service reminder reset"))
        .joinToString(" ")
