package si.whitesmoke.obd.ui.screens

import si.whitesmoke.obd.ui.components.Basis
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import si.whitesmoke.obd.AppServices
import si.whitesmoke.obd.data.FuelType
import si.whitesmoke.obd.health.CarSystem
import si.whitesmoke.obd.health.Insight
import si.whitesmoke.obd.health.SystemOverview
import si.whitesmoke.obd.health.SystemStatus.Level
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.stringResource
import si.whitesmoke.obd.obd.dtc.DtcLibrary
import si.whitesmoke.obd.ui.components.Button
import si.whitesmoke.obd.ui.components.LocalVehicle
import si.whitesmoke.obd.ui.components.SectionCard
import si.whitesmoke.obd.ui.theme.LocalStatus

/**
 * Pregled po sistemih vozila (FS-HLT-07): motor, izpuh, hlajenje … z besedo o stanju. Dokler napake niso prebrane, to
 * jasno piše – »brez napak« se pokaže šele po branju. Dotik vrstice odpre Napake.
 */
@Composable
fun SystemsCard(app: AppServices, insights: List<Insight>, openCodes: () -> Unit) {
    val dtc by app.obd.dtc.collectAsStateWithLifecycle()
    val ecus by app.obd.ecuCodes.collectAsStateWithLifecycle()
    val toyota = rememberToyotaEnabled(app) && app.obd.canAddressEcus
    val electric = rememberFuel(app) == FuelType.ELECTRIC
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var reading by remember { mutableStateOf<String?>(null) }
    val make = app.obd.vehicle.value?.make ?: si.whitesmoke.obd.ui.components.LocalVehicle.current?.make
    val st = LocalStatus.current
    val systems = SystemOverview.build(insights, dtc, ecus, toyota, combustion = !electric)
    SectionCard(title = stringResource(R.string.sys_title)) {
        // gumb pred seznamom: dokler napake niso prebrane, je to prvo, kar uporabnik potrebuje
        Button(enabled = !busy, modifier = Modifier.fillMaxWidth(), onClick = {
            busy = true
            scope.launch {
                try {
                    si.whitesmoke.obd.health.FaultReader.all(app.obd, make, toyota) { reading = it.get() }
                } finally { busy = false; reading = null }
            }
        }) { Text(stringResource(if (busy) R.string.sys_reading else R.string.sys_read)) }
        reading?.let { Text(stringResource(R.string.ecux_reading, it), style = MaterialTheme.typography.bodySmall) }
        systems.forEachIndexed { i, s ->
            if (i > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            val (fg, bg, icon) = when (s.level) {
                Level.OK -> Triple(st.ok, st.okSoft, Icons.Filled.CheckCircle)
                Level.UNREAD -> Triple(st.muted, MaterialTheme.colorScheme.surfaceVariant, Icons.Filled.Info)
                Level.INFO -> Triple(st.info, st.infoSoft, Icons.Filled.Info)
                Level.WARN -> Triple(st.warn, st.warnSoft, Icons.Filled.Warning)
                Level.DANGER -> Triple(st.danger, st.dangerSoft, Icons.Filled.Warning)
            }
            val text = when {
                s.codes.isNotEmpty() -> s.codes.take(3).joinToString("\n") { it + " – " + DtcLibrary.explain(it.substringBefore('-'), app.obd.vehicle.value?.make).title.get() } +
                    if (s.codes.size > 3) "\n+ ${s.codes.size - 3}" else ""
                s.insight != null -> s.insight.title.get() + if (Basis.of(s.insight) == null) "" else " (" + stringResource(R.string.est_tag) + ")"
                s.level == Level.UNREAD -> stringResource(R.string.sys_unread)
                else -> stringResource(R.string.sys_no_faults)
            }
            Row(Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = openCodes).padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(36.dp).clip(MaterialTheme.shapes.medium).background(bg), contentAlignment = Alignment.Center) {
                    Icon(icon, null, tint = fg, modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(stringResource(label(s.system)), style = MaterialTheme.typography.titleSmall)
                    Text(text, style = MaterialTheme.typography.bodySmall, color = if (s.level == Level.OK || s.level == Level.UNREAD) MaterialTheme.colorScheme.onSurfaceVariant else fg)
                }
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

private fun label(s: CarSystem) = when (s) {
    CarSystem.ENGINE -> R.string.sys_engine
    CarSystem.EXHAUST -> R.string.sys_exhaust
    CarSystem.COOLING -> R.string.sys_cooling
    CarSystem.CHARGING -> R.string.sys_charging
    CarSystem.GEARBOX -> R.string.sys_gearbox
    CarSystem.HYBRID -> R.string.sys_hybrid
    CarSystem.BRAKES -> R.string.sys_brakes
    CarSystem.AIRBAGS -> R.string.sys_airbags
    CarSystem.BODY -> R.string.sys_body
}
