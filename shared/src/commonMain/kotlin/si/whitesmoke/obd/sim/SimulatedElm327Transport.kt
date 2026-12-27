package si.whitesmoke.obd.sim

import si.whitesmoke.obd.obd.car.CarFamily
import si.whitesmoke.obd.obd.control.ControlFamily
import si.whitesmoke.obd.obd.vin.VinDecoder
import kotlin.math.roundToInt
import kotlin.math.roundToLong
import kotlin.random.Random
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import si.whitesmoke.obd.obd.toyota.ToyotaEcu
import si.whitesmoke.obd.obd.transport.ChannelTransport
import si.whitesmoke.obd.platform.fixed
import si.whitesmoke.obd.platform.hex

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
    /** katero izmišljeno vozilo odgovarja (FS-DEM-03); privzeto vse naenkrat */
    private val car: DemoCar = vehicle.car,
    private val latencyMs: LongRange = 35L..70L,
    private val stubbornFormatting: Boolean = true,
    override val label: String = "Demo ELM327",
    /** obnašaj se kot OBDLink MX+ (čip STN): STI/STDI, ATAT2 in več PID-ov v eni poizvedbi */
    private val stn: Boolean = false,
    /** znamka, po kateri odgovarjajo krmilniki (FS-KRM); privzeto po VIN, mešani demo kot Ford */
    carFamily: CarFamily? = if (car == DemoCar.MIXED) CarFamily.FORD else CarFamily.of(car.vin?.let { VinDecoder.decode(it).make }),
    /** VIN, ki ga avto pošlje (preizkusi znamk brez lastnega izmišljenega vozila) */
    private val vin: String? = car.vin,
) : ChannelTransport() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val pending = StringBuilder()
    private var echo = true
    private var spaces = true
    private var headers = false
    private var searched = false

    /** izmišljen hibridni sklop Toyota (odgovori na Mode 22 in napake drugih krmilnikov) */
    val toyota = SimToyota(vehicle).also { t ->
        // Toyota ob okvari motorja izklopi VSC/TRC (C1201), ob nizki napetosti zapiše C1241; brez okvare ostane demo koda
        when (vehicle.fault) {
            Fault.NONE -> Unit
            Fault.ALTERNATOR -> t.absCodes = listOf(listOf(0x52, 0x41, 0x00, 0x09))
            Fault.INJECTOR, Fault.INJECTOR_LEAK, Fault.BOOST_LEAK, Fault.DPF_CLOGGED, Fault.VACUUM_LEAK -> t.absCodes = listOf(listOf(0x52, 0x01, 0x00, 0x09))
            else -> t.absCodes = emptyList()
        }
    }
    /** izmišljeno električno vozilo (zapis Hyundai / Kia) */
    val ev = SimEv(vehicle)
    /** izmišljeno stanje naprav (luči, vrata, klima) */
    val body = SimBody()
    /** izbrani krmilnik (ATSH); null = privzeto 7DF */
    private var header: String? = null
    /** krmilniki drugih znamk (napake vseh krmilnikov) */
    private val modules = SimModules(car, vehicle)
    /** adapter je preklopljen na vodilo MS-CAN (STP53, le čip STN) */
    private var ms = false
    /** razširjeni naslov (ATCEA) */
    private var ext: String? = null
    val carData = SimCar(carFamily, car.electric)
    val raw = SimRaw(si.whitesmoke.obd.obd.raw.RawFamily.of(carFamily?.makes?.first() ?: if (car.toyota) "toyota" else null))
    /** ukazi za funkcije vozila (FS-UPR) */
    val control = SimControl(ControlFamily.of(vin?.let { VinDecoder.decode(it).make }))
    /** hitrost, ki jo avto pošlje na 010D: null = po simulaciji, −1 = je ne pošlje */
    var speedOverride: Int? = null
    /** motor ugasnjen, kontakt vklopljen (za kodiranje); napetost, ki jo javi adapter */
    var engineOff = false
    var voltsOverride: Double? = null
    var longMessages = true
    /** izmišljeni neobjavljeni podatki (za iskanje); null = jih ni */
    var secret: SimSecret? = null
    /** false = poceni klon, ki razširjenega naslova (ATCEA) ne pozna */
    var extendedSupported = true
    /** dodatni izmišljeni krmilniki za preizkuse: »naslov« ali »naslov/razširjeni« → kode; delujejo tudi na 29-bitnem CAN */
    val moduleCodes = mutableMapOf<String, List<Pair<Int, Int>>>()
    /** krmilniki, katerih podatki so dosegljivi le na vodilu MS-CAN */
    val msOnly = mutableSetOf<String>()
    /** naslov in ukaz vsake poizvedbe na izbrani krmilnik (za preizkuse) */
    val sentTo = mutableListOf<String>()

    override suspend fun open() {}

    override suspend fun write(bytes: ByteArray) {
        pending.append(bytes.decodeToString())
        while (true) {
            val i = pending.indexOf("\r")
            if (i < 0) break
            val cmd = pending.substring(0, i).trim()
            pending.deleteRange(0, i + 1)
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
        val bytes = text.encodeToByteArray()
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
        when {
            cmd.startsWith("ATSH") -> { header = cmd.removePrefix("ATSH").takeIf { it != "7DF" && it != "DB33F1" }; return listOf("OK") }
            cmd in listOf("ATSP6", "ATSP7", "ATSP8") -> { ms = false; return listOf("OK") }
            cmd.startsWith("STCFCPA") -> return listOf(if (stn && longMessages) "OK" else "?")
            cmd.startsWith("STPXD:") -> return if (stn && header != null) answerEcu(header!!, cmd.removePrefix("STPXD:")) else listOf("?")
            header != null && cmd.length > 16 && !cmd.startsWith("AT") -> return listOf("?") // ELM327: največ 8 bajtov
            cmd == "STP53" -> return if (stn) { ms = true; listOf("OK") } else listOf("?")
            cmd.startsWith("ATTA") -> return listOf("OK")
            cmd.startsWith("ATCEA") && !extendedSupported -> return listOf("?")
            cmd.startsWith("ATCEA") -> { ext = cmd.removePrefix("ATCEA").ifEmpty { null }; return listOf("OK") }
            cmd.startsWith("ATCRA") || cmd == "ATAR" || cmd.startsWith("ATFCS") || cmd.startsWith("ATCP") -> return listOf("OK")
        }
        header?.takeIf { cmd != "ATZ" }?.let { h -> return answerEcu(h, cmd) }
        if (cmd == "010D") speedOverride?.let { return if (it < 0) listOf("NO DATA") else listOf(fmt(listOf(0x41, 0x0D, it))) }
        if (cmd == "010C" && engineOff) return listOf(fmt(listOf(0x41, 0x0C, 0, 0)))
        if (car.protocol != "A6" && cmd == "ATDPN") return listOf(car.protocol)
        // Mode 09 (podatki o krmilniku) in Mode 06 (samopreverjanja) – SimDiagnostics
        if (cmd.startsWith("06") || (cmd.startsWith("09") && cmd != "0902")) {
            return SimDiagnostics.answer(cmd, vehicle.fault == Fault.INJECTOR || vehicle.fault == Fault.INJECTOR_LEAK)?.let { multi(it) } ?: listOf("NO DATA")
        }
        when {
            cmd == "ATZ" -> { header = null; ext = null; ms = false; echo = true; spaces = true; headers = false; searched = false; return listOf("", "ELM327 v2.1") }
            stn && cmd == "STI" -> return listOf("STN2255 v5.6.19")
            stn && cmd == "STDI" -> return listOf("OBDLink MX+ r3.1.1")
            stn && cmd.startsWith("ATAT") -> return listOf("OK")
            cmd == "ATI" -> return listOf("ELM327 v2.1")
            cmd == "ATE0" -> { if (!stubbornFormatting) echo = false; return listOf("OK") }
            cmd == "ATS0" -> { if (!stubbornFormatting) spaces = false; return listOf("OK") }
            cmd == "ATH0" -> { headers = false; return listOf("OK") }
            cmd == "ATL0" || cmd == "ATSP0" -> return listOf("OK")
            cmd == "ATRV" -> return listOf(voltsOverride?.let { it.fixed(1) + "V" } ?: vehicle.batteryVoltage().fixed(1) + "V")
            cmd == "ATDPN" -> return listOf("A6")
            cmd.startsWith("AT") -> return listOf("?") // poceni klon: AT@1, ATAT1, ATST… niso podprti
            cmd == "04" -> { vehicle.clearCodes(); return listOf("44") }
            cmd == "03" || cmd == "07" || cmd == "0A" -> {
                val (resp, codes) = when (cmd) {
                    "03" -> 0x43 to vehicle.storedCodes
                    "07" -> 0x47 to vehicle.pendingCodes
                    else -> 0x4A to vehicle.permanentCodes
                }
                return (listOf(resp, codes.size) + codes.flatMap { listOf(it.first, it.second) }).let { if (car.protocol == "A6") multi(it) else listOf(fmt(it)) }
            }
            cmd == "0902" && vin == null -> return listOf("NO DATA")
            cmd == "0902" -> {
                // izmišljen VIN, večokvirni odgovor CAN kot pri pravem vozilu
                val b = listOf(0x49, 0x02, 0x01) + vin!!.map { it.code }
                return listOf(b.size.hex(3)) + (listOf(b.take(6)) + b.drop(6).chunked(7)).mapIndexed { i, c -> (i % 16).hex(1) + ":" + (if (spaces) " " else "") + fmtRaw(c) }
            }
            cmd.length == 6 && cmd.startsWith("02") && cmd.endsWith("00") -> return freeze(cmd.substring(2, 4).toInt(16))
            cmd.length in 6..14 && cmd.length % 2 == 0 && cmd.startsWith("01") -> {
                if (!stn) return listOf("?")
                vehicle.advanceToNow()
                val b = cmd.substring(2).chunked(2).map { it.toInt(16) }.flatMap { p -> (speedOverride?.takeIf { p == 0x0D }?.let { if (it < 0) null else listOf(it) } ?: encode(p))?.let { listOf(p) + it }.orEmpty() }
                return if (b.isEmpty()) listOf("NO DATA") else multi(listOf(0x41) + b)
            }
            cmd.length >= 4 && cmd.startsWith("01") -> {
                vehicle.advanceToNow()
                val pid = cmd.substring(2, 4).toIntOrNull(16) ?: return listOf("?")
                val prefix = if (!searched) { searched = true; listOf("SEARCHING...") } else emptyList()
                if (pid == 0x0C && car.ev && ev.active()) return prefix + fmt(listOf(0x41, pid, 0, 0))
                val data = (if (pid == 0x0C && car.toyota && toyota.active()) toyota.engineRpmOverride()?.let { listOf(0, 0) } else null)
                    ?: encode(pid) ?: return prefix + "NO DATA"
                return prefix + if (car.protocol == "A6") multi(listOf(0x41, pid) + data) else listOf(fmt(listOf(0x41, pid) + data))
            }
            else -> return listOf("?")
        }
    }

    /** Izmišljena zamrznjena slika prve shranjene napake: hladen motor v mestni vožnji. */
    private fun freeze(pid: Int): List<String> {
        val code = vehicle.storedCodes.firstOrNull() ?: return listOf("NO DATA")
        val d = when (pid) {
            0x00 -> listOf(0x58, 0x18, 0x00, 0x00) // 02, 04, 05, 0C, 0D
            0x02 -> listOf(code.first, code.second)
            0x04 -> listOf(107); 0x05 -> listOf(81); 0x0C -> listOf(0x1C, 0x20); 0x0D -> listOf(43)
            else -> return listOf("NO DATA")
        }
        return multi(listOf(0x42, pid, 0) + d)
    }

    private val TOYOTA_HEADERS = ToyotaEcu.entries.map { it.tx }

    /** Odgovori izbranega krmilnika (Toyota): Mode 22, napake, brisanje. */
    private fun answerEcu(h: String, cmd: String): List<String> {
        if (!cmd.startsWith("AT")) sentTo += "$h $cmd"
        if (!ms && ext == null) secret?.answer(h, cmd)?.let { return multi(it) }
        if (!ms) control.answer(h, ext, cmd)?.let { return multi(it) }
        if (cmd == "19020D") moduleCodes[h + (ext?.let { "/$it" } ?: "")]?.takeIf { !ms }?.let { codes ->
            return multi(listOf(0x59, 0x02, 0xFF) + codes.flatMap { listOf(it.first, it.second, 0x00, 0x09) })
        }
        if (h in msOnly) return (if (ms) carData.answer(h, ext, cmd) ?: body.answer(h, cmd) else null)?.let(::multi) ?: listOf("NO DATA")
        // ostali izmišljeni krmilniki imajo prednost; podatki po znamki (FS-KRM) dopolnijo, česar ti ne poznajo
        val known = if (ext == null) answerKnown(h, cmd) else listOf("NO DATA")
        if (!car.protocol.startsWith("A6") || ms || (known != listOf("NO DATA") && !known.first().replace(" ", "").startsWith("7F"))) return known
        if (car.olderHybrid && h in setOf("7D2", "747", "700", "701")) return known // novejših naslovov v tem avtu ni
        return (carData.answer(h, ext, cmd) ?: raw.answer(h, ext, cmd))?.let(::multi) ?: known
    }

    private fun answerKnown(h: String, cmd: String): List<String> {
        if (car.olderHybrid) return when {
            h == "7E2" && cmd.length == 4 && cmd.startsWith("21") -> {
                val lid = cmd.substring(2).toInt(16)
                multi(toyota.answer21(lid)?.let { listOf(0x61, lid) + it } ?: listOf(0x7F, 0x21, 0x12))
            }
            // starejši zapis kod (KWP) na zavornem krmilniku; naslovov 7D2 in 747 v tem avtu ni
            h == "7B0" && cmd == "13" -> multi(listOf(0x53, 2, 0x52, 0x14, 0x52, 0x53))
            h in setOf("7B0", "7C0", "7C4", "780", "7E0", "7E2") && cmd.startsWith("19") -> multi(listOf(0x7F, 0x19, 0x11))
            h in setOf("7C0", "7C4", "780") && cmd == "13" -> multi(listOf(0x53, 0))
            else -> listOf("NO DATA")
        }
        if (!car.toyota || h !in TOYOTA_HEADERS) {
            if (!car.protocol.startsWith("A6")) return listOf("NO DATA")
            if (!car.toyota) modules.answer(h, cmd, ms)?.let { return multi(it) }
            if (ms) return listOf("NO DATA")
            return ((if (car.body) body.answer(h, cmd) else null) ?: (if (car.ev) ev.answer(h, cmd) else null) ?: return listOf("NO DATA")).let(::multi)
        }
        val bytes: List<Int>? = when {
            cmd.length == 6 && cmd.startsWith("22") -> {
                val did = cmd.substring(2).toIntOrNull(16) ?: return listOf("?")
                toyota.answer22(h, did)?.let { listOf(0x62, did shr 8, did and 0xFF) + it } ?: listOf(0x7F, 0x22, 0x31)
            }
            cmd == "14FFFFFF" || cmd == "14FF00" -> toyota.clear(h)
            cmd == "19020D" || cmd == "13" -> toyota.answerCodes(h, cmd)
            else -> null
        }
        return bytes?.let { multi(it) } ?: listOf("NO DATA")
    }

    /** večokvirni odgovor CAN (dolžina, nato »0:«, »1:« … po 7 bajtov) ali en okvir, če je kratek */
    private fun multi(b: List<Int>): List<String> =
        if (b.size <= 7) listOf(fmt(b))
        else listOf(b.size.hex(3)) + (listOf(b.take(6)) + b.drop(6).chunked(7)).mapIndexed { i, c -> (i % 16).hex(1) + ":" + (if (spaces) " " else "") + fmtRaw(c) }

    private fun fmtRaw(bytes: List<Int>) = bytes.joinToString(if (spaces) " " else "") { it.hex() }

    private fun fmt(bytes: List<Int>): String {
        val sep = if (spaces) " " else ""
        val hdr = if (headers) "7E8$sep${bytes.size.hex()}$sep" else ""
        return hdr + bytes.joinToString(sep) { it.hex() }
    }

    /** Obratne formule SAE J1979 za simulirane PID-e. */
    private fun encode(pid: Int): List<Int>? {
        if (pid % 0x20 == 0) return mask(pid)
        if (pid !in vehicle.supported) return null
        if (pid == 0x5B) return listOf(((if (car.ev) ev.soc else toyota.soc) * 255 / 100).roundToInt())
        vehicle.raw(pid)?.let { return it }
        val v = vehicle.value(pid) ?: return null
        fun b1(x: Double) = listOf(x.roundToInt().coerceIn(0, 255))
        fun b2(x: Double) = x.roundToLong().coerceIn(0, 65535).toInt().let { listOf(it shr 8, it and 0xFF) }
        return when (pid) {
            // ob okvari sveti lučka napake (bit 7)
            0x01 -> listOf((v.toInt() and 0x7F) or (if (vehicle.fault != Fault.NONE) 0x80 else 0), if (car.diesel) 0x0F else 0x07, 0xE5, 0x04) // demo: izhlapevanje (EVAP) še ni dokončano
            0x04, 0x11, 0x2F, 0x49 -> b1(v * 255 / 100)
            0x05, 0x0F, 0x46, 0x5C -> b1(v + 40)
            0x06, 0x07 -> b1(v * 128 / 100 + 128)
            0x0B, 0x0D, 0x33, 0x51 -> b1(v)
            0x23 -> b2(v / 10)
            0x2C -> b1(v * 255 / 100)
            0x0C -> b2(v * 4)
            0x0E -> b1((v + 64) * 2)
            0x10 -> b2(v * 100)
            0x1F, 0x21, 0x31 -> b2(v)
            0x3C -> b2((v + 40) * 10)
            0x42 -> b2(v * 1000)
            0x44 -> b2(v * 65536 / 2)
            0x5E -> b2(v * 20)
            0x61, 0x62, 0x8E -> b1(v + 125)
            0x63 -> b2(v)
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
