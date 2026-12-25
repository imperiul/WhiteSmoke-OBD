package si.whitesmoke.obd.sim

import si.whitesmoke.obd.platform.nanoTime

import si.whitesmoke.obd.platform.Lock
import si.whitesmoke.obd.platform.withLock

import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

/**
 * Preprost fizikalni model vožnje za Demo način (FS-DEM-01): ogrevanje motorja, vrtljaji z menjalnikom,
 * hitrost, obremenitev, napetost … ter scenarija "speljevanje s polnim plinom" in "zaviranje iz hitrosti".
 * Čas teče realno (System.nanoTime), stanje se izračuna ob vsaki poizvedbi v korakih po 10 ms.
 */
class VehicleSimulator(
    private val clock: () -> Long = ::nanoTime,
    seed: Int = 7,
    /** katero izmišljeno vozilo (FS-DEM-03) */
    val car: DemoCar = DemoCar.MIXED,
    /** izmišljena okvara za preizkus diagnoze (FS-DEM-04) */
    val fault: Fault = Fault.NONE,
) {
    private val lock = Lock()
    enum class Scenario { AUTO, LAUNCH, BRAKE_TEST }

    private val rnd = Random(seed)
    private var lastNanos = clock()
    private var elapsed = 0.0

    // stanje vozila
    var speedMps = 0.0; private set
    private var rpm = 900.0
    private var gear = 1
    private var shiftTimer = 0.0
    private var throttle = 0.0
    private var brakeDecel = 0.0
    private var coolant = 19.0
    private var oil = 18.0
    private var cat = 25.0
    private var travelledKm = 0.0
    private var fuelLevel = 63.0
    private var egt = 180.0
    private var turboRpm = 15000.0

    // vodenje scenarijev
    var scenario = Scenario.AUTO; private set
    private var phase = 0
    private var phaseTime = 0.0
    private var brakeTarget = 100.0

    private val gearFactor = doubleArrayOf(0.0, 430.0, 260.0, 175.0, 132.0, 106.0, 88.0)
    private val massKg = 1450.0
    private val powerW = 125_000.0

    fun startLaunch() { lock.withLock { scenario = Scenario.LAUNCH; phase = 0; phaseTime = 0.0 } }

    fun startBrakeTest(fromKmh: Double) { lock.withLock { scenario = Scenario.BRAKE_TEST; brakeTarget = fromKmh; phase = 0; phaseTime = 0.0 } }

    fun advanceToNow() { lock.withLock {
        val now = clock()
        var dt = (now - lastNanos) / 1e9
        lastNanos = now
        dt = min(dt, 5.0) // po premoru ne simuliraj minut naenkrat
        while (dt > 0) {
            val step = min(0.01, dt)
            step(step)
            dt -= step
        }
    } }

    private fun step(dt: Double) {
        elapsed += dt
        phaseTime += dt
        control()

        // dinamika
        val v = speedMps
        val drag = (0.39 * v * v + 170.0) / massKg
        val acc = when {
            brakeDecel > 0 -> -brakeDecel
            shiftTimer > 0 -> -drag
            throttle > 0.02 -> min(6.2 * throttle, throttle * powerW / (massKg * max(v, 3.0))) - drag
            else -> -drag - (if (v > 1) 0.35 else 0.0)
        }
        speedMps = max(0.0, v + acc * dt)
        travelledKm += speedMps * dt / 1000
        if (shiftTimer > 0) shiftTimer -= dt

        // menjalnik in vrtljaji
        val idle = 800.0 + max(0.0, 70.0 - coolant) * 5.0
        val shiftUp = if (throttle > 0.9) 6300.0 else 2400.0
        if (speedMps < 1.5) {
            gear = 1
            rpm = if (throttle > 0.5) 2600.0 else idle
        } else {
            var r = speedMps * gearFactor[gear]
            if (r > shiftUp && gear < 6) { gear++; shiftTimer = if (throttle > 0.9) 0.25 else 0.4; r = speedMps * gearFactor[gear] }
            if (r < 1250 && gear > 1) { gear--; r = speedMps * gearFactor[gear] }
            rpm = max(idle, r)
        }

        // temperature
        val load = engineLoad()
        coolant += if (fault == Fault.THERMOSTAT && coolant > 55) ((64.0 + 4 * load / 100 - speedMps * 0.05) - coolant) * 0.05 * dt
        else if (coolant < 89) (0.30 + 0.6 * load / 100) * dt else (90.0 + 5 * load / 100 - coolant) * 0.05 * dt
        oil += (coolant + 4 - oil) * 0.006 * dt * 10
        cat += ((250 + 5.5 * load + speedMps * 2) - cat) * 0.03 * dt
        fuelLevel = max(5.0, fuelLevel - fuelRateLh() / 50.0 / 3600 * 100 * dt)

        // izpušni plini in turbo (z zakasnitvijo)
        val egtTarget = min(930.0, 320.0 + load * 5.2 + rpm * 0.035)
        egt += (egtTarget - egt) * 0.6 * dt
        val turboTarget = min(215000.0, 12000.0 + max(0.0, mapKpa() - 95) * 2600 + rpm * 4)
        turboRpm += (turboTarget - turboRpm) * 2.5 * dt
    }

    /** Vodenje plina/zavore po scenariju. */
    private fun control() {
        when (scenario) {
            Scenario.AUTO -> auto()
            Scenario.LAUNCH -> when (phase) {
                0 -> {
                    // najprej ustavi vozilo, nato 2,5 s mirovanja (čas teče šele, ko vozilo stoji)
                    throttle = 0.0
                    brakeDecel = if (speedMps > 0) 4.0 else 0.0
                    if (speedMps > 0.01) phaseTime = 0.0 else if (phaseTime > 2.5) next()
                }
                1 -> { throttle = 1.0; brakeDecel = 0.0; if (kmh() >= 185 || phaseTime > 30) next() }
                2 -> { throttle = 0.0; brakeDecel = 3.0; if (speedMps <= 0.01) { scenario = Scenario.AUTO; phase = 0; phaseTime = 0.0 } }
            }
            Scenario.BRAKE_TEST -> when (phase) {
                0 -> { accelerateTo(brakeTarget, 0.75); if (kmh() >= brakeTarget - 0.5) next() }
                1 -> { cruise(brakeTarget); if (phaseTime > 3.0) next() }
                2 -> {
                    throttle = 0.0
                    brakeDecel = min(8.6, 2.0 + phaseTime * 25) // naraščanje zavornega tlaka ~0,25 s
                    if (speedMps <= 0.01) next()
                }
                3 -> { hold(0.0); if (phaseTime > 3.0) { scenario = Scenario.AUTO; phase = 0; phaseTime = 0.0 } }
            }
        }
    }

    private fun auto() {
        when (phase) {
            0 -> { hold(0.0); if (phaseTime > 6) next() }
            1 -> { accelerateTo(50.0, 0.42); if (kmh() >= 50) next() }
            2 -> { cruise(50.0); if (phaseTime > 8) next() }
            3 -> { accelerateTo(90.0, 0.55); if (kmh() >= 90) next() }
            4 -> { cruise(90.0 + 3 * sin(elapsed / 3)); if (phaseTime > 12) next() }
            5 -> { throttle = 0.0; brakeDecel = 2.8; if (kmh() <= 30) next() }
            6 -> { cruise(30.0); if (phaseTime > 5) next() }
            7 -> { throttle = 0.0; brakeDecel = 2.2; if (speedMps <= 0.01) { phase = 0; phaseTime = 0.0 } }
        }
    }

    private fun next() { phase++; phaseTime = 0.0 }
    private fun hold(t: Double) { throttle = t; brakeDecel = if (speedMps > 0) 1.5 else 0.0 }
    private fun accelerateTo(kmh: Double, t: Double) { brakeDecel = 0.0; throttle = if (kmh() < kmh) t else 0.0 }
    private fun cruise(kmh: Double) {
        brakeDecel = 0.0
        val err = kmh - kmh()
        throttle = (0.16 + 0.05 * err).coerceIn(0.0, 0.6)
    }

    fun kmh() = speedMps * 3.6

    private fun engineLoad(): Double = when {
        throttle > 0.02 -> min(100.0, 18 + throttle * 82)
        speedMps > 1 -> 8.0
        else -> 22.0 + max(0.0, 50 - coolant) * 0.2
    }

    private fun mapKpa(): Double = (if (throttle > 0.02) min(175.0, 35 + throttle * (if (rpm > 2000) 140 else 65)) else 31.0)
        .let { if (fault == Fault.BOOST_LEAK) min(it, 112.0) else it }

    private fun maf(): Double = rpm / 1000 * mapKpa() / 100 * 11.4

    private fun fuelRateLh(): Double = if (throttle <= 0.02 && speedMps > 1) 0.0 else maf() / 14.7 / 740 * 3600

    private fun noise(a: Double) = (rnd.nextDouble() - 0.5) * 2 * a

    /** Fizikalna vrednost za PID (Mode 01) ali null, če ga simulirano vozilo ne podpira. */
    fun value(pid: Int): Double? = lock.withLock { when (pid) {
        0x01 -> if (car.electric) 0.0 else storedCodes.size.toDouble() // število shranjenih napak
        0x04 -> engineLoad() + noise(1.0)
        0x05 -> coolant
        0x06 -> noise(3.0) + leakPct() * 0.35
        0x07 -> 2.3 + leakPct() * 0.65
        0x0B -> mapKpa() + noise(0.8)
        0x0C -> rpm + noise(12.0) + injectorShake()
        0x0D -> kmh()
        0x23 -> (if (fault == Fault.INJECTOR_LEAK) 4_000.0 + engineLoad() * 300 else 10_000.0 + engineLoad() * 900) + noise(400.0)
        0x2C -> if (throttle in 0.02..0.5) 38.0 - throttle * 50 else 0.0
        0x51 -> car.fuelCode?.toDouble()
        0x0E -> if (throttle > 0.6) 12.0 else if (speedMps > 1) 26.0 + noise(2.0) else 9.5 + noise(1.0)
        0x0F -> 21.0 + max(0.0, 9 - speedMps / 3)
        0x10 -> maf() + noise(0.2)
        0x11 -> 14.0 + throttle * 80
        0x1F -> elapsed
        0x21 -> 0.0
        0x2F -> fuelLevel
        0x31 -> 1234 + travelledKm
        0x33 -> 98.0
        0x3C -> cat
        0x42 -> batteryVoltage() - 0.15
        0x44 -> if (throttle > 0.9) 0.86 else 1.0
        0x46 -> 18.0
        0x49 -> 15.0 + throttle * 68
        0x5C -> oil
        0x5E -> fuelRateLh()
        0xA6 -> 87654.3 + travelledKm
        // navor (izmišljena krivulja): 61 = zahteva voznika, 62 = dejanski (z notranjim trenjem), 63 = referenčni, 8E = trenje
        0x61 -> netTorquePct()
        0x62 -> if (throttle <= 0.02 && speedMps > 1 && rpm > 1200) 0.0 else netTorquePct() + frictionPct() + noise(0.6)
        0x63 -> if (car.diesel) 300.0 else 250.0
        0x8E -> frictionPct()
        else -> null
    } }

    private fun frictionPct() = 6.0 + rpm / 1000 * 1.5
    private fun torqueCurve(): Double = if (car.diesel) when {
        rpm < 1750 -> 0.5 + 0.5 * max(0.0, rpm - 900) / 850
        rpm <= 2750 -> 1.0
        else -> max(0.55, 1.0 - (rpm - 2750) / 4000)
    } else when {
        rpm < 1600 -> 0.55 + 0.45 * max(0.0, rpm - 1000) / 600
        rpm <= 3500 -> 1.0
        else -> max(0.7, 1.0 - (rpm - 3500) / 9000)
    }
    private fun netTorquePct(): Double = if (throttle > 0.02) min(100.0, throttle * 100 * torqueCurve() * 1.4) else 2.0

    private fun boost() = mapKpa() + noise(0.5)
    private fun chargeAir() = 22.0 + max(0.0, mapKpa() - 100) * 0.12 + max(0.0, 6 - speedMps / 4)
    private val gearRatio = doubleArrayOf(0.0, 3.6, 2.1, 1.4, 1.05, 0.85, 0.7)

    /**
     * Surovi podatkovni bajti za večvrednostne PID-e (SAE J1979: bajt A = bitna maska prisotnih senzorjev).
     * Simulirano vozilo je bencinski turbo motor z eno turbino in dvema tipaloma EGT.
     */
    fun raw(pid: Int): List<Int>? { lock.withLock {
        fun b(x: Double) = x.toInt().coerceIn(0, 255)
        fun w(x: Double) = x.toLong().coerceIn(0, 65535).toInt().let { listOf(it shr 8, it and 0xFF) }
        return when (pid) {
            0x67 -> listOf(0x03, b(coolant + 40), b(coolant - 7 + 40))
            0x68 -> listOf(0x03, b(21.0 + max(0.0, 9 - speedMps / 3) + 40), b(chargeAir() + 40))
            0x70 -> listOf(0x03) + w((mapKpa() + if (throttle > 0.5) 6 else 0) * 32) + w(boost() * 32) + listOf(0, 0, 0, 0, 0)
            0x73 -> listOf(0x01) + w((101.0 + max(0.0, mapKpa() - 90) * 1.15) * 100) + listOf(0, 0)
            0x74 -> listOf(0x01) + w(turboRpm / 10) + listOf(0, 0)
            0x75 -> listOf(0x0F, b(21.0 + 40), b(22.0 + max(0.0, mapKpa() - 100) * 1.1 + 40)) +
                w((egt + 40) * 10) + w((egt - 160 + 40) * 10)
            0x77 -> listOf(0x01, b(chargeAir() + 40), 0)
            0x78 -> listOf(0x03) + w((egt + noise(3.0) + 40) * 10) + w((egt - 140 + 40) * 10) + listOf(0, 0, 0, 0)
            // dizel: filter delcev (diferenčni tlak raste s pretokom zraka), temperatura pred in za filtrom, AdBlue
            0x7A -> listOf(0x07) + w((if (fault == Fault.DPF_CLOGGED) 9.0 + maf() / 3 else maf() / 18) * 100) + w((103.0 + maf() / 15) * 100) + w(101.5 * 100)
            0x7C -> listOf(0x03) + w((egt - 90 + 40) * 10) + w((egt - 110 + 40) * 10)
            0x85 -> listOf(0x05) + w((0.04 + fuelRateLh() * 0.03) / 0.005) + listOf(0, 0, b(62.0 * 255 / 100))
            // dizel: regeneracija filtra (izmišljeno: poteka, ko je izpuh vroč), zapolnjenost in povprečna razdalja
            0x8B -> listOf(0x51, if (egt > 600) 1 else 0, b(if (egt > 600) 85.0 else 34.0), 0, 0) + w(412.0)
            0x65 -> listOf(0x08, if (coolant < 20) 0x08 else 0)
            // star avto: ozkopasovni lambda sondi pred in za katalizatorjem
            0x14 -> listOf(b((0.45 + 0.4 * sin(elapsed * 7)) * 200), b(128 + noise(4.0)))
            0x15 -> listOf(b((if (fault == Fault.CATALYST) 0.5 + 0.33 * sin(elapsed * 7 + 0.6) else 0.66 + noise(0.02)) * 200), 0xFF)
            0xA4 -> listOf(0x03, (if (speedMps < 0.5) 0 else gear) shl 4) + w(gearRatio[gear] * 1000)
            else -> null
        }
    } }

    fun batteryVoltage() = lock.withLock {
        if (fault == Fault.ALTERNATOR) 12.45 - min(0.5, elapsed / 900) + noise(0.03) else 14.25 + noise(0.06)
    }

    /** puščanje zraka mimo merilnika: delež neizmerjenega zraka je največji pri majhnem pretoku (prosti tek) */
    private fun leakPct(): Double = if (fault != Fault.VACUUM_LEAK) 0.0 else min(22.0, 60.0 / max(maf(), 1.0))

    /** šoba izven tolerance: v prostem teku obrati nihajo (motor »cuka«), med vožnjo občasen sunek */
    private fun injectorShake(): Double = if (fault != Fault.INJECTOR && fault != Fault.INJECTOR_LEAK) 0.0
        else if (speedMps < 1.5) 130 * sin(elapsed * 2.6) + noise(70.0) else noise(35.0)

    val supported: Set<Int> = car.pids

    /** Demo napaki za Mode 03 (CAN zapis): P0171 (prerevna mešanica), P0420 (učinkovitost katalizatorja). */
    var storedCodes = when (fault) {
        Fault.NONE -> if (car.electric) emptyList() else listOf(0x01 to 0x71, 0x04 to 0x20)
        Fault.INJECTOR -> listOf(0x03 to 0x01) // P0301
        Fault.INJECTOR_LEAK -> if (car.toyota) listOf(0x12 to 0x38, 0x00 to 0x93) else listOf(0x02 to 0x63, 0x00 to 0x87)
        Fault.ALTERNATOR -> listOf(0x05 to 0x62) // P0562
        Fault.THERMOSTAT -> listOf(0x01 to 0x28) // P0128
        Fault.VACUUM_LEAK -> listOf(0x01 to 0x71) // P0171
        Fault.CATALYST -> listOf(0x04 to 0x20) // P0420
        Fault.BOOST_LEAK -> listOf(0x02 to 0x99) // P0299
        Fault.DPF_CLOGGED -> listOf(0x20 to 0x02) // P2002
    }; private set

    /** Demo čakajoča napaka (Mode 07): P0128 (termostat – motor se počasi segreje), še ni potrjena. */
    var pendingCodes = if (fault == Fault.NONE && !car.electric) listOf(0x01 to 0x28) else emptyList(); private set

    /** demo: brisanje napak (Mode 04) izbriše shranjene in čakajoče, trajne ostanejo */
    fun clearCodes() { storedCodes = emptyList(); pendingCodes = emptyList() }

    /** Demo trajna napaka (Mode 0A): P0420 – ostane, dokler vozilo samo ne potrdi popravila. */
    val permanentCodes = if (fault == Fault.NONE) listOf(0x04 to 0x20) else storedCodes

    companion object {
        /** Izmišljen VIN za demo (zaporedna številka 000001, ni pravo vozilo); 10. znak R = modelno leto 2024. */
        const val DEMO_VIN = "VF1DEMXA0RS000001"
    }
}
