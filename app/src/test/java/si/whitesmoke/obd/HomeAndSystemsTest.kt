package si.whitesmoke.obd

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import si.whitesmoke.obd.data.FuelType
import si.whitesmoke.obd.data.HomeStyle
import si.whitesmoke.obd.data.HomeTiles
import si.whitesmoke.obd.data.SettingsRepository
import si.whitesmoke.obd.health.CarSystem
import si.whitesmoke.obd.health.SystemOverview
import si.whitesmoke.obd.health.SystemStatus.Level
import si.whitesmoke.obd.obd.DtcKind
import si.whitesmoke.obd.obd.DtcResult
import si.whitesmoke.obd.obd.EcuDtc
import si.whitesmoke.obd.obd.pid.PidKeys
import si.whitesmoke.obd.obd.toyota.ToyotaEcu
import si.whitesmoke.obd.platform.Prefs
import si.whitesmoke.obd.platform.PrefsEditor

/** Videz prve strani (FS-DSH-13 … 15) in pregled po sistemih (FS-HLT-07). */
class HomeAndSystemsTest {
    private class MemPrefs : Prefs, PrefsEditor {
        val m = mutableMapOf<String, Any?>()
        override fun getString(key: String, def: String?) = m[key] as? String ?: def
        override fun getBoolean(key: String, def: Boolean) = m[key] as? Boolean ?: def
        override fun getInt(key: String, def: Int) = m[key] as? Int ?: def
        override fun getLong(key: String, def: Long) = m[key] as? Long ?: def
        override fun getFloat(key: String, def: Float) = m[key] as? Float ?: def
        override fun contains(key: String) = key in m
        override fun edit() = this
        override fun putString(key: String, value: String?) = apply { if (value == null) m.remove(key) else m[key] = value }
        override fun putBoolean(key: String, value: Boolean) = apply { m[key] = value }
        override fun putInt(key: String, value: Int) = apply { m[key] = value }
        override fun putLong(key: String, value: Long) = apply { m[key] = value }
        override fun putFloat(key: String, value: Float) = apply { m[key] = value }
        override fun remove(key: String) = apply { m.remove(key) }
        override fun apply() = Unit
    }

    private val supported = setOf(0x04, 0x05, 0x0B, 0x0C, 0x0D, 0x0F, 0x2F, 0x46, 0x5B, 0x5C, 0x5E, 0x70, 0x78)

    @Test fun `izbira videza in ploscic se ohrani`() {
        val prefs = MemPrefs()
        val a = SettingsRepository(prefs)
        assertEquals(HomeStyle.CLEAR, a.settings.value.homeStyle)
        assertNull(a.homeTiles.value)
        a.update { it.copy(homeStyle = HomeStyle.COCKPIT) }
        a.setHomeTiles(listOf(PidKeys.SPEED, 0x5C))
        val b = SettingsRepository(prefs)
        assertEquals(HomeStyle.COCKPIT, b.settings.value.homeStyle)
        assertEquals(listOf(PidKeys.SPEED, 0x5C), b.homeTiles.value)
        b.setHomeTiles(null)
        assertNull(SettingsRepository(prefs).homeTiles.value)
    }

    @Test fun `samodejne ploscice ustrezajo pogonu`() {
        val ev = HomeTiles.auto(FuelType.ELECTRIC, supported)
        assertTrue(0x5B in ev)
        assertFalse(ev.any { it == 0x5C || it == PidKeys.RPM || it == 0x2F })
        assertFalse(PidKeys.SPEED in HomeTiles.auto(FuelType.ELECTRIC, supported, cockpit = true))
        assertTrue(PidKeys.sub(0x70, 1) in HomeTiles.auto(FuelType.DIESEL, supported))
        for (f in FuelType.entries) for (c in listOf(false, true)) {
            val t = HomeTiles.auto(f, supported, cockpit = c)
            assertEquals("$f brez podvojenih", t.size, t.distinct().size)
            assertTrue("$f sodo", t.size == 1 || t.size % 2 == 0)
            if (c) assertFalse("$f: vrtljaji so na velikem stevcu", PidKeys.RPM in t)
        }
        // senzorja, ki ga vozilo nima, ni med ploscicami
        assertFalse(0x5C in HomeTiles.auto(FuelType.PETROL, supported - 0x5C))
        assertFalse(0x5C in HomeTiles.auto(FuelType.PETROL, supported, unavailable = setOf(0x5C)))
    }

    @Test fun `kode napak gredo k pravemu sistemu`() {
        mapOf(
            "P0171" to CarSystem.ENGINE, "P0301" to CarSystem.ENGINE, "P0420" to CarSystem.EXHAUST, "P2002" to CarSystem.EXHAUST,
            "P0128" to CarSystem.COOLING, "P0562" to CarSystem.CHARGING, "P0741" to CarSystem.GEARBOX, "P0A80" to CarSystem.HYBRID,
            "C1241" to CarSystem.BRAKES, "P0462" to CarSystem.ENGINE,
        ).forEach { (code, s) -> assertEquals(code, s, SystemOverview.systemOf(code)) }
    }

    @Test fun `neprebrano nikoli ni brez napak`() {
        val none = SystemOverview.build(emptyList(), null, emptyMap(), toyota = true)
        assertTrue(none.all { it.level == Level.UNREAD })
        assertTrue(SystemOverview.build(emptyList(), DtcResult.Failed("x"), emptyMap(), toyota = false).all { it.level == Level.UNREAD })

        val read = DtcResult.Codes(mapOf(DtcKind.entries.first() to listOf("P0420")))
        // splosne napake prebrane, krmilnik zavor se ni odzval
        val some = SystemOverview.build(emptyList(), read, mapOf(ToyotaEcu.BRAKES to EcuDtc.NoResponse, ToyotaEcu.AIRBAG to EcuDtc.Codes(emptyList(), EcuDtc.Method.UDS)), toyota = true)
            .associateBy { it.system }
        assertEquals(Level.WARN, some.getValue(CarSystem.EXHAUST).level)
        assertEquals(Level.OK, some.getValue(CarSystem.ENGINE).level)
        assertFalse("krmilnika ni, zato se sistem ne ponudi", CarSystem.BRAKES in some)
        assertEquals(Level.OK, some.getValue(CarSystem.AIRBAGS).level)
    }

    @Test fun `sistemi, ki jih splosni OBD ne vidi, se ne pokazejo`() {
        val s = SystemOverview.build(emptyList(), null, emptyMap(), toyota = false).map { it.system }
        assertFalse(CarSystem.BRAKES in s || CarSystem.AIRBAGS in s || CarSystem.HYBRID in s)
        assertFalse(CarSystem.ENGINE in SystemOverview.build(emptyList(), null, emptyMap(), toyota = false, combustion = false).map { it.system })
    }
}
