package si.whitesmoke.obd.obd.transport

import si.whitesmoke.obd.i18n.tr
import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothGattDescriptor
import android.bluetooth.BluetoothProfile
import android.content.Context
import android.os.Build
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.withTimeout
import java.io.IOException
import java.util.UUID

/**
 * Neobvezni BLE prenos (FS-POV-02) za adapterje "BLE 4.0" (npr. storitve FFF0/FFE0).
 * Samodejno poišče par značilnosti: eno za obvestila (prejem), eno za pisanje (pošiljanje).
 */
@SuppressLint("MissingPermission")
class BleTransport(
    private val context: Context,
    private val device: BluetoothDevice,
    override val label: String,
) : ChannelTransport() {

    private var gatt: BluetoothGatt? = null
    private var writeChar: BluetoothGattCharacteristic? = null
    private val ready = CompletableDeferred<Unit>()
    private val writeAck = Channel<Int>(Channel.CONFLATED)

    private val callback = object : BluetoothGattCallback() {
        override fun onConnectionStateChange(g: BluetoothGatt, status: Int, newState: Int) {
            if (newState == BluetoothProfile.STATE_CONNECTED) {
                g.requestMtu(185)
            } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                val e = IOException(tr("BLE povezava prekinjena (stanje $status).", "BLE connection lost (status $status)."))
                if (!ready.isCompleted) ready.completeExceptionally(e)
                closeInbound(e)
            }
        }

        override fun onMtuChanged(g: BluetoothGatt, mtu: Int, status: Int) { g.discoverServices() }

        override fun onServicesDiscovered(g: BluetoothGatt, status: Int) {
            val pair = findCharacteristics(g)
            if (pair == null) {
                ready.completeExceptionally(IOException(tr("Naprava nima znane BLE storitve za ELM327.", "The device has no known BLE service for ELM327.")))
                return
            }
            val (notify, write) = pair
            writeChar = write
            g.setCharacteristicNotification(notify, true)
            val cccd = notify.getDescriptor(CCCD)
            if (cccd == null) { ready.complete(Unit); return }
            val value = if (notify.properties and BluetoothGattCharacteristic.PROPERTY_NOTIFY != 0)
                BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE else BluetoothGattDescriptor.ENABLE_INDICATION_VALUE
            if (Build.VERSION.SDK_INT >= 33) {
                g.writeDescriptor(cccd, value)
            } else {
                @Suppress("DEPRECATION")
                run { cccd.value = value; g.writeDescriptor(cccd) }
            }
        }

        override fun onDescriptorWrite(g: BluetoothGatt, d: BluetoothGattDescriptor, status: Int) {
            if (!ready.isCompleted) ready.complete(Unit)
        }

        @Deprecated("Android < 13")
        override fun onCharacteristicChanged(g: BluetoothGatt, c: BluetoothGattCharacteristic) {
            @Suppress("DEPRECATION")
            c.value?.let { inbound.trySend(it.copyOf()) }
        }

        override fun onCharacteristicChanged(g: BluetoothGatt, c: BluetoothGattCharacteristic, value: ByteArray) {
            inbound.trySend(value.copyOf())
        }

        override fun onCharacteristicWrite(g: BluetoothGatt, c: BluetoothGattCharacteristic, status: Int) {
            writeAck.trySend(status)
        }
    }

    override suspend fun open() {
        gatt = device.connectGatt(context, false, callback, BluetoothDevice.TRANSPORT_LE)
        withTimeout(15_000) { ready.await() }
    }

    override suspend fun write(bytes: ByteArray) {
        val g = gatt ?: throw IOException(tr("Ni BLE povezave.", "No BLE connection."))
        val c = writeChar ?: throw IOException(tr("Ni BLE značilnosti za pisanje.", "No writable BLE characteristic."))
        val noResponse = c.properties and BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE != 0
        val type = if (noResponse) BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE
        else BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT
        for (part in bytes.toList().chunked(20)) {
            val chunk = part.toByteArray()
            if (Build.VERSION.SDK_INT >= 33) {
                g.writeCharacteristic(c, chunk, type)
            } else {
                @Suppress("DEPRECATION")
                run { c.writeType = type; c.value = chunk; g.writeCharacteristic(c) }
            }
            runCatching { withTimeout(1_000) { writeAck.receive() } }
        }
    }

    override fun close() {
        runCatching { gatt?.disconnect(); gatt?.close() }
        closeInbound()
    }

    private fun findCharacteristics(g: BluetoothGatt): Pair<BluetoothGattCharacteristic, BluetoothGattCharacteristic>? {
        val services = g.services.sortedByDescending { it.uuid in PREFERRED_SERVICES }
        for (s in services) {
            val notify = s.characteristics.firstOrNull {
                it.properties and (BluetoothGattCharacteristic.PROPERTY_NOTIFY or BluetoothGattCharacteristic.PROPERTY_INDICATE) != 0
            } ?: continue
            val write = s.characteristics.firstOrNull {
                it.properties and (BluetoothGattCharacteristic.PROPERTY_WRITE or BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE) != 0
            } ?: continue
            return notify to write
        }
        return null
    }

    companion object {
        private fun uuid16(x: String) = UUID.fromString("0000$x-0000-1000-8000-00805F9B34FB")
        val CCCD: UUID = uuid16("2902")
        val PREFERRED_SERVICES = setOf(uuid16("FFF0"), uuid16("FFE0"), uuid16("18F0"))
    }
}
