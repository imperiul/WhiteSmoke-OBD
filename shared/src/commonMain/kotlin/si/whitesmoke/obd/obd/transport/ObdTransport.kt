package si.whitesmoke.obd.obd.transport

import si.whitesmoke.obd.i18n.tr
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.ClosedReceiveChannelException
import kotlinx.coroutines.withTimeoutOrNull

/** Fizična povezava do adapterja (Bluetooth Classic, BLE ali simulator). Ne pozna ukazov OBD. */
interface ObdTransport {
    val label: String
    suspend fun open()
    suspend fun write(bytes: ByteArray)
    /** Naslednji kos prejetih bajtov ali null, če v [timeoutMs] ni ničesar (0 = samo preveri). */
    suspend fun readChunk(timeoutMs: Long): ByteArray?
    fun close()
}

/** Skupna osnova: prejeti bajti tečejo v kanal, branje s časovno omejitvijo. */
abstract class ChannelTransport : ObdTransport {
    // omejeno (največ ~1 MB): adapter, ki pošilja brez konca, ne more zapolniti pomnilnika – najstarejše se zavrže
    protected val inbound = Channel<ByteArray>(1024, BufferOverflow.DROP_OLDEST)

    override suspend fun readChunk(timeoutMs: Long): ByteArray? {
        if (timeoutMs <= 0) {
            val r = inbound.tryReceive()
            if (r.isClosed) throw ObdIoException(tr("Povezava z adapterjem je prekinjena.", "The connection to the adapter was lost."), r.exceptionOrNull())
            return r.getOrNull()
        }
        return try {
            withTimeoutOrNull(timeoutMs) { inbound.receive() }
        } catch (e: ClosedReceiveChannelException) {
            throw ObdIoException(tr("Povezava z adapterjem je prekinjena.", "The connection to the adapter was lost."), e)
        }
    }

    protected fun closeInbound(cause: Throwable? = null) { inbound.close(cause) }
}

/** Napaka povezave z adapterjem (skupna koda nima Javinega IOException). */
class ObdIoException(message: String, cause: Throwable? = null) : Exception(message, cause)
