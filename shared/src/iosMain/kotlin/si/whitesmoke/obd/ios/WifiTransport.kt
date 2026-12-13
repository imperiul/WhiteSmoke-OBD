@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package si.whitesmoke.obd.ios

import si.whitesmoke.obd.i18n.tr
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.alloc
import kotlinx.cinterop.convert
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.reinterpret
import kotlinx.cinterop.sizeOf
import kotlinx.cinterop.usePinned
import kotlinx.cinterop.value
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import platform.posix.AF_INET
import platform.posix.EINPROGRESS
import platform.posix.F_GETFL
import platform.posix.F_SETFL
import platform.posix.IPPROTO_TCP
import platform.posix.O_NONBLOCK
import platform.posix.POLLIN
import platform.posix.POLLOUT
import platform.posix.SOCK_STREAM
import platform.posix.SOL_SOCKET
import platform.posix.SO_ERROR
import platform.posix.SO_NOSIGPIPE
import platform.posix.TCP_NODELAY
import platform.posix.close
import platform.posix.connect
import platform.posix.errno
import platform.posix.fcntl
import platform.posix.getsockopt
import platform.posix.poll
import platform.posix.pollfd
import platform.posix.recv
import platform.posix.send
import platform.posix.setsockopt
import platform.posix.shutdown
import platform.posix.SHUT_RDWR
import platform.posix.sockaddr_in
import platform.posix.socket
import platform.posix.socklen_tVar
import kotlinx.cinterop.IntVar
import si.whitesmoke.obd.obd.transport.ChannelTransport
import si.whitesmoke.obd.obd.transport.ObdIoException

/**
 * Adapter ELM327 Wi-Fi (TCP, običajno 192.168.0.10:35000). Telefon mora biti prej povezan z omrežjem Wi-Fi
 * adapterja (nastavitve iPhona). Ukazi gredo enako kot pri Bluetoothu skozi Elm327Session in CommandPolicy.
 */
class WifiTransport(private val host: String, private val port: Int) : ChannelTransport() {
    override val label: String = "Wi-Fi $host:$port"
    private var fd = -1
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var reader: Job? = null

    override suspend fun open() = withContext(Dispatchers.IO) {
        val s = socket(AF_INET, SOCK_STREAM, IPPROTO_TCP)
        if (s < 0) throw ObdIoException(tr("Povezave Wi-Fi ni mogoče odpreti.", "Cannot open the Wi-Fi connection."))
        memScoped {
            val one = alloc<IntVar>().apply { value = 1 }
            setsockopt(s, SOL_SOCKET, SO_NOSIGPIPE, one.ptr, sizeOf<IntVar>().convert())
            setsockopt(s, IPPROTO_TCP, TCP_NODELAY, one.ptr, sizeOf<IntVar>().convert())

            val addr = alloc<sockaddr_in>()
            addr.sin_len = sizeOf<sockaddr_in>().convert()
            addr.sin_family = AF_INET.convert()
            addr.sin_port = (((port and 0xFF) shl 8) or ((port shr 8) and 0xFF)).convert() // htons
            val ip = parseIpv4(host) ?: run {
                platform.posix.close(s)
                throw ObdIoException(tr("Napačen naslov IP: $host", "Invalid IP address: $host"))
            }
            addr.sin_addr.s_addr = ip
            // povezava s časovno omejitvijo (neblokirni način)
            fcntl(s, F_SETFL, fcntl(s, F_GETFL, 0) or O_NONBLOCK)
            val r = connect(s, addr.ptr.reinterpret(), sizeOf<sockaddr_in>().convert())
            if (r != 0 && errno != EINPROGRESS) {
                platform.posix.close(s)
                throw ObdIoException(tr("Adapter Wi-Fi ni dosegljiv ($host:$port).", "The Wi-Fi adapter cannot be reached ($host:$port)."))
            }
            if (r != 0) {
                val p = alloc<pollfd>().apply { this.fd = s; events = POLLOUT.convert() }
                val ready = poll(p.ptr, 1u, 8_000)
                val err = alloc<IntVar>()
                val len = alloc<socklen_tVar>().apply { value = sizeOf<IntVar>().convert() }
                getsockopt(s, SOL_SOCKET, SO_ERROR, err.ptr, len.ptr)
                if (ready <= 0 || err.value != 0) {
                    platform.posix.close(s)
                    throw ObdIoException(tr("Adapter Wi-Fi ni dosegljiv ($host:$port). Ali je iPhone povezan z omrežjem Wi-Fi adapterja?", "The Wi-Fi adapter cannot be reached ($host:$port). Is the iPhone connected to the adapter’s Wi-Fi network?"))
                }
            }
        }
        fd = s
        reader = scope.launch { readLoop(s) }
    }

    private fun readLoop(s: Int) {
        val buf = ByteArray(1024)
        while (scope.isActive) {
            val ready = memScoped {
                val p = alloc<pollfd>().apply { this.fd = s; events = POLLIN.convert() }
                poll(p.ptr, 1u, 200)
            }
            if (ready < 0) { closeInbound(ObdIoException(tr("Povezava Wi-Fi je prekinjena.", "The Wi-Fi connection was lost."))); return }
            if (ready == 0) continue
            val n = buf.usePinned { recv(s, it.addressOf(0), buf.size.convert(), 0) }
            when {
                n > 0 -> inbound.trySend(buf.copyOf(n.toInt()))
                n == 0L -> { closeInbound(ObdIoException(tr("Adapter Wi-Fi je prekinil povezavo.", "The Wi-Fi adapter closed the connection."))); return }
                errno == platform.posix.EAGAIN -> continue
                else -> { closeInbound(ObdIoException(tr("Povezava Wi-Fi je prekinjena.", "The Wi-Fi connection was lost."))); return }
            }
        }
    }

    override suspend fun write(bytes: ByteArray) = withContext(Dispatchers.IO) {
        val s = fd
        if (s < 0) throw ObdIoException(tr("Ni povezave Wi-Fi.", "No Wi-Fi connection."))
        var off = 0
        while (off < bytes.size) {
            val n = bytes.usePinned { send(s, it.addressOf(off), (bytes.size - off).convert(), 0) }
            if (n < 0) {
                if (errno == platform.posix.EAGAIN) {
                    memScoped {
                        val p = alloc<pollfd>().apply { this.fd = s; events = POLLOUT.convert() }
                        poll(p.ptr, 1u, 1_000)
                    }
                    continue
                }
                throw ObdIoException(tr("Pošiljanje prek Wi-Fi ni uspelo.", "Sending over Wi-Fi failed."))
            }
            off += n.toInt()
        }
    }

    override fun close() {
        reader?.cancel()
        val s = fd
        fd = -1
        if (s >= 0) { shutdown(s, SHUT_RDWR); platform.posix.close(s) }
        closeInbound()
    }

    companion object {
        /** a.b.c.d → in_addr_t v omrežnem vrstnem redu (bajti v pomnilniku a, b, c, d; iPhone je little-endian). */
        fun parseIpv4(host: String): UInt? {
            val p = host.trim().split('.').map { it.toIntOrNull() ?: return null }
            if (p.size != 4 || p.any { it !in 0..255 }) return null
            return (p[0].toUInt()) or (p[1].toUInt() shl 8) or (p[2].toUInt() shl 16) or (p[3].toUInt() shl 24)
        }

        const val DEFAULT_HOST = "192.168.0.10"
        const val DEFAULT_PORT = 35000
        /** Shranjen naslov adapterja Wi-Fi v SavedDevice.address. */
        const val PREFIX = "wifi:"
    }
}
