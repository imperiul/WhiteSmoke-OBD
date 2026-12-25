package si.whitesmoke.obd.obd.pid

/**
 * Merilo po SAE J1979 (FS-PID-09): vozilo lahko s PID 4F in 50 sporoči drugačen razpon tlaka v kolektorju, lambde, tipal
 * lambda in pretoka zraka (npr. 0–340 namesto 0–255 kPa pri turbo motorjih). Vrednost 0 pomeni običajni razpon. Brez
 * tega bi bil prikazani tlak prenizek.
 */
class PidScale private constructor(private val factors: Map<Int, Double>) {

    val isDefault: Boolean get() = factors.isEmpty()

    fun apply(key: Int, value: Double): Double = factors[key]?.let { value * it } ?: value

    companion object {
        const val RANGES = 0x4F
        const val MAF_RANGE = 0x50
        val NONE = PidScale(emptyMap())

        /** [ranges] = bajti A–D odgovora 4F (lambda, V, mA, kPa × 10), [maf] = bajti odgovora 50 (g/s × 10) */
        fun of(ranges: IntArray?, maf: IntArray?): PidScale {
            val f = mutableMapOf<Int, Double>()
            fun max(d: IntArray?, i: Int) = d?.getOrNull(i)?.takeIf { it > 0 }?.toDouble()
            max(ranges, 0)?.let { m -> ((0x24..0x2B) + (0x34..0x3B)).forEach { f[PidKeys.sub(it, 0)] = m / 2 }; f[0x44] = m / 2 }
            max(ranges, 1)?.let { m -> (0x24..0x2B).forEach { f[PidKeys.sub(it, 1)] = m / 8 } }
            max(ranges, 2)?.let { m -> (0x34..0x3B).forEach { f[PidKeys.sub(it, 1)] = m / 128 } }
            max(ranges, 3)?.let { m -> f[0x0B] = m * 10 / 255 }
            max(maf, 0)?.let { m -> f[0x10] = m * 10 / 655.35 }
            return if (f.isEmpty()) NONE else PidScale(f)
        }
    }
}
