package si.whitesmoke.obd.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import si.whitesmoke.obd.AppServices
import si.whitesmoke.obd.data.Backup
import si.whitesmoke.obd.i18n.Lang
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.string
import si.whitesmoke.obd.i18n.stringResource
import si.whitesmoke.obd.platform.currentTimeMillis
import si.whitesmoke.obd.service.Days
import si.whitesmoke.obd.ui.components.AppIcons
import si.whitesmoke.obd.ui.components.Button
import si.whitesmoke.obd.ui.components.OutlinedButton
import si.whitesmoke.obd.ui.components.SettingsCard

/** Varnostna kopija (FS-KOP-01): datoteko shrani in izbere uporabnik; obnovitev zamenja vse podatke, zato jo mora potrditi. */
@Composable
internal fun BackupCard(app: AppServices) {
    var found by remember { mutableStateOf<Backup.Content?>(null) }
    val save = app.ui.rememberFileSaver { ok -> app.platform.toast(string(if (ok) R.string.file_saved else R.string.file_failed)) }
    val open = app.ui.rememberTextPicker { text ->
        val c = text?.let { Backup.read(it) }
        if (c == null) app.platform.toast(string(R.string.bak_bad)) else found = c
    }
    SettingsCard(stringResource(R.string.bak_title), AppIcons.Home) {
        Text(stringResource(R.string.bak_text), style = MaterialTheme.typography.bodySmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                val now = currentTimeMillis()
                val (y, m, d) = Days.ymd(Days.of(now))
                val name = "whitesmoke-backup-$y-${m.toString().padStart(2, '0')}-${d.toString().padStart(2, '0')}.json"
                save(name, "application/json", app.settings.backup(app.platform.versionName, now).encodeToByteArray())
            }) { Text(stringResource(R.string.bak_save)) }
            OutlinedButton(onClick = open) { Text(stringResource(R.string.bak_restore)) }
        }
    }
    found?.let { c ->
        AlertDialog(
            onDismissRequest = { found = null },
            title = { Text(stringResource(R.string.bak_confirm_title)) },
            text = { Text(stringResource(R.string.bak_confirm, Days.text(Days.of(c.createdMs), Lang.current), c.vehicleIds.size)) },
            confirmButton = {
                TextButton(onClick = {
                    // med obnovitvijo ne sme teči vožnja, ki bi pisala v stare podatke
                    app.measurements.cancel(); app.measurements.setBrakeWatching(false); app.obd.disconnect()
                    app.settings.restore(c)
                    val s = app.settings.settings.value
                    app.obd.profile = s.profile
                    Lang.current = s.language
                    found = null
                    app.platform.toast(string(R.string.bak_done))
                }) { Text(stringResource(R.string.bak_confirm_yes)) }
            },
            dismissButton = { TextButton(onClick = { found = null }) { Text(stringResource(R.string.cancel)) } },
        )
    }
}
