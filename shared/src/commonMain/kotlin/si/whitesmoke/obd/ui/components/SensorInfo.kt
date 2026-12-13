package si.whitesmoke.obd.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.stringResource
import si.whitesmoke.obd.obd.pid.PidDef

/**
 * Gumb »i« pri senzorju (FS-SEN-04): poljudna razlaga, kaj meritev pomeni, zakaj je pomembna, običajne meje in
 * trenutna vrednost – za voznike brez tehničnega znanja.
 */
@Composable
fun SensorInfoButton(def: PidDef) {
    var open by remember { mutableStateOf(false) }
    IconButton(onClick = { open = true }) {
        Icon(Icons.Outlined.Info, stringResource(R.string.cd_explain, def.name.get()), tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    val app = LocalApp.current
    if (open && app != null) SensorDetailDialog(app, def) { open = false }
}
