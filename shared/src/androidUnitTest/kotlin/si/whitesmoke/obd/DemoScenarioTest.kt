package si.whitesmoke.obd

import org.junit.Assert.assertTrue
import org.junit.Test
import si.whitesmoke.obd.sim.VehicleSimulator

/** Demo scenariji morajo delovati iz katerega koli stanja vožnje (najdeno ob pregledu na emulatorju). */
class DemoScenarioTest {

    private var now = 0L
    private val sim = VehicleSimulator(clock = { now })

    private fun run(seconds: Double) {
        now += (seconds * 1e9).toLong()
        sim.advanceToNow()
    }

    /** Sekunde (v korakih po 0,1 s), dokler pogoj ne velja, ali -1. */
    private fun until(maxS: Double, cond: () -> Boolean): Double {
        var t = 0.0
        while (t < maxS) {
            if (cond()) return t
            run(0.1); t += 0.1
        }
        return -1.0
    }

    @Test fun launchWhileDrivingStopsFirstThenAccelerates() {
        // samodejna vožnja do vsaj 80 km/h
        assertTrue(until(120.0) { sim.kmh() >= 80 } >= 0)
        sim.startLaunch()
        assertTrue("vozilo se mora ustaviti", until(30.0) { sim.speedMps <= 0.01 } >= 0)
        // mirovanje ~2,5 s, nato polni plin do 100 km/h
        run(1.0)
        assertTrue("med mirovanjem stoji", sim.speedMps <= 0.01)
        assertTrue("doseže 100 km/h", until(30.0) { sim.kmh() >= 100 } >= 0)
    }

    @Test fun brakeTestReachesTargetAndStops() {
        sim.startBrakeTest(100.0)
        assertTrue(until(60.0) { sim.kmh() >= 99.5 } >= 0)
        assertTrue("zaviranje se konča z ustavitvijo", until(30.0) { sim.speedMps <= 0.01 } >= 0)
    }
}
