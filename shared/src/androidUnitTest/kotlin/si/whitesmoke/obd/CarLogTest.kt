package si.whitesmoke.obd

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import si.whitesmoke.obd.health.Insight
import si.whitesmoke.obd.health.InsightKind
import si.whitesmoke.obd.health.PdfCanvas
import si.whitesmoke.obd.health.ReportDoc
import si.whitesmoke.obd.health.ReportPdf
import si.whitesmoke.obd.health.ReportRow
import si.whitesmoke.obd.health.ReportSection
import si.whitesmoke.obd.health.Severity
import si.whitesmoke.obd.i18n.L
import si.whitesmoke.obd.json.JSONObject
import si.whitesmoke.obd.obd.elm.CommandPolicy
import si.whitesmoke.obd.obd.elm.Terminal
import si.whitesmoke.obd.service.AlertGate
import si.whitesmoke.obd.service.CarLog
import si.whitesmoke.obd.service.Days
import si.whitesmoke.obd.service.DpfEnd
import si.whitesmoke.obd.service.DpfEvent
import si.whitesmoke.obd.service.DpfTracker
import si.whitesmoke.obd.service.DueLevel
import si.whitesmoke.obd.service.IdleGuard
import si.whitesmoke.obd.service.ServiceItem
import si.whitesmoke.obd.service.ServiceType

/** Servisna knjižica, dnevnik DPF, delovanje v ozadju, terminal in PDF (od 2.1.7). */
class CarLogTest {
    @Test fun `datumi se ujemajo s koledarjem`() {
        for (d in -800..40_000 step 7) {
            val j = LocalDate.ofEpochDay(d.toLong())
            assertEquals(Triple(j.year, j.monthValue, j.dayOfMonth), Days.ymd(d))
            assertEquals(d, Days.of(j.year, j.monthValue, j.dayOfMonth))
            assertEquals(j.plusMonths(13).toEpochDay().toInt(), Days.addMonths(d, 13))
        }
        assertEquals(Days.of(2027, 2, 28), Days.addMonths(Days.of(2026, 12, 31), 2))
    }

    private val today = Days.of(2026, 12, 21)
    private fun item(lastKm: Double?, km: Int?, months: Int?, day: Int = Days.of(2026, 1, 10)) =
        ServiceItem("a", ServiceType.OIL, "", day, lastKm, km, months)

    @Test fun `opomnik po kilometrih in datumu`() {
        val log = CarLog(odoKm = 100_000.0)
        assertEquals(DueLevel.OK, log.due(item(90_000.0, 15_000, null), today).level)
        assertEquals(DueLevel.SOON, log.due(item(90_000.0, 11_000, null), today).level)
        assertEquals(DueLevel.DUE, log.due(item(90_000.0, 10_000, null), today).level)
        assertEquals(DueLevel.SOON, log.due(item(90_000.0, 15_000, 12), today).level) // še 20 dni
        assertEquals(20, log.due(item(90_000.0, 15_000, 12), today).days)
        assertEquals(DueLevel.DUE, log.due(item(90_000.0, 15_000, 6), today).level)
        // brez stanja števca se kilometri ne izmislijo
        assertNull(CarLog().due(item(90_000.0, 15_000, null), today).km)
        assertNull(log.due(item(null, 15_000, null), today).km)
        assertEquals(listOf(Severity.WARN), log.copy(items = listOf(item(90_000.0, 10_000, null))).insights(today).map { it.severity })
        assertTrue(log.copy(items = listOf(item(90_000.0, 15_000, null))).insights(today).isEmpty())
    }

    @Test fun `opravljen servis zacne nov interval in ostane v zgodovini`() {
        val i = item(80_000.0, 10_000, null)
        val log = CarLog(odoKm = 100_000.0, items = listOf(i)).done(i, today, 100_000.0, 210.5, "e1")
        assertEquals(DueLevel.OK, log.due(log.items.single(), today).level)
        assertEquals(210.5, log.history.single().cost!!, 0.0)
        val again = CarLog.fromJson(JSONObject(log.copy(fuelPrice = 1.459, currency = "€", dpf = listOf(DpfEvent(5, 12.0, null, DpfEnd.DONE, true))).toJson().toString()))
        assertEquals(log.items, again.items); assertEquals(log.history, again.history)
        assertEquals(1.459, again.fuelPrice!!, 0.0); assertNull(again.dpf.single().odoKm)
        assertEquals(CarLog(), CarLog.fromJson(JSONObject("{}")))
    }

    @Test fun `ciscenje filtra - zacetek, konec, prekinitev in sum`() {
        val t = DpfTracker()
        var ms = 0L
        fun run(sec: Int, active: Boolean?, engine: Boolean = true, odo: Double? = 1000.0): DpfEvent? {
            var e: DpfEvent? = null
            repeat(sec / 3) { ms += 3_000; t.feed(ms, active, engine, odo)?.let { x -> e = x } }
            return e
        }
        assertNull(run(60, false)); assertNull(run(600, true))
        val done = run(6, false)!!
        assertEquals(DpfEnd.DONE, done.end); assertEquals(10.0, done.minutes, 0.1); assertTrue(done.fromStart)
        run(12, true); assertNull("kratka zastavica je šum", run(6, false))
        run(300, true); assertEquals(DpfEnd.ENGINE_OFF, run(6, false, engine = false)!!.end)
        run(300, true); assertNull("kratka vrzel", run(30, null)); run(30, true)
        assertEquals(DpfEnd.UNKNOWN, run(90, null)!!.end)
        run(300, true); assertEquals(DpfEnd.UNKNOWN, t.end()!!.end)
        run(300, true); assertFalse("ob povezavi je že teklo", run(6, false)!!.fromStart)
        val log = CarLog(dpf = listOf(DpfEvent(2, 9.0, 1500.0, DpfEnd.DONE, true), DpfEvent(1, 9.0, 1000.0, DpfEnd.DONE, true)))
        assertEquals(500.0, log.kmSincePrevious(0)!!, 0.0); assertNull(log.kmSincePrevious(1))
    }

