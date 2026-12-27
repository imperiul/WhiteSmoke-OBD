package si.whitesmoke.obd.obd.control

import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import si.whitesmoke.obd.obd.EcuBus
import si.whitesmoke.obd.obd.elm.CodingPermit
import si.whitesmoke.obd.obd.elm.ControlPermit
import si.whitesmoke.obd.obd.elm.Elm327Session
import si.whitesmoke.obd.obd.elm.ElmResponseParser
import si.whitesmoke.obd.obd.ev.HvDecoder
import si.whitesmoke.obd.obd.toyota.ToyotaHybridDecoder
import si.whitesmoke.obd.platform.hex
import si.whitesmoke.obd.service.Days

/** Izid dejanja. [Accepted] pomeni le, da je krmilnik ukaz potrdil – ali se je zgodilo, preveri uporabnik na avtu. */
sealed interface ControlResult {
    data object Accepted : ControlResult
    data class Refused(val nrc: String) : ControlResult
    /** ukaz je bil poslan, potrditve ni – avto ga je vseeno lahko izvedel */
    data object Unconfirmed : ControlResult
    /** krmilnik se ni oglasil, zato ni bilo poslano nič */
    data object Silent : ControlResult
    data object Moving : ControlResult
    data object SpeedUnknown : ControlResult
    data object WrongMake : ControlResult
    /** trenutne vrednosti ni bilo mogoče zanesljivo prebrati, zato ni bilo zapisano nič */
    data object Unreadable : ControlResult
    data object NotConnected : ControlResult
    /** kodiranje: motor mora biti ugasnjen */
    data object EngineRunning : ControlResult
    /** kodiranje: napetost pod 12 V ali neznana – ob izpadu napajanja bi zapis lahko ostal nedokončan */
    data object LowVoltage : ControlResult
    /** adapter ne zna poslati dolgega sporočila; poslano ni bilo nič */
    data object NeedsAdapter : ControlResult
    /** krmilnik zahteva odklepanje (NRC 33), tega aplikacija ne dela; spremenjeno ni bilo nič */
    data object Locked : ControlResult
    data class Failed(val reason: String) : ControlResult
}

/** Izvedba (FS-UPR-02…05). Pokliče jo le ObdManager, ki pred tem preveri znamko in da vozilo miruje. */
internal object ControlRunner {
    private const val TIMEOUT = 2_500L

    /** Hitrost, prebrana prav zdaj: 0 = stoji; null = avto je ne pošlje. Če odgovori več krmilnikov, velja največja. */
    suspend fun speed(bus: EcuBus): Int? {
        val b = ElmResponseParser.frameBytes(bus.exec("010D", 3_000).lines)
        return (0 until b.size - 2).filter { b[it] == 0x41 && b[it + 1] == 0x0D }.maxOfOrNull { b[it + 2] }
    }

    suspend fun engineRuns(bus: EcuBus): Boolean {
        val b = ElmResponseParser.frameBytes(bus.exec("010C", 3_000).lines)
        return (0 until b.size - 3).any { b[it] == 0x41 && b[it + 1] == 0x0C && (b[it + 2] shl 8 or b[it + 3]) / 4 > 50 }
    }

    suspend fun volts(bus: EcuBus): Double? = bus.exec("ATRV", 2_000).lines.firstNotNullOfOrNull { Regex("""(\d+(\.\d+)?)\s*V""", RegexOption.IGNORE_CASE).find(it)?.groupValues?.get(1)?.toDoubleOrNull() }

    // ------------------------------------------------------------------------------------ kodirni zapis (FS-UPR-07)

    /** Podatki odgovora 62…; null, če je odgovor nepopoln – skrajšan zapis se ne sme nikoli zapisati nazaj. */
    private suspend fun full(s: Elm327Session, cmd: String): IntArray? {
        val lines = s.execute(cmd, TIMEOUT).lines.map { it.trim() }
        if (ElmResponseParser.isCutShort(lines)) return null
        val declared = lines.firstOrNull { it.length == 3 && it.all { c -> c.isDigit() || c.uppercaseChar() in 'A'..'F' } }?.toInt(16)
        val data = HvDecoder.payload(lines, cmd) ?: return null
        return data.takeIf { it.isNotEmpty() && (declared == null || it.size == declared - cmd.length / 2) }
    }

    /** Zapis, dvakrat enako prebran, če številka dela ustreza. */
    private suspend fun record(s: Elm327Session, c: CarCoding): IntArray? {
        val part = full(s, "22F187")?.map { it.toChar() }?.filter { it.isLetterOrDigit() }?.joinToString("")?.uppercase() ?: return null
        if (!c.parts.matches(part)) return null
        val a = full(s, "22" + CodingCatalog.DID) ?: return null
        return a.takeIf { full(s, "22" + CodingCatalog.DID)?.contentEquals(it) == true }
    }

