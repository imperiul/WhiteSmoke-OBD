package si.whitesmoke.obd

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import si.whitesmoke.obd.obd.elm.CommandPolicy
import si.whitesmoke.obd.obd.elm.Elm327Initializer
import si.whitesmoke.obd.obd.elm.Elm327Session
import si.whitesmoke.obd.obd.vin.VinDecoder
import si.whitesmoke.obd.sim.SimulatedElm327Transport
import si.whitesmoke.obd.sim.VehicleSimulator

/** FS-VOZ-01: VIN iz odgovora 0902 (izmišljeni VIN-i) in razčlenitev brez interneta. */
class VinDecoderTest {
    private val vin = "WVWZZZTEST000001".let { it.substring(0, 9) + "L" + it.substring(10) + "2" }.take(17)

    private fun hex(s: String, spaces: Boolean) = s.map { "%02X".format(it.code) }.joinToString(if (spaces) " " else "")

    @Test fun parsesCanMultiFrameAndLegacyResponses() {
        assertEquals(17, vin.length)
        val b = "490201" + vin.map { "%02X".format(it.code) }.joinToString("")
        val frames = b.chunked(14)
        // CAN, brez presledkov
        assertEquals(vin, VinDecoder.parseResponse(listOf("014") + frames.mapIndexed { i, f -> "$i:$f" }))
        // CAN, s presledki
        assertEquals(vin, VinDecoder.parseResponse(listOf("014") + frames.mapIndexed { i, f -> "$i: " + f.chunked(2).joinToString(" ") }))
        // starejši protokoli: 5 vrstic po 4 bajte, prva z ničlami
        val padded = "\u0000\u0000\u0000" + vin
        val legacy = padded.chunked(4).mapIndexed { i, c -> "49 02 %02X ".format(i + 1) + hex(c, true) }
        assertEquals(vin, VinDecoder.parseResponse(legacy))
        assertNull(VinDecoder.parseResponse(listOf("NO DATA")))
        assertNull(VinDecoder.parseResponse(listOf("49 02 01 41 42")))
    }

    @Test fun decodesMakeYearAndCountry() {
        val i = VinDecoder.decode(VehicleSimulator.DEMO_VIN)
        assertEquals("Renault", i.make)
        assertEquals("Francija", i.country!!.sl)
        assertEquals(2024, VinDecoder.modelYear(VehicleSimulator.DEMO_VIN, currentYear = 2026))
        assertEquals(2010, VinDecoder.modelYear("XXXXXXXXXAXXXXXXX", currentYear = 2026))
        assertEquals(2000, VinDecoder.modelYear("XXXXXXXXXYXXXXXXX", currentYear = 2026))
        assertNull(VinDecoder.decode("ABC12345678901234").make)
        assertTrue(VinDecoder.isValid(VehicleSimulator.DEMO_VIN))
    }

    @Test fun demoAnswersVinThroughTheReadOnlyPolicy() = runBlocking {
        assertTrue(CommandPolicy.isAllowed("0902"))
        val t = SimulatedElm327Transport(latencyMs = 0L..0L)
        t.open()
        val s = Elm327Session(t)
        Elm327Initializer(s).initialize(emptyList())
        val r = s.execute("0902", 1000)
        assertEquals(VehicleSimulator.DEMO_VIN, VinDecoder.parseResponse(r.lines))
        t.close()
    }
}
