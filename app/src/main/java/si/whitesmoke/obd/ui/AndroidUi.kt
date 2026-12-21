package si.whitesmoke.obd.ui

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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import si.whitesmoke.obd.AppServices
import si.whitesmoke.obd.data.Backup
import si.whitesmoke.obd.data.SavedDevice
import si.whitesmoke.obd.data.Vehicle
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.stringResource
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.obd.transport.BleTransport
import si.whitesmoke.obd.obd.transport.BluetoothClassicTransport
import si.whitesmoke.obd.platform.PlatformUi
import si.whitesmoke.obd.ui.components.Button
import si.whitesmoke.obd.ui.components.Notice
import si.whitesmoke.obd.ui.components.NoticeKind
import si.whitesmoke.obd.ui.components.OutlinedButton

/** Deli vmesnika, ki so samo na Androidu: Bluetooth (Classic + BLE) in dovoljenja. */
object AndroidUi : PlatformUi {

    private fun btPermissions(): Array<String> =
        if (Build.VERSION.SDK_INT >= 31) arrayOf(Manifest.permission.BLUETOOTH_CONNECT, Manifest.permission.BLUETOOTH_SCAN)
        else arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)

    private fun hasPermissions(ctx: Context) =
        btPermissions().all { ContextCompat.checkSelfPermission(ctx, it) == PackageManager.PERMISSION_GRANTED }

    @SuppressLint("MissingPermission")
    @OptIn(ExperimentalLayoutApi::class)
    @Composable
    override fun AdapterControls(app: AppServices, active: Vehicle, extra: @Composable () -> Unit) {
        val ctx = LocalContext.current
        val state by app.obd.state.collectAsStateWithLifecycle()
        val btManager = ctx.getSystemService(BluetoothManager::class.java)
        val adapter = btManager?.adapter
        var picker by remember { mutableStateOf(false) }
        var permissionDenied by remember { mutableStateOf(false) }

        val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { res ->
            if (res.values.all { it }) { permissionDenied = false; picker = true } else permissionDenied = true
        }

        fun connectTo(d: SavedDevice) {
            val a = adapter ?: return
            // adapter si zapomni izbrano vozilo (vsako vozilo ima svojega)
            app.settings.updateVehicle(active.id) { it.copy(device = d) }
            fun open() = if (d.ble) BleTransport(ctx.applicationContext, a.getRemoteDevice(d.address), d.name)
            else BluetoothClassicTransport(a, d.address, d.name)
            app.obd.connect(open(), reopen = ::open)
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
            extra()
        }
        Text(stringResource(R.string.pairing_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

        if (picker && adapter != null) {
            DevicePicker(adapter, onDismiss = { picker = false }) { d -> picker = false; connectTo(d) }
        }
    }

    @Composable
    override fun rememberLocationRequest(onResult: () -> Unit): () -> Unit {
        val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { onResult() }
        return { launcher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)) }
    }

    /** Android 13+: ob prvi povezavi enkrat vpraša za obvestila (sistem ob zavrnitvi sam poskrbi, da se ne ponavlja). */
    @Composable
    override fun NotificationPermission(app: AppServices) {
        if (Build.VERSION.SDK_INT < 33) return
        val ctx = LocalContext.current
        val state by app.obd.state.collectAsStateWithLifecycle()
        val s by app.settings.settings.collectAsStateWithLifecycle()
        var asked by rememberSaveable { mutableStateOf(false) }
        val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
        LaunchedEffect(state is ConnectionState.Connected, s.keepRunning || s.alerts) {
            if (asked || state !is ConnectionState.Connected || !(s.keepRunning || s.alerts)) return@LaunchedEffect
            if (ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) return@LaunchedEffect
            asked = true
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    @Composable
    override fun rememberFileSaver(onDone: (Boolean) -> Unit): (String, String, ByteArray) -> Unit {
        val ctx = LocalContext.current
        val scope = rememberCoroutineScope()
        val pending = remember { arrayOfNulls<ByteArray>(1) }
        val launcher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
            val bytes = pending[0]; pending[0] = null
            if (uri != null && bytes != null) scope.launch {
                onDone(withContext(Dispatchers.IO) { runCatching { ctx.contentResolver.openOutputStream(uri, "wt")!!.use { it.write(bytes) } }.isSuccess })
            }
        }
        return { name, _, bytes -> pending[0] = bytes; if (runCatching { launcher.launch(name) }.isFailure) onDone(false) }
    }

    @Composable
    override fun rememberTextPicker(onText: (String?) -> Unit): () -> Unit {
        val ctx = LocalContext.current
        val scope = rememberCoroutineScope()
        val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) scope.launch { onText(withContext(Dispatchers.IO) { runCatching { readLimited(ctx, uri) }.getOrNull() }) }
        }
        // vrste datoteke ne omejujemo: upravljalniki datotek .json pogosto označijo kot neznano vrsto; vsebina se preveri
        return { if (runCatching { launcher.launch(arrayOf("*/*")) }.isFailure) onText(null) }
    }

    private fun readLimited(ctx: Context, uri: android.net.Uri): String? = ctx.contentResolver.openInputStream(uri)?.use { input ->
        val out = java.io.ByteArrayOutputStream()
        val buf = ByteArray(64 * 1024)
        while (true) {
            val n = input.read(buf)
            if (n < 0) break
            if (out.size() + n > Backup.MAX_CHARS) return null
            out.write(buf, 0, n)
        }
        out.toString("UTF-8")
    }
}

@SuppressLint("MissingPermission")
@Composable
private fun DevicePicker(adapter: android.bluetooth.BluetoothAdapter, onDismiss: () -> Unit, onPick: (SavedDevice) -> Unit) {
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
