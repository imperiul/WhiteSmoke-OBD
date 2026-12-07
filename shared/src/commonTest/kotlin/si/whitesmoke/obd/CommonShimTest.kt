package si.whitesmoke.obd

import si.whitesmoke.obd.i18n.AppLanguage
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.formatString
import si.whitesmoke.obd.i18n.stringFor
import si.whitesmoke.obd.json.JSONArray
import si.whitesmoke.obd.json.JSONObject
import si.whitesmoke.obd.platform.urlEncode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Skupna JSON, besedila in oblikovanje – enako na Androidu in iPhonu. */
class CommonShimTest {
    @Test fun jsonRoundTripLikeOrgJson() {
        val o = JSONObject().put("a", 1).put("b", 1.5).put("c", "x\"y\n").put("d", true).put("e", null)
            .put("arr", JSONArray().put(1.0).put(JSONArray().put(2.25)))
        assertEquals("""{"a":1,"b":1.5,"c":"x\"y\n","d":true,"arr":[1,[2.25]]}""", o.toString())
        val back = JSONObject(o.toString())
        assertEquals(1, back.getInt("a"))
        assertEquals(1.5, back.getDouble("b"))
        assertEquals("x\"y\n", back.getString("c"))
        assertTrue(back.optBoolean("d"))
        assertEquals(-1.0, back.optDouble("missing", -1.0))
        assertNull(back.optJSONObject("missing"))
        assertEquals(2.25, back.getJSONArray("arr").getJSONArray(1).getDouble(0))
    }

    @Test fun formatLikeJava() {
        assertEquals("Reconnect: OBDII", formatString("Reconnect: %1\$s", "OBDII"))
        assertEquals("1 h 05 min", formatString("%d h %02d min", 1, 5))
        assertEquals("3.14 100%", formatString("%.2f 100%%", 3.14159))
        assertEquals("b a", formatString("%2\$s %1\$s", "a", "b"))
    }

    @Test fun stringsInEveryLanguage() {
        for (l in AppLanguage.entries) assertTrue(stringFor(l, R.string.wifi_connect).isNotBlank(), l.name)
        assertEquals("Wi-Fi adapter", stringFor(AppLanguage.EN, R.string.wifi_title))
        assertEquals("Reconnect: X", stringFor(AppLanguage.EN, R.string.reconnect, "X"))
    }

    @Test fun urlEncodingLikeUrlEncoder() {
        assertEquals("Skoda%20Octavia%202019%20%C5%A0", urlEncode("Skoda Octavia 2019 Š"))
        assertEquals("a-b_c.d*e%2Bf", urlEncode("a-b_c.d*e+f"))
    }
}
