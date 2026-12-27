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
import si.whitesmoke.obd.obd.elm.ElmResponseParser
import si.whitesmoke.obd.obd.elm.ElmStatus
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

    /**
     * Vpraša na privzetem naslovu in odgovor razdeli po krmilnikih (FS-ELM-11). Če se večokvirni odgovori več krmilnikov
     * prepletejo, vsakega prebere posebej s filtrom odgovorov (ATCRA – le nastavitev adapterja); izgubljen del vpraša znova.
     * Kar kljub temu manjka, ostane označeno ([ElmResponseParser.Messages.complete]).
     */
    suspend fun ask(command: String, timeoutMs: Long): Pair<ElmReply, ElmResponseParser.Messages> = lock.withLock {
        val mode = command.take(2).toInt(16)
        fun split(r: ElmReply) = ElmResponseParser.messages(if (r.isOk) r.lines else emptyList(), mode, info.isCan)
        var r = session.execute(command, timeoutMs)
        var m = split(r)
        var tries = 0
        while (m.cut && m.mixed == 0 && ++tries < 3) { r = session.execute(command, timeoutMs); m = split(r) }
        if (m.mixed == 0) return@withLock r to m
        // toliko krmilnikov je odgovorilo: v več okvirih ali v enem
        val want = m.mixed + m.single
        val got = mutableListOf<IntArray>()
        var units = 0
        var clean = true
        val s = session
        try {
            for (u in if (wideAddress) ModuleCatalog.obd29 else ModuleCatalog.obd) {
                if (!ok(s.execute("ATCRA" + u.rx, 1_500))) break
                var one = split(s.execute(command, timeoutMs))
                if (one.cut) one = split(s.execute(command, timeoutMs))
                if (one.list.isEmpty()) continue
                got += one.list
                if (!one.complete) clean = false
                if (++units == want) break
            }
        } finally {
            withContext(NonCancellable) { restore(listOf("ATAR")) }
        }
        if (units < want) r to m else r to ElmResponseParser.Messages(got, 0, 0, !clean, m.refused)
    }

    val wideAddress: Boolean get() = info.protocolCode == "7" || info.protocolCode == "9"

    /** Ali vozilo uporablja 11-bitni CAN – le tam se krmilniki naslavljajo z ATSH (Toyota od ~2008). */
    val canAddressEcus: Boolean get() = info.protocolCode == "6" || info.protocolCode == "8"

    private fun ok(r: ElmReply) = r.lines.any { it.trim().equals("OK", true) }

    /** Ali je adapter nastavitev morda sprejel: »?« pomeni ne, iztek časa pa, da tega ne vemo. */
    private fun maybe(r: ElmReply) = r.status != ElmStatus.UNKNOWN_COMMAND

    /**
     * Izbere krmilnik (ATSH + ATCRA), izvede [block] in se vrne na privzeti naslov. Če adapter naslova ne potrdi,
     * se ne pošlje nič in vrne null.
     */
    suspend fun <T> withEcu(ecu: ToyotaEcu, block: suspend (Elm327Session) -> T): T? = lock.withLock {
        val s = session
        var undo = emptyList<String>()
        try {
            s.execute("ATSH" + ecu.tx, 1_500)
            if (s.header != ecu.tx) return@withLock null
            undo = listOf("ATAR")
            if (!maybe(s.execute("ATCRA" + ecu.rx, 1_500))) undo = emptyList() // filter odgovorov; kloni brez podpore vrnejo "?" – ni nujen
            block(s)
        } finally {
            withContext(NonCancellable) { restore(undo) }
        }
    }

    /** Po dolgem sporočilu (kodiranje) naj se adapter ponastavi, da v njem ne ostane tuj par naslovov. */
    var resetAfter = false

    /**
     * Vrne nastavitve adapterja na prejšnje. Česar adapter tudi v drugo ne potrdi, bi pokvarilo vse naslednje poizvedbe
     * (napačen filter, vodilo ali naslov), zato sledi ponastavitev in osnovne nastavitve kot ob povezavi.
     */
    private suspend fun restore(undo: List<String>) {
        val s = session
        suspend fun sure(c: String) = (1..2).any { runCatching { ok(s.execute(c, 1_500)) }.getOrDefault(false) }
        val clean = undo.map { sure(it) }.all { it }
        val home = "ATSH" + if (wideAddress) CommandPolicy.DEFAULT_HEADER_29 else CommandPolicy.DEFAULT_HEADER
        if (!resetAfter && sure(home) && clean && s.header == null) return
        resetAfter = false
        log(tr("Ponastavitev vmesnika na osnovne nastavitve", "Resetting the adapter to its basic settings"))
        runCatching { s.execute("ATZ", 3_000) }
        delay(300)
        for (c in listOf("ATE0", "ATL0", "ATS0", "ATH0")) runCatching { s.execute(c, 1_500) }
        // znani protokol; če ga adapter ne sprejme, naj ga poišče sam
        if (info.protocolCode !in listOf("6", "7", "8", "9") || !sure("ATSP" + info.protocolCode)) sure("ATSP0")
    }

    /** Ali je adapter že zavrnil drugo vodilo (MS-CAN) – poceni kloni ga ne poznajo; ne poskuša se znova. */
    @kotlin.concurrent.Volatile var msCanRefused = false
        private set

    /** Ali se sme poskusiti na vodilu MS-CAN: krmilnik [ecu] vozila Ford ali Mazda, adapter s čipom STN. */
    fun canTryMs(ecu: HvEcu, fordOrMazda: Boolean): Boolean =
        fordOrMazda && ecu.header in ModuleCatalog.msHeaders && info.capable && !msCanRefused && canAddressEcus

    /** Krmilnik iz [ModuleCatalog] (napake krmilnikov vseh znamk). */
    suspend fun <T> withModule(m: DiagModule, block: suspend (Elm327Session) -> T): T? = withHvEcu(m.ecu, m.bus == ModuleBus.MS, block)

    /**
     * Kot [withEcu], za krmilnike iz ostalih katalogov: po potrebi še protokol (11/29 bitov), prednost naslova in potrditev
     * večokvirnih odgovorov; [ms] = drugo vodilo MS-CAN (STP53, le čip STN). Vse so nastavitve adapterja; na koncu se
     * vrnejo na prejšnje. Null = adapter naslova ali vodila ne potrdi.
     */
    suspend fun <T> withHvEcu(ecu: HvEcu?, ms: Boolean = false, block: suspend (Elm327Session) -> T): T? = lock.withLock {
        val s = session
        if (ecu == null) return@withLock block(s) // standardni PID-i na privzetem naslovu
        val code = info.protocolCode
        if (ms && (ecu.extended || msCanRefused || !info.capable || code == null)) return@withLock null
        val switch = ms || ecu.extended != wideAddress
        // hitrost vodila mora ostati ista: 6/7 = 500, 8/9 = 250 kbit/s
        val slowBus = code == "8" || code == "9"
        // kaj je treba na koncu vrniti, v tem vrstnem redu
        val undo = mutableListOf<String>()
        try {
            if (ms) {
                undo += "ATSP$code"
                val r = s.execute(ModuleCatalog.MS_CAN, 1_500)
                if (!ok(r)) { if (!maybe(r)) { msCanRefused = true; undo.clear() }; return@withLock null }
            } else if (switch) {
                if (code != null) undo += "ATSP$code"
                if (!ok(s.execute(if (ecu.extended) (if (slowBus) "ATSP9" else "ATSP7") else (if (slowBus) "ATSP8" else "ATSP6"), 1_500))) return@withLock null
            }
            if (ecu.priority != null) {
                if (ecu.priority != "18") undo.add(0, "ATCP18")
                if (!ok(s.execute("ATCP" + ecu.priority, 1_500))) return@withLock null
            }
            s.execute("ATSH" + ecu.header, 1_500)
            if (s.header != ecu.header) return@withLock null
            undo += "ATAR"
            if (!maybe(s.execute("ATCRA" + ecu.rx, 1_500))) undo -= "ATAR"
            if (ecu.ext != null) {
                // razširjeni naslov: če ga adapter ne pozna, se temu krmilniku ne pošlje nič
                val ta = s.execute("ATTA" + (ecu.tester ?: "F1"), 1_000)
                if (maybe(ta)) undo += "ATTAF1"
                if (!ok(ta)) return@withLock null
                val cea = s.execute("ATCEA" + ecu.ext, 1_000)
                if (maybe(cea)) undo += "ATCEA"
                if (!ok(cea)) return@withLock null
            }
            if (ecu.confirm && ok(s.execute("ATFCSH" + ecu.flowId, 1_000)) && ok(s.execute("ATFCSD" + ecu.ext.orEmpty() + "300000", 1_000))) {
                // brez potrditve pošlje krmilnik le prvi okvir; če je adapter ne zna, delajo vsaj kratki odgovori
                if (maybe(s.execute("ATFCSM1", 1_000))) undo += "ATFCSM0"
            }
            block(s)
        } finally {
            withContext(NonCancellable) { restore(undo) }
        }
    }
}
