package si.whitesmoke.obd.obd.ev

import kotlin.math.abs
import si.whitesmoke.obd.obd.elm.ElmResponseParser
import si.whitesmoke.obd.obd.toyota.HybridData

/** Razbiranje odgovorov po zapisih iz [HvCatalog] (FS-EV-02). Vrednosti zunaj smiselnih meja se zavržejo. */
object HvDecoder {

    /**
     * Podatkovni bajti za »62 DID«, »61 LID« ali »41 PID«; null, če odgovora ni. [lines] so vrstice adapterja:
     * če je navedena dolžina večokvirnega odgovora (npr. »035«), se polnilni bajti na koncu odrežejo.
     */
    fun payload(lines: List<String>, cmd: String): IntArray? {
        val declared = lines.map { it.trim() }.firstOrNull { it.length == 3 && it.all { c -> c.isDigit() || c.uppercaseChar() in 'A'..'F' } }?.toInt(16)
        val bytes = ElmResponseParser.frameBytes(lines)
        val head = cmd.chunked(2).map { it.toInt(16) }.toMutableList().also { it[0] += 0x40 }
        for (i in 0..bytes.size - head.size) {
            if (head.indices.all { bytes[i + it] == head[it] }) {
                val end = if (declared != null) minOf(bytes.size, i + declared) else bytes.size
                return if (end > i + head.size) bytes.copyOfRange(i + head.size, end) else IntArray(0)
            }
        }
        return null
    }

    fun raw(b: IntArray, bit: Int, len: Int, signed: Boolean): Long? {
        if (len !in 1..32 || (bit + len + 7) / 8 > b.size) return null
        var v = 0L
        for (k in bit until bit + len) v = (v shl 1) or ((b[k / 8] shr (7 - k % 8)) and 1).toLong()
        return if (signed && (v shr (len - 1)) and 1L == 1L) v - (1L shl len) else v
    }

    private fun limits(key: HvKey): ClosedFloatingPointRange<Double> = when (key) {
        // natanko 0 pomeni »ni podatka« (npr. nekateri hibridi); tudi prazna baterija kaže vsaj pol odstotka
        HvKey.SOC, HvKey.SOC_DISPLAY -> 0.4..100.5
        HvKey.VOLT -> 40.0..1000.0
        HvKey.AMP -> -1400.0..1400.0
        HvKey.RPM -> -30_000.0..30_000.0
        HvKey.MOTOR_T, HvKey.INVERTER_T -> -39.0..200.0
        HvKey.TEMP_MAX, HvKey.TEMP_MIN, HvKey.TEMP_AVG, HvKey.TEMP -> -39.0..90.0
        HvKey.SOH -> 20.0..110.0
        HvKey.KWH -> 0.1..250.0
        HvKey.AH -> 5.0..500.0
        HvKey.CELL_MAX, HvKey.CELL_MIN -> CELL_V
        HvKey.TORQUE, HvKey.GEN_TORQUE -> -1000.0..1000.0
        HvKey.GEN_RPM -> -30_000.0..30_000.0
        HvKey.GEN_T, HvKey.GEN_INVERTER_T, HvKey.COOLANT_T, HvKey.CONVERTER_T -> -39.0..200.0
        HvKey.V_BOOST -> 40.0..1000.0
        HvKey.SOC_MAX, HvKey.SOC_MIN -> 1.0..100.0
        HvKey.FAN -> 0.0..100.0
        HvKey.BLOCK_R -> 1.0..254.0
    }

    /** smiselna napetost litijeve celice (LFP ali NMC) */
    private val CELL_V = 2.0..4.6
    /** blok baterije NiMH: 6–18 celic zaporedno */
    private val BLOCK_V = 5.0..40.0
    private val TEMPS = setOf(HvKey.TEMP, HvKey.TEMP_MAX, HvKey.TEMP_MIN)

    fun value(f: HvField, b: IntArray): Double? {
        if (b.size !in f.size) return null
        val src = if (!f.little) b else {
            // nižji bajt je prvi: obrnemo le bajte tega podatka
            val from = f.bit / 8; val n = f.len / 8
            if (from + n > b.size) return null
            b.copyOf().also { for (k in 0 until n) it[from + k] = b[from + n - 1 - k] }
        }
        val r = raw(src, f.bit, f.len, f.signed) ?: return null
        return (r * f.mul + f.add).takeIf { it in limits(f.key) }
    }

