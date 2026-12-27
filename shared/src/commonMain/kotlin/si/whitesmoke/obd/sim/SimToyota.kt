package si.whitesmoke.obd.sim

import si.whitesmoke.obd.obd.toyota.ToyotaHybridCatalog as C
import si.whitesmoke.obd.platform.Lock
import si.whitesmoke.obd.platform.nanoTime
import si.whitesmoke.obd.platform.withLock
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Izmišljen hibridni sklop za Demo način in preizkuse (FS-TOY-06): iz simuliranega vozila (hitrost, plin) izračuna,
 * kdaj teče motor, kdaj vozi elektrika in kdaj se baterija polni, ter odgovarja na poizvedbe Mode 22 kot krmilnika
 * hibrida (7D2) in baterije (747). Napake: ABS/VSC (C1241 – UDS) in klima (B1421 – starejši zapis KWP).
 */
class SimToyota(private val vehicle: VehicleSimulator, private val clock: () -> Long = ::nanoTime) {

    private val lock = Lock()
    private val rnd = Random(11)
    private var last = clock()
    private var lastQuery = 0L

    /** baterija NiMH (10 blokov, 5 jih je dvojnih) brez ločenega krmilnika – kot pri nekaterih Corollah Hybrid */
    var nimh = false
    var soc = 58.0; private set
    var engineOn = false; private set
    private var powerKw = 0.0
    private var batteryT = 27.0
    private var inverterT = 34.0

    var absCodes = listOf(listOf(0x52, 0x41, 0x00, 0x09)); internal set
    var climateCodes = listOf(0x94 to 0x21); private set

    /** ali je bil v zadnjih 3 s poizvedovan (takrat demo motor ob vožnji na elektriko kaže 0 obratov) */
    fun active(): Boolean = lock.withLock { clock() - lastQuery < 3_000_000_000L }

    private fun update() {
        val now = clock()
        val dt = min(5.0, (now - last) / 1e9)
        last = now
        val kmh = vehicle.kmh()
        val throttle = vehicle.value(0x11) ?: 0.0
        val demand = if (kmh > 0.5 || throttle > 2) throttle * 1.1 else 0.0
        engineOn = when {
            soc < 45 -> true
            demand > 45 || kmh > 80 -> true
            engineOn && (demand > 25 || kmh > 65) -> true
            else -> false
        }
        val target = when {
            kmh < 1 && throttle < 2 -> if (engineOn) -5.0 else 0.4
            throttle < 2 && kmh > 3 -> -min(22.0, kmh * 0.35) // rekuperacija
            engineOn -> if (demand > 60) 14.0 else if (soc < 60) -6.0 else 1.5
            else -> min(28.0, demand)
        }
        powerKw += (target - powerKw) * min(1.0, dt * 3)
        soc = (soc - powerKw * dt / (1.3 * 3600) * 100).coerceIn(40.0, 80.0)
        batteryT += ((25 + abs(powerKw) * 0.35) - batteryT) * min(1.0, dt / 60)
        inverterT += ((33 + abs(powerKw) * 0.8) - inverterT) * min(1.0, dt / 25)
    }

    fun engineRpmOverride(): Double? = lock.withLock { if (engineOn) null else 0.0 }

    private fun packVoltage() = 56 * (3.55 + soc * 0.0035)
    private fun current(): Double = powerKw * 1000 / packVoltage()

    /** Odgovor na Mode 22 za krmilnik [header] ali null (ni podatka). */
    fun answer22(header: String, did: Int): List<Int>? = lock.withLock {
        lastQuery = clock()
        update()
        val v = packVoltage() - current() * 0.05
        val i = current()
        val kmh = vehicle.kmh()
        fun w(x: Int) = listOf((x shr 8) and 0xFF, x and 0xFF)
        when (header) {
            "7D2" -> when (did) {
                C.SOC -> listOf((soc * 255 / 100).roundToInt())
                C.HV_POWER -> listOf(0, 0) + w((v * 64).roundToInt()) + w((i * 10).roundToInt() and 0xFFFF)
                C.MOTOR -> {
                    val rpm = kmh * 60
                    val torque = if (rpm > 50) (powerKw * 9549 / rpm).coerceIn(-180.0, 210.0) else 0.0
                    w((rpm + 32_768).roundToInt()) + listOf(0, 0, 0, 0) + w(((torque + 4_096) * 8).roundToInt())
                }
                C.REGEN -> {
                    val regen = max(0.0, -powerKw).takeIf { !engineOn } ?: 0.0
                    w(((regen + 4_096) * 8).roundToInt()) + w(((regen * 0.95 + 4_096) * 8).roundToInt())
                }
                C.GEN_INVERTER_T -> listOf((inverterT - 3 + 40).roundToInt())
                C.MOTOR_INVERTER_T -> listOf((inverterT + 40).roundToInt(), (inverterT + 39).roundToInt(), (inverterT + 44).roundToInt())
                C.INVERTER_COOLANT_T -> listOf((inverterT - 6 + 40).roundToInt())
                C.BOOST_V -> w((v * 2).roundToInt()) + w(((if (kmh > 2) 600.0 else v) * 2).roundToInt())
                C.SOC_WINDOW -> listOf(0, 160, 80)
                // en modul (6 celic) manjši blok = 12 celic, dvojni = 24; blok 5 je v demu rahlo šibkejši
                C.BLOCK_VOLTAGES -> if (!nimh) null else listOf(1, 1, 2, 2, 2, 2, 2, 1, 1, 1).flatMapIndexed { n, size ->
                    w(((v / 15 - if (n == 4) 0.06 + max(0.0, i) * 0.0015 else 0.0) * size * 65_535 / 80).roundToInt())
                }
                C.BATTERY_TEMPS -> if (!nimh) null else listOf(batteryT, batteryT + 2.4, batteryT - 0.6).flatMap { w(((it + 50) * 256).roundToInt()) }
                C.BATTERY_FAN -> listOf(0, 0, if (batteryT > 30) 40 else 0)
                else -> null
            }
            "747" -> if (nimh) null else when (did) {
                C.CELL_VOLTAGES -> (1..56).flatMap { n ->
                    var cell = v / 56 + (rnd.nextDouble() - 0.5) * 0.008
                    if (n == 23) cell -= 0.018 + abs(i) * 0.0009 // demo: rahlo šibkejša celica
                    w((cell * 65_535 / 5).roundToInt())
                } + listOf(0xFF, 0xFF, 0xFF, 0xFF)
                C.BATTERY_TEMPS -> listOf(batteryT, batteryT + 1.2, batteryT + 2.4, batteryT - 1.5).flatMap { w(((it + 50) * 256).roundToInt()) }
                else -> null
            }
            else -> null
        }
    }

