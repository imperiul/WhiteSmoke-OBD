package si.whitesmoke.obd

import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertTrue
import org.junit.Test
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.obd.ObdManager
import si.whitesmoke.obd.obd.pid.PidCatalog
import si.whitesmoke.obd.obd.pid.PidKeys
import si.whitesmoke.obd.sim.DemoCar
import si.whitesmoke.obd.sim.SimulatedElm327Transport
import si.whitesmoke.obd.sim.VehicleSimulator

/** FS-ELM-09 »Beri vse«: brez zaslona se preberejo vsi podprti senzorji; izklopljeno se ne bere nič neprikazanega. */
class ReadAllTest {

    private suspend fun connected(): ObdManager {
        val obd = ObdManager()
        obd.connect(SimulatedElm327Transport(VehicleSimulator(car = DemoCar.PETROL), latencyMs = 0L..0L), demo = true)
        withTimeout(20_000) { while (obd.state.value !is ConnectionState.Connected) delay(20) }
        return obd
    }

    @Test fun readAllReadsEverySupportedSensor() = runBlocking {
        val obd = connected()
        val all = PidCatalog.displayable(obd.supported.value).map { it.key }
            .filter { !PidKeys.isGps(it) && it != PidKeys.ADAPTER_VOLTAGE && it !in obd.unavailable.value }
        assertTrue(all.size > 20)
        obd.setReadAll(true)
        withTimeout(60_000) {
            while (all.any { it !in obd.values.value && it !in obd.unavailable.value }) delay(100)
        }
        obd.disconnect()
    }

    @Test fun withoutReadAllNothingHiddenIsRead() = runBlocking {
        val obd = connected()
        delay(3_000)
        // brez prikaza in brez branja v ozadju ostane prazno (razen napetosti in podatkov ob povezavi)
        assertTrue(obd.values.value.keys.count { !PidKeys.isStatic(it) && it != PidKeys.ADAPTER_VOLTAGE } < 5)
        obd.disconnect()
    }
}
