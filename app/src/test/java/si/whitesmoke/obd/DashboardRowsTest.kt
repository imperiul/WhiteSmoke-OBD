package si.whitesmoke.obd

import org.junit.Assert.assertEquals
import org.junit.Test
import si.whitesmoke.obd.data.DashboardItem
import si.whitesmoke.obd.data.TileSize
import si.whitesmoke.obd.data.dashboardRows

/** FS-DSH-06: dve zaporedni kartici pol širine sta v isti vrstici. */
class DashboardRowsTest {
    @Test fun halfTilesArePaired() {
        val h = { id: String -> DashboardItem(id = id, size = TileSize.HALF) }
        val f = { id: String -> DashboardItem(id = id, size = TileSize.FULL) }
        val rows = dashboardRows(listOf(h("a"), h("b"), h("c"), f("d"), h("e"), h("f"), DashboardItem(id = "g", size = TileSize.LARGE)))
        assertEquals(listOf(listOf("a", "b"), listOf("c"), listOf("d"), listOf("e", "f"), listOf("g")), rows.map { r -> r.map { it.id } })
    }
}
