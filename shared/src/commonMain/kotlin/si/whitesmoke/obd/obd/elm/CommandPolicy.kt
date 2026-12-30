package si.whitesmoke.obd.obd.elm

import si.whitesmoke.obd.i18n.tr
import si.whitesmoke.obd.obd.body.BodyCatalog
import si.whitesmoke.obd.obd.car.CarCatalog
import si.whitesmoke.obd.obd.control.CodingCatalog
import si.whitesmoke.obd.obd.control.ControlCatalog
import si.whitesmoke.obd.obd.ev.HvCatalog
import si.whitesmoke.obd.obd.discover.Discovery
import si.whitesmoke.obd.obd.modules.ModuleCatalog
import si.whitesmoke.obd.obd.raw.RawCatalog
import si.whitesmoke.obd.obd.toyota.ToyotaEcu
import si.whitesmoke.obd.obd.toyota.ToyotaHybridCatalog
import si.whitesmoke.obd.platform.hex

/**
 * Varovalo SAMO ZA BRANJE (URS-VAR-01, FS-ELM-01).
 *
 * Vsak ukaz, ki gre proti adapterju, mora prej skozi [requireAllowed]. Dovoljen je izključno zaprt seznam:
 *  - nastavitve samega vmesnika ELM327 (ne vozila): ATZ, ATE0, ATL0, ATS0, ATH0, ATSP0, ATI, ATRV, ATDPN,
 *    neobvezno ATAT0/1/2, AT@1 in ATSTxx (poceni kloni nanje vrnejo "?", kar se elegantno preskoči),
 *  - Mode 01 (žive vrednosti), tudi z neobvezno števko števila odgovorov (npr. "010C1"),
 *  - Mode 01 z več PID-i hkrati (npr. "010C0D05", 2–6; zahteva lastnika 12. 12. 2026 – zmogljivi adapterji),
 *  - "STI" in "STDI": ime čipa in adapterja OBDLink (podatek o adapterju, ne gre na vodilo vozila),
 *  - Mode 02, okvir 00 (zamrznjena slika ob napaki, npr. "020C00") – samo branje,
 *  - Mode 03 (pasivno branje shranjenih napak) – točno "03",
 *  - Mode 07 (čakajoče napake) – točno "07" in Mode 0A (trajne napake) – točno "0A" (odločitev lastnika 7. 12. 2026),
 *  - Mode 09 PID 02 (branje VIN, identifikacijske številke vozila) – točno "0902" (odločitev lastnika 6. 12. 2026),
 *  - Mode 09 informacije o krmilniku: 0900 (podprte), 0904 (kalibracija), 0906 (CVN), 0908/090B (števci
 *    delovanja nadzornikov), 090A (ime krmilnika) – odločitev lastnika 7. 12. 2026,
 *  - Mode 06 (rezultati samopreverjanj krmilnika: izpadi vžiga, katalizator, lambda sonde) – "06" + številka
 *    nadzornika (MID), npr. "0600", "06A2" (odločitev lastnika 7. 12. 2026),
 *  - Toyota / Lexus (odločitev lastnika 8. 12. 2026, FS-TOY): izbira krmilnika z ATSH samo na naslove iz [ToyotaEcu]
 *    (in nazaj na 7DF), filter odgovora ATCRA samo na pripadajoče naslove in ATAR (samodejno); Mode 22 (branje po
 *    identifikatorju) samo z identifikatorji iz [ToyotaHybridCatalog] za TRENUTNO izbrani krmilnik; branje napak
 *    drugih krmilnikov "19020D" (UDS), "13" (KWP) in "03",
 *  - električna in hibridna vozila drugih znamk (zahteva lastnika 12. 12. 2026, FS-EV): naslovi in ukazi Mode 21 / 22
 *    samo iz [HvCatalog] in samo za TRENUTNO izbrani krmilnik; zanje še nastavitve vmesnika ATSP6–9 (11- ali 29-bitni
 *    naslovi), ATCP (prednost naslova) in ATFCSH / ATFCSD300000 / ATFCSM (potrditev večokvirnega odgovora). Na teh
 *    krmilnikih ni dovoljeno nič drugega – niti branje niti brisanje napak,
 *  - stanje naprav (luči, vrata, klima …; zahteva lastnika 14. 12. 2026, FS-NAP): naslovi in ukazi Mode 21 / 22 samo iz
 *    [BodyCatalog] in samo za TRENUTNO izbrani krmilnik. Vklapljanje naprav (Mode 2F, 30, 31 …) ostane prepovedano,
 *  - napake vseh krmilnikov različnih znamk (zahteva lastnika 20. 12. 2026, FS-MOD): naslovi samo iz [ModuleCatalog],
 *    na njih le branje napak "19020D" (UDS), na naslovih OBD 7E0–7E7 še "03"; brisanja tu ni. Za drugo vodilo
 *    (MS-CAN, Ford / Mazda) nastavitev adapterja "STP53" (le čip STN; kloni vrnejo »?«), nazaj z ATSP6/8.
 *
 *  - podatki več krmilnikov (kilometri, pnevmatike, akumulator, olje, motor …; zahteva lastnika 24. 12. 2026, FS-KRM):
 *    naslovi in ukazi Mode 21 / 22 samo iz [CarCatalog] in samo za TRENUTNO izbrani krmilnik; nastavitvi adapterja ATCEA
 *    (razširjeni naslov) in ATTA (naslov testerja) le z vrednostmi iz istega seznama.
 *
 *  - vsi ostali javno znani podatki krmilnikov vseh znamk (zahteva lastnika 27. 12. 2026, FS-VSE): naslovi in ukazi Mode 21 / 22
 *    samo iz [RawCatalog] in samo za TRENUTNO izbrani krmilnik; VIN (22F190) in drugi osebni podatki niso na seznamu.
 *
 * Brisanje napak (edina izjema od branja) je dovoljeno le z izrecnim dovoljenjem [ClearPermit], ki ga ustvari samo
 * [si.whitesmoke.obd.obd.ObdManager] po dvojni potrditvi uporabnika:
 *  - "04" na privzetem naslovu (krmilnik motorja – odločitev 7. 12. 2026, FS-DTC-09),
 *  - "14FFFFFF" (UDS), "14FF00" (KWP) ali "04" na krmilniku, ki ima [ToyotaEcu.clearAllowed] (ABS/VSC, instrumentna
 *    plošča, klima – odločitev 8. 12. 2026). Krmilnika hibrida in baterije ter zračnih blazin se ne briše.
 *
 * Upravljanje funkcij vozila (zahteva lastnika 27. 12. 2026, FS-UPR): ukazi iz [ControlCatalog] le z dovolilnico [ControlPermit] in le na
 * krmilniku (naslov in razširjeni naslov), pri katerem so našteti; dolgi gredo z STPX (čip STN). Ustvari jo samo ObdManager po potrditvi uporabnika, ko je preveril, da vozilo miruje.
 *
 * Kodiranje nastavitev (zahteva lastnika 27. 12. 2026, FS-UPR-07): zapis 2E na naslovih iz [CodingCatalog] le s [CodingPermit], ki nosi prej prebrani
 * zapis; novi sme od njega odstopati samo v eni znani nastavitvi. Dolgo sporočilo gre z ukazom adapterja STPX (le čip STN).
 *
 * Vse ostalo (npr. 0400, 08, 2E, 31, 27, 10, ATSH na drug naslov, ATWS, ATPP …) sproži [ReadOnlyViolation].
 * Seznam je namenoma "dovoli samo znano" in ne "prepovej znano slabo".
 */
