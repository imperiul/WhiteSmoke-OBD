package si.whitesmoke.obd.obd.monitor

import si.whitesmoke.obd.platform.hex

import si.whitesmoke.obd.i18n.L

/**
 * En rezultat samopreverjanja krmilnika (Mode 06, FS-M06-01): krmilnik med vožnjo sam preizkuša sestavne dele
 * (katalizator, lambda sonde, vžig …) in shrani izmerjeno vrednost ter dovoljeni razpon. Če je vrednost izven razpona,
 * je preizkus padel – pogosto še preden se prižge lučka napake.
 */
data class MonitorTest(
    /** nadzornik (On-board Monitor ID), npr. 0x21 katalizator banka 1, 0xA2 izpadi vžiga valj 1 */
    val mid: Int,
    /** številka preizkusa (Test ID) znotraj nadzornika */
    val tid: Int,
    /** enota in merilo (Unit and Scaling ID, SAE J1979 dodatek E) */
    val uas: Int,
    val value: Double,
    val min: Double,
    val max: Double,
    val unit: String,
) {
    val passed: Boolean get() = value >= min - EPS && value <= max + EPS

    /** za nadzornike izpadov vžiga (0xA2–0xAD) številka valja, sicer null */
    val cylinder: Int? get() = MonitorTests.misfireCylinder(mid)

    private companion object { const val EPS = 1e-9 }
}

/** Izid branja samopreverjanj. */
sealed interface MonitorResult {
    data class Tests(val tests: List<MonitorTest>) : MonitorResult
    /** vozilo ne podpira Mode 06 ali ni na protokolu CAN (starejši zapis ni podprt) */
    data class NotSupported(val reason: L) : MonitorResult
    data class Failed(val message: String) : MonitorResult
}

/**
 * Razčlenjevanje in razlaga Mode 06 po SAE J1979 (zapis CAN, ISO 15765-4). Odgovor na »06 MID« je
 * »46« in zaporedje zapisov po 9 bajtov: MID, TID, UASID, vrednost (2), najmanj (2), največ (2).
 */
object MonitorTests {

    /** obsegi za odkrivanje podprtih nadzornikov: 0600, 0620 … 06E0 */
    val RANGES = listOf(0x00, 0x20, 0x40, 0x60, 0x80, 0xA0, 0xC0, 0xE0)

    /** Iz zlepljenih bajtov odgovora (brez glav) prebere zapise; vrne prazen seznam, če odgovor ni Mode 06. */
    fun parse(bytes: IntArray): List<MonitorTest> {
        val start = bytes.indexOfFirst { it == 0x46 }
        if (start < 0) return emptyList()
        val out = mutableListOf<MonitorTest>()
        var i = start + 1
        while (i + 9 <= bytes.size) {
            val mid = bytes[i]
            val tid = bytes[i + 1]
            val uas = bytes[i + 2]
            val (scale, unit) = scaling(uas)
            fun raw(k: Int) = bytes[i + k] * 256 + bytes[i + k + 1]
            out += MonitorTest(mid, tid, uas, scale(raw(3)), scale(raw(5)), scale(raw(7)), unit)
            i += 9
        }
        return out.filter { it.mid % 0x20 != 0 } // zapisi z MID 00/20/40 … so maske podprtih, ne preizkusi
    }

    /** Podprti nadzorniki iz odgovora 06 xx (»46 xx« + 4 bajti maske). */
    fun supported(base: Int, bytes: IntArray): Set<Int> {
        val start = (0 until bytes.size - 1).firstOrNull { bytes[it] == 0x46 && bytes[it + 1] == base } ?: return emptySet()
        if (start + 6 > bytes.size) return emptySet()
        val m = (bytes[start + 2].toLong() shl 24) or (bytes[start + 3].toLong() shl 16) or
            (bytes[start + 4].toLong() shl 8) or bytes[start + 5].toLong()
        return (0 until 32).filter { (m shr (31 - it)) and 1L == 1L }.map { base + it + 1 }.toSet()
    }

    fun misfireCylinder(mid: Int): Int? = if (mid in 0xA2..0xAD) mid - 0xA1 else null

    private fun signed(x: Int) = if (x >= 0x8000) x - 0x10000 else x

