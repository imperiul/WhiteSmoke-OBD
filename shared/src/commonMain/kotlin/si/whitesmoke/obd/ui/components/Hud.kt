package si.whitesmoke.obd.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import si.whitesmoke.obd.AppServices
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.stringResource
import si.whitesmoke.obd.obd.pid.PidCatalog
import si.whitesmoke.obd.obd.pid.PidKeys
import si.whitesmoke.obd.ui.theme.Numerals

/**
 * Način HUD (FS-HUD-01; po zgledu Torque / Car Scanner): velika vrednost na črnem ozadju, po želji zrcaljena, da se
 * ponoči odseva v vetrobranskem steklu. Telefon položite pod steklo; med vožnjo se ga ne dotikajte.
 */
@Composable
fun HudDialog(app: AppServices, onDismiss: () -> Unit) {
    val supported by app.obd.supported.collectAsStateWithLifecycle()
    val unavailable by app.obd.unavailable.collectAsStateWithLifecycle()
    val choices = listOf(PidKeys.SPEED, PidKeys.RPM, 0x05, PidKeys.ADAPTER_VOLTAGE).filter { PidCatalog.available(it, supported, unavailable) }
    var picked by rememberSaveable { mutableStateOf(PidKeys.SPEED) }
    val key = if (picked in choices) picked else choices.firstOrNull() ?: PidKeys.ADAPTER_VOLTAGE
    var mirror by rememberSaveable { mutableStateOf(true) }
    DisposableEffect(key) {
        app.obd.setDemand("hud", setOf(key))
        onDispose { app.obd.setDemand("hud", emptySet()) }
    }
    val values by app.obd.values.collectAsStateWithLifecycle()
    val def = PidCatalog[key]
    val green = Color(0xFF39FF7A)
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize().background(Color.Black).clickable(onClick = onDismiss)) {
            Column(
                Modifier.fillMaxSize().graphicsLayer { scaleX = if (mirror) -1f else 1f },
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
            ) {
                Text(def?.let { Fmt.value(it, values[key]?.value) } ?: "–", color = green, fontSize = 180.sp, style = Numerals)
                Text(def?.unit ?: "", color = green, fontSize = 40.sp)
            }
            Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    choices.forEach { k ->
                        PidCatalog[k]?.let { d ->
                            FilterChip(selected = key == k, onClick = { picked = k }, label = { Text(d.unit.ifEmpty { d.name.get() }) },
                                colors = FilterChipDefaults.filterChipColors(labelColor = Color.Gray, selectedLabelColor = Color.Black, selectedContainerColor = green))
                        }
                    }
                    FilterChip(selected = mirror, onClick = { mirror = !mirror }, label = { Text(stringResource(R.string.hud_mirror)) },
                        colors = FilterChipDefaults.filterChipColors(labelColor = Color.Gray, selectedLabelColor = Color.Black, selectedContainerColor = green))
                }
                Text(stringResource(R.string.hud_hint), color = Color.Gray, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
            }
        }
    }
}
