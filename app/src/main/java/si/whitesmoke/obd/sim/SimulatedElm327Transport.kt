package si.whitesmoke.obd.sim

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import si.whitesmoke.obd.obd.transport.ChannelTransport
import kotlin.math.roundToInt
import kotlin.math.roundToLong
import kotlin.random.Random

/**
 * Navidezni adapter ELM327 za Demo način in preizkuse (FS-DEM-02). Obnaša se kot poceni klon v2.1:
 *  - privzeto vrača odmev in presledke ([stubbornFormatting] = true: ATE0/ATS0 "ne primeta"),
 *  - napredne AT ukaze (AT@1, ATAT…, ATST…) zavrne z "?",
 *  - prva poizvedba po ATSP0 vrne "SEARCHING...",
 *  - odgovor razdeli na več kosov (razdrobljeni paketi) in ga zaključi z '>'.
 * Tako Demo način preizkusi celotno pot (vrsta ukazov → razčlenjevalnik → katalog), ne le uporabniški vmesnik.
 */
class SimulatedElm327Transport(
    val vehicle: VehicleSimulator = VehicleSimulator(),
    private val latencyMs: LongRange = 35L..70L,
    private val stubbornFormatting: Boolean = true,
    override val label: String = "Demo ELM327",
) : ChannelTransport() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val pending = StringBuilder()
    private var echo = true
    private var spaces = true
    private var headers = false
    private var searched = false

    override suspend fun open() {}

    override suspend fun write(bytes: ByteArray) {
        pending.append(String(bytes, Charsets.US_ASCII))
        while (true) {
            val i = pending.indexOf("\r")
            if (i < 0) break
            val cmd = pending.substring(0, i).trim()
            pending.delete(0, i + 1)
            respond(cmd)
        }
    }

    private fun respond(rawCmd: String) {
        val cmd = rawCmd.uppercase().replace(" ", "")
        val body = answer(cmd)
        val text = buildString {
            if (echo) append(rawCmd).append('\r')
            append(body.joinToString("\r")).append("\r\r>")
        }
        val bytes = text.toByteArray(Charsets.US_ASCII)
        val lat = if (latencyMs.last <= 0) 0 else Random.nextLong(latencyMs.first, latencyMs.last + 1)
        if (lat == 0L) {
            inbound.trySend(bytes)
        } else {
            scope.launch {
                delay(lat)
                // razdrobljeni paketi, kot pri pravem Bluetooth SPP
                val cut = bytes.size / 2
                inbound.send(bytes.copyOfRange(0, cut))
                delay(3)
                inbound.send(bytes.copyOfRange(cut, bytes.size))
            }
        }
    }

    private fun answer(cmd: String): List<String> {
        // Mode 09 (podatki o krmilniku) in Mode 06 (samopreverjanja) – SimDiagnostics
        if (cmd.startsWith("06") || (cmd.startsWith("09") && cmd != "0902")) {
            return SimDiagnostics.answer(cmd)?.let { multi(it) } ?: listOf("NO DATA")
        }
        when {
            cmd == "ATZ" -> { echo = true; spaces = true; headers = false; searched = false; return listOf("", "ELM327 v2.1") }
            cmd == "ATI" -> return listOf("ELM327 v2.1")
            cmd == "ATE0" -> { if (!stubbornFormatting) echo = false; return listOf("OK") }
            cmd == "ATS0" -> { if (!stubbornFormatting) spaces = false; return listOf("OK") }
            cmd == "ATH0" -> { headers = false; return listOf("OK") }
            cmd == "ATL0" || cmd == "ATSP0" -> return listOf("OK")
            cmd == "ATRV" -> return listOf("%.1fV".format(java.util.Locale.ROOT, vehicle.batteryVoltage()))
            cmd == "ATDPN" -> return listOf("A6")
            cmd.startsWith("AT") -> return listOf("?") // poceni klon: AT@1, ATAT1, ATST… niso podprti
            cmd == "04" -> { vehicle.clearCodes(); return listOf("44") }
            cmd == "03" || cmd == "07" || cmd == "0A" -> {
                val (resp, codes) = when (cmd) {
                    "03" -> 0x43 to vehicle.storedCodes
                    "07" -> 0x47 to vehicle.pendingCodes
                    else -> 0x4A to vehicle.permanentCodes
                }
                return listOf(fmt(listOf(resp, codes.size) + codes.flatMap { listOf(it.first, it.second) }))
            }
            cmd == "0902" -> {
                // izmišljen VIN, večokvirni odgovor CAN kot pri pravem vozilu
                val b = listOf(0x49, 0x02, 0x01) + VehicleSimulator.DEMO_VIN.map { it.code }
                return listOf("%03X".format(b.size)) + b.chunked(7).mapIndexed { i, c -> "$i:" + (if (spaces) " " else "") + fmtRaw(c) }
            }
            cmd.length >= 4 && cmd.startsWith("01") -> {
                vehicle.advanceToNow()
                val pid = cmd.substring(2, 4).toIntOrNull(16) ?: return listOf("?")
                val prefix = if (!searched) { searched = true; listOf("SEARCHING...") } else emptyList()
                val data = encode(pid) ?: return prefix + "NO DATA"
                return prefix + fmt(listOf(0x41, pid) + data)
            }
            else -> return listOf("?")
        }
    }

    /** večokvirni odgovor CAN (dolžina, nato »0:«, »1:« … po 7 bajtov) ali en okvir, če je kratek */
    private fun multi(b: List<Int>): List<String> =
        if (b.size <= 7) listOf(fmt(b))
        else listOf("%03X".format(b.size)) + b.chunked(7).mapIndexed { i, c -> "$i:" + (if (spaces) " " else "") + fmtRaw(c) }

    private fun fmtRaw(bytes: List<Int>) = bytes.joinToString(if (spaces) " " else "") { "%02X".format(it) }

    private fun fmt(bytes: List<Int>): String {
        val sep = if (spaces) " " else ""
        val hdr = if (headers) "7E8${sep}%02X$sep".format(bytes.size) else ""
        return hdr + bytes.joinToString(sep) { "%02X".format(it) }
    }

    /** Obratne formule SAE J1979 za simulirane PID-e. */
    private fun encode(pid: Int): List<Int>? {
        if (pid % 0x20 == 0) return mask(pid)
        vehicle.raw(pid)?.let { return it }
        val v = vehicle.value(pid) ?: return null
        fun b1(x: Double) = listOf(x.roundToInt().coerceIn(0, 255))
        fun b2(x: Double) = x.roundToLong().coerceIn(0, 65535).toInt().let { listOf(it shr 8, it and 0xFF) }
        return when (pid) {
            0x01 -> listOf(v.toInt() and 0x7F, 0x07, 0xE5, 0x04) // demo: izhlapevanje (EVAP) še ni dokončano
            0x04, 0x11, 0x2F, 0x49 -> b1(v * 255 / 100)
            0x05, 0x0F, 0x46, 0x5C -> b1(v + 40)
            0x06, 0x07 -> b1(v * 128 / 100 + 128)
            0x0B, 0x0D, 0x33 -> b1(v)
            0x0C -> b2(v * 4)
            0x0E -> b1((v + 64) * 2)
            0x10 -> b2(v * 100)
            0x1F, 0x21, 0x31 -> b2(v)
            0x3C -> b2((v + 40) * 10)
            0x42 -> b2(v * 1000)
            0x44 -> b2(v * 65536 / 2)
            0x5E -> b2(v * 20)
            0xA6 -> (v * 10).roundToLong().let { x -> listOf((x shr 24).toInt() and 0xFF, (x shr 16).toInt() and 0xFF, (x shr 8).toInt() and 0xFF, x.toInt() and 0xFF) }
            else -> null
        }
    }

    private fun mask(base: Int): List<Int>? {
        val sup = vehicle.supported
        if (base != 0 && sup.none { it in (base - 0x1F)..base } && sup.none { it > base }) return null
        var m = 0L
        for (i in 0 until 32) {
            val pid = base + i + 1
            val set = if (i == 31) sup.any { it > base + 0x20 } || pid in sup else pid in sup
            if (set) m = m or (1L shl (31 - i))
        }
        return listOf((m shr 24).toInt() and 0xFF, (m shr 16).toInt() and 0xFF, (m shr 8).toInt() and 0xFF, m.toInt() and 0xFF)
    }

    override fun close() {
        scope.cancel()
        closeInbound()
    }
}