    /** Merilo in enota po UASID (najpogostejše; neznano → surova vrednost). */
    fun scaling(uas: Int): Pair<(Int) -> Double, String> {
        fun u(f: Double, unit: String, off: Double = 0.0): Pair<(Int) -> Double, String> = { r: Int -> r * f + off } to unit
        fun s(f: Double, unit: String): Pair<(Int) -> Double, String> = { r: Int -> signed(r) * f } to unit
        return when (uas) {
            0x01 -> u(1.0, ""); 0x02 -> u(0.1, ""); 0x03 -> u(0.01, ""); 0x04 -> u(0.001, "")
            0x05 -> u(0.0000305, ""); 0x06 -> u(0.000305, ""); 0x07 -> u(0.25, "rpm"); 0x08 -> u(0.01, "km/h")
            0x09 -> u(1.0, "km/h"); 0x0A -> u(0.122, "mV"); 0x0B -> u(0.001, "V"); 0x0C -> u(0.01, "V")
            0x0D -> u(0.00390625, "mA"); 0x0E -> u(0.001, "A"); 0x0F -> u(0.01, "A"); 0x10 -> u(1.0, "ms")
            0x11 -> u(100.0, "ms"); 0x12 -> u(1.0, "s"); 0x13 -> u(1.0, "mΩ"); 0x14 -> u(1.0, "Ω")
            0x15 -> u(1.0, "kΩ"); 0x16 -> u(0.1, "°C", -40.0); 0x17 -> u(0.01, "kPa"); 0x18 -> u(0.0117, "kPa")
            0x19 -> u(0.079, "kPa"); 0x1A -> u(1.0, "kPa"); 0x1B -> u(10.0, "kPa"); 0x1C -> u(0.01, "°")
            0x1D -> u(0.5, "°"); 0x1E -> u(0.0000305, "λ"); 0x1F -> u(0.05, "A/F"); 0x20 -> u(0.0039062, "")
            0x21 -> u(1.0, "mHz"); 0x22 -> u(1.0, "Hz"); 0x23 -> u(1.0, "kHz"); 0x24 -> u(1.0, "")
            0x25 -> u(1.0, "km"); 0x26 -> u(0.1, "mV/ms"); 0x27 -> u(0.01, "g/s"); 0x28 -> u(1.0, "g/s")
            0x29 -> u(0.25, "Pa/s"); 0x2A -> u(0.001, "kg/h"); 0x2B -> u(1.0, ""); 0x2C -> u(0.01, "g/cyl")
            0x2D -> u(0.01, "mg/stroke"); 0x2E -> u(1.0, ""); 0x2F -> u(0.01, "%"); 0x30 -> u(0.001526, "%")
            0x31 -> u(0.001, "L"); 0x33 -> u(0.00024414, "λ"); 0x34 -> u(1.0, "min"); 0x35 -> u(10.0, "ms"); 0x36 -> u(0.01, "g")
            0x37 -> u(0.1, "g"); 0x38 -> u(1.0, "g"); 0x39 -> u(0.01, "%", -327.68); 0x3A -> u(0.001, "g")
            0x3C -> u(0.1, "µs"); 0x3D -> u(0.01, "mA"); 0x3F -> u(0.01, "L"); 0x40 -> u(1.0, "ppm")
            0x81 -> s(1.0, ""); 0x82 -> s(0.1, ""); 0x83 -> s(0.01, ""); 0x84 -> s(0.001, "")
            0x85 -> s(0.0000305, ""); 0x86 -> s(0.000305, ""); 0x8A -> s(0.122, "mV"); 0x8B -> s(0.001, "V")
            0x8C -> s(0.01, "V"); 0x8D -> s(0.00390625, "mA"); 0x8E -> s(0.001, "A"); 0x90 -> s(1.0, "ms")
            0x96 -> s(0.1, "°C"); 0x99 -> s(0.1, "kPa"); 0x9C -> s(0.01, "°"); 0x9D -> s(0.5, "°")
            0xA8 -> s(1.0, "g/s"); 0xA9 -> s(0.25, "Pa/s"); 0xAD -> s(0.01, "mg/stroke"); 0xAF -> s(0.01, "%")
            0xB0 -> s(0.003052, "%"); 0xB1 -> s(2.0, "mV/s"); 0xFC -> s(0.01, "kPa"); 0xFD -> s(0.001, "kPa")
            0xFE -> s(0.25, "Pa")
            // neznano merilo: surova vrednost; od 0x80 naprej so vsa merila predznačena
            else -> if (uas >= 0x80) s(1.0, "") else u(1.0, "")
        }
    }