object CommandPolicy {

    private val allowedAt = setOf(
        "ATZ", "ATE0", "ATL0", "ATS0", "ATH0", "ATSP0", "ATI", "ATRV", "ATDPN",
        "ATAT0", "ATAT1", "ATAT2", "AT@1", "ATAR",
        "STI", "STDI", ModuleCatalog.MS_CAN,
        "ATSP6", "ATSP7", "ATSP8", "ATSP9", "ATFCSD300000", "ATFCSM0", "ATFCSM1", "ATCEA",
    )
    private val atTimeout = Regex("^ATST[0-9A-F]{2}$")
    private val mode01 = Regex("^01[0-9A-F]{2}[1-9]?$")
    private val mode01Batch = Regex("^01([0-9A-F]{2}){2,6}$")
    private val freezeFrame = Regex("^02[0-9A-F]{2}00$")
    /** pasivno branje: 03 shranjene, 07 čakajoče, 0A trajne napake; Mode 09: VIN in podatki o krmilniku */
    private val readCodes = setOf("03", "07", "0A", "0900", "0902", "0904", "0906", "0908", "090A", "090B")
    /** Mode 06: rezultati samopreverjanj (samo branje) */
    private val mode06 = Regex("^06[0-9A-F]{2}$")
    private val mode22 = Regex("^22([0-9A-F]{4})$")

    /** privzeti (funkcionalni) naslov OBD za 11-bitni CAN */
    const val DEFAULT_HEADER = "7DF"

