package si.whitesmoke.obd.sim

/**
 * Izmišljeni odgovori demo adapterja za podatke o krmilniku (Mode 09) in samopreverjanja (Mode 06).
 * Vrne bajte odgovora (brez oblikovanja) ali null, če ukaz ni eden od teh.
 */
internal object SimDiagnostics {

    private fun ascii(s: String) = s.map { it.code }

    fun answer(cmd: String, badInjector: Boolean = false): List<Int>? = when {
        cmd == "0900" -> listOf(0x49, 0x00, 0x55, 0x40, 0x00, 0x00)
        cmd == "0904" -> listOf(0x49, 0x04, 0x01) + ascii("DEMO-CAL-0001234")
        cmd == "0906" -> listOf(0x49, 0x06, 0x01, 0x1A, 0x2B, 0x3C, 0x4D)
        cmd == "090A" -> listOf(0x49, 0x0A, 0x01) + ascii("ECM-EngineControl") + listOf(0, 0, 0)
        cmd.length == 4 && cmd.startsWith("06") -> cmd.substring(2).toIntOrNull(16)?.let { mode06(it, badInjector) }?.let { listOf(0x46) + it }
        else -> null
    }

    /**
     * Lambda sonda B1 S1, katalizator B1 in izpadi vžiga za 4 valje; na valju 3 je nekaj izpadov
     * (za prikaz opozorila v demo načinu).
     */
    private fun mode06(mid: Int, badInjector: Boolean): List<Int>? {
        fun test(m: Int, tid: Int, uas: Int, v: Int, min: Int, max: Int) =
            listOf(m, tid, uas, v shr 8, v and 0xFF, min shr 8, min and 0xFF, max shr 8, max and 0xFF)
        fun mask(base: Int, mids: List<Int>): List<Int> {
            var m = 0L
            mids.forEach { m = m or (1L shl (31 - (it - base - 1))) }
            return listOf(base, (m shr 24).toInt() and 0xFF, (m shr 16).toInt() and 0xFF, (m shr 8).toInt() and 0xFF, m.toInt() and 0xFF)
        }
        return when (mid) {
            0x00 -> mask(0x00, listOf(0x01, 0x20))
            0x20 -> mask(0x20, listOf(0x21, 0x40))
            0x40 -> mask(0x40, listOf(0x60))
            0x60 -> mask(0x60, listOf(0x80))
            0x80 -> mask(0x80, listOf(0xA0))
            0xA0 -> mask(0xA0, listOf(0xA1, 0xA2, 0xA3, 0xA4, 0xA5))
            0x01 -> test(0x01, 0x01, 0x0A, 3_689, 0, 4_918) + test(0x01, 0x02, 0x0A, 2_049, 0, 3_279)
            0x21 -> test(0x21, 0x80, 0x20, 61, 0, 128)
            0xA1 -> test(0xA1, 0x0B, 0x24, 9, 0, 0xFFFF) + test(0xA1, 0x0C, 0x24, 14, 0, 0xFFFF)
            in 0xA2..0xA5 -> {
                val n = if (badInjector) (if (mid == 0xA2) 240 else 0) else if (mid == 0xA4) 14 else 0
                test(mid, 0x0B, 0x24, n * 2 / 3, 0, 0xFFFF) + test(mid, 0x0C, 0x24, n, 0, 0xFFFF)
            }
            else -> null
        }
    }
}
