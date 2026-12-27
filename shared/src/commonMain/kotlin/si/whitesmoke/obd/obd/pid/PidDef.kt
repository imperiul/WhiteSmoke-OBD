package si.whitesmoke.obd.obd.pid

import si.whitesmoke.obd.i18n.L
import si.whitesmoke.obd.platform.hex

/** Barvni indikator stanja – vedno skupaj z ikono in besedilom (GR-UX-02). */
enum class Zone(val label: L) {
    LOW(L("nizko", "low")),
    COLD(L("hladno", "cold")),
    NORMAL(L("normalno", "normal")),
    ELEVATED(L("povišano", "elevated")),
    HIGH(L("visoko", "high")),
}

/** Meja območja: vrednost < [below] → [zone]. Zadnji vnos naj ima below = Double.POSITIVE_INFINITY. */
data class ZoneLimit(val below: Double, val zone: Zone)

enum class PidCategory(val label: L) {
    ENGINE(L("Motor", "Engine")),
    TEMPERATURE(L("Temperature", "Temperatures")),
    TURBO(L("Turbo in polnilni tlak", "Turbocharger and boost")),
    AIR(L("Zrak in polnjenje", "Air and boost")),
    FUEL(L("Gorivo in mešanica", "Fuel and mixture")),
    EMISSIONS(L("Izpuh in emisije", "Exhaust and emissions")),
    DRIVING(L("Vožnja", "Driving")),
    ELECTRICAL(L("Elektrika", "Electrical")),
    LAMBDA(L("Lambda sonde", "Oxygen sensors")),
    STATUS(L("Stanje sistema", "System status")),
    GPS(L("Lokacija (GPS telefona)", "Location (phone GPS)")),
}

/**
 * Opis enega parametra (FS-PID-01). [key] je številka PID Mode 01 (0x00–0xFF), posebna oznaka
 * (npr. [PidKeys.ADAPTER_VOLTAGE] za ATRV) ali [PidKeys.sub] za eno od več vrednosti v istem odgovoru
 * (npr. turbo A in B v PID 0x70). [pid] je PID, ki se pošlje vozilu.
 */
data class PidDef(
    val key: Int,
    val name: L,
    val unit: String,
    val description: L,
    val category: PidCategory,
    val min: Double,
    val max: Double,
    val decimals: Int = 0,
    /** najmanjše število podatkovnih bajtov (A, B, C …) */
    val bytes: Int = 1,
    val zones: List<ZoneLimit> = emptyList(),
    val pid: Int = key,
    val decode: (IntArray) -> Double,
) {
    val command: String get() = when {
        key == PidKeys.ADAPTER_VOLTAGE -> "ATRV"
        PidKeys.isGps(key) -> "GPS"
        else -> "01" + pid.hex()
    }

    /** true za PID-e, ki se berejo iz vozila (ne za ATRV in GPS telefona) */
    val isVehiclePid: Boolean get() = key != PidKeys.ADAPTER_VOLTAGE && !PidKeys.isGps(key)

    fun zoneOf(value: Double): Zone? = zones.firstOrNull { value < it.below }?.zone

    /** Tipalo obstaja, a trenutno še nima rezultata (npr. hladen senzor NOx) – zato se ne skrije. */
    fun isWaiting(data: IntArray): Boolean = data.size >= bytes && runCatching { decode(data) }.getOrNull() == Double.POSITIVE_INFINITY

    fun decodeOrNull(data: IntArray?): Double? =
        if (data == null || data.size < bytes) null else runCatching { decode(data) }.getOrNull()?.takeIf { it.isFinite() }
}

object PidKeys {
    const val MONITOR_STATUS = 0x01
    const val SPEED = 0x0D
    const val RPM = 0x0C
    const val COOLANT = 0x05
    const val ENGINE_LOAD = 0x04
    /** napetost na priključku OBD, prebrana z ATRV (ni PID vozila) */
    const val ADAPTER_VOLTAGE = 0x1000

    /** lokacija telefona (FS-GPS-01) – vir je GPS telefona, ne vozilo; prikazuje se samo v živo */
    const val GPS_SPEED = 0x2000
    const val GPS_ALT = 0x2001
    const val GPS_LAT = 0x2002
    const val GPS_LON = 0x2003
    const val GPS_ACC = 0x2004
    const val GPS_BEARING = 0x2005
    /** vrednosti, ki jih krmilnik vozila izračuna in jih ne meri nobeno tipalo (SAE J1979: obremenitev, korekcije, navor, poraba …) */
    fun isCalculatedByCar(key: Int): Boolean = (if (key >= 0x10000) (key - 0x10000) shr 4 else key) in CALCULATED
    private val CALCULATED = setOf(0x04, 0x06, 0x07, 0x08, 0x09, 0x43, 0x44, 0x55, 0x56, 0x57, 0x58, 0x5B, 0x5E, 0x61, 0x62, 0x63, 0x64, 0x8E, 0x9D)

    fun isGps(key: Int) = key in 0x2000..0x20FF

    /**
     * Vrednosti, ki jih izračuna aplikacija iz podatkov vozila (FS-NAV-01, zahteva lastnika 20. 12. 2026):
     * navor v Nm = (dejanski % − trenje %) × referenčni navor; moč v kW = navor × vrtljaji / 9549,3.
     */
    const val ENGINE_TORQUE = 0x1100
    const val ENGINE_POWER = 0x1101
    const val RPM_PID = 0x0C
    const val ACTUAL_TORQUE = 0x62
    const val REFERENCE_TORQUE = 0x63
    const val FRICTION_TORQUE = 0x8E
    const val PEDAL = 0x49
    const val RELATIVE_PEDAL = 0x5A
    fun isDerived(key: Int) = key in 0x1100..0x11FF

    /**
     * Nespremenljivi podatki (vrsta goriva, referenčni navor, razponi, krivulja navora): preberejo se enkrat na povezavo
     * in nimajo grafa – graf ravne črte nima smisla (zahteva lastnika 20. 12. 2026).
     */
    fun isStatic(key: Int): Boolean = (if (key >= 0x10000) (key - 0x10000) shr 4 else key) in STATIC
    private val STATIC = setOf(0x1C, 0x4F, 0x50, 0x51, 0x63, 0x64)

    /** ključ [index]-te vrednosti večvrednostnega PID (npr. 0x75: temperature turbine) */
    fun sub(pid: Int, index: Int) = 0x10000 + (pid shl 4) + index
}
