package si.whitesmoke.obd.obd.pid

/**
 * Dekodiranje bitnih mask podprtih PID-jev (0100, 0120, 0140 …) – FS-PID-04.
 * Bit 31 (najvišji bit bajta A) pomeni PID base+1, bit 0 pomeni PID base+0x20 (= naslednja maska je podprta).
 */
object SupportedPids {
    val RANGES = listOf(0x00, 0x20, 0x40, 0x60, 0x80, 0xA0, 0xC0)

    fun decode(base: Int, data: IntArray): Set<Int> {
        if (data.size < 4) return emptySet()
        val mask = (data[0].toLong() shl 24) or (data[1].toLong() shl 16) or (data[2].toLong() shl 8) or data[3].toLong()
        val out = mutableSetOf<Int>()
        for (i in 0 until 32) {
            if ((mask shr (31 - i)) and 1L == 1L) out += base + i + 1
        }
        return out
    }

    /** Ali je naslednja maska (base+0x20) podprta. */
    fun hasNext(base: Int, supported: Set<Int>) = (base + 0x20) in supported
}
