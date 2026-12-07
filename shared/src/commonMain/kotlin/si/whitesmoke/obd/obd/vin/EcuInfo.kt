package si.whitesmoke.obd.obd.vin

import si.whitesmoke.obd.platform.hex

/**
 * Podatki o krmilniku motorja iz Mode 09 (FS-VOZ-08, odločitev lastnika 7. 12. 2026): ime krmilnika (090A),
 * oznaka programske opreme – kalibracija (0904) in kontrolna vsota (CVN, 0906). Samo za prikaz; nič se ne pošlje.
 */
data class EcuInfo(
    val ecuName: String? = null,
    val calibrationIds: List<String> = emptyList(),
    val cvns: List<String> = emptyList(),
) {
    val isEmpty: Boolean get() = ecuName == null && calibrationIds.isEmpty() && cvns.isEmpty()

    companion object {
        /**
         * Besedilo ASCII iz odgovora Mode 09 ([bytes] zlepljeni brez glav): po »49 xx« je število zapisov, nato
         * znaki. Kalibracije so po 16 znakov, ime krmilnika 20 znakov; ničle in nenatisljivi znaki se odstranijo.
         */
        fun ascii(bytes: IntArray, infoType: Int, blockLen: Int): List<String> {
            val start = (0 until bytes.size - 1).firstOrNull { bytes[it] == 0x49 && bytes[it + 1] == infoType } ?: return emptyList()
            // nekateri krmilniki ponovijo »49 xx nn« v vsakem okvirju (starejši protokoli) – odstrani ponovitve
            val data = mutableListOf<Int>()
            var i = start + 3
            while (i < bytes.size) {
                if (i + 2 < bytes.size && bytes[i] == 0x49 && bytes[i + 1] == infoType) { i += 3; continue }
                data += bytes[i]; i++
            }
            return data.chunked(blockLen).map { block ->
                block.filter { it in 0x20..0x7E }.map { it.toChar() }.joinToString("").trim()
            }.filter { it.isNotEmpty() }
        }

        /** CVN: po 4 bajte, prikazani šestnajstiško (npr. »1A2B3C4D«). */
        fun cvn(bytes: IntArray): List<String> {
            val start = (0 until bytes.size - 1).firstOrNull { bytes[it] == 0x49 && bytes[it + 1] == 0x06 } ?: return emptyList()
            return bytes.drop(start + 3).chunked(4).filter { it.size == 4 }.map { b -> b.joinToString("") { it.hex() } }
        }

        /** Ime krmilnika (090A) je oblike »ECM-EngineControl« – vrne samo berljivi del. */
        fun ecuName(bytes: IntArray): String? = ascii(bytes, 0x0A, 20).firstOrNull()
    }
}
