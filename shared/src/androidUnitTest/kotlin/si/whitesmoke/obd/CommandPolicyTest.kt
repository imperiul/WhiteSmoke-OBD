package si.whitesmoke.obd

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import si.whitesmoke.obd.obd.elm.CommandPolicy

/** URS-VAR-01: dovoljeno je samo branje. */
class CommandPolicyTest {
    /** FS-VSE: veliki seznam dovoli samo Mode 21/22 z našteto kombinacijo naslova in ukaza; VIN in pisanje nikoli. */
    @Test fun allPublicDataIsReadOnly() {
        val all = si.whitesmoke.obd.obd.raw.RawCatalog.allowed
        assertTrue(all.values.sumOf { it.size } > 8_000)
        val shape = Regex("21[0-9A-F]{2}|22[0-9A-F]{4}")
        for ((h, cmds) in all) {
            assertTrue(h, Regex("[0-9A-F]{3}|[0-9A-F]{6}").matches(h) && h != "7DF" && h != "DB33F1")
            assertTrue(h, cmds.all(shape::matches) && "22F190" !in cmds)
            assertTrue(CommandPolicy.isAllowed("ATSH$h"))
            for (bad in listOf("2EF190", "2701", "3101FF00", "2F0101", "1003", "1101", "3E00", "2802", "8502", "14FFFFFF", "04"))
                assertFalse("$h $bad", CommandPolicy.isAllowed(bad, null, h))
        }
        assertFalse(CommandPolicy.isAllowed(all.getValue("7E2").first { it.startsWith("21") }, null, null))
    }

    @Test fun allowsInitAndReadCommands() {
        listOf("ATZ", "ATE0", "ATL0", "ATS0", "ATH0", "ATSP0", "ATI", "ATRV", "ATDPN", "ATAT1", "AT@1", "ATST32",
            "0100", "0120", "010C", "010D", "010C1", "01A6", "03", "07", "0A", "0a", "0902", "09 02", "at z", "atrv",
            // odločitev 7. 12. 2026: Mode 06 (samopreverjanja) in podatki o krmilniku Mode 09
            "0600", "0620", "06A2", "0621", "06 01", "0900", "0904", "0906", "0908", "090A", "090B").forEach {
            assertTrue("mora biti dovoljen: $it", CommandPolicy.isAllowed(it))
        }
    }

    @Test fun blocksAnythingThatCouldChangeTheVehicle() {
        listOf("04", "0400", "14", "08", "0801", "2E F1 90", "31", "3E", "10 03", "27 01", "11 01", "09", "0901", "0903", "0905", "090C", "09021", "06", "060", "06A2B", "0602 01", "0G00",
            "ATSH7F0", "ATWS", "ATD", "ATPP0CSV0A", "ATMA", "ATCRA7F8", "", "01", "010", "01ZZ", "0300", "0700", "0A00", "47", "4A", "0B", "AT").forEach {
            assertFalse("mora biti zavrnjen: '$it'", CommandPolicy.isAllowed(it))
        }
    }

    /** odločitev lastnika 7. 12. 2026 (FS-DTC-09): 04 samo z izrecnim dovoljenjem, nič drugega */
    @Test fun clearCodesOnlyWithPermit() {
        val permit = si.whitesmoke.obd.obd.elm.ClearPermit()
        assertFalse(CommandPolicy.isAllowed("04"))
        assertFalse(CommandPolicy.isAllowed("04", null))
        assertTrue(CommandPolicy.isAllowed("04", permit))
        assertTrue(CommandPolicy.isAllowed(" 04 ", permit))
        listOf("0400", "14", "14FFFFFF", "08", "ATSH7F0", "2E", "31", "0401").forEach {
            assertFalse("mora biti zavrnjen tudi z dovoljenjem: $it", CommandPolicy.isAllowed(it, permit))
        }
    }
}

/** odločitev lastnika 8. 12. 2026 (FS-TOY): Toyota hibrid – izbira krmilnika in Mode 22 samo z zaprtega seznama */
class ToyotaPolicyTest {
    private val permit = si.whitesmoke.obd.obd.elm.ClearPermit()