    /** Vpiše vrednosti odgovora v [d]; vrne [d] nespremenjen, če odgovor ni smiseln (npr. krmilnik spi in pošilja ničle). */
    fun apply(d: HybridData, v: HvVariant, c: HvCommand, b: IntArray): HybridData {
        var got = c.fields.mapNotNull { f -> value(f, b)?.let { f.key to it } }
        // same ničle pri vseh tipalih: krmilnik temperatur ne pošilja (prava baterija nima povsod natanko 0 °C)
        if (got.count { it.first in TEMPS } >= 3 && got.filter { it.first in TEMPS }.all { it.second == 0.0 }) got = got.filter { it.first !in TEMPS }
        if (c.fields.any { it.key == HvKey.VOLT } && got.none { it.first == HvKey.VOLT }) return d
        fun one(k: HvKey) = got.firstOrNull { it.first == k }?.second
        var out = d.copy(
            soc = one(HvKey.SOC) ?: d.soc,
            socDisplay = one(HvKey.SOC_DISPLAY)?.coerceAtMost(100.0) ?: d.socDisplay,
            hvVoltage = one(HvKey.VOLT) ?: d.hvVoltage,
            hvCurrent = one(HvKey.AMP)?.let { it * v.ampSign } ?: d.hvCurrent,
            motorRpm = got.filter { it.first == HvKey.RPM }.maxByOrNull { abs(it.second) }?.second ?: d.motorRpm,
            motorT = one(HvKey.MOTOR_T) ?: d.motorT,
            motorInverterT = one(HvKey.INVERTER_T) ?: d.motorInverterT,
            tempMax = one(HvKey.TEMP_MAX) ?: d.tempMax,
            tempMin = one(HvKey.TEMP_MIN) ?: d.tempMin,
            tempAvg = one(HvKey.TEMP_AVG) ?: d.tempAvg,
            soh = one(HvKey.SOH)?.coerceAtMost(100.0) ?: d.soh,
            energyKwh = one(HvKey.KWH) ?: d.energyKwh,
            capacityAh = one(HvKey.AH) ?: d.capacityAh,
            cellMax = one(HvKey.CELL_MAX) ?: d.cellMax,
            cellMin = one(HvKey.CELL_MIN) ?: d.cellMin,
            motorTorque = one(HvKey.TORQUE) ?: d.motorTorque,
            genRpm = one(HvKey.GEN_RPM) ?: d.genRpm,
            genTorque = one(HvKey.GEN_TORQUE) ?: d.genTorque,
            genT = one(HvKey.GEN_T) ?: d.genT,
            genInverterT = one(HvKey.GEN_INVERTER_T) ?: d.genInverterT,
            inverterCoolantT = one(HvKey.COOLANT_T) ?: d.inverterCoolantT,
            converterT = one(HvKey.CONVERTER_T) ?: d.converterT,
            voltageBeforeBoost = if (c.fields.any { it.key == HvKey.V_BOOST }) one(HvKey.VOLT) else d.voltageBeforeBoost,
            voltageAfterBoost = one(HvKey.V_BOOST) ?: d.voltageAfterBoost,
            socMax = one(HvKey.SOC_MAX) ?: d.socMax,
            socMin = one(HvKey.SOC_MIN) ?: d.socMin,
            fanPercent = one(HvKey.FAN) ?: d.fanPercent,
        )
        if (c.fields.any { it.key == HvKey.TEMP }) got.filter { it.first == HvKey.TEMP }.map { it.second }.let { if (it.isNotEmpty()) out = out.copy(batteryTemps = it) }
        if (c.fields.any { it.key == HvKey.BLOCK_R }) out = out.copy(blockResistance = got.filter { it.first == HvKey.BLOCK_R }.map { it.second })
        c.cells?.let { out = if (it.blocks) out.copy(blocks = cells(it, b)) else out.withCells(it.block, cells(it, b)) }
        return out
    }

    /** Napetosti celic; prazna mesta na koncu se izpustijo, nesmisel vmes pa pomeni, da zapis ni pravi – brez celic. */
    fun cells(c: HvCells, b: IntArray): List<Double> {
        val v = (0 until c.count).map { i -> raw(b, c.bit + i * c.len, c.len, false)?.let { it * c.mul }?.takeIf { it in if (c.blocks) BLOCK_V else CELL_V } }.dropLastWhile { it == null }
        return if (v.any { it == null }) emptyList() else v.filterNotNull()
    }

    /** Ali odgovor potrdi različico: smiselna napetost ali napolnjenost nad 0 %. */
    fun confirms(d: HybridData): Boolean = d.hvVoltage != null || (d.soc ?: 0.0) > 0 || (d.socDisplay ?: 0.0) > 0 || d.socMax != null
}

/**
 * Samodejni popravek predznaka toka (FS-EV-03): zbirke zapisov si niso enotne, ali pozitiven tok pomeni praznjenje.
 * Fizika pa je enaka povsod – ko baterija daje več toka, ji napetost pade. Če opažanja jasno kažejo obratno, je predznak
 * treba obrniti. Napetost in tok pri nekaterih znamkah prideta z zamikom, zato odloča več opažanj in le veliki skoki.
 */
class CurrentSign {
    private var lastV: Double? = null
    private var lastA: Double? = null
    private var votes = 0

    /** true = prebrani tok je treba obrniti */
    var inverted = false; private set

    fun add(voltage: Double, rawAmp: Double) {
        val v = lastV; val a = lastA
        lastV = voltage; lastA = rawAmp
        if (v == null || a == null) return
        val dv = voltage - v; val da = rawAmp - a
        if (abs(da) < MIN_STEP_A || abs(dv) < voltage * MIN_STEP_V) return
        votes = (votes + if (dv * da > 0) 1 else -1).coerceIn(-LIMIT, LIMIT)
        if (votes >= DECIDE) inverted = true else if (votes <= -DECIDE) inverted = false
    }

    fun clear() { lastV = null; lastA = null; votes = 0; inverted = false }

    companion object {
        const val MIN_STEP_A = 15.0
        /** najmanjši skok napetosti (delež napetosti baterije) */
        const val MIN_STEP_V = 0.002
        const val DECIDE = 6
        const val LIMIT = 12
    }
}