    /** privzeti (funkcionalni) naslov OBD za 29-bitni CAN */
    const val DEFAULT_HEADER_29 = "DB33F1"

    private val headers = ToyotaEcu.entries.map { it.tx }.toSet() + HvCatalog.allowed.keys + BodyCatalog.allowed.keys + ModuleCatalog.headers + CarCatalog.allowed.keys + DEFAULT_HEADER + DEFAULT_HEADER_29
    private val receive = ToyotaEcu.entries.map { it.rx }.toSet() + HvCatalog.receive + BodyCatalog.receive + ModuleCatalog.receive + CarCatalog.receive

    /** branje napak na drugih krmilnikih (le, ko je izbran krmilnik iz [ToyotaEcu]) */
    private val ecuReadCodes = setOf("19020D", "13")

    fun normalize(command: String): String = command.uppercase().replace(" ", "").trim()

    /** Ali je ukaz dovoljen na privzetem naslovu (brez izbranega krmilnika). */
    fun isAllowed(command: String): Boolean = isAllowed(command, null, null)

    /** edini ukaz, ki ni branje, na privzetem naslovu: brisanje napak OBD (Mode 04) */
    const val CLEAR_CODES = "04"

    /** Brisanje napak na drugem krmilniku (UDS / KWP). */
    const val CLEAR_UDS = "14FFFFFF"
    const val CLEAR_KWP = "14FF00"

    /** Ali je ukaz dovoljen; [header] = trenutno izbrani krmilnik (null ali 7DF = privzeto), brisanje samo s [permit]; [ext] = razširjeni naslov (ATCEA). */
    fun isAllowed(command: String, permit: WritePermit?, header: String? = null, ext: String? = null): Boolean {
        val c = normalize(command)
        if (c.isEmpty()) return false
        // nastavitve vmesnika veljajo ne glede na izbrani krmilnik
        if (c in allowedAt || atTimeout.matches(c)) return true
        if (c.startsWith("ATSH")) return c.removePrefix("ATSH").let { it in headers || it in RawCatalog.headers || it in ControlCatalog.headers || it in CodingCatalog.reads }
        if (c.startsWith("ATCRA")) return c.removePrefix("ATCRA").let { it in receive || it in RawCatalog.receive || it in ControlCatalog.receive || it in CodingCatalog.receive }

        if (c.startsWith("ATFCSH")) return c.removePrefix("ATFCSH") .let { it in CodingCatalog.flowHeaders || it in HvCatalog.flowHeaders || it in BodyCatalog.flowHeaders || it in CarCatalog.flowHeaders || it in ModuleCatalog.flowHeaders || it in RawCatalog.flowHeaders || it in ControlCatalog.flowHeaders }
        if (c.startsWith("ATCP")) return c.removePrefix("ATCP") .let { it in HvCatalog.priorities || it in BodyCatalog.priorities || it in CarCatalog.priorities || it in RawCatalog.priorities }
        if (c.startsWith("ATCEA")) return c.removePrefix("ATCEA").let { it in CarCatalog.extended || it in ModuleCatalog.extended || it in RawCatalog.extended || it in ControlCatalog.extended }
        if (c.startsWith("ATTA")) return c.removePrefix("ATTA").let { it in CarCatalog.testers || it in ModuleCatalog.testers || it in RawCatalog.testers || it in ControlCatalog.testers }
        if (c.startsWith("ATFCSD")) return c.removePrefix("ATFCSD").let { it.endsWith("300000") && it.removeSuffix("300000").let { e -> e in CarCatalog.extended || e in ModuleCatalog.extended || e in RawCatalog.extended || e in ControlCatalog.extended } }

        val unit = header?.let { ControlCatalog.key(it, ext) }
        if (ControlCatalog.reads[unit]?.contains(c) == true) return true // trenutna nastavitev: le branje
        if (permit is DiscoveryPermit) return header != null && permit.allows(unit!!, c) // iskanje neznanih podatkov: le branje, na naštetih naslovih
        if (permit is CodingPermit) return c in CodingCatalog.pairs || (header != null && permit.allows(header, payload(c)))
        if (header != null && CodingCatalog.reads[header]?.contains(c) == true) return true // kodirni zapis in številka dela: le branje
        if (permit is ControlPermit) return c in ControlCatalog.pairs || ControlCatalog.controls[unit]?.contains(payload(c)) == true // z njo NIČ drugega
        if (header != null && BodyCatalog.allowed[header]?.contains(c) == true) return true // stanje naprav: le naštete poizvedbe
        if (header != null && CarCatalog.allowed[header]?.contains(c) == true) return true // podatki krmilnikov: le naštete poizvedbe
        if (header != null && ModuleCatalog.allows(header, c)) return true // napake krmilnikov drugih znamk: le branje
        if (header != null && (c.startsWith("21") || c.startsWith("22")) && RawCatalog.allows(header, c)) return true // vsi javno znani podatki: le naštete poizvedbe
        HvCatalog.allowed[header]?.let { return c in it } // električna in hibridna vozila: le naštete poizvedbe
        val default = header == null || header == DEFAULT_HEADER || header == DEFAULT_HEADER_29
        val ecu = if (default) null else ToyotaEcu.byTx(header)
        if (!default && ecu == null) return false // neznan naslov – nič proti vozilu

        if (ecu == null) {
            if (mode01.matches(c) || mode01Batch.matches(c) || freezeFrame.matches(c) || mode06.matches(c) || c in readCodes) return true
            return permit is ClearPermit && c == CLEAR_CODES
        }
        // izbran je drug krmilnik: samo branje iz kataloga, napake in (z dovoljenjem) brisanje napak
        mode22.matchEntire(c)?.let { m ->
            val did = m.groupValues[1].toInt(16)
            return did in ToyotaHybridCatalog.allowed[ecu].orEmpty()
        }
        if (c in ecuReadCodes || c == "03") return true
        if (permit is ClearPermit && ecu.clearAllowed && (c == CLEAR_UDS || c == CLEAR_KWP || c == CLEAR_CODES)) return true
        return false
    }

