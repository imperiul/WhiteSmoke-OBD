package si.whitesmoke.obd

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import si.whitesmoke.obd.health.DiagSummary
import si.whitesmoke.obd.obd.DtcKind
import si.whitesmoke.obd.obd.DtcResult
import si.whitesmoke.obd.obd.EcuDtc
import si.whitesmoke.obd.obd.dtc.DtcSeverity
import si.whitesmoke.obd.ui.Finder
import si.whitesmoke.obd.ui.NavPath
import si.whitesmoke.obd.ui.Tab
import si.whitesmoke.obd.ui.screens.SETTING_PAGES
import si.whitesmoke.obd.ui.screens.monitorOffered

/** FS-NVG: pot po zaslonih, iskanje po menijih in prvi odgovor diagnoze. */
class NavTest {

    @Test fun fiveTabsInTheBar() = assertEquals(listOf(Tab.DASHBOARD, Tab.SENSORS, Tab.PERFORMANCE, Tab.DIAGNOSIS, Tab.MENU), Tab.entries.filter { it.inBar })

    @Test fun backReturnsWhereTheUserCameFrom() {
        var p = NavPath.go(NavPath.HOME, Tab.MENU)
        p = NavPath.go(p, Tab.SETTINGS); p = NavPath.go(p, Tab.SET_ADVANCED); p = NavPath.go(p, Tab.TERMINAL)
        assertEquals(listOf(Tab.MENU, Tab.SETTINGS, Tab.SET_ADVANCED, Tab.TERMINAL), p)
        p = NavPath.back(p); assertEquals(Tab.SET_ADVANCED, p.last())
        assertEquals("ista stran se ne odpre dvakrat", listOf(Tab.MENU, Tab.SETTINGS), NavPath.go(p, Tab.SETTINGS))
        assertEquals("zavihek zapre podstrani", listOf(Tab.DIAGNOSIS), NavPath.go(p, Tab.DIAGNOSIS))
        assertEquals("z zavihka ni kam nazaj", NavPath.HOME, NavPath.back(NavPath.HOME))
    }

    @Test fun searchIgnoresAccentsAndPutsTitlesFirst() {
        val l = listOf("Nastavitve luči", "Luči", "Zračni tlak", "Brisanje napak", "Größe")
        assertEquals(listOf("Luči", "Nastavitve luči"), Finder.find("LUCI", l) { listOf(it) })
        assertEquals(listOf("Zračni tlak"), Finder.find("zra tl", l) { listOf(it) })
        assertEquals(listOf("Größe"), Finder.find("grosse", l) { listOf(it) })
        assertEquals("vse besede", emptyList<String>(), Finder.find("luci tlak", l) { listOf(it) })
        assertEquals(emptyList<String>(), Finder.find("  ", l) { listOf(it) })
        assertEquals("tudi po drugih besedah", listOf("Brisanje napak"), Finder.find("DTC", l) { listOf(it, if ("napak" in it) "dtc" else "") })
    }

    @Test fun settingPagesAreSubpages() {
        assertEquals(7, SETTING_PAGES.map { it.tab }.distinct().size)
        assertTrue(SETTING_PAGES.none { it.tab.inBar })
    }

    private fun codes(vararg c: String, partial: Boolean = false) = DtcResult.Codes(mapOf(DtcKind.STORED to c.toList()), partial = partial)
    private fun sum(e: DtcResult?, vararg o: EcuDtc.Codes) = DiagSummary.of(e, o.toList(), "Toyota", false)

    @Test fun noFaultsOnlyAfterReading() {
        assertEquals(DiagSummary.State.UNREAD, sum(null).state)
        assertEquals(DiagSummary.State.UNREAD, sum(DtcResult.Failed("x")).state)
        assertEquals(DiagSummary.State.CLEAN, sum(codes()).state)
        assertEquals(DiagSummary.State.PARTIAL, sum(codes(partial = true)).state)
        val two = sum(codes("P0301"), EcuDtc.Codes(listOf("C1214", "P0301"), EcuDtc.Method.UDS))
        assertEquals(DiagSummary.State.CODES, two.state); assertEquals("ista koda se šteje enkrat", 2, two.codes); assertEquals(2, two.unitCodes)
        assertTrue(two.severity!! >= DtcSeverity.MEDIUM)
    }

    @Test fun selfTestsHiddenOnlyWhenTheCarHasNone() {
        assertTrue(monitorOffered(false, false, setOf(0x0C))); assertTrue(monitorOffered(true, null, setOf(0x0C)))
        assertTrue(!monitorOffered(true, false, setOf(0x0C)))
    }
}
