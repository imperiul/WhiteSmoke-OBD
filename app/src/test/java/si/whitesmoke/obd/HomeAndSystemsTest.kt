package si.whitesmoke.obd

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.assertNotNull
import org.junit.Test
import si.whitesmoke.obd.data.FuelType
import si.whitesmoke.obd.data.Backup
import si.whitesmoke.obd.data.HomeStyle
import si.whitesmoke.obd.data.ThemeMode
import si.whitesmoke.obd.data.HomeTiles
import si.whitesmoke.obd.data.SettingsRepository
import si.whitesmoke.obd.health.CarSystem
import si.whitesmoke.obd.health.SystemOverview
import si.whitesmoke.obd.health.SystemStatus.Level
import si.whitesmoke.obd.measure.CombinedPoint
import si.whitesmoke.obd.measure.CombinedRecord
import si.whitesmoke.obd.measure.ElectricRecord
import si.whitesmoke.obd.measure.PowerPoint
import si.whitesmoke.obd.measure.PowerRecord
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

    @Test fun `varnostna kopija prenese vse na nov telefon`() {
        val old = MemPrefs(); val a = SettingsRepository(old)
        a.update { it.copy(theme = ThemeMode.DARK, chartWindowS = 300, keepRunning = false) }
        a.updateCarLog { it.copy(odoKm = 12_345.0, fuelPrice = 1.5) }
        val second = a.addVehicle("Drugi")
        a.selectVehicle(second.id)
        a.updateCarLog { it.copy(odoKm = 777.0) }
        val text = a.backup("2.1.7", 1_000L)
        assertFalse("sprejem pogojev se ne prenaša", text.contains("termsAccepted"))

        val fresh = MemPrefs(); val b = SettingsRepository(fresh)
        b.updateCarLog { it.copy(odoKm = 1.0) }
        b.restore(Backup.read(text)!!)
        for (r in listOf(b, SettingsRepository(fresh))) { // takoj in po ponovnem zagonu
            assertEquals(a.settings.value, r.settings.value)
            assertEquals(a.vehicles.value, r.vehicles.value)
            assertEquals(second.id, r.activeVehicle.id)
            assertEquals(777.0, r.carLog.value.odoKm!!, 0.0)
        }
        b.selectVehicle(SettingsRepository.FIRST_ID)
        assertEquals(12_345.0, b.carLog.value.odoKm!!, 0.0)
    }

    @Test fun `pokvarjena ali tuja datoteka se zavrne`() {
        val good = SettingsRepository(MemPrefs()).let { it.addVehicle("X"); it.backup("2.1.7", 1L) }
        assertNotNull(Backup.read(good))
        for (bad in listOf("", "{}", "abc", good.dropLast(20), good.replace(Backup.FORMAT, "x"), good.replace("\"version\":1", "\"version\":99"),
            good.replace("\\\"id\\\":\\\"first\\\"", "\\\"id\\\":\\\"a.b/../c\\\"")))
            assertNull(bad.take(60), Backup.read(bad))
    }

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

    @Test fun `rekord hibrida se shrani in prebere, stari zapisi ostanejo berljivi`() {
        val prefs = MemPrefs()
        val a = SettingsRepository(prefs)
        val el = ElectricRecord(70.5, 6000.0, 202.0, 1500.0, listOf(PowerPoint(1750.0, 202.0, 32.0)))
        val sum = CombinedRecord(80.0, 25.0, listOf(CombinedPoint(-500.0, 70.0, 20.0), CombinedPoint(0.0, 80.0, 25.0)))
        val full = PowerRecord(1, 80.0, 5000.0, 180.0, 4400.0, false, listOf(PowerPoint(4375.0, 180.0, 80.0)), el, sum)
        val battery = PowerRecord(2, 0.0, 0.0, 0.0, 0.0, true, emptyList(), ElectricRecord(42.0, null, null, null, emptyList()))
        a.savePower(full); a.savePower(battery)
        assertEquals(listOf(battery, full), SettingsRepository(prefs).powerOf(a.activeId.value))
        // zapis različice pred tem (brez električnega dela)
        val key = prefs.m.keys.first { it.contains("power") }
        prefs.edit().putString(key, """[{"ts":5,"kw":90,"kwRpm":4000,"nm":300,"nmRpm":2000,"net":true,"curve":[[1875,300,80]]}]""").apply()
        val old = SettingsRepository(prefs).powerOf(a.activeId.value).single()
        assertNull(old.electric); assertNull(old.combined); assertTrue(old.hasEngine)
    }

    @Test fun `rekord navora in moci se shrani in posodobi pri pravem vozilu`() {
        val prefs = MemPrefs()
        fun rec(ts: Long, kw: Double, nm: Double) = PowerRecord(ts, kw, 2422.0, nm, 1930.0, false, listOf(PowerPoint(1875.0, nm, 80.0), PowerPoint(2125.0, 300.0, kw)))
        val a = SettingsRepository(prefs)
        val first = a.activeId.value
        a.savePower(rec(1, 60.0, 250.0))
        val second = a.addVehicle("B").id
        a.savePower(rec(1, 90.0, 320.0)) // ista vožnja ostane pri prvem vozilu
        a.savePower(rec(2, 50.0, 200.0))
        val b = SettingsRepository(prefs)
        assertEquals(listOf(rec(1, 90.0, 320.0)), b.powerOf(first))
        assertEquals(listOf(rec(2, 50.0, 200.0)), b.powerOf(second))
        b.deletePower(first, rec(1, 0.0, 0.0))
        assertTrue(SettingsRepository(prefs).powerOf(first).isEmpty())
        // najboljši zapis ostane, tudi ko ga izrinejo novejši
        var list = listOf(rec(1, 130.0, 100.0), rec(2, 20.0, 400.0))
        for (t in 3L..60L) list = PowerRecord.merge(list, rec(t, 30.0, 150.0))
        assertEquals(PowerRecord.MAX_KEPT, list.size)
        assertEquals(130.0, list.maxOf { it.kw }, 0.0)
        assertEquals(400.0, list.maxOf { it.nm }, 0.0)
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