    /** Trenutne vrednosti nastavitev, ki jih ta avto pozna: id → vrednost. Samo branje. */
    suspend fun readCodings(bus: EcuBus, list: List<CarCoding>): Map<String, Int> = buildMap {
        for ((ecu, l) in list.groupBy { it.ecu }) bus.withHvEcu(ecu) { s ->
            for (same in l.groupBy { it.parts.pattern }.values) {
                val r = record(s, same.first()) ?: continue
                for (c in same) c.value(r)?.let { put(c.id, it) }
            }
        }
    }

    private fun long(cmd: String) = cmd.length > 14

    private suspend fun code(s: Elm327Session, cmd: String, permit: CodingPermit): ControlResult {
        val b = ElmResponseParser.frameBytes(s.execute(if (long(cmd)) "STPX d:$cmd" else cmd, 5_000, permit).lines)
        val service = cmd.take(2).toInt(16)
        val ok = listOf(service + 0x40, cmd.substring(2, 4).toInt(16))
        // krmilnik lahko prej pošlje »počakaj« (7F 2E 78)
        if ((0 until b.size - 1).any { b[it] == ok[0] && b[it + 1] == ok[1] }) return ControlResult.Accepted
        return when (val nrc = (0 until b.size - 2).lastOrNull { b[it] == 0x7F && b[it + 1] == service }?.let { b[it + 2] }) {
            null, 0x78 -> ControlResult.Unconfirmed
            0x33 -> ControlResult.Locked
            else -> ControlResult.Refused(nrc.hex())
        }
    }

    /** [day] = dan od 1. 1. 1970 za datum kodiranja. Uspeh le, če je ponovno prebrani zapis natanko pričakovan. */
    suspend fun writeCoding(bus: EcuBus, c: CarCoding, target: Int, day: Int, before: (Int) -> Unit): ControlResult {
        if (target !in c.options) return ControlResult.Failed("value")
        return bus.withHvEcu(c.ecu) { s ->
            val old = record(s, c) ?: return@withHvEcu ControlResult.Unreadable
            val now = c.value(old) ?: return@withHvEcu ControlResult.Unreadable
            val new = c.changed(old, target)
            before(now)
            if (now == target) return@withHvEcu ControlResult.Accepted
            if (!bus.info.capable) return@withHvEcu ControlResult.NeedsAdapter
            val workshop = full(s, "22F1A5") ?: return@withHvEcu ControlResult.Unreadable
            val permit = CodingPermit(c.ecu.header, old, workshop)
            val write = "2E" + CodingCatalog.DID + new.joinToString("") { it.hex() }
            if (c.ecu.confirm) {
                bus.resetAfter = true // par naslovov odstrani le ponastavitev adapterja
                if (s.execute(CodingCatalog.pair(c.ecu), 1_500, permit).lines.none { it.trim().equals("OK", true) }) return@withHvEcu ControlResult.NeedsAdapter
            }
            val o = code(s, "1003", permit)
            if (o != ControlResult.Accepted) return@withHvEcu if (o == ControlResult.Unconfirmed) ControlResult.Silent else o
            try {
                // brez šifre delavnice (ista, kot že je v krmilniku) in datuma krmilnik kodiranje zavrne (NRC 24)
                val (y, m, d) = Days.ymd(day)
                val date = listOf(y % 100, m, d).joinToString("") { it.toString().padStart(2, '0') }
                for (x in listOf("2EF198" + workshop.joinToString("") { it.hex() }, "2EF199$date")) code(s, x, permit).let { if (it != ControlResult.Accepted) return@withHvEcu it }
                // zapis se začne in konča skupaj s preverjanjem, tudi če uporabnik medtem zapre zaslon
                withContext(NonCancellable) {
                    val w = code(s, write, permit)
                    if (w is ControlResult.Refused || w == ControlResult.Locked) return@withContext w
                    delay(500)
                    if (record(s, c)?.contentEquals(new) == true) ControlResult.Accepted else ControlResult.Unconfirmed
                }
            } finally {
                withContext(NonCancellable) { runCatching { code(s, "1001", permit) } }
            }
        } ?: ControlResult.Silent
    }

    /** za preizkuse: čakanje med vklopom in izklopom naprave */
    internal var holdFactor = 1.0

    /** NRC, pri katerih krmilnik ukaza sploh ne pozna: 11 in 12 (storitev), 31 (podatek) – zgodilo se ni nič. */
    private val unknown = setOf("11", "12", "31")

    private suspend fun send(s: Elm327Session, cmd: String, permit: ControlPermit, long: Boolean = false): ControlResult {
        val service = cmd.take(2).toInt(16)
        val b = ElmResponseParser.frameBytes(s.execute(if (long) "STPX d:$cmd" else cmd, TIMEOUT, permit).lines)
        val nrc = ToyotaHybridDecoder.negative(b, service)
        return when {
            b.take(2).contains(service + 0x40) -> ControlResult.Accepted
            nrc == 0x78 -> ControlResult.Unconfirmed // »počakaj« brez končnega odgovora
            nrc != null -> ControlResult.Refused(nrc.hex())
            else -> ControlResult.Unconfirmed
        }
    }

