@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class, kotlinx.cinterop.BetaInteropApi::class)

package si.whitesmoke.obd.ios

import si.whitesmoke.obd.i18n.tr
import kotlinx.cinterop.ObjCSignatureOverride
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withTimeout
import platform.CoreBluetooth.CBAdvertisementDataLocalNameKey
import platform.CoreBluetooth.CBCentralManager
import platform.CoreBluetooth.CBCentralManagerDelegateProtocol
import platform.CoreBluetooth.CBCharacteristic
import platform.CoreBluetooth.CBCharacteristicPropertyIndicate
import platform.CoreBluetooth.CBCharacteristicPropertyNotify
import platform.CoreBluetooth.CBCharacteristicPropertyWrite
import platform.CoreBluetooth.CBCharacteristicPropertyWriteWithoutResponse
import platform.CoreBluetooth.CBCharacteristicWriteWithResponse
import platform.CoreBluetooth.CBCharacteristicWriteWithoutResponse
import platform.CoreBluetooth.CBManagerStatePoweredOn
import platform.CoreBluetooth.CBManagerStateUnknown
import platform.CoreBluetooth.CBPeripheral
import platform.CoreBluetooth.CBPeripheralDelegateProtocol
import platform.CoreBluetooth.CBService
import platform.CoreBluetooth.CBUUID
import platform.Foundation.NSData
import platform.Foundation.NSError
import platform.Foundation.NSNumber
import platform.Foundation.NSUUID
import platform.Foundation.create
import platform.darwin.NSObject
import platform.posix.memcpy
import si.whitesmoke.obd.obd.transport.ChannelTransport
import si.whitesmoke.obd.obd.transport.ObdIoException

/** Najdena naprava BLE (oznaka = identifikator, ki ga iPhone dodeli napravi). */
data class BleDevice(val id: String, val name: String)

/** Pretvorbe med bajti Kotlina in NSData. */
internal fun ByteArray.toNSData(): NSData =
    if (isEmpty()) NSData() else usePinned { NSData.create(bytes = it.addressOf(0), length = size.toULong()) }

internal fun NSData.toByteArray(): ByteArray {
    val n = length.toInt()
    val out = ByteArray(n)
    if (n > 0) out.usePinned { memcpy(it.addressOf(0), bytes, length) }
    return out
}

/**
 * Bluetooth LE na iPhonu (CoreBluetooth). Ustvari se šele, ko uporabnik prvič išče ali poveže adapter BLE –
 * takrat iPhone vpraša za dovoljenje za Bluetooth.
 */
class BleCentral : NSObject(), CBCentralManagerDelegateProtocol {
    private val manager = CBCentralManager(delegate = this, queue = null)
    private val _state = MutableStateFlow(CBManagerStateUnknown)
    /** stanje Bluetootha (CBManagerState…) */
    val state: StateFlow<Long> = _state.asStateFlow()
    private val _found = MutableStateFlow<List<BleDevice>>(emptyList())
    val found: StateFlow<List<BleDevice>> = _found.asStateFlow()
    private val _scanning = MutableStateFlow(false)
    val scanning: StateFlow<Boolean> = _scanning.asStateFlow()

    private val peripherals = HashMap<String, CBPeripheral>()
    private var poweredOn = CompletableDeferred<Unit>()
    private val connectWaiters = HashMap<String, CompletableDeferred<Unit>>()
    private val disconnectListeners = HashMap<String, (String) -> Unit>()

    override fun centralManagerDidUpdateState(central: CBCentralManager) {
        _state.value = central.state
        if (central.state == CBManagerStatePoweredOn) {
            if (!poweredOn.isCompleted) poweredOn.complete(Unit)
            if (_scanning.value) startScanNow()
        } else if (poweredOn.isCompleted) {
            poweredOn = CompletableDeferred()
        }
    }

    suspend fun awaitPoweredOn() {
        if (manager.state == CBManagerStatePoweredOn) return
        try {
            withTimeout(8_000) { poweredOn.await() }
        } catch (e: Exception) {
            throw ObdIoException(tr("Bluetooth ni vklopljen ali ni dovoljen.", "Bluetooth is off or not allowed."), e)
        }
    }

    fun startScan() {
        _found.value = emptyList()
        _scanning.value = true
        if (manager.state == CBManagerStatePoweredOn) startScanNow()
    }

