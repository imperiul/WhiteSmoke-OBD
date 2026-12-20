package si.whitesmoke.obd

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import si.whitesmoke.obd.data.FuelType
import si.whitesmoke.obd.health.HealthAnalyzer
import si.whitesmoke.obd.health.HealthInput
import si.whitesmoke.obd.health.Insight
import si.whitesmoke.obd.obd.Sample
import si.whitesmoke.obd.obd.dtc.DtcLibrary
import si.whitesmoke.obd.obd.pid.PidCatalog
import si.whitesmoke.obd.obd.pid.PidKeys
import si.whitesmoke.obd.platform.hex
import si.whitesmoke.obd.sim.DemoCar
import si.whitesmoke.obd.sim.Fault
import si.whitesmoke.obd.sim.VehicleSimulator

/**
 * FS-HLT-08: mehanikova delavnica brez tovarniškega orodja. Simulator vozi vozilo z izmišljeno okvaro (FS-DEM-04)
 * toliko minut, kot bi jih vozil mehanik, aplikacija pa mora iz kod in živih meritev sama priti do pravega sklepa.
 */
class MechanicScenariosTest {

    private fun List<Insight>.ids() = map { it.id }

    @Test fun avensisInjectorWithVscLights() {
        val b = Bench(DemoCar.AVENSIS, Fault.INJECTOR)
        b.drive(4.0)
        val out = b.analyze(other = listOf("C1201"))
        val injector = out.first { it.id == "link-injector" }
        assertTrue("dizel: šoba, ne tuljava", injector.advice!!.en.contains("leak-off") && !injector.advice!!.en.contains("coil"))
        assertTrue("lučke VSC/ABS povezane z motorjem", "link-chassis" in out.ids())
        assertTrue(DtcLibrary.explain("P0301", "Toyota", diesel = true).causes.en.contains("injector"))
        assertTrue(DtcLibrary.explain("C1201", "Toyota").detailed)
        assertFalse("pomen C1201 velja le za Toyoto", DtcLibrary.explain("C1201", "Ford").detailed)
    }

    @Test fun alternatorNotCharging() {
        val b = Bench(DemoCar.PETROL, Fault.ALTERNATOR)
        b.drive(2.0)
        val out = b.analyze(other = listOf("C1241"))
        assertTrue("charging" in out.ids())
        assertTrue("napake nizke napetosti imajo skupni vzrok", "link-voltage" in out.ids())
        // brez okvare je C1241 stara koda
        val ok = Bench(DemoCar.PETROL, Fault.NONE).also { it.drive(2.0) }.analyze(other = listOf("C1241"))
        assertTrue("link-old-voltage" in ok.ids()); assertFalse("link-voltage" in ok.ids())
    }

    @Test fun thermostatStuckOpenIsConfirmedByLiveData() {
        val b = Bench(DemoCar.PETROL, Fault.THERMOSTAT)
        b.drive(7.0)
        assertTrue("link-thermostat" in b.analyze().ids())
    }

    @Test fun vacuumLeakIsToldApartFromFuelSupply() {
        val b = Bench(DemoCar.PETROL, Fault.VACUUM_LEAK)
        b.drive(6.0)
        val lean = b.analyze().first { it.id == "link-lean" }
        assertEquals("Most likely an air (vacuum) leak", lean.title.en)
    }

    @Test fun wornCatalystIsConfirmed() {
        val b = Bench(DemoCar.OLD, Fault.CATALYST)
        b.drive(5.0)
        val out = b.analyze()
        assertEquals(si.whitesmoke.obd.health.Severity.WARN, out.first { it.id == "link-catalyst" }.severity)
        // zdrav katalizator s kodo P0420: aplikacija opozori, da katalizator morda ni kriv
        val healthy = Bench(DemoCar.OLD, Fault.NONE).also { it.drive(5.0) }.analyze()
        assertEquals(si.whitesmoke.obd.health.Severity.INFO, healthy.first { it.id == "link-catalyst" }.severity)
    }

    @Test fun boostLeakNeedsAFullLoadPull() {
        val b = Bench(DemoCar.DIESEL, Fault.BOOST_LEAK)
        b.drive(1.0)
        assertTrue(b.analyze().first { it.id == "link-boost" }.title.en.contains("measurement"))
        b.sim.startLaunch(); b.drive(0.6)
        assertTrue(b.analyze().first { it.id == "link-boost" }.title.en.contains("hoses"))
    }

    @Test fun cloggedParticulateFilter() {
        val b = Bench(DemoCar.DIESEL, Fault.DPF_CLOGGED)
        b.drive(5.0)
        // demo vozilo med vožnjo občasno stoji – takrat se meri diferenčni tlak v prostem teku; analiza teče vsaki 2 s kot v aplikaciji
        var found = false
        repeat(300) { if (!found) { b.drive(2.0 / 60); found = "link-dpf" in b.analyze().ids() } }
        assertTrue(found)
        val clean = Bench(DemoCar.DIESEL, Fault.NONE)
        var falseAlarm = false
        repeat(300) { clean.drive(2.0 / 60); if ("link-dpf" in clean.analyze().ids()) falseAlarm = true }
        assertFalse("zdrav filter ne sproži opozorila", falseAlarm)
    }
}