    suspend fun run(bus: EcuBus, action: CarAction, permit: ControlPermit): ControlResult {
        var last: ControlResult = ControlResult.Silent
        for (r in action.recipes) {
            val result = bus.withHvEcu(r.ecu) { s -> one(bus, s, r, permit) } ?: ControlResult.Silent
            // naslednji zapis le, če pri tem ni bilo poslano še nič drugega kot odpiranje preizkusnega načina oziroma krmilnik ukaza ne pozna
            if (result !is NotOpened) return result as ControlResult
            // »krmilnik ne pozna« ali »adapter ne zmore« pove več kot molk naslova, ki ga avto nima
            if (result.why != ControlResult.Silent && last != ControlResult.NeedsAdapter) last = result.why
        }
        return last
    }

    private class NotOpened(val why: ControlResult)

    private suspend fun one(bus: EcuBus, s: Elm327Session, r: ControlRecipe, permit: ControlPermit): Any {
        if (r.probe != null) {
            val b = ElmResponseParser.frameBytes(s.execute(r.probe, TIMEOUT).lines)
            if (0x62 !in b.take(2)) return NotOpened(ToyotaHybridDecoder.negative(b, 0x22)?.let { ControlResult.Refused(it.hex()) } ?: ControlResult.Silent)
        }
        fun long(c: String) = ControlCatalog.long(r.ecu, c)
        if ((r.on + r.off).any(::long)) {
            if (!bus.info.capable) return NotOpened(ControlResult.NeedsAdapter)
            bus.resetAfter = true // par naslovov odstrani le ponastavitev adapterja
            if (s.execute(ControlCatalog.pair(r.ecu), 1_500, permit).lines.none { it.trim().equals("OK", true) }) return NotOpened(ControlResult.NeedsAdapter)
        }
        if (r.open != null) {
            val o = send(s, r.open, permit)
            if (o != ControlResult.Accepted) return NotOpened(if (o == ControlResult.Unconfirmed) ControlResult.Silent else o)
        }
        var result: ControlResult = ControlResult.Accepted
        var close = r.close
        try {
            for ((i, c) in r.on.withIndex()) {
                var x = send(s, c, permit, long(c))
                if (r.retry != null && x is ControlResult.Refused && x.nrc in setOf("7E", "7F")) {
                    close = "1001"
                    if (send(s, r.retry, permit) == ControlResult.Accepted) x = send(s, c, permit, long(c))
                }
                if (i == 0 && x is ControlResult.Refused && x.nrc in unknown) return NotOpened(x)
                if (x != ControlResult.Accepted) { result = x; if (x is ControlResult.Refused) break }
            }
            if (r.holdMs > 0 && result !is ControlResult.Refused) delay((r.holdMs * holdFactor).toLong())
        } finally {
            // kar je vklopljeno, se izklopi tudi, če uporabnik zapre zaslon
            withContext(NonCancellable) {
                for (c in r.off + listOfNotNull(close)) runCatching { send(s, c, permit, long(c)) }
            }
        }
        return result
    }

    /** Trenutna vrednost: natanko en bajt z eno od znanih vrednosti, sicer null. Branje ničesar ne spremeni. */
    private suspend fun value(s: Elm327Session, x: CarSetting): Int? =
        HvDecoder.payload(s.execute(x.read, TIMEOUT).lines, x.read)?.singleOrNull()?.takeIf { it in x.options }

    suspend fun read(bus: EcuBus, x: CarSetting): Int? = bus.withHvEcu(x.ecu) { s -> value(s, x) }

    /** [before] dobi prebrano prvotno vrednost PRED zapisom, da jo je mogoče vrniti. Uspeh = ponovno prebrana vrednost je nova. */
    suspend fun write(bus: EcuBus, x: CarSetting, target: Int, permit: ControlPermit, before: (Int) -> Unit): ControlResult {
        if (target !in x.options) return ControlResult.Failed("value")
        return bus.withHvEcu(x.ecu) { s ->
            val o = send(s, x.open, permit)
            if (o != ControlResult.Accepted) return@withHvEcu if (o == ControlResult.Unconfirmed) ControlResult.Silent else o
            try {
                val now = value(s, x) ?: return@withHvEcu ControlResult.Unreadable
                before(now)
                if (now == target) return@withHvEcu ControlResult.Accepted
                val w = send(s, x.command(target), permit)
                if (w is ControlResult.Refused) return@withHvEcu w
                delay(200)
                if (value(s, x) == target) ControlResult.Accepted else ControlResult.Unconfirmed
            } finally {
                withContext(NonCancellable) { runCatching { send(s, x.close, permit) } }
            }
        } ?: ControlResult.Silent
    }
}
