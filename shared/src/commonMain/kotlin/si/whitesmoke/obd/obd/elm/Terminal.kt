package si.whitesmoke.obd.obd.elm

import si.whitesmoke.obd.i18n.L
import si.whitesmoke.obd.obd.pid.PidCatalog
import si.whitesmoke.obd.platform.fixed

/**
 * Terminal za ukaze (FS-TRM-01, odločitev lastnika 21. 12. 2026): ožji od [CommandPolicy] – samo branje standardnih podatkov
 * in podatki o adapterju. Nastavitve adapterja, naslavljanje krmilnikov in brisanje napak tu niso na voljo.
 */
object Terminal {
    private val adapter = setOf("ATI", "AT@1", "ATRV", "ATDPN", "STI", "STDI")
    private val readModes = setOf("01", "02", "03", "06", "07", "09", "0A")

    const val MAX_LENGTH = 16

    /** null = ukaz se sme poslati; sicer razlaga, zakaj ne. */
    fun refusal(input: String): L? {
        val c = CommandPolicy.normalize(input)
        return when {
            c in adapter -> null
            c.startsWith("AT") || c.startsWith("ST") -> L(
                "Ta ukaz spreminja nastavitve adapterja in bi lahko prekinil branje. Dovoljeni so ATI, AT@1, ATRV, ATDPN, STI in STDI.",
                "This command changes the adapter settings and could break the reading. Allowed: ATI, AT@1, ATRV, ATDPN, STI and STDI.")
            c.length % 2 != 0 && !(c.length == 5 && c.startsWith("01")) || c.isEmpty() || c.any { it !in "0123456789ABCDEF" } -> L(
                "To ni ukaz OBD. Vpišite pare šestnajstiških znakov, npr. 010C za vrtljaje.",
                "This is not an OBD command. Enter pairs of hexadecimal characters, e.g. 010C for engine speed.")
            c.startsWith("04") || c.startsWith("14") -> L(
                "Ta ukaz briše napake. To gre samo v Diagnoza → Brisanje napak, kjer aplikacija prej pokaže posledice.",
                "This command clears fault codes. Use Diagnosis → Clear codes, where the app shows the consequences first.")
            c.take(2) !in readModes -> L(
                "Ta ukaz ne sodi med standardno branje: lahko bi pisal v krmilnik ali vklopil napravo. Aplikacija samo bere, zato ga ne pošlje.",
                "This command is not standard reading: it could write to a control unit or switch a device on. The app only reads, so it is not sent.")
            CommandPolicy.isAllowed(c) -> null
            else -> L(
                "Oblika ukaza ni prava. Primeri: 010C, 0105, 020C00, 03, 07, 0A, 0600, 0902.",
                "The command format is not right. Examples: 010C, 0105, 020C00, 03, 07, 0A, 0600, 0902.")
        }
    }

    /** Pomen odgovora na en PID (Mode 01), če ga aplikacija pozna. */
    fun explain(command: String, lines: List<String>, scale: si.whitesmoke.obd.obd.pid.PidScale = si.whitesmoke.obd.obd.pid.PidScale.NONE): List<String> {
        val c = CommandPolicy.normalize(command)
        if (!c.startsWith("01") || c.length !in 4..5) return emptyList()
        val pid = c.substring(2, 4).toInt(16)
        val data = ElmResponseParser.extractMode01(lines, pid) ?: return emptyList()
        return PidCatalog.forPid(pid).mapNotNull { d -> d.decodeOrNull(data)?.let { scale.apply(d.key, it) }?.let { "${d.name.get()}: ${it.fixed(d.decimals)} ${d.unit}".trim() } }
    }
}