    @Test fun headersOnlyFromClosedList() {
        listOf("ATSH7D2", "ATSH747", "ATSH7B0", "ATSH780", "ATSH7C0", "ATSH7C4", "ATSH7DF", "ATCRA7DA", "ATCRA74F", "ATCRA7B8", "ATAR").forEach {
            assertTrue("mora biti dovoljen: $it", CommandPolicy.isAllowed(it))
        }
        listOf("ATSH7F0", "ATSH7F1", "ATSH7F2", "ATSH18DA10F1", "ATSH", "ATCRA", "ATCRA7F8", "ATCEAFF", "ATFCSH7D2", "ATWS").forEach {
            assertFalse("mora biti zavrnjen: $it", CommandPolicy.isAllowed(it))
        }
    }

    /** 750 (karoserija, tipala tlaka): odločitvi lastnika 24. in 25. 12. 2026 – le branje iz CarCatalog in branje napak */
    @Test fun tyreUnitIsReadOnly() {
        assertTrue(CommandPolicy.isAllowed("ATSH750"))
        assertTrue(CommandPolicy.isAllowed("19020D", null, "750"))
        listOf("2EF190", "14FFFFFF", "14FF00", "1902FF", "1003", "2701", "3001", "2F0101", "04", "22F190").forEach { assertFalse(it, CommandPolicy.isAllowed(it, null, "750")) }
    }

    @Test fun mode22OnlyFromCatalogueOfSelectedEcu() {
        assertTrue(CommandPolicy.isAllowed("221F5B", null, "7D2"))
        assertTrue(CommandPolicy.isAllowed("22 18 2E", null, "747"))
        assertTrue(CommandPolicy.isAllowed("221830", null, "747")) // območje zajema
        // na privzetem naslovu Mode 22 ni dovoljen
        assertFalse(CommandPolicy.isAllowed("221F5B"))
        assertFalse(CommandPolicy.isAllowed("221F5B", null, "7DF"))
        // identifikator drugega krmilnika ali zunaj kataloga
        assertFalse(CommandPolicy.isAllowed("22FFFF", null, "747")) // 221F5B je od 27. 12. 2026 na javnem seznamu (RawCatalog)
        assertFalse(CommandPolicy.isAllowed("22FFFF", null, "7D2"))
        assertFalse(CommandPolicy.isAllowed("22F190", null, "7D2"))
        assertFalse(CommandPolicy.isAllowed("221F5B", null, "7B0"))
        // neznan ali nepotrjen naslov: nič proti vozilu, nastavitve vmesnika pa da
        assertFalse(CommandPolicy.isAllowed("0100", null, "?"))
        assertTrue(CommandPolicy.isAllowed("ATSH7DF", null, "?"))
        assertTrue(CommandPolicy.isAllowed("ATZ", null, "?"))
    }

    @Test fun writingStaysBlockedOnEveryEcu() {
        for (ecu in si.whitesmoke.obd.obd.toyota.ToyotaEcu.entries) {
            listOf("2E1F5B00", "31010203", "2701", "1003", "1101", "3E00", "2F100003", "85 02", "28 00", "14FFFF", "1902FF", "0100").forEach {
                assertFalse("mora biti zavrnjen na ${ecu.tx}: $it", CommandPolicy.isAllowed(it, permit, ecu.tx))
            }
            assertTrue(CommandPolicy.isAllowed("19020D", null, ecu.tx))
            assertTrue(CommandPolicy.isAllowed("13", null, ecu.tx))
            assertTrue(CommandPolicy.isAllowed("03", null, ecu.tx))
        }
    }

    @Test fun clearingOnlyAllowedEcusAndOnlyWithPermit() {
        for (ecu in si.whitesmoke.obd.obd.toyota.ToyotaEcu.entries) {
            listOf("14FFFFFF", "14FF00", "04").forEach {
                assertFalse("brez dovoljenja: $it", CommandPolicy.isAllowed(it, null, ecu.tx))
                assertTrue("${ecu.name} $it", CommandPolicy.isAllowed(it, permit, ecu.tx) == ecu.clearAllowed)
            }
        }
        // hibrid, baterija in zračne blazine se nikoli ne brišejo
        listOf("7D2", "747", "780").forEach { assertFalse(CommandPolicy.isAllowed("14FFFFFF", permit, it)) }
        // UDS brisanje na privzetem (funkcionalnem) naslovu bi izbrisalo vse krmilnike – prepovedano
        assertFalse(CommandPolicy.isAllowed("14FFFFFF", permit))
        assertFalse(CommandPolicy.isAllowed("14FFFFFF", permit, "7DF"))
    }
}