    /** Starejši hibrid (7E2, Mode 21): podatki brez »61 LID« ali null. */
    fun answer21(lid: Int): List<Int>? = lock.withLock {
        lastQuery = clock()
        update()
        val i = powerKw * 1000 / 210
        val v = 212.0 - i * 0.35
        val kmh = vehicle.kmh()
        val rpm = kmh * 78
        val torque = if (rpm > 50) (powerKw * 9549 / rpm).coerceIn(-150.0, 200.0) else 0.0
        fun w(x: Double) = x.roundToInt().let { listOf((it shr 8) and 0xFF, it and 0xFF) }
        fun t(x: Double) = (x + 40).roundToInt()
        when (lid) {
            0x61 -> listOf(t(inverterT + 6), t(20.0), t(inverterT + 15)) + w(32_768 + if (engineOn) 3200.0 else -kmh * 60)
            0x62 -> listOf(t(inverterT + 4), t(20.0), t(inverterT + 12)) + w(rpm + 32_768)
            0x67 -> w(((if (engineOn) -18.0 else 0.0) + 4_096) * 8) + w(4_096.0 * 8) + listOf(0)
            0x68 -> w((torque + 4_096) * 8) + w((torque + 4_096) * 8) + listOf(0)
            0x70 -> listOf(t(inverterT - 3), t(20.0), t(inverterT + 5), 0)
            0x71 -> listOf(t(inverterT), t(20.0), t(inverterT + 5), 0)
            0x74 -> listOf(t(inverterT + 1), t(inverterT), t(20.0), t(inverterT + 6), 0) + w(v * 2) + w((if (kmh > 2) 600.0 else v) * 2)
            0x75 -> listOf(0x10) + w(3200.0) + listOf(t(inverterT - 6))
            // 14 blokov po 12 celic; blok 5 je rahlo šibkejši
            0x81 -> (0 until 14).flatMap { n -> w((v / 14 - if (n == 4) 0.12 + max(0.0, i) * 0.003 else 0.0) * 65_535 / 80) }
            0x87 -> listOf(batteryT - 3, batteryT, batteryT + 2.4, batteryT - 0.6).flatMap { w((it + 50) * 65_535 / 255.9) }
            0x8E -> listOf(if (batteryT > 30) 40 else 0, 0)
            0x95 -> (0 until 14).map { if (it == 4) 34 else 20 + it % 3 }
            0x98 -> w((i + 327.68) * 100) + listOf(0, 178, 60, 120, 160, 80)
            else -> null
        }
    }

    /** Odgovor na branje napak (19020D / 13 / 03) za krmilnik [header]; null = ne pozna ukaza. */
    fun answerCodes(header: String, cmd: String): List<Int>? = lock.withLock {
        when {
            cmd == "19020D" && header == "7C4" -> listOf(0x7F, 0x19, 0x11)
            cmd == "19020D" && header == "7B0" -> listOf(0x59, 0x02, 0xFF) + absCodes.flatten()
            cmd == "19020D" -> listOf(0x59, 0x02, 0xFF)
            cmd == "13" && header == "7C4" -> listOf(0x53, climateCodes.size) + climateCodes.flatMap { listOf(it.first, it.second) }
            else -> null
        }
    }

    /** Brisanje napak (14FFFFFF / 14FF00) na dovoljenem krmilniku. */
    fun clear(header: String): List<Int> = lock.withLock {
        when (header) {
            "7B0" -> { absCodes = emptyList(); listOf(0x54) }
            "7C4" -> { climateCodes = emptyList(); listOf(0x54) }
            else -> listOf(0x7F, 0x14, 0x22)
        }
    }
}