    private fun startScanNow() {
        // vse naprave BLE; poceni adapterji pogosto ne oglašujejo storitve, zato brez filtra
        manager.scanForPeripheralsWithServices(null, options = null)
    }

    fun stopScan() {
        _scanning.value = false
        if (manager.state == CBManagerStatePoweredOn) manager.stopScan()
    }

    override fun centralManager(central: CBCentralManager, didDiscoverPeripheral: CBPeripheral, advertisementData: Map<Any?, *>, RSSI: NSNumber) {
        val id = didDiscoverPeripheral.identifier.UUIDString
        val name = didDiscoverPeripheral.name ?: advertisementData[CBAdvertisementDataLocalNameKey] as? String ?: return
        peripherals[id] = didDiscoverPeripheral
        if (_found.value.none { it.id == id }) _found.value = _found.value + BleDevice(id, name)
    }

    /** Naprava po identifikatorju (tudi shranjena iz prejšnjih povezav). */
    fun peripheral(id: String): CBPeripheral? {
        peripherals[id]?.let { return it }
        val uuid = NSUUID(uUIDString = id)
        val p = manager.retrievePeripheralsWithIdentifiers(listOf(uuid)).firstOrNull() as? CBPeripheral ?: return null
        peripherals[id] = p
        return p
    }

    suspend fun connect(p: CBPeripheral, onDisconnect: (String) -> Unit) {
        val id = p.identifier.UUIDString
        val waiter = CompletableDeferred<Unit>()
        connectWaiters[id] = waiter
        disconnectListeners[id] = onDisconnect
        manager.connectPeripheral(p, options = null)
        try {
            withTimeout(15_000) { waiter.await() }
        } catch (e: Exception) {
            manager.cancelPeripheralConnection(p)
            throw if (e is ObdIoException) e else ObdIoException(tr("Adapter BLE se ni odzval.", "The BLE adapter did not respond."), e)
        } finally {
            connectWaiters.remove(id)
        }
    }

    fun disconnect(p: CBPeripheral) {
        disconnectListeners.remove(p.identifier.UUIDString)
        manager.cancelPeripheralConnection(p)
    }

    override fun centralManager(central: CBCentralManager, didConnectPeripheral: CBPeripheral) {
        connectWaiters[didConnectPeripheral.identifier.UUIDString]?.complete(Unit)
    }

    @ObjCSignatureOverride
    override fun centralManager(central: CBCentralManager, didFailToConnectPeripheral: CBPeripheral, error: NSError?) {
        connectWaiters[didFailToConnectPeripheral.identifier.UUIDString]
            ?.completeExceptionally(ObdIoException(tr("Povezava BLE ni uspela: ", "BLE connection failed: ") + (error?.localizedDescription ?: "")))
    }

    @ObjCSignatureOverride
    override fun centralManager(central: CBCentralManager, didDisconnectPeripheral: CBPeripheral, error: NSError?) {
        val id = didDisconnectPeripheral.identifier.UUIDString
        disconnectListeners.remove(id)?.invoke(error?.localizedDescription ?: "")
    }
}

/** En primerek za celo aplikacijo (ustvari se ob prvi uporabi). */
val bleCentral: BleCentral by lazy { BleCentral() }

/**
 * Prenos BLE za adapterje "BLE 4.0" na iPhonu (enako kot BleTransport na Androidu): poišče par značilnosti –
 * eno za obvestila (prejem) in eno za pisanje (pošiljanje); prednost imajo storitve FFF0, FFE0 in 18F0.
 */
class IosBleTransport(private val peripheral: CBPeripheral, override val label: String) : ChannelTransport() {
    private val ready = CompletableDeferred<Unit>()
    private val writeAck = Channel<Int>(Channel.CONFLATED)
    private var writeChar: CBCharacteristic? = null
    private var notifyChar: CBCharacteristic? = null
    private var pendingServices = 0
    private val delegate = Delegate(this)

    override suspend fun open() {
        bleCentral.awaitPoweredOn()
        peripheral.delegate = delegate
        bleCentral.connect(peripheral) { reason -> lost("Povezava BLE je prekinjena. $reason") }
        peripheral.discoverServices(null)
        try {
            withTimeout(15_000) { ready.await() }
        } catch (e: Exception) {
            close()
            throw if (e is ObdIoException) e else ObdIoException(tr("Adapter BLE se ni odzval.", "The BLE adapter did not respond."), e)
        }
    }

