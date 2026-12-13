package si.whitesmoke.obd.obd.elm

import si.whitesmoke.obd.i18n.tr
import si.whitesmoke.obd.platform.hex

import kotlinx.coroutines.delay
import si.whitesmoke.obd.obd.pid.SupportedPids

/** Rezultat inicializacije (FS-ELM-04). */
data class ElmInfo(
    val version: String?,
    val protocolCode: String?,
    val protocolName: String,
    val isCan: Boolean,
    val supported: Set<Int>,
    val skippedCommands: List<String>,
    /** čip STN (npr. OBDLink MX+, »STN2255 v5.6.19«); null = navaden ELM327 ali klon */
    val stnChip: String? = null,
    /** ime adapterja, kot ga pove sam (»OBDLink MX+ r3.1.1«) */
    val device: String? = null,
) {
    /** zmogljiv adapter: hitri način in več vrednosti v eni poizvedbi */
    val capable: Boolean get() = stnChip != null
}

/**
 * Inicializacija vmesnika in odkrivanje podprtih PID-jev (FS-ELM-04, FS-PID-04).
 * Uporablja samo osnovne ukaze, ki jih poznajo tudi najcenejši kloni; neobvezne ukaze preskoči, če vrnejo "?".
 */
class Elm327Initializer(private val session: Elm327Session, private val progress: (String) -> Unit = {}) {

    suspend fun initialize(optional: List<String>): ElmInfo {
        val skipped = mutableListOf<String>()

        progress("ATZ")
        var reset = session.execute("ATZ", 3_000)
        if (reset.status == ElmStatus.TIMEOUT) {
            delay(500)
            reset = session.execute("ATZ", 4_000) // nekateri kloni se po vklopu zbudijo počasi
        }
        delay(300) // klon po ponastavitvi potrebuje trenutek
        val version = (reset.lines.firstOrNull { it.contains("ELM", true) }
            ?: session.execute("ATI", 1_500).lines.firstOrNull { it.contains("ELM", true) })?.trim()

        for (cmd in listOf("ATE0", "ATL0", "ATS0", "ATH0", "ATSP0")) {
            progress(cmd)
            val r = session.execute(cmd, 1_500)
            if (!r.isOk) skipped += cmd // tudi osnovni ukaz lahko na klonu "ne prime" – razčlenjevalnik to prenese
        }
        // zmogljivi adapterji (OBDLink …) se predstavijo na STI; kloni vrnejo »?« in ostanejo v varčnem načinu
        val stn = runCatching { session.execute("STI", 1_000) }.getOrNull()?.lines
            ?.firstOrNull { it.contains("STN", true) }?.trim()
        val device = if (stn == null) null else session.execute("STDI", 1_000).takeIf { it.isOk }?.lines?.firstOrNull()?.trim()
        for (cmd in if (stn != null) (optional + "ATAT2").distinct() else optional) {
            val r = session.execute(cmd, 1_000)
            if (!r.isOk) skipped += cmd
        }

        // odkrivanje podprtih PID-jev; prva poizvedba sproži iskanje protokola (SEARCHING... lahko traja ~10 s)
        progress("0100")
        val supported = mutableSetOf<Int>()
        for (base in SupportedPids.RANGES) {
            val cmd = "01" + base.hex()
            val r = session.execute(cmd, if (base == 0) 12_000 else 2_000)
            if (base == 0 && r.status == ElmStatus.UNABLE_TO_CONNECT) {
                throw VehicleNotRespondingException()
            }
            val masks = ElmResponseParser.extractAll(r.lines, 0x41, base)
            if (masks.isEmpty()) break
            masks.forEach { supported += SupportedPids.decode(base, it) } // več krmilnikov: unija
            if (!SupportedPids.hasNext(base, supported)) break
        }
        if (supported.isEmpty()) throw VehicleNotRespondingException()

        val dp = session.execute("ATDPN", 1_500)
        val code = dp.lines.firstOrNull()?.trim()?.uppercase()?.removePrefix("A")
        return ElmInfo(
            version = version,
            protocolCode = code,
            protocolName = protocolName(code),
            isCan = code != null && code.firstOrNull() in listOf('6', '7', '8', '9'),
            supported = supported.filter { it % 0x20 != 0 }.toSet(),
            skippedCommands = skipped,
            stnChip = stn,
            device = device,
        )
    }

    companion object {
        fun protocolName(code: String?): String = when (code) {
            "1" -> "SAE J1850 PWM"
            "2" -> "SAE J1850 VPW"
            "3" -> "ISO 9141-2"
            "4" -> "ISO 14230-4 KWP (5 baud)"
            "5" -> "ISO 14230-4 KWP (fast)"
            "6" -> "ISO 15765-4 CAN (11 bit, 500 kbaud)"
            "7" -> "ISO 15765-4 CAN (29 bit, 500 kbaud)"
            "8" -> "ISO 15765-4 CAN (11 bit, 250 kbaud)"
            "9" -> "ISO 15765-4 CAN (29 bit, 250 kbaud)"
            "A" -> "SAE J1939 CAN"
            null -> "?"
            else -> "protokol $code"
        }
    }
}

class VehicleNotRespondingException :
    Exception(tr("Vozilo se ne odziva. Je kontakt vključen (ali motor prižgan)?", "The vehicle does not respond. Is the ignition on (or the engine running)?"))
