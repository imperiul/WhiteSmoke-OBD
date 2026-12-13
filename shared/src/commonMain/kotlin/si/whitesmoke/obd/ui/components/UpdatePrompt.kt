package si.whitesmoke.obd.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import si.whitesmoke.obd.AppServices
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.stringResource
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.ui.screens.Toggle
import si.whitesmoke.obd.update.UpdateState

/**
 * Ponudba nove različice (FS-POS-02). Samodejno se pokaže le, ko aplikacija ni povezana z vozilom, da okno ne prekrije
 * podatkov med vožnjo; [manual] (Nastavitve → Preveri zdaj) ga pokaže vedno.
 */
@Composable
fun UpdatePrompt(app: AppServices, manual: Boolean) {
    val settings by app.settings.settings.collectAsStateWithLifecycle()
    val connection by app.obd.state.collectAsStateWithLifecycle()
    val prompt by app.updates.prompt.collectAsStateWithLifecycle()
    val state by app.updates.state.collectAsStateWithLifecycle()
    LaunchedEffect(settings.updateCheck) { app.updates.autoCheck(settings.updateCheck) }

    val s = state as? UpdateState.Found ?: return
    val idle = connection is ConnectionState.Disconnected || connection is ConnectionState.Failed
    if (!prompt || !(manual || idle || s !is UpdateState.Available)) return
    val u = s.update
    AlertDialog(
        // med prenosom dotik ob oknu ne sme nehote prekiniti prenosa
        onDismissRequest = { if (s !is UpdateState.Downloading) app.updates.later() },
        icon = { Icon(Icons.Filled.Refresh, null, tint = MaterialTheme.colorScheme.primary) },
        title = { Text(stringResource(R.string.upd_title, u.version)) },
        text = {
            Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                when (s) {
                    is UpdateState.Downloading -> {
                        Text(stringResource(R.string.upd_downloading, s.percent.toString()))
                        LinearProgressIndicator(progress = { s.percent / 100f }, modifier = Modifier.fillMaxWidth())
                    }
                    is UpdateState.Ready -> Text(stringResource(R.string.upd_ready))
                    is UpdateState.Failed -> Notice(stringResource(if (s.genuine) R.string.upd_failed else R.string.upd_bad), NoticeKind.WARN)
                    is UpdateState.Available -> {
                        val f = u.file
                        Text(
                            if (f != null) stringResource(R.string.upd_text, app.platform.versionName.substringBefore('-'), ((f.size + 999_999) / 1_000_000).toString())
                            else stringResource(R.string.upd_text_page, app.platform.versionName.substringBefore('-')),
                        )
                        if (u.notes.isNotEmpty()) {
                            Text(stringResource(R.string.upd_notes), fontWeight = FontWeight.Bold)
                            Text(u.notes, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        },
        confirmButton = {
            when {
                u.file == null -> Button(onClick = { app.updates.later(); app.platform.openUrl(u.page) }) { Text(stringResource(R.string.upd_page)) }
                s is UpdateState.Available -> Button(onClick = { app.updates.download() }) { Text(stringResource(R.string.upd_yes)) }
                s is UpdateState.Failed -> Button(onClick = { app.updates.download() }) { Text(stringResource(R.string.upd_retry)) }
                s is UpdateState.Ready -> Button(onClick = { app.updates.install() }) { Text(stringResource(R.string.upd_install)) }
            }
        },
        dismissButton = {
            TextButton(onClick = { app.updates.later() }) { Text(stringResource(if (s is UpdateState.Downloading) R.string.cancel else R.string.later)) }
        },
    )
}

/** Nastavitve → Posodobitve (FS-POS-03): vklop samodejnega preverjanja in preverjanje na zahtevo. */
@Composable
fun UpdateSettings(app: AppServices) {
    val settings by app.settings.settings.collectAsStateWithLifecycle()
    val state by app.updates.state.collectAsStateWithLifecycle()
    SettingsCard(stringResource(R.string.upd_card), Icons.Filled.Refresh) {
        Toggle(settings.updateCheck, stringResource(R.string.upd_setting), stringResource(R.string.upd_setting_text)) { on ->
            app.settings.update { it.copy(updateCheck = on) }
        }
        OutlinedButton(onClick = { app.updates.checkNow() }, enabled = state !is UpdateState.Checking) {
            Text(stringResource(if (state is UpdateState.Checking) R.string.upd_checking else R.string.upd_check))
        }
        when (val s = state) {
            UpdateState.Latest -> Text(stringResource(R.string.upd_latest), style = MaterialTheme.typography.bodySmall)
            UpdateState.CheckFailed -> Notice(stringResource(R.string.upd_check_failed), NoticeKind.WARN)
            is UpdateState.Found -> Text(stringResource(R.string.upd_title, s.update.version), fontWeight = FontWeight.Bold)
            else -> {}
        }
    }
}
