package si.whitesmoke.obd.ios

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.MutableStateFlow
import platform.CoreBluetooth.CBManagerStatePoweredOff
import platform.CoreBluetooth.CBManagerStateUnauthorized
import platform.CoreBluetooth.CBManagerStateUnsupported
import si.whitesmoke.obd.AppServices
import si.whitesmoke.obd.data.SavedDevice
import si.whitesmoke.obd.data.Vehicle
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.stringResource
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.obd.transport.ObdTransport
import si.whitesmoke.obd.platform.PlatformUi
import si.whitesmoke.obd.ui.components.Button
import si.whitesmoke.obd.ui.components.Notice
import si.whitesmoke.obd.ui.components.NoticeKind
import si.whitesmoke.obd.ui.components.OutlinedButton

/**
 * Deli vmesnika, ki so samo na iPhonu: adapterji BLE (CoreBluetooth) in Wi-Fi (TCP). Klasičnega Bluetootha (SPP)
 * iPhone aplikacijam ne dovoli – to piše tudi na zaslonu.
 */
class IosUi(private val location: IosLocation) : PlatformUi {

    /** ali je uporabnik že uporabil Bluetooth (šele takrat se ustvari CoreBluetooth in iPhone vpraša za dovoljenje) */
    private val bleUsed = MutableStateFlow(false)

    private fun transportFor(d: SavedDevice): ObdTransport? {
        if (d.address.startsWith(WifiTransport.PREFIX)) {
            val (host, port) = parseWifi(d.address.removePrefix(WifiTransport.PREFIX)) ?: return null
            return WifiTransport(host, port)
        }
        bleUsed.value = true
        val p = bleCentral.peripheral(d.address) ?: return null
        return IosBleTransport(p, d.name)
    }

    private fun parseWifi(s: String): Pair<String, Int>? {
        val host = s.substringBeforeLast(':').trim()
        val port = s.substringAfterLast(':').trim().toIntOrNull() ?: return null
        if (host.isEmpty() || port !in 1..65535) return null
        if (!Regex("""\d{1,3}(\.\d{1,3}){3}""").matches(host)) return null
        return host to port
    }

    @OptIn(ExperimentalLayoutApi::class)
    @Composable
    override fun AdapterControls(app: AppServices, active: Vehicle, extra: @Composable () -> Unit) {
        val state by app.obd.state.collectAsStateWithLifecycle()
        val used by bleUsed.collectAsState()
        var picker by remember { mutableStateOf(false) }
        var wifiError by remember { mutableStateOf(false) }
        val saved = active.device
        val savedWifi = saved?.address?.takeIf { it.startsWith(WifiTransport.PREFIX) }?.let { parseWifi(it.removePrefix(WifiTransport.PREFIX)) }
        var host by remember(active.id) { mutableStateOf(savedWifi?.first ?: WifiTransport.DEFAULT_HOST) }
        var port by remember(active.id) { mutableStateOf((savedWifi?.second ?: WifiTransport.DEFAULT_PORT).toString()) }
        val busy = state is ConnectionState.Connected || state is ConnectionState.Connecting

        fun connectTo(d: SavedDevice) {
            val t = transportFor(d) ?: return
            // adapter si zapomni izbrano vozilo (vsako vozilo ima svojega)
            app.settings.updateVehicle(active.id) { it.copy(device = d) }
            app.obd.connect(t, reopen = { transportFor(d) })
        }

        Notice(stringResource(R.string.ios_adapter_note), NoticeKind.INFO)
        if (used) {
            val bt by bleCentral.state.collectAsState()
            when (bt) {
                CBManagerStatePoweredOff -> Text(stringResource(R.string.bluetooth_off))
                CBManagerStateUnauthorized -> Notice(stringResource(R.string.permission_denied), NoticeKind.WARN)
                CBManagerStateUnsupported -> Text(stringResource(R.string.no_bluetooth))
            }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { bleUsed.value = true; picker = true; bleCentral.startScan() }) { Text(stringResource(R.string.ble_scan)) }
            if (saved != null && !busy) OutlinedButton(onClick = { connectTo(saved) }) { Text(stringResource(R.string.reconnect, saved.name)) }
            extra()
        }

        // adapter Wi-Fi: naslov in vrata (privzeto 192.168.0.10:35000)
        Text(stringResource(R.string.wifi_title), fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = host, onValueChange = { host = it.take(40); wifiError = false }, singleLine = true,
                label = { Text(stringResource(R.string.wifi_host)) }, modifier = Modifier.weight(2f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )
            OutlinedTextField(
                value = port, onValueChange = { port = it.filter(Char::isDigit).take(5); wifiError = false }, singleLine = true,
                label = { Text(stringResource(R.string.wifi_port)) }, modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )
        }
        if (wifiError) Notice(stringResource(R.string.wifi_bad_address), NoticeKind.WARN)
        OutlinedButton(enabled = !busy, onClick = {
            val p = parseWifi("$host:$port")
            if (p == null) wifiError = true
            else connectTo(SavedDevice(WifiTransport.PREFIX + p.first + ":" + p.second, "Wi-Fi ${p.first}:${p.second}", false))
        }) { Text(stringResource(R.string.wifi_connect)) }
        Text(stringResource(R.string.ios_pairing_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

        if (picker) {
            BlePicker(onDismiss = { picker = false }) { d -> picker = false; connectTo(d) }
        }
    }

    @Composable
    override fun rememberLocationRequest(onResult: () -> Unit): () -> Unit = remember(onResult) { { location.request(onResult) } }

    @Composable
    override fun NotificationPermission(app: AppServices) {
        val state by app.obd.state.collectAsStateWithLifecycle()
        val s by app.settings.settings.collectAsStateWithLifecycle()
        LaunchedEffect(state is ConnectionState.Connected, s.alerts) { if (state is ConnectionState.Connected && s.alerts) IosNotifications.request() }
    }

    /** iPhone datoteko shrani prek okna za deljenje (»Shrani v Datoteke«). */
    @Composable
    override fun rememberFileSaver(onDone: (Boolean) -> Unit): (String, String, ByteArray) -> Unit =
        { name, _, bytes -> if (!shareBytes(name, bytes, onDone)) onDone(false) }

    @Composable
    override fun rememberTextPicker(onText: (String?) -> Unit): () -> Unit = { TextPicker.open(onText) }
}

@Composable
private fun BlePicker(onDismiss: () -> Unit, onPick: (SavedDevice) -> Unit) {
    val found by bleCentral.found.collectAsState()
    val scanning by bleCentral.scanning.collectAsState()
    DisposableEffect(Unit) { onDispose { bleCentral.stopScan() } }
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.close)) } },
        title = { Text(stringResource(R.string.ble_scan)) },
        text = {
            LazyColumn(Modifier.heightIn(max = 440.dp)) {
                if (scanning) item { Text(stringResource(R.string.ble_scanning), style = MaterialTheme.typography.bodySmall) }
                if (found.isEmpty()) item { Text(stringResource(R.string.ble_none), modifier = Modifier.padding(vertical = 8.dp)) }
                items(found) { d ->
                    Column(Modifier.fillMaxWidth().clickable { onPick(SavedDevice(d.id, d.name, true)) }.padding(vertical = 10.dp)) {
                        Text(d.name, fontWeight = FontWeight.Bold)
                        Text("BLE · " + d.id.take(8), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        },
    )
}
