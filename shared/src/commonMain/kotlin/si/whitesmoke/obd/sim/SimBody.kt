package si.whitesmoke.obd.sim

import si.whitesmoke.obd.platform.Lock
import si.whitesmoke.obd.platform.nanoTime
import si.whitesmoke.obd.platform.withLock

/**
 * Izmišljeno stanje naprav za Demo način in preizkuse (FS-NAP-06) v zapisu Hyundai / Kia (krmilniki 770, 7A0 in 7B3).
 * Smernik utripa kot pri pravem vozilu, vrednosti pa lahko preizkus spremeni.
 */
class SimBody(private val clock: () -> Long = ::nanoTime) {
    private val lock = Lock()
    var lowBeam = true
    var highBeam = false
    var leftSignal = true
    var wheelHeat = true
    var trunkOpen = false
    var cabin = 21.5
    /** krmilnik ogrevanja volana v tem vozilu ne obstaja */
    var hasWheelHeat = true

    private fun bits(vararg on: Pair<Int, Boolean>): List<Int> {
        val b = IntArray(8)
        for ((i, v) in on) if (v) b[i / 8] = b[i / 8] or (0x80 shr (i % 8))
        return b.toList()
    }

    /** Odgovor krmilnika [header] na ukaz ali null (krmilnika ali podatka ni). */
    fun answer(header: String, cmd: String): List<Int>? = lock.withLock {
        val blink = (clock() / 350_000_000L) % 2 == 0L
        val d = when (header + cmd) {
            "77022BC03" -> bits(32 to trunkOpen, 46 to true)
            "77022BC04" -> bits(36 to false)
            "77022BC07" -> bits(47 to false)
            "77022BC08" -> bits(38 to (leftSignal && blink))
            "77022BC09" -> bits(55 to highBeam, 63 to lowBeam)
            "7A022B00C" -> if (hasWheelHeat) bits(34 to wheelHeat) else return@withLock null
            "7B3220100" -> listOf(0, 0, 0, 0, 0, ((cabin + 40) * 2).toInt(), (12 + 40) * 2, 0)
            else -> return@withLock null
        }
        cmd.chunked(2).map { it.toInt(16) }.let { listOf(it[0] + 0x40) + it.drop(1) } + d
    }
}