    @Test fun `v ozadju se povezava konca sele po daljsem mirovanju`() {
        val g = IdleGuard()
        val min = 60_000.0
        assertFalse(g.shouldStop(0.0, false, 0.0, 0.0, 12.4))
        assertFalse(g.shouldStop(4.9 * min, false, 0.0, 0.0, 12.4))
        assertTrue(g.shouldStop(5 * min, false, 0.0, 0.0, 12.4))
        assertFalse("vožnja", g.shouldStop(21 * min, false, 0.0, 40.0, 12.4)) // hibrid na elektriko
        assertFalse("vklopljen hibrid pred semaforjem", g.shouldStop(40 * min, false, 0.0, 0.0, 14.1))
        // kontakt izklopljen: avto ne odgovarja, zato se branje konča hitro in tudi, če je zaslon prižgan
        assertFalse(g.shouldStop(41 * min, false, null, null, 12.6))
        assertTrue(g.shouldStop(43 * min, false, null, null, 12.6))
        assertFalse("električni avto brez vrtljajev in hitrosti", g.shouldStop(90 * min, true, null, null, 14.2))
        val v = IdleGuard()
        assertFalse(v.shouldStop(0.0, true, 0.0, 0.0, 12.4))
        assertFalse("berem napake", v.shouldStop(19 * min, true, 0.0, 0.0, 12.4))
        assertTrue(v.shouldStop(20 * min, true, 0.0, 0.0, 12.4))
        assertTrue(v.shouldStop(20 * min, true, null, null))
    }

    @Test fun `nevarno opozorilo se oglasi enkrat na deset minut`() {
        fun i(id: String, s: Severity) = Insight(id, s, InsightKind.NOW, L("a", "a"), L("b", "b"))
        val g = AlertGate()
        val all = listOf(i("hot", Severity.DANGER), i("x", Severity.WARN))
        assertEquals(listOf("hot"), g.next(0.0, all).map { it.id })
        assertTrue(g.next(60_000.0, all).isEmpty())
        assertEquals(1, g.next(11 * 60_000.0, all).size)
    }

    @Test fun `terminal dovoli le branje in vse zavrnjeno razlozi`() {
        for (c in listOf("010C", "01 0c", "010C1", "03", "07", "0A", "0600", "0902", "ATRV", "ati", "ATDPN", "STI", "020C00")) {
            assertNull(c, Terminal.refusal(c)); assertTrue(c, CommandPolicy.isAllowed(c))
        }
        for (c in listOf("", "04", "14FFFFFF", "0801", "2E1234", "31010203", "3E00", "1003", "2701", "2F0101", "22F190", "2101", "19020D", "ATZ", "ATWS", "ATSP6",
            "ATSH7E0", "ATCRA7E8", "ATPP2CSV81", "STP53", "XYZ", "010", "010C\r04", "010C;04", "0", "ATMA", "09020"))
            assertNotNull(c, Terminal.refusal(c))
        // karkoli terminal spusti, je dovoljeno tudi v splošnem seznamu
        for (m in 0..255) for (p in listOf("", "00", "0C", "0C00", "0C1", "FFFF")) {
            val c = m.toString(16).padStart(2, '0').uppercase() + p
            if (Terminal.refusal(c) == null) { assertTrue(c, CommandPolicy.isAllowed(c)); assertTrue(c, m in setOf(1, 2, 3, 6, 7, 9, 10)) }
        }
        assertTrue(Terminal.explain("010C", listOf("41 0C 1A F8")).single().contains("1726"))
    }

    /** posnema širino pisave; pokaže, ali kaj uide s strani */
    private class Fake : PdfCanvas {
        var pages = 0; val texts = mutableListOf<String>(); var maxX = 0f; var maxY = 0f
        override fun newPage() { pages++ }
        override fun width(text: String, size: Float, bold: Boolean) = text.length * size * 0.55f
        override fun text(text: String, x: Float, y: Float, size: Float, bold: Boolean, color: Int) {
            texts += text; maxX = maxOf(maxX, x + width(text, size, bold)); maxY = maxOf(maxY, y)
        }
        override fun line(x1: Float, y1: Float, x2: Float, y2: Float, color: Int) = Unit
    }

    @Test fun `porocilo PDF se prelomi in ostane na strani`() {
        val rows = (1..120).map { ReportRow("Vrstica številka $it", "vrednost ".repeat(it % 9 + 1).trim()) } + ReportRow("x".repeat(400))
        val c = Fake()
        val n = ReportPdf.draw(c, ReportDoc("Poročilo", listOf("a", "b"), listOf(ReportSection("Prvi", rows), ReportSection("Drugi", listOf(ReportRow("konec")))), "noga"))
        assertEquals(n, c.pages); assertTrue(n > 2)
        assertTrue(c.maxX <= ReportPdf.W - 47); assertTrue(c.maxY <= ReportPdf.H - 30)
        assertTrue("konec" in c.texts); assertEquals(n, c.texts.count { it == "noga" })
        assertEquals(400, c.texts.filter { it.isNotEmpty() && it.all { ch -> ch == 'x' } }.sumOf { it.length })
    }
}
