package si.whitesmoke.obd.obd.control

import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import si.whitesmoke.obd.obd.EcuBus
import si.whitesmoke.obd.obd.elm.ControlPermit
import si.whitesmoke.obd.obd.elm.Elm327Session
import si.whitesmoke.obd.obd.elm.ElmResponseParser
import si.whitesmoke.obd.obd.ev.HvDecoder
import si.whitesmoke.obd.obd.toyota.ToyotaHybridDecoder
import si.whitesmoke.obd.platform.hex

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

    private suspend fun send(s: Elm327Session, cmd: String, permit: ControlPermit): ControlResult {
        val service = cmd.take(2).toInt(16)
        val b = ElmResponseParser.frameBytes(s.execute(cmd, TIMEOUT, permit).lines)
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
            val result = bus.withHvEcu(r.ecu) { s -> one(s, r, permit) } ?: ControlResult.Silent
            // naslednji zapis le, če pri tem ni bilo poslano še nič drugega kot odpiranje preizkusnega načina
            if (result !is NotOpened) return result as ControlResult
            last = result.why
        }
        return last
    }

    private class NotOpened(val why: ControlResult)

    private suspend fun one(s: Elm327Session, r: ControlRecipe, permit: ControlPermit): Any {
        if (r.open != null) {
            val o = send(s, r.open, permit)
            if (o != ControlResult.Accepted) return NotOpened(if (o == ControlResult.Unconfirmed) ControlResult.Silent else o)
        }
        var result: ControlResult = ControlResult.Accepted
        try {
            for (c in r.on) {
                val x = send(s, c, permit)
                if (x != ControlResult.Accepted) { result = x; if (x is ControlResult.Refused) break }
            }
            if (r.holdMs > 0 && result !is ControlResult.Refused) delay(r.holdMs)
        } finally {
            // kar je vklopljeno, se izklopi tudi, če uporabnik zapre zaslon
            withContext(NonCancellable) {
                for (c in r.off + listOfNotNull(r.close)) runCatching { send(s, c, permit) }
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
