package si.whitesmoke.obd.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import si.whitesmoke.obd.ui.components.Button
import androidx.compose.material3.MaterialTheme
import si.whitesmoke.obd.ui.components.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import si.whitesmoke.obd.R
import si.whitesmoke.obd.WhiteSmokeApp
import si.whitesmoke.obd.data.SavedDevice
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.obd.pid.PidKeys
import si.whitesmoke.obd.obd.transport.BleTransport
import si.whitesmoke.obd.obd.transport.BluetoothClassicTransport
import si.whitesmoke.obd.ui.components.Fmt
import si.whitesmoke.obd.ui.components.HighlightCard
import si.whitesmoke.obd.ui.components.KeyValue
import si.whitesmoke.obd.ui.components.Notice
import si.whitesmoke.obd.ui.components.NoticeKind
import si.whitesmoke.obd.ui.components.SectionCard

private fun btPermissions(): Array<String> =
    if (Build.VERSION.SDK_INT >= 31) arrayOf(Manifest.permission.BLUETOOTH_CONNECT, Manifest.permission.BLUETOOTH_SCAN)
    else arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)

private fun hasPermissions(ctx: Context) =
    btPermissions().all { ContextCompat.checkSelfPermission(ctx, it) == PackageManager.PERMISSION_GRANTED }

