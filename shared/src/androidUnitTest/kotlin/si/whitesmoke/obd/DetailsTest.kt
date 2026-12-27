package si.whitesmoke.obd

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import si.whitesmoke.obd.obd.car.CarExplain
import si.whitesmoke.obd.obd.car.CarItem
import si.whitesmoke.obd.obd.pid.PidCatalog
import si.whitesmoke.obd.obd.pid.PlainExplain
import si.whitesmoke.obd.obd.toyota.HybridData
import si.whitesmoke.obd.ui.components.HybridValue
import si.whitesmoke.obd.ui.components.nearest

/** Podrobnosti ob dotiku in odčitavanje z grafa (FS-UI-18, FS-GRF-07). */
class DetailsTest {
    @Test
    fun everyControlUnitValueHasAnExplanation() = CarItem.entries.forEach { i ->
        val t = CarExplain.of(i)
        assertTrue("$i", t.sl.length > 10 && t.en.length > 10)
        CarExplain.twin(i)?.let { k -> assertNotNull("$i", PlainExplain.plain(k) ?: PidCatalog[k]?.description) }
    }

    @Test
    fun noDataMeansNoNumber() = HybridValue.entries.forEach { assertNull("$it", it.read(HybridData())) }

    @Test
    fun cursorReadsOnlyMeasuredPoints() {
        val p = listOf(0.0 to 10.0, 1.0 to 20.0, 9.0 to 90.0)
        assertEquals(20.0, nearest(p, 1.3, 1.0)!!.second, 0.0)
        assertNull("v vrzeli ni izmišljene vrednosti", nearest(p, 5.0, 1.0))
        assertNull(nearest(emptyList(), 0.0, 1.0))
    }
}
