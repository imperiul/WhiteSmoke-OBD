package si.whitesmoke.obd.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import si.whitesmoke.obd.AppServices
import si.whitesmoke.obd.data.FuelType
import si.whitesmoke.obd.data.Vehicle
import si.whitesmoke.obd.data.VehicleSpec
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.stringResource
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.ui.components.AppIcons
import si.whitesmoke.obd.ui.components.Button
import si.whitesmoke.obd.ui.components.Fmt
import si.whitesmoke.obd.ui.components.KeyValue
import si.whitesmoke.obd.ui.components.Notice
import si.whitesmoke.obd.ui.components.NoticeKind
import si.whitesmoke.obd.ui.components.OutlinedButton
import si.whitesmoke.obd.ui.components.SectionCard
import si.whitesmoke.obd.ui.components.SettingsCard

private sealed interface VehDialog {
    data object Add : VehDialog
    data class Rename(val v: Vehicle) : VehDialog
    data class Delete(val v: Vehicle) : VehDialog
    data class Spec(val v: Vehicle) : VehDialog
}

/** Profili vozil in prepoznano vozilo iz VIN (FS-VOZ-01…03). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VehiclesCard(app: AppServices, vehicles: List<Vehicle>, active: Vehicle) {
    val state by app.obd.state.collectAsStateWithLifecycle()
    val info by app.obd.vehicle.collectAsStateWithLifecycle()
    val ecu by app.obd.ecu.collectAsStateWithLifecycle()
    var dialog by remember { mutableStateOf<VehDialog?>(null) }
    val demo = (state as? ConnectionState.Connected)?.demo == true

    SettingsCard(stringResource(R.string.veh_profiles), AppIcons.Tune) {
        Text(stringResource(R.string.veh_profiles_hint), style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        vehicles.forEach { v ->
            Row(
                Modifier.fillMaxWidth().clickable(role = Role.RadioButton) { app.settings.selectVehicle(v.id) }.padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RadioButton(selected = v.id == active.id, onClick = null)
                Column(Modifier.padding(start = 8.dp)) {
                    Text(v.name + if (v.id == active.id) " · " + stringResource(R.string.veh_active) else "", fontWeight = FontWeight.Bold)
                    val sub = listOfNotNull(v.make, v.spec?.model, v.year?.toString(), v.device?.name).joinToString(" · ")
                    if (sub.isNotEmpty()) Text(sub, style = MaterialTheme.typography.bodySmall)
                    v.spec?.let { sp -> specSummary(sp).takeIf { it.isNotEmpty() }?.let { Text(it, style = MaterialTheme.typography.bodySmall) } }
                    if (v.id == active.id) Text(
                        v.spec?.takeIf { it.hasEngineData }?.let { stringResource(R.string.veh_basis_data, sourceName(it.source)) }
                            ?: stringResource(R.string.veh_basis_est),
                        style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary,
                    )
                    v.vin?.let { Text(it, style = MaterialTheme.typography.labelSmall, fontFamily = FontFamily.Monospace) }
                }
            }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { dialog = VehDialog.Spec(active) }) { Text(stringResource(R.string.veh_spec)) }
            OutlinedButton(onClick = { dialog = VehDialog.Add }) { Text(stringResource(R.string.veh_add)) }
            OutlinedButton(onClick = { dialog = VehDialog.Rename(active) }) { Text(stringResource(R.string.veh_rename)) }
            OutlinedButton(enabled = vehicles.size > 1, onClick = { dialog = VehDialog.Delete(active) }) { Text(stringResource(R.string.veh_delete)) }
        }
    }

    SectionCard(title = stringResource(R.string.veh_title)) {
        val i = info
        when {
            i != null -> {
                KeyValue(stringResource(R.string.veh_vin), i.vin)
                KeyValue(stringResource(R.string.veh_make), i.make ?: stringResource(R.string.veh_make_unknown))
                KeyValue(stringResource(R.string.veh_year), i.modelYear?.toString() ?: "–")
                KeyValue(stringResource(R.string.veh_country), i.country?.get() ?: "–")
                if (demo) Text(stringResource(R.string.veh_demo_vin), style = MaterialTheme.typography.bodySmall)
                else if (active.vin != i.vin && vehicles.none { it.vin == i.vin }) {
                    Notice(stringResource(R.string.veh_other_vin), NoticeKind.INFO)
                    Button(onClick = { app.settings.addVehicle(name = i.make, vin = i.vin, make = i.make, year = i.modelYear) }) {
                        Text(stringResource(R.string.veh_add_from_vin))
                    }
                }
            }
            state is ConnectionState.Connected -> Text(stringResource(R.string.veh_no_vin))
            else -> Text(stringResource(R.string.veh_not_connected), style = MaterialTheme.typography.bodySmall)
        }
        // podatki o krmilniku motorja (Mode 09, FS-VOZ-08)
        ecu?.takeIf { !it.isEmpty }?.let { e ->
            Text(stringResource(R.string.ecu_title), fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 6.dp))
            e.ecuName?.let { KeyValue(stringResource(R.string.ecu_name), it) }
            e.calibrationIds.forEach { KeyValue(stringResource(R.string.ecu_cal), it) }
            e.cvns.forEach { KeyValue(stringResource(R.string.ecu_cvn), it) }
            Text(stringResource(R.string.ecu_help), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }

    when (val d = dialog) {
        VehDialog.Add -> NameDialog("", onDismiss = { dialog = null }) { app.settings.addVehicle(name = it); dialog = null }
        is VehDialog.Rename -> NameDialog(d.v.name, onDismiss = { dialog = null }) { name ->
            if (name.isNotBlank()) app.settings.updateVehicle(d.v.id) { it.copy(name = name.trim()) }
            dialog = null
        }
        is VehDialog.Delete -> AlertDialog(
            onDismissRequest = { dialog = null },
            title = { Text(stringResource(R.string.veh_delete)) },
            text = { Text(stringResource(R.string.veh_delete_confirm, d.v.name)) },
            confirmButton = { TextButton(onClick = { app.settings.deleteVehicle(d.v.id); dialog = null }) { Text(stringResource(R.string.veh_delete)) } },
            dismissButton = { TextButton(onClick = { dialog = null }) { Text(stringResource(R.string.cancel)) } },
        )
        is VehDialog.Spec -> VehicleSpecDialog(d.v, onDismiss = { dialog = null },
            reported = if (d.v.id == app.settings.activeVehicle.id) app.obd.engine.value.let { FuelType.reported(it.fuelCode, it.diesel) } else FuelType.UNKNOWN) { nv ->
            app.settings.updateVehicle(nv.id) { nv }
            dialog = null
        }
        null -> Unit
    }
}

/** Kratek povzetek podatkov motorja, npr. »dizel · 2,0 L · turbo«. */
private fun specSummary(s: VehicleSpec): String = listOfNotNull(
    s.fuel.takeIf { it != FuelType.UNKNOWN }?.label?.get(),
    s.displacementL?.let { Fmt.num(it, 1) + " L" },
    s.powerKw?.let { Fmt.num(it, 0) + " kW" },
    when (s.turbo) { true -> "turbo"; else -> null },
).joinToString(" · ")

@Composable
private fun NameDialog(initial: String, onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var name by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.veh_name)) },
        text = {
            OutlinedTextField(value = name, onValueChange = { name = it.take(40) }, singleLine = true,
                label = { Text(stringResource(R.string.veh_name)) })
        },
        confirmButton = { TextButton(onClick = { onSave(name) }) { Text(stringResource(R.string.save)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

@Composable
private fun sourceName(src: String?): String = stringResource(
    when (src) {
        "rdw" -> R.string.veh_src_rdw
        "epa" -> R.string.veh_src_epa
        "vpic" -> R.string.veh_src_vpic
        "ai" -> R.string.veh_src_ai
        "car" -> R.string.veh_src_car
        else -> R.string.veh_src_manual
    }
)
