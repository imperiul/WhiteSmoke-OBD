package si.whitesmoke.obd.obd

import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import si.whitesmoke.obd.i18n.tr
import si.whitesmoke.obd.obd.elm.ClearPermit
import si.whitesmoke.obd.obd.elm.CommandPolicy
import si.whitesmoke.obd.obd.elm.Elm327Session
import si.whitesmoke.obd.obd.elm.ElmInfo
import si.whitesmoke.obd.obd.elm.ElmReply
import si.whitesmoke.obd.obd.ev.HvEcu
import si.whitesmoke.obd.obd.modules.DiagModule
import si.whitesmoke.obd.obd.modules.ModuleBus
import si.whitesmoke.obd.obd.modules.ModuleCatalog
import si.whitesmoke.obd.obd.toyota.ToyotaEcu

/**
 * Vodilo ene povezave. Poizvedbe na privzetem naslovu gredo skozi [exec], izbira drugega krmilnika ([withEcu],
 * [withHvEcu]) pa zaklene vodilo za ves čas – tako se standardna poizvedba nikoli ne pošlje drugemu krmilniku
 * (CommandPolicy bi jo tudi zavrnila). Naslov se vrne na privzetega tudi, če uporabnik branje prekine.
 */
internal class EcuBus(private val session: Elm327Session, val info: ElmInfo, val log: (String) -> Unit) {
    private val lock = Mutex()

    suspend fun exec(command: String, timeoutMs: Long, permit: ClearPermit? = null): ElmReply =
        lock.withLock { session.execute(command, timeoutMs, permit) }

    private val wideAddress: Boolean get() = info.protocolCode == "7" || info.protocolCode == "9"

    /** Ali vozilo uporablja 11-bitni CAN – le tam se krmilniki naslavljajo z ATSH (Toyota od ~2008). */
    val canAddressEcus: Boolean get() = info.protocolCode == "6" || info.protocolCode == "8"

    /**
     * Izbere krmilnik (ATSH + ATCRA), izvede [block] in se vrne na privzeti naslov. Če adapter naslova ne potrdi,
     * se ne pošlje nič in vrne null.
     */
    suspend fun <T> withEcu(ecu: ToyotaEcu, block: suspend (Elm327Session) -> T): T? = lock.withLock {
        val s = session
        try {
            s.execute("ATSH" + ecu.tx, 1_500)
            if (s.header != ecu.tx) return@withLock null
            s.execute("ATCRA" + ecu.rx, 1_500) // filter odgovorov; kloni brez podpore vrnejo "?" – ni nujen
            block(s)
        } finally {
            withContext(NonCancellable) { restoreHeader() }
        }
    }

    private suspend fun restoreHeader() {
        val s = session
        runCatching { s.execute("ATAR", 1_000) }
        runCatching { s.execute("ATSH" + if (wideAddress) CommandPolicy.DEFAULT_HEADER_29 else CommandPolicy.DEFAULT_HEADER, 1_500) }
        if (s.header != null) {
            // adapter ni potrdil vrnitve – ponastavitev in osnovne nastavitve (kot ob povezavi)
            log(tr("Naslov ni potrjen – ponastavitev vmesnika", "Address not confirmed – resetting the adapter"))
            runCatching { s.execute("ATZ", 3_000) }
            delay(300)
            for (c in listOf("ATE0", "ATL0", "ATS0", "ATH0", "ATSP0")) runCatching { s.execute(c, 1_500) }
        }
    }

    /** Ali je adapter že zavrnil drugo vodilo (MS-CAN) – poceni kloni ga ne poznajo; ne poskuša se znova. */
    @kotlin.concurrent.Volatile var msCanRefused = false
        private set

