package si.whitesmoke.obd.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import si.whitesmoke.obd.i18n.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.obd.LiveValue
import si.whitesmoke.obd.obd.pid.PidDef
import si.whitesmoke.obd.obd.pid.PlainExplain

/**
 * Gumb »i« pri senzorju (FS-SEN-04): poljudna razlaga, kaj meritev pomeni, zakaj je pomembna, običajne meje in
 * trenutna vrednost – za voznike brez tehničnega znanja.
 */
@Composable
fun SensorInfoButton(def: PidDef, live: LiveValue?) {
    var open by remember { mutableStateOf(false) }
    IconButton(onClick = { open = true }) {
        Icon(androidx.compose.material.icons.Icons.Outlined.Info, stringResource(R.string.cd_explain, def.name.get()), tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    if (open) SensorInfoDialog(def, live) { open = false }
}

@Composable
fun SensorInfoDialog(def: PidDef, live: LiveValue?, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.close)) } },
        title = { Text(def.name.get()) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                val plain = PlainExplain.plain(def.key)
                Label(stringResource(R.string.info_what))
                Text(plain?.get() ?: def.description.get(), style = MaterialTheme.typography.bodyMedium)
                if (plain != null) {
                    Label(stringResource(R.string.info_technical))
                    Text(def.description.get(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Label(stringResource(R.string.info_why))
                Text(PlainExplain.why(def.category).get(), style = MaterialTheme.typography.bodyMedium)
                Label(stringResource(R.string.info_now))
                Text(if (live != null) "${Fmt.value(def, live.value)} ${def.unit}".trim() else stringResource(R.string.no_value_yet),
                    style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                TypicalRow(def, live?.value)
                Text(stringResource(R.string.info_group, def.category.label.get(), def.command),
                    style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
    )
}

@Composable
private fun Label(text: String) =
    Text(text, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
