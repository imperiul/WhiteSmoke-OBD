package si.whitesmoke.obd

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import si.whitesmoke.obd.measure.BrakeEvent
import si.whitesmoke.obd.measure.BrakingMonitor
import kotlin.math.roundToInt

class BrakingPeakTest {

    /** Enakomerno zaviranje 8 m/s² iz 100 km/h, vzorčenje 5 Hz, hitrost zaokrožena na cele km/h (kot ELM327). */
    @Test fun peakIsNotInflatedByIntegerSpeed() {
        val m = BrakingMonitor(now = { 0L })
        val a = 8.0
        var ev: BrakeEvent? = null
        for (i in 0 until 100) {
            val t = i * 0.2
            val v = if (t < 1.0) 100.0 else maxOf(0.0, 100.0 - a * 3.6 * (t - 1.0))
            ev = m.feed(t * 1000, v.roundToInt().toDouble()) ?: ev
        }
        assertNotNull(ev)
        assertEquals(a, ev!!.avgDecel, 0.4)
        assertEquals(a, ev!!.peakDecel, 0.6)
    }
}
