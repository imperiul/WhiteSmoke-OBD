package si.whitesmoke.obd.obd.transport

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.util.UUID
import kotlin.concurrent.thread
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import si.whitesmoke.obd.i18n.tr

/**
 * Bluetooth Classic SPP (RFCOMM, UUID 00001101-…) – večina ELM327 klonov v1.5 / v2.1 (FS-POV-01).
 * Poskusi po vrsti: varna vtičnica → nevarna vtičnica → kanal 1 (refleksija; nekateri kloni nimajo SDP zapisa).
 */
@SuppressLint("MissingPermission") // dovoljenja preveri zaslon Povezava pred klicem open()
class BluetoothClassicTransport(
    private val adapter: BluetoothAdapter,
    private val address: String,
    override val label: String,
) : ChannelTransport() {

    private var socket: BluetoothSocket? = null
    private var output: OutputStream? = null
    @Volatile private var closed = false

    override suspend fun open() = withContext(Dispatchers.IO) {
        val device: BluetoothDevice = adapter.getRemoteDevice(address)
        runCatching { adapter.cancelDiscovery() }
        val attempts: List<() -> BluetoothSocket> = listOf(
            { device.createRfcommSocketToServiceRecord(SPP) },
            { device.createInsecureRfcommSocketToServiceRecord(SPP) },
            {
                device.javaClass.getMethod("createRfcommSocket", Int::class.javaPrimitiveType)
                    .invoke(device, 1) as BluetoothSocket
            },
        )
        var last: Exception? = null
        for (make in attempts) {
            val s = runCatching { make() }.getOrElse { last = it as? Exception; null } ?: continue
            // shranjeno že pred povezovanjem: če uporabnik prekine, close() ustavi čakanje in sprosti adapter
            socket = s
            try {
                if (closed) throw IOException()
                s.connect()
                break
            } catch (e: IOException) {
                last = e
                socket = null
                runCatching { s.close() }
                if (closed) break
            }
        }
        val s = socket ?: throw IOException(tr("Povezava z adapterjem ni uspela: ${last?.message ?: "neznana napaka"}", "Could not connect to the adapter: ${last?.message ?: "unknown error"}"), last)
        output = s.outputStream
        startReader(s.inputStream)
    }

    private fun startReader(input: InputStream) {
        thread(name = "elm-bt-reader", isDaemon = true) {
            val buf = ByteArray(1024)
            try {
                while (!closed) {
                    val n = input.read(buf)
                    if (n < 0) break
                    if (n > 0) inbound.trySend(buf.copyOf(n))
                }
                closeInbound(IOException(tr("Adapter je zaprl povezavo.", "The adapter closed the connection.")))
            } catch (e: IOException) {
                closeInbound(e)
            }
        }
    }

    override suspend fun write(bytes: ByteArray) = withContext(Dispatchers.IO) {
        val o = output ?: throw IOException(tr("Ni povezave.", "Not connected."))
        o.write(bytes)
        o.flush()
    }

    override fun close() {
        closed = true
        runCatching { socket?.close() }
        closeInbound()
    }

    companion object {
        val SPP: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
    }
}
