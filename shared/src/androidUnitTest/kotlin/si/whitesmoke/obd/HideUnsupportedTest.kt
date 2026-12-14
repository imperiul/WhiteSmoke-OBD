package si.whitesmoke.obd

import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.obd.ObdManager
import si.whitesmoke.obd.obd.body.BodyData
import si.whitesmoke.obd.obd.body.BodyFamily
import si.whitesmoke.obd.obd.body.BodyItem
import si.whitesmoke.obd.obd.pid.PidCatalog
import si.whitesmoke.obd.obd.pid.PidKeys
import si.whitesmoke.obd.sim.SimulatedElm327Transport
import si.whitesmoke.obd.ui.screens.usable

/** FS-UI-15: česar vozilo ne podpira, se ne ponudi; dokler ni znano, se ne skrije nič. */
class HideUnsupportedTest {

    @Test fun availabilityRules() {
        val oil = 0x5C; val boostB = PidKeys.sub(0x70, 3)
        assertTrue("še ni povezave", PidCatalog.available(oil, emptySet(), emptySet()))
        val car = setOf(0x0C, 0x0D, 0x70)
        assertFalse(PidCatalog.available(oil, car, emptySet())); assertTrue(PidCatalog.available(PidKeys.RPM, car, emptySet()))
        assertTrue(PidCatalog.available(boostB, car, emptySet())); assertFalse("drugega turba ni", PidCatalog.available(boostB, car, setOf(boostB)))
        assertTrue("napetost meri adapter", PidCatalog.available(PidKeys.ADAPTER_VOLTAGE, car, emptySet()))
        assertTrue("GPS je v telefonu", PidCatalog.available(PidKeys.GPS_LAT, car, emptySet()))
    }

    @Test fun vehicleFunctionsAppearOnlyWithData() {
        val f = BodyFamily.FORD
        assertFalse(null.usable(f)); assertFalse(BodyData(f, emptyMap(), 1, false).usable(f)); assertFalse(BodyData(f, emptyMap(), 1, true).usable(f))
        val d = BodyData(f, mapOf(BodyItem.LOW_BEAM to 0.0), 1, false)
        assertTrue(d.usable(f)); assertFalse("podatki druge znamke", d.usable(BodyFamily.VOLVO))
    }

    @Test fun capabilitiesAreReadOnConnectAndClearedAfter() = runBlocking {
        val obd = ObdManager()
        try {
            obd.connect(SimulatedElm327Transport(latencyMs = 0L..0L), demo = true)
            withTimeout(20_000) { while (obd.state.value !is ConnectionState.Connected) delay(20) }
            assertEquals(true, obd.engine.value.selfTests)
            assertEquals("demo je bencinski", false, obd.engine.value.diesel)
        } finally { obd.disconnect() }
    }
}
