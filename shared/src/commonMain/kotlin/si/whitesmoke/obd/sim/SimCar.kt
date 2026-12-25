package si.whitesmoke.obd.sim

import kotlin.math.roundToLong
import si.whitesmoke.obd.obd.car.CarCommand
import si.whitesmoke.obd.obd.car.CarField
import si.whitesmoke.obd.obd.car.CarFamily
import si.whitesmoke.obd.obd.car.CarGroup
import si.whitesmoke.obd.obd.car.CarItem
import si.whitesmoke.obd.platform.concurrentMap

/** Izmišljeni podatki krmilnikov za Demo in preizkuse: vrednosti zapiše natanko tako, kot jih opisuje katalog znamke. */
class SimCar(val family: CarFamily?, private val electric: Boolean = false) {
    /** vrednosti, ki jih lahko preizkus spremeni; null v [missing] = podatka vozilo ne pozna */
    val values = concurrentMap<CarItem, Double>()
    val missing = mutableSetOf<CarItem>()
    /** števec posameznega krmilnika (po naslovu), če se razlikuje od [CarItem.ODO] */
    val odometers = concurrentMap<String, Double>()

    init { for (i in CarItem.entries) values[i] = default(i) }

    private fun default(i: CarItem): Double = when (i) {
        CarItem.ODO, CarItem.ODO_U, CarItem.TRANS_KM -> 87_654.0
        CarItem.HOURS, CarItem.DRIVE_H -> 1_830.0
        CarItem.TP_FL, CarItem.TP_FR, CarItem.TPS_FL, CarItem.TPS_FR -> 2.4
        CarItem.TP_RL, CarItem.TP_RR, CarItem.TPS_RL, CarItem.TPS_RR, CarItem.TP_SPARE -> 2.3
        CarItem.AUX_SOC -> 82.0
        CarItem.AUX_V, CarItem.GEN_V, CarItem.CMV, CarItem.DCDC_V -> 14.1
        CarItem.OIL_LIFE -> 64.0
        CarItem.DPF_SOOT -> 38.0
        CarItem.HV_V -> 355.0
        CarItem.HV_CMIN, CarItem.HV_CMAX -> 3.7
        CarItem.HV_SOH -> 96.0
        CarItem.GEAR_T -> 74.0
        CarItem.OIL_T, CarItem.OIL_SUMP -> 96.0
        CarItem.CABIN_T -> 21.5
        CarItem.OUT_T -> 7.0
        CarItem.EGT, CarItem.EGT_1, CarItem.EGT_2, CarItem.EGT_3, CarItem.EGT_4, CarItem.DPF_TI, CarItem.DPF_TO, CarItem.CAT_T1 -> 410.0
        CarItem.CLU_T, CarItem.CLU1_T, CarItem.CLU2_T -> 82.0
        CarItem.GEAR -> 4.0
        CarItem.STEER -> 8.0
        CarItem.BRK_P -> 12.0
        else -> when (i.unit) {
            "°C" -> 28.0
            "%" -> if (i.limits.start < 0) 1.5 else 25.0
            "" -> 1.0
            "km/h" -> 50.0
            else -> (i.limits.start.coerceAtLeast(0.0) + (i.limits.endInclusive - i.limits.start.coerceAtLeast(0.0)) * 0.1)
        }
    }

    fun has(i: CarItem) = i !in missing && !(electric && (i.group in setOf(CarGroup.OIL, CarGroup.DPF, CarGroup.ENGINE, CarGroup.INTAKE, CarGroup.EXHAUST, CarGroup.GEARBOX) || i == CarItem.HOURS)) &&
        !(!electric && i.group == CarGroup.HYBRID)

    fun answer(header: String, ext: String?, cmd: String): List<Int>? {
        val c = family?.commands?.firstOrNull { it.ecu.header == header && it.ecu.ext == ext && it.cmd == cmd } ?: return null
        val items = c.fields.filter { has(it.item) }
        // krmilnik obstaja, podatka pa ne pozna
        if (items.isEmpty()) return listOf(0x7F, cmd.take(2).toInt(16), 0x31)
        return cmd.chunked(2).map { it.toInt(16) }.let { listOf(it[0] + 0x40) + it.drop(1) } + encode(c, items, header)
    }

    private fun encode(c: CarCommand, fields: List<CarField>, header: String): List<Int> {
        // zapisi z dovoljeno dolžino: izberi prvo različico
        val size = fields.first().size
        val use = fields.filter { it.size == size }
        val b = IntArray(maxOf(if (size.last < 4095) size.first else 0, c.fields.filter { it.size == size }.maxOf { (it.bit + it.len + 7) / 8 }))
        for (f in use) {
            if (use.any { it !== f && it.item == f.item && it.bit == f.bit && !it.little } && f.little) continue
            val v = if (f.item.odometer) odometers[header] ?: values.getValue(CarItem.ODO) else values.getValue(f.item)
            val top = (1L shl (if (f.signed) f.len - 1 else f.len)) - 2
            val raw = ((v - f.add) / f.mul).roundToLong().coerceIn(if (f.signed) -top else 0, top)
            for (k in 0 until f.len) if ((raw shr (f.len - 1 - k)) and 1L == 1L) {
                val at = f.bit + k
                val byte = if (f.little) f.bit / 8 + f.len / 8 - 1 - (k / 8) else at / 8
                b[byte] = b[byte] or (0x80 shr (at % 8))
            }
            if (f.item == CarItem.ODO_U) b[0] = 1
        }
        return b.toList()
    }
}