    /**
     * Krmilnik iz [ModuleCatalog] (napake drugih znamk): po potrebi preklop na vodilo MS-CAN (STP53, le čip STN), nato
     * ATSH + ATCRA, [block] in vrnitev na prejšnji protokol in privzeti naslov. Null = adapter naslova ali vodila ne potrdi.
     */
    suspend fun <T> withModule(m: DiagModule, block: suspend (Elm327Session) -> T): T? = lock.withLock {
        val s = session
        val code = info.protocolCode
        val ms = m.bus == ModuleBus.MS
        if (ms && (msCanRefused || !info.capable || code == null)) return@withLock null
        var switched = false
        try {
            if (ms) {
                val r = s.execute(ModuleCatalog.MS_CAN, 1_500)
                if (r.lines.none { it.trim().equals("OK", true) }) { msCanRefused = true; return@withLock null }
                switched = true
            }
            s.execute("ATSH" + m.tx, 1_500)
            if (s.header != m.tx) return@withLock null
            s.execute("ATCRA" + m.rx, 1_500)
            block(s)
        } finally {
            withContext(NonCancellable) {
                if (switched) runCatching { s.execute("ATSP$code", 1_500) }
                restoreHeader()
            }
        }
    }

    /**
     * Kot [withEcu], za krmilnike iz HvCatalog in BodyCatalog: po potrebi še protokol (11/29 bitov), prednost naslova in potrditev
     * večokvirnih odgovorov. Vse so nastavitve adapterja; na koncu se vrnejo na prejšnje.
     */
    suspend fun <T> withHvEcu(ecu: HvEcu?, block: suspend (Elm327Session) -> T): T? = lock.withLock {
        val s = session
        if (ecu == null) return@withLock block(s) // standardni PID-i na privzetem naslovu
        val code = info.protocolCode
        val switch = ecu.extended != wideAddress
        fun ok(r: ElmReply) = r.lines.any { it.trim().equals("OK", true) }
        var flow = false
        var ext = false
        try {
            if (switch && !ok(s.execute(if (ecu.extended) "ATSP7" else "ATSP6", 1_500))) return@withLock null
            if (ecu.priority != null && !ok(s.execute("ATCP" + ecu.priority, 1_500))) return@withLock null
            s.execute("ATSH" + ecu.header, 1_500)
            if (s.header != ecu.header) return@withLock null
            s.execute("ATCRA" + ecu.rx, 1_500)
            if (ecu.ext != null) {
                // razširjeni naslov: če ga adapter ne pozna, se temu krmilniku ne pošlje nič
                ext = true
                if (!ok(s.execute("ATTA" + (ecu.tester ?: "F1"), 1_000)) || !ok(s.execute("ATCEA" + ecu.ext, 1_000))) return@withLock null
            }
            if (ecu.flow) {
                // brez potrditve pošlje krmilnik le prvi okvir; če je adapter ne zna, delajo vsaj kratki odgovori
                flow = ok(s.execute("ATFCSH" + ecu.header, 1_000)) && ok(s.execute("ATFCSD" + ecu.ext.orEmpty() + "300000", 1_000)) && ok(s.execute("ATFCSM1", 1_000))
            }
            block(s)
        } finally {
            withContext(NonCancellable) {
                if (flow) runCatching { s.execute("ATFCSM0", 1_000) }
                if (ecu.priority != null && ecu.priority != "18") runCatching { s.execute("ATCP18", 1_000) }
                if (switch && code != null) runCatching { s.execute("ATSP$code", 1_500) }
                restoreHeader()
                if (ext) clearExtended()
            }
        }
    }

    /** Izklop razširjenega naslova; če adapter tega ne potrdi, bi bile vse naslednje poizvedbe napačne – ponastavitev. */
    private suspend fun clearExtended() {
        val s = session
        runCatching { s.execute("ATTAF1", 1_000) }
        val off = runCatching { s.execute("ATCEA", 1_000).lines.any { it.trim().equals("OK", true) || it.trim() == "?" } }.getOrDefault(false)
        if (off) return
        log(tr("Razširjeni naslov ni izklopljen – ponastavitev vmesnika", "Extended address not cleared – resetting the adapter"))
        runCatching { s.execute("ATZ", 3_000) }
        delay(300)
        for (c in listOf("ATE0", "ATL0", "ATS0", "ATH0", "ATSP0")) runCatching { s.execute(c, 1_500) }
    }
}
