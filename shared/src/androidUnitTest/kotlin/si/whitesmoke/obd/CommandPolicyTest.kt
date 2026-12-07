package si.whitesmoke.obd

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import si.whitesmoke.obd.obd.elm.CommandPolicy

/** URS-VAR-01: dovoljeno je samo branje. */
class CommandPolicyTest {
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
            "ATSH7E0", "ATWS", "ATD", "ATPP0CSV0A", "ATMA", "ATCRA7E8", "", "01", "010", "01ZZ", "0300", "0700", "0A00", "47", "4A", "0B", "AT").forEach {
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
        listOf("0400", "14", "14FFFFFF", "08", "ATSH7E0", "2E", "31", "0401").forEach {
            assertFalse("mora biti zavrnjen tudi z dovoljenjem: $it", CommandPolicy.isAllowed(it, permit))
        }
    }
}
