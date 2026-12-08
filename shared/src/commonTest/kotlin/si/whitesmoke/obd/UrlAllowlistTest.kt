package si.whitesmoke.obd

import si.whitesmoke.obd.platform.isAllowedUrl
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Spletni naslovi (OWASP MASVS-NETWORK): samo HTTPS do treh javnih virov podatkov vozila. */
class UrlAllowlistTest {
    @Test fun allowedSources() {
        assertTrue(isAllowedUrl("https://opendata.rdw.nl/resource/m9d7-ebf2.json?kenteken=AB123C"))
        assertTrue(isAllowedUrl("https://vpic.nhtsa.dot.gov/api/vehicles/DecodeVinValues/WVWZZZ1KZAW000000?format=json"))
        assertTrue(isAllowedUrl("https://www.fueleconomy.gov/ws/rest/vehicle/menu/make?year=2015"))
        assertTrue(isAllowedUrl("https://OPENDATA.RDW.NL/resource/x.json"))
    }

    @Test fun rejected() {
        assertFalse(isAllowedUrl("http://opendata.rdw.nl/resource/x.json"))          // brez HTTPS
        assertFalse(isAllowedUrl("https://example.com/"))                             // drug strežnik
        assertFalse(isAllowedUrl("https://opendata.rdw.nl.example.com/"))             // podtaknjena domena
        assertFalse(isAllowedUrl("https://opendata.rdw.nl@example.com/"))             // uporabnik v naslovu
        assertFalse(isAllowedUrl("https://opendata.rdw.nl:8443/"))                    // druga vrata
        assertFalse(isAllowedUrl("https://example.com\\@opendata.rdw.nl/"))
        assertFalse(isAllowedUrl("file:///etc/passwd"))
        assertFalse(isAllowedUrl(""))
    }
}
