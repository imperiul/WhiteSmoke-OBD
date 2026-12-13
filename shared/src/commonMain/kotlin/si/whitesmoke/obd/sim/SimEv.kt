package si.whitesmoke.obd.sim

import si.whitesmoke.obd.platform.Lock
import si.whitesmoke.obd.platform.nanoTime
import si.whitesmoke.obd.platform.withLock
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Izmišljeno električno vozilo za Demo način in preizkuse (FS-EV-07): baterija 64 kWh s 96 celicami, odgovarja v zapisu
 * Hyundai / Kia (krmilnik 7E4, Mode 22). Vse vrednosti so izračunane iz simulirane vožnje.
 */
class SimEv(private val vehicle: VehicleSimulator, private val clock: () -> Long = ::nanoTime) {
    private val lock = Lock()
    private val rnd = Random(7)
    private var last = clock()
    private var lastQuery = 0L

    var soc = 71.0; private set
    var powerKw = 0.0; private set
    private var batteryT = 24.0
    /** priključen na polnilnico (le za prikaz polnjenja v preizkusih) */
    var plugged = false

    /** ali je bil v zadnjih 3 s poizvedovan (takrat demo nima motorja z notranjim izgorevanjem) */
    fun active(): Boolean = lock.withLock { clock() - lastQuery < 3_000_000_000L }

    private fun update() {
        val now = clock()
        val dt = min(5.0, (now - last) / 1e9)
        last = now
        val kmh = vehicle.kmh()
        val throttle = vehicle.value(0x11) ?: 0.0
        val target = when {
            plugged -> -52.0
            kmh < 1 && throttle < 2 -> 0.6
            throttle < 2 -> -min(65.0, kmh * 0.9) // rekuperacija
            else -> min(150.0, throttle * 1.5)
        }
        powerKw += (target - powerKw) * min(1.0, dt * 3)
        soc = (soc - powerKw * dt / (64 * 3600) * 100).coerceIn(8.0, 100.0)
        batteryT += ((23 + abs(powerKw) * 0.1) - batteryT) * min(1.0, dt / 90)
    }

    fun answer(header: String, cmd: String): List<Int>? = lock.withLock {
        if (header != "7E4") return@withLock null
        lastQuery = clock()
        update()
        val open = CELLS * (3.45 + soc * 0.0065)
        val i = powerKw * 1000 / open
        val v = open - i * 0.09
        fun w(x: Int) = listOf((x shr 8) and 0xFF, x and 0xFF)
        val b = MutableList(64) { 0 }
        fun put(at: Int, vararg x: Int) = x.forEachIndexed { k, q -> b[at + k] = q and 0xFF }
        fun cell(n: Int): Double = v / CELLS + (rnd.nextDouble() - 0.5) * 0.006 - if (n == 37) 0.02 else 0.0
        when (cmd) {
            "220101" -> {
                put(0, 0xFF, 0xFB, 0xE7, 0xFF, (soc * 2).roundToInt())
                w((i * 10).roundToInt() and 0xFFFF).forEachIndexed { k, q -> put(10 + k, q) }
                w((v * 10).roundToInt()).forEachIndexed { k, q -> put(12 + k, q) }
                val t = batteryT.roundToInt()
                put(14, t + 1, t - 1, t, t + 1, t, t - 1)
                put(23, ((v / CELLS + 0.004) * 50).roundToInt(), 12, ((v / CELLS - 0.012) * 50).roundToInt(), 37)
                w((vehicle.kmh() * 72).roundToInt()).forEachIndexed { k, q -> put(53 + k, q) }
                b.take(59)
            }
            "220102", "220103", "220104" -> {
                val block = cmd.last() - '2'
                listOf(0xFF, 0xFF, 0xFF, 0xFF) + (1..32).map { (cell(block * 32 + it) * 50).roundToInt() }
            }
            "220105" -> {
                w(946).forEachIndexed { k, q -> put(25 + k, q) }
                put(31, ((soc * 1.05 - 2).coerceIn(0.0, 100.0) * 2).roundToInt())
                b.take(43)
            }
            else -> null
        }?.let { listOf(0x62, 0x01, cmd.takeLast(2).toInt(16)) + it }
    }

    private companion object { const val CELLS = 96 }
}
