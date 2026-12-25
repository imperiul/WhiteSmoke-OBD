package si.whitesmoke.obd.obd.pid

import si.whitesmoke.obd.platform.hex

import si.whitesmoke.obd.i18n.L

/**
 * Pasivno branje napak – Mode 03 (shranjene), 07 (čakajoče), 0A (trajne) (FS-DTC-01, FS-DTC-05). Brisanja (Mode 04)
 * aplikacija nima. Odgovor se začne z 0x43, 0x47 ali 0x4A (način + 0x40).
 * Na CAN (protokoli 6–9) je za tem bajtom bajt s številom napak; na starejših protokolih ga ni in so odgovori po 6 bajtov.
 */
object DtcDecoder {

    fun decode(bytes: IntArray, isCan: Boolean, responseByte: Int = 0x43): List<String> {
        val out = mutableListOf<String>()
        var i = 0
        while (i < bytes.size) {
            if (bytes[i] != responseByte) { i++; continue }
            i++ // preskoči 43 / 47 / 4A
            if (isCan) {
                val count = bytes.getOrNull(i) ?: break
                i++
                repeat(count) {
                    if (i + 1 < bytes.size) out += code(bytes[i], bytes[i + 1])
                    i += 2
                }
            } else {
                repeat(3) {
                    if (i + 1 < bytes.size) {
                        if (bytes[i] != 0 || bytes[i + 1] != 0) out += code(bytes[i], bytes[i + 1])
                    }
                    i += 2
                }
            }
        }
        return out.distinct()
    }

    /** Kode iz sporočil posameznih krmilnikov ([ElmResponseParser.messages]); neobstoječih kod za manjkajočim delom ni. */
    fun decode(messages: List<IntArray>, isCan: Boolean): List<String> = messages.flatMap { m ->
        val from = if (isCan) 2 else 1
        val count = if (isCan) m.getOrElse(1) { 0 } else 3
        (0 until count).mapNotNull { k ->
            val a = m.getOrNull(from + 2 * k) ?: return@mapNotNull null
            val b = m.getOrNull(from + 2 * k + 1) ?: return@mapNotNull null
            if (a == 0 && b == 0) null else code(a, b)
        }
    }.distinct()

    fun code(a: Int, b: Int): String {
        val letter = "PCBU"[(a shr 6) and 0x03]
        val d1 = (a shr 4) and 0x03
        val rest = (a and 0x0F).hex(1) + b.hex()
        return "$letter$d1$rest"
    }

    /** Splošen opis skupine napak (podroben opis je odvisen od proizvajalca). */
    fun describe(code: String): L {
        val system = when (code.firstOrNull()) {
            'P' -> L("pogonski sklop (motor, menjalnik)", "powertrain")
            'C' -> L("podvozje (ABS, krmiljenje)", "chassis")
            'B' -> L("karoserija (zračne blazine, udobje)", "body")
            'U' -> L("komunikacija med krmilniki", "network communication")
            else -> L("neznano", "unknown")
        }
        val generic = code.getOrNull(1) == '0' || code.getOrNull(1) == '2'
        val group = if (code.startsWith("P")) when (code.getOrNull(2)) {
            '0', '1', '2' -> L("dovod zraka in goriva", "fuel and air metering")
            '3' -> L("vžig ali izpuščanje vžigov", "ignition or misfire")
            '4' -> L("dodatni nadzor emisij (katalizator, EGR, izhlapevanje)", "auxiliary emission controls")
            '5' -> L("hitrost vozila, prosti tek", "vehicle speed / idle control")
            '6' -> L("krmilnik in izhodi", "computer and output circuits")
            '7', '8', '9' -> L("menjalnik", "transmission")
            else -> null
        } else null
        val kind = if (generic) L("splošna (SAE)", "generic (SAE)") else L("proizvajalčeva", "manufacturer-specific")
        val sl = "Sistem: ${system.sl}${group?.let { "; področje: ${it.sl}" } ?: ""}; koda: ${kind.sl}."
        val en = "System: ${system.en}${group?.let { "; area: ${it.en}" } ?: ""}; code: ${kind.en}."
        return L(sl, en)
    }
}
