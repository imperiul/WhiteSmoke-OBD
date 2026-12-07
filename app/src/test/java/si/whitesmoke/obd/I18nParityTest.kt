package si.whitesmoke.obd

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** GR-JEZ-02: vsak ključ obstaja v obeh jezikih, z enakimi oznakami za vrednosti (%1$s …). */
class I18nParityTest {
    private fun load(path: String): Map<String, String> {
        val f = File(path).takeIf { it.exists() } ?: File("app/$path")
        val re = Regex("<string name=\"([a-z0-9_]+)\">(.*?)</string>", RegexOption.DOT_MATCHES_ALL)
        return re.findAll(f.readText()).associate { it.groupValues[1] to it.groupValues[2] }
    }

    @Test fun keysAndPlaceholdersMatch() {
        val sl = load("src/main/res/values/strings.xml")
        assertTrue(sl.size > 100)
        val ph = Regex("%\\d\\$[sd]")
        // 2.0.0: vsi jeziki morajo imeti vse ključe (manjkajoč ključ bi pokazal slovensko besedilo)
        listOf("en", "de", "fr", "es", "it", "pt", "pl").forEach { lang ->
            val other = load("src/main/res/values-$lang/strings.xml")
            assertEquals("$lang: ključi se razlikujejo: ${(sl.keys - other.keys) + (other.keys - sl.keys)}", sl.keys, other.keys)
            sl.forEach { (k, v) ->
                assertEquals("$lang: oznake v '$k'", ph.findAll(v).map { it.value }.sorted().toList(), ph.findAll(other[k]!!).map { it.value }.sorted().toList())
            }
        }
    }
}