    private const val LONG = "STPXD:"

    /** Ukaz vozilu: pri dolgih sporočilih (STPX) tisto, kar adapter pošlje po vodilu. */
    fun payload(normalized: String): String = normalized.removePrefix(LONG)

    fun requireAllowed(command: String, permit: WritePermit? = null, header: String? = null, ext: String? = null) {
        if (!isAllowed(command, permit, header, ext)) throw ReadOnlyViolation(command)
    }
}

/** Izrecno dovoljenje za brisanje napak – ustvari se šele po dvojni potrditvi uporabnika. */
class ClearPermit internal constructor() : WritePermit

/** Izrecno dovoljenje za en ukaz iz [ControlCatalog] – po potrditvi uporabnika in preverjenem mirovanju vozila (FS-UPR-02). */
class ControlPermit internal constructor() : WritePermit

/** Dovoljenje za spremembo ene nastavitve v kodirnem zapisu [record], pravkar prebranem iz krmilnika [header] (FS-UPR-07). */
class CodingPermit internal constructor(private val header: String, record: IntArray, workshop: IntArray) : WritePermit {
    private val old = record.copyOf()
    private val login = "2EF198" + workshop.joinToString("") { it.hex() }

    internal fun allows(h: String, c: String): Boolean = h == header && when {
        c == "1003" || c == "1001" -> true
        c == login || date.matches(c) -> true
        c.startsWith("2E" + CodingCatalog.DID) && c.length == 6 + old.size * 2 && c.drop(6).all { it in "0123456789ABCDEF" } ->
            CodingCatalog.writes(h, old, c.drop(6).chunked(2).map { it.toInt(16) }.toIntArray())
        else -> false
    }

    private companion object { val date = Regex("^2EF199[0-9]{6}$") }
}

/**
 * Dovoljenje za iskanje neobjavljenih podatkov (FS-ISK-02): le BRANJE po identifikatorju (21xx, 22xxxx; največ trije 22 v eni poizvedbi) in le na krmilnikih [units]
 * (»naslov« ali »naslov/razširjeni«), brez identifikacije krmilnika in vozila. Ustvari ga ObdManager, ko uporabnik požene iskanje.
 */
class DiscoveryPermit internal constructor(private val units: Set<String>) : WritePermit {
    internal fun allows(unit: String, c: String): Boolean = unit in units && read.matches(c) &&
        if (c.startsWith("22")) c.drop(2).chunked(4).none { Discovery.isPrivate("22$it") } else !Discovery.isPrivate(c)

    private companion object { val read = Regex("^(21[0-9A-F]{2}|22([0-9A-F]{4}){1,3})$") }
}

/** Dovolilnica za ukaz zunaj stalnega seznama. */
sealed interface WritePermit

class ReadOnlyViolation(command: String) :
    IllegalArgumentException(tr("Ukaz \"$command\" ni dovoljen – aplikacija deluje samo v načinu branja.", "Command \"$command\" is not allowed – the app only reads."))