    private val o2Pos = listOf("B1 S1", "B1 S2", "B1 S3", "B1 S4", "B2 S1", "B2 S2", "B2 S3", "B2 S4",
        "B3 S1", "B3 S2", "B3 S3", "B3 S4", "B4 S1", "B4 S2", "B4 S3", "B4 S4")

    /** Poljudno ime nadzornika (SAE J1979 dodatek D). */
    fun midName(mid: Int): L = when (mid) {
        in 0x01..0x10 -> o2Pos[mid - 0x01].let { L("Lambda sonda $it", "O₂ sensor $it") }
        in 0x21..0x24 -> (mid - 0x20).let { L("Katalizator, banka $it", "Catalyst, bank $it") }
        in 0x31..0x34 -> (mid - 0x30).let { L("Recirkulacija izpušnih plinov (EGR), banka $it", "EGR system, bank $it") }
        in 0x35..0x38 -> (mid - 0x34).let { L("Spremenljivo krmiljenje ventilov (VVT), banka $it", "Variable valve timing, bank $it") }
        0x39 -> L("Sistem hlapov goriva (odprt pokrovček)", "EVAP system (cap off)")
        0x3A -> L("Sistem hlapov goriva (puščanje 2 mm)", "EVAP system (0.090\" leak)")
        0x3B -> L("Sistem hlapov goriva (puščanje 1 mm)", "EVAP system (0.040\" leak)")
        0x3C -> L("Sistem hlapov goriva (puščanje 0,5 mm)", "EVAP system (0.020\" leak)")
        0x3D -> L("Sistem hlapov goriva (pretok čiščenja)", "EVAP purge flow")
        in 0x41..0x50 -> o2Pos[mid - 0x41].let { L("Grelec lambda sonde $it", "O₂ sensor heater $it") }
        in 0x61..0x64 -> (mid - 0x60).let { L("Ogrevani katalizator, banka $it", "Heated catalyst, bank $it") }
        in 0x71..0x74 -> (mid - 0x70).let { L("Sekundarni zrak, sistem $it", "Secondary air, system $it") }
        in 0x81..0x84 -> (mid - 0x80).let { L("Sistem goriva, banka $it", "Fuel system, bank $it") }
        in 0x85..0x88 -> (mid - 0x84).let { L("Polnilni tlak (turbo), banka $it", "Boost pressure control, bank $it") }
        in 0x90..0x91 -> (mid - 0x8F).let { L("Lovilnik NOx, banka $it", "NOx adsorber, bank $it") }
        in 0x98..0x99 -> (mid - 0x97).let { L("Katalizator NOx (SCR), banka $it", "NOx/SCR catalyst, bank $it") }
        0xA1 -> L("Izpadi vžiga – skupaj", "Misfire – general")
        in 0xA2..0xAD -> (mid - 0xA1).let { L("Izpadi vžiga – valj $it", "Misfire – cylinder $it") }
        in 0xB0..0xB1 -> (mid - 0xAF).let { L("Filter trdnih delcev (DPF), banka $it", "Particulate filter (DPF), bank $it") }
        else -> L("Nadzornik " + mid.hex(), "Monitor " + mid.hex())
    }

    /** Poljudno ime preizkusa; standardni TID-i za izpade vžiga in lambda sonde, ostalo »preizkus xx«. */
    fun tidName(mid: Int, tid: Int): L = when {
        mid in 0xA1..0xAD && tid == 0x0B -> L("povprečje izpadov (zadnjih 10 voženj)", "average misfires (last 10 cycles)")
        mid in 0xA1..0xAD && tid == 0x0C -> L("izpadi v zadnji / trenutni vožnji", "misfires last / current cycle")
        mid in 0x01..0x10 && tid == 0x01 -> L("prag bogate → revne mešanice", "rich-to-lean threshold voltage")
        mid in 0x01..0x10 && tid == 0x02 -> L("prag revne → bogate mešanice", "lean-to-rich threshold voltage")
        mid in 0x01..0x10 && tid == 0x05 -> L("čas preklopa bogata → revna", "rich-to-lean switch time")
        mid in 0x01..0x10 && tid == 0x06 -> L("čas preklopa revna → bogata", "lean-to-rich switch time")
        else -> L("preizkus " + tid.hex(), "test " + tid.hex())
    }
}