    override suspend fun write(bytes: ByteArray) {
        val c = writeChar ?: throw ObdIoException(tr("Ni BLE značilnosti za pisanje.", "No writable BLE characteristic."))
        val withResponse = (c.properties and CBCharacteristicPropertyWriteWithoutResponse) == 0uL
        val type = if (withResponse) CBCharacteristicWriteWithResponse else CBCharacteristicWriteWithoutResponse
        for (part in bytes.toList().chunked(20)) {
            peripheral.writeValue(part.toByteArray().toNSData(), forCharacteristic = c, type = type)
            if (withResponse) runCatching { withTimeout(1_000) { writeAck.receive() } }
        }
    }

    override fun close() {
        runCatching {
            notifyChar?.let { peripheral.setNotifyValue(false, forCharacteristic = it) }
            bleCentral.disconnect(peripheral)
        }
        closeInbound()
    }

    private fun lost(message: String) {
        val e = ObdIoException(message)
        if (!ready.isCompleted) ready.completeExceptionally(e)
        closeInbound(e)
    }

    private fun servicesDiscovered(error: NSError?) {
        val services = peripheral.services?.filterIsInstance<CBService>().orEmpty()
        if (error != null || services.isEmpty()) {
            ready.completeExceptionally(ObdIoException(tr("Naprava nima znane BLE storitve za ELM327.", "The device has no known BLE service for ELM327.")))
            return
        }
        pendingServices = services.size
        services.forEach { peripheral.discoverCharacteristics(null, forService = it) }
    }

    private fun characteristicsDiscovered() {
        if (--pendingServices > 0) return
        val services = peripheral.services?.filterIsInstance<CBService>().orEmpty()
            .sortedByDescending { s -> PREFERRED.any { it == s.UUID.UUIDString.uppercase() } }
        for (s in services) {
            val chars = s.characteristics?.filterIsInstance<CBCharacteristic>().orEmpty()
            val notify = chars.firstOrNull { (it.properties and (CBCharacteristicPropertyNotify or CBCharacteristicPropertyIndicate)) != 0uL } ?: continue
            val write = chars.firstOrNull { (it.properties and (CBCharacteristicPropertyWrite or CBCharacteristicPropertyWriteWithoutResponse)) != 0uL } ?: continue
            writeChar = write
            notifyChar = notify
            peripheral.setNotifyValue(true, forCharacteristic = notify)
            return
        }
        ready.completeExceptionally(ObdIoException(tr("Naprava nima znane BLE storitve za ELM327.", "The device has no known BLE service for ELM327.")))
    }

    private class Delegate(private val t: IosBleTransport) : NSObject(), CBPeripheralDelegateProtocol {
        override fun peripheral(peripheral: CBPeripheral, didDiscoverServices: NSError?) = t.servicesDiscovered(didDiscoverServices)

        @ObjCSignatureOverride
        override fun peripheral(peripheral: CBPeripheral, didDiscoverCharacteristicsForService: CBService, error: NSError?) =
            t.characteristicsDiscovered()

        @ObjCSignatureOverride
        override fun peripheral(peripheral: CBPeripheral, didUpdateNotificationStateForCharacteristic: CBCharacteristic, error: NSError?) {
            if (!t.ready.isCompleted) t.ready.complete(Unit)
        }

        @ObjCSignatureOverride
        override fun peripheral(peripheral: CBPeripheral, didUpdateValueForCharacteristic: CBCharacteristic, error: NSError?) {
            didUpdateValueForCharacteristic.value?.let { t.inboundSend(it.toByteArray()) }
        }

        @ObjCSignatureOverride
        override fun peripheral(peripheral: CBPeripheral, didWriteValueForCharacteristic: CBCharacteristic, error: NSError?) {
            t.writeAck.trySend(if (error == null) 0 else 1)
        }
    }

    private fun inboundSend(bytes: ByteArray) { inbound.trySend(bytes) }

    companion object {
        /** storitve znanih adapterjev ELM327 BLE (16-bitne oznake) */
        val PREFERRED = setOf("FFF0", "FFE0", "18F0")
    }
}