/** Povezava, diagnostika in pasivno branje napak (FS-POV, FS-DIA, FS-DTC). */
@SuppressLint("MissingPermission")
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun ConnectionScreen(app: WhiteSmokeApp) {
    val ctx = LocalContext.current
    val state by app.obd.state.collectAsStateWithLifecycle()
    val diag by app.obd.diagnostics.collectAsStateWithLifecycle()
    val log by app.obd.log.collectAsStateWithLifecycle()
    val settings by app.settings.settings.collectAsStateWithLifecycle()
    // živa diagnostika: med ogledom tega zaslona se berejo hitrost, vrtljaji in napetost (lahki ukazi)
    DisposableEffect(Unit) {
        app.obd.setDemand("connection", setOf(PidKeys.SPEED, PidKeys.RPM, PidKeys.ADAPTER_VOLTAGE))
        onDispose { app.obd.setDemand("connection", emptySet()) }
    }
    val btManager = ctx.getSystemService(BluetoothManager::class.java)
    val adapter = btManager?.adapter
    var picker by remember { mutableStateOf(false) }
    var permissionDenied by remember { mutableStateOf(false) }
    val vehicles by app.settings.vehicles.collectAsStateWithLifecycle()
    val activeId by app.settings.activeId.collectAsStateWithLifecycle()
    val active = vehicles.firstOrNull { it.id == activeId } ?: vehicles.first()

    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { res ->
        if (res.values.all { it }) { permissionDenied = false; picker = true } else permissionDenied = true
    }

    fun connectTo(d: SavedDevice) {
        val a = adapter ?: return
        // adapter si zapomni izbrano vozilo (vsako vozilo ima svojega)
        app.settings.updateVehicle(active.id) { it.copy(device = d) }
        val t = if (d.ble) BleTransport(ctx.applicationContext, a.getRemoteDevice(d.address), d.name)
        else BluetoothClassicTransport(a, d.address, d.name)
        app.obd.connect(t)
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        HighlightCard(stringResource(R.string.conn_title), si.whitesmoke.obd.ui.components.AppIcons.Bluetooth) {
            when (val s = state) {
                is ConnectionState.Connected -> Text(if (s.demo) stringResource(R.string.status_demo) else stringResource(R.string.status_connected, s.label), fontWeight = FontWeight.Bold)
                is ConnectionState.Connecting -> Text(stringResource(R.string.status_connecting, s.step))
                is ConnectionState.Failed -> Notice(s.message + "\n" + stringResource(R.string.conn_failed_hint), NoticeKind.WARN, stringResource(R.string.status_failed))
                ConnectionState.Disconnected -> Text(stringResource(R.string.status_disconnected))
            }
            when {
                adapter == null -> Text(stringResource(R.string.no_bluetooth))
                !adapter.isEnabled -> Text(stringResource(R.string.bluetooth_off))
            }
            if (permissionDenied) Notice(stringResource(R.string.permission_denied), NoticeKind.WARN)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(enabled = adapter != null, onClick = {
                    if (hasPermissions(ctx)) picker = true else permLauncher.launch(btPermissions())
                }) { Text(stringResource(R.string.choose_device)) }
                active.device?.let { d ->
                    if (state !is ConnectionState.Connected && adapter != null) OutlinedButton(onClick = {
                        if (hasPermissions(ctx)) connectTo(d) else permLauncher.launch(btPermissions())
                    }) { Text(stringResource(R.string.reconnect, d.name)) }
                }
                if (state is ConnectionState.Connected || state is ConnectionState.Connecting) {
                    OutlinedButton(onClick = { app.measurements.cancel(); app.measurements.setBrakeWatching(false); app.obd.disconnect() }) { Text(stringResource(R.string.disconnect)) }
                }
            }
            Text(stringResource(R.string.pairing_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        VehiclesCard(app, vehicles, active)

        Notice(stringResource(R.string.read_only_text), NoticeKind.INFO, stringResource(R.string.read_only_title))

        SectionCard(title = stringResource(R.string.diag_title)) {
            KeyValue(stringResource(R.string.diag_elm), diag.elmVersion ?: "–")
            KeyValue(stringResource(R.string.diag_protocol), diag.protocol ?: "–")
            KeyValue(stringResource(R.string.diag_avg), if (diag.avgResponseMs > 0) "${Fmt.num(diag.avgResponseMs, 0)} ms" else "–")
            KeyValue(stringResource(R.string.diag_ok), Fmt.num(diag.ok.toDouble(), 0))
            KeyValue(stringResource(R.string.diag_failed), Fmt.num(diag.failed.toDouble(), 0))
            KeyValue(stringResource(R.string.diag_supported), Fmt.num(diag.supportedCount.toDouble(), 0))
            KeyValue(stringResource(R.string.diag_speed_rate), if (diag.speedHz > 0) "${Fmt.num(diag.speedHz, 1)} Hz" else "–")
            KeyValue(stringResource(R.string.diag_profile), settings.profile.title.get())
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

    if (picker && adapter != null) {
        DevicePicker(ctx, adapter, onDismiss = { picker = false }) { d -> picker = false; connectTo(d) }
    }
}

@SuppressLint("MissingPermission")
@Composable
private fun DevicePicker(ctx: Context, adapter: android.bluetooth.BluetoothAdapter, onDismiss: () -> Unit, onPick: (SavedDevice) -> Unit) {
    val bonded = remember { runCatching { adapter.bondedDevices.toList() }.getOrDefault(emptyList()) }
    val found = remember { mutableStateListOf<BluetoothDevice>() }
    var scanning by remember { mutableStateOf(false) }
    val callback = remember {
        object : ScanCallback() {
            override fun onScanResult(callbackType: Int, result: ScanResult) {
                if (found.none { it.address == result.device.address } && bonded.none { it.address == result.device.address }) found += result.device
            }
        }
    }
    DisposableEffect(Unit) { onDispose { runCatching { adapter.bluetoothLeScanner?.stopScan(callback) } } }

    fun label(d: BluetoothDevice) = (runCatching { d.name }.getOrNull() ?: d.address)
    fun isBle(d: BluetoothDevice) = d.type == BluetoothDevice.DEVICE_TYPE_LE

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.close)) } },
        title = { Text(stringResource(R.string.choose_device)) },
        text = {
            LazyColumn(Modifier.heightIn(max = 440.dp)) {
                item { Text(stringResource(R.string.paired_devices), fontWeight = FontWeight.Bold) }
                if (bonded.isEmpty()) item { Text(stringResource(R.string.no_paired)) }
                items(bonded) { d ->
                    Column(Modifier.fillMaxWidth().clickable { onPick(SavedDevice(d.address, label(d), isBle(d))) }.padding(vertical = 10.dp)) {
                        Text(label(d), fontWeight = FontWeight.Bold)
                        Text("${d.address} · ${if (isBle(d)) "BLE" else "Bluetooth Classic (SPP)"}", style = MaterialTheme.typography.bodySmall)
                    }
                }
                item {
                    OutlinedButton(enabled = !scanning, onClick = {
                        scanning = true
                        runCatching { adapter.bluetoothLeScanner?.startScan(callback) }
                    }) { Text(stringResource(if (scanning) R.string.ble_scanning else R.string.ble_scan)) }
                }
                items(found) { d ->
                    Column(Modifier.fillMaxWidth().clickable { onPick(SavedDevice(d.address, label(d), true)) }.padding(vertical = 10.dp)) {
                        Text(label(d), fontWeight = FontWeight.Bold)
                        Text("${d.address} · BLE", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        },
    )
}
