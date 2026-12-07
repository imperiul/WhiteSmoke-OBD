package si.whitesmoke.obd.obd.elm

/**
 * Varovalo SAMO ZA BRANJE (URS-VAR-01, FS-ELM-01).
 *
 * Vsak ukaz, ki gre proti adapterju, mora prej skozi [requireAllowed]. Dovoljen je izključno zaprt seznam:
 *  - nastavitve samega vmesnika ELM327 (ne vozila): ATZ, ATE0, ATL0, ATS0, ATH0, ATSP0, ATI, ATRV, ATDPN,
 *    neobvezno ATAT0/1/2, AT@1 in ATSTxx (poceni kloni nanje vrnejo "?", kar se elegantno preskoči),
 *  - Mode 01 (žive vrednosti), tudi z neobvezno števko števila odgovorov (npr. "010C1"),
 *  - Mode 03 (pasivno branje shranjenih napak) – točno "03",
 *  - Mode 07 (čakajoče napake) – točno "07" in Mode 0A (trajne napake) – točno "0A" (odločitev lastnika 7. 12. 2026),
 *  - Mode 09 PID 02 (branje VIN, identifikacijske številke vozila) – točno "0902" (odločitev lastnika 6. 12. 2026),
 *  - Mode 09 informacije o krmilniku: 0900 (podprte), 0904 (kalibracija), 0906 (CVN), 0908/090B (števci
 *    delovanja nadzornikov), 090A (ime krmilnika) – odločitev lastnika 7. 12. 2026,
 *  - Mode 06 (rezultati samopreverjanj krmilnika: izpadi vžiga, katalizator, lambda sonde) – "06" + številka
 *    nadzornika (MID), npr. "0600", "06A2" (odločitev lastnika 7. 12. 2026).
 *
 * Edina izjema od branja je **brisanje napak OBD – točno "04"** (odločitev lastnika 7. 12. 2026, FS-DTC-09). Ta ukaz
 * redna pot ([isAllowed]) še vedno zavrne; dovoljen je le z izrecnim dovoljenjem [ClearPermit], ki ga ustvari samo
 * [si.whitesmoke.obd.obd.ObdManager.clearCodes] po dvojni potrditvi uporabnika.
 *
 * Vse ostalo (npr. 0400, 08, 14, 2E, 31, ATSH, ATWS, ATPP …) sproži [ReadOnlyViolation].
 * Seznam je namenoma "dovoli samo znano" in ne "prepovej znano slabo".
 */
object CommandPolicy {

    private val allowedAt = setOf(
        "ATZ", "ATE0", "ATL0", "ATS0", "ATH0", "ATSP0", "ATI", "ATRV", "ATDPN",
        "ATAT0", "ATAT1", "ATAT2", "AT@1",
    )
    private val atTimeout = Regex("^ATST[0-9A-F]{2}$")
    private val mode01 = Regex("^01[0-9A-F]{2}[1-9]?$")
    /** pasivno branje: 03 shranjene, 07 čakajoče, 0A trajne napake; Mode 09: VIN in podatki o krmilniku */
    private val readCodes = setOf("03", "07", "0A", "0900", "0902", "0904", "0906", "0908", "090A", "090B")
    /** Mode 06: rezultati samopreverjanj (samo branje) */
    private val mode06 = Regex("^06[0-9A-F]{2}$")

    fun normalize(command: String): String = command.uppercase().replace(" ", "").trim()

    fun isAllowed(command: String): Boolean {
        val c = normalize(command)
        if (c.isEmpty()) return false
        return c in allowedAt || atTimeout.matches(c) || mode01.matches(c) || mode06.matches(c) || c in readCodes
    }

    /** edini ukaz, ki ni branje: brisanje napak OBD (Mode 04) */
    const val CLEAR_CODES = "04"

    /** Ali je ukaz dovoljen; "04" samo z [permit]. */
    fun isAllowed(command: String, permit: ClearPermit?): Boolean =
        isAllowed(command) || (permit != null && normalize(command) == CLEAR_CODES)

    fun requireAllowed(command: String, permit: ClearPermit? = null) {
        if (!isAllowed(command, permit)) throw ReadOnlyViolation(command)
    }
}

/** Izrecno dovoljenje za brisanje napak (Mode 04) – ustvari se šele po dvojni potrditvi uporabnika. */
class ClearPermit internal constructor()

class ReadOnlyViolation(command: String) :
    IllegalArgumentException("Ukaz \"$command\" ni dovoljen – aplikacija deluje samo v načinu branja.")
