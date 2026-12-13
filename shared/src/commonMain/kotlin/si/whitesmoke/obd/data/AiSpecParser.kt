package si.whitesmoke.obd.data

import kotlin.math.floor


/**
 * Pomoč z AI (FS-VOZ-09, zahteva lastnika 7. 12. 2026): aplikacija pripravi vprašanje, uporabnik ga v brskalniku
 * zastavi poljubnemu AI orodju (ChatGPT, Gemini …), odgovor prilepi nazaj in [parse] iz besedila razbere podatke
 * motorja. Aplikacija sama ničesar ne pošlje; prilepljeno besedilo se uporabi samo za številke in izbire v mejah
 * smiselnih vrednosti (nikoli kot ukaz).
 */
object AiSpecParser {

    data class Parsed(
        val make: String? = null,
        val model: String? = null,
        val year: Int? = null,
        val fuel: FuelType = FuelType.UNKNOWN,
        val displacementL: Double? = null,
        val cylinders: Int? = null,
        val powerKw: Double? = null,
        val turbo: Boolean? = null,
        val idleRpm: Double? = null,
        val redlineRpm: Double? = null,
        val maxBoostBar: Double? = null,
    ) {
        val isEmpty get() = this == Parsed()
    }

    /** Vprašanje za AI v jeziku aplikacije; zahteva strogo obliko »Ključ: vrednost«, ki jo [parse] najlažje bere. */
    fun prompt(make: String, model: String, year: String, fuel: FuelType, sl: Boolean): String {
        val car = listOf(make, model, year).filter { it.isNotBlank() }.joinToString(" ") +
            if (fuel != FuelType.UNKNOWN) " (" + (if (sl) fuel.label.sl else fuel.label.en) + ")" else ""
        return if (sl) """
            Za osebno vozilo $car navedi tehnične podatke motorja (najpogostejša različica za evropski trg, če jih je več, navedi vse).
            Odgovori SAMO v tej obliki, vsak podatek v svoji vrstici, brez dodatnega besedila:
            Znamka:
            Model:
            Letnik:
            Gorivo: (bencin / dizel / hibrid / plin)
            Prostornina (cm3):
            Valji:
            Moč (kW):
            Turbo: (da / ne)
            Prosti tek (vrt/min):
            Rdeče polje (vrt/min):
            Največji nadtlak polnjenja (bar):
        """.trimIndent() else """
            For the passenger car $car give the engine specifications (most common European version; if there are several, list each).
            Answer ONLY in this format, one item per line, no extra text:
            Make:
            Model:
            Year:
            Fuel: (petrol / diesel / hybrid / gas)
            Displacement (cc):
            Cylinders:
            Power (kW):
            Turbo: (yes / no)
            Idle (rpm):
            Redline (rpm):
            Max boost pressure (bar):
        """.trimIndent()
    }

    private val numRe = Regex("""(\d{1,3}(?:[ . ]\d{3})+|\d+(?:[.,]\d+)?)""")

    /** prvo število v besedilu; »1.968« / »1 968« = 1968, »1,6« = 1,6 */
    private fun firstNum(s: String): Double? = numbers(s).firstOrNull()

    private fun numbers(s: String): List<Double> = numRe.findAll(s).mapNotNull { m ->
        val t = m.value
        val thousands = Regex("""\d{1,3}([ . ]\d{3})+""").matches(t) && !(t.contains('.') && t.substringAfter('.').length != 3)
        (if (thousands) t.replace(Regex("[ . ]"), "") else t.replace(',', '.')).toDoubleOrNull()
    }.toList()

    private fun yesNo(s: String): Boolean? {
        val v = s.lowercase()
        return when {
            Regex("""\b(ne|no|none|brez|naravno|atmosfersk|aspirated|n/a)\b""").containsMatchIn(v) -> false
            Regex("""\b(da|yes|turbo|biturbo|twin|kompresor|supercharg)""").containsMatchIn(v) -> true
            else -> null
        }
    }

    private fun fuelOf(s: String): FuelType {
        val v = s.lowercase()
        return when {
            Regex("hibrid|hybrid").containsMatchIn(v) -> FuelType.HYBRID
            Regex("dizel|diesel|tdi|cdi|hdi|dci|crdi").containsMatchIn(v) -> FuelType.DIESEL
            Regex("lpg|cng|plin|\\bgas\\b|autogas").containsMatchIn(v) -> FuelType.GAS
            Regex("bencin|petrol|gasoline|benzin|tsi|tfsi").containsMatchIn(v) -> FuelType.PETROL
            Regex("elektri|electric|\\bbev\\b").containsMatchIn(v) -> FuelType.ELECTRIC
            else -> FuelType.UNKNOWN
        }
    }

    /** Razbere podatke iz odgovora AI (ali katerega koli besedila s tehničnimi podatki). */
    fun parse(text: String): Parsed {
        var p = Parsed()
        // vrstice »ključ: vrednost« (tudi »**Ključ:** vrednost«, »- ključ – vrednost«)
        // odgovor v eni vrstici (»Znamka: Škoda Moč: 110 kW …«): prelom pred vsakim znanim ključem iz vprašanja
        val split = text.replace(Regex("""[ \t]+(?=\**(Znamka|Make|Model|Letnik|Year|Gorivo|Fuel|Prostornina|Displacement|Valji|Cylinders|Moč|Power|Turbo|Prosti tek|Idle|Rdeče polje|Redline|Največji|Max boost)[\p{L} ()/0-9]{0,30}\**:)"""), "\n")
        val lines = split.lines().map { it.replace("*", "").replace("#", "").trim().trimStart('-', '•', ' ') }.filter { it.isNotBlank() }
        for (line in lines) {
            val sep = Regex("""\s*[:=–—]\s*|\s+-\s+""").find(line) ?: continue
            val key = line.substring(0, sep.range.first).lowercase()
            val value = line.substring(sep.range.last + 1).trim()
            if (value.isEmpty()) continue
            val v = value.lowercase()
            when {
                Regex("znamka|make|brand|proizvajalec|manufacturer").containsMatchIn(key) && p.make == null ->
                    p = p.copy(make = value.take(30).takeIf { it.any(Char::isLetter) })
                Regex("^model").containsMatchIn(key) && p.model == null ->
                    p = p.copy(model = value.take(40).takeIf { it.any(Char::isLetterOrDigit) })
                Regex("letnik|year|leto").containsMatchIn(key) && p.year == null ->
                    p = p.copy(year = Regex("""(19[89]\d|20\d\d)""").find(value)?.value?.toInt())
                Regex("gorivo|fuel").containsMatchIn(key) && p.fuel == FuelType.UNKNOWN -> p = p.copy(fuel = fuelOf(v))
                Regex("prostornin|displacement|capacity|engine size|cm3|ccm|delovna").containsMatchIn(key) && p.displacementL == null ->
                    p = p.copy(displacementL = displacement(v, key))
                Regex("valj|cylind").containsMatchIn(key) && p.cylinders == null ->
                    p = p.copy(cylinders = firstNum(v)?.toInt()?.takeIf { it in 1..16 })
                Regex("moč|moc|power|output|zmogljiv").containsMatchIn(key) && p.powerKw == null -> p = p.copy(powerKw = power(v, key))
                Regex("turbo|polnjenj|aspiration|induction|charg").containsMatchIn(key) && !Regex("tlak|pressure|boost|bar").containsMatchIn(key) && p.turbo == null ->
                    p = p.copy(turbo = yesNo(v))
                Regex("prosti tek|prostem teku|idle").containsMatchIn(key) && p.idleRpm == null ->
                    p = p.copy(idleRpm = numbers(v).filter { it in 300.0..2000.0 }.takeIf { it.isNotEmpty() }?.average())
                Regex("rdeč|rdec|redline|rev limit|omejeval|max.*rpm|največ.*vrt").containsMatchIn(key) && p.redlineRpm == null ->
                    p = p.copy(redlineRpm = numbers(v).filter { it in 2000.0..12000.0 }.maxOrNull())
                Regex("tlak|boost|pressure").containsMatchIn(key) && p.maxBoostBar == null -> p = p.copy(maxBoostBar = boost(v))
            }
        }
        // prosto besedilo: dopolni, česar ni bilo v vrsticah (npr. »2.0 TDI 110 kW (150 KM)«)
        val all = text.lowercase()
        if (p.fuel == FuelType.UNKNOWN) p = p.copy(fuel = fuelOf(all))
        if (p.powerKw == null) Regex("""(\d{2,3}(?:[.,]\d)?)\s*kw""").find(all)?.let { p = p.copy(powerKw = it.groupValues[1].replace(',', '.').toDouble().takeIf { k -> k in 20.0..800.0 }) }
        if (p.powerKw == null) Regex("""(\d{2,4})\s*(ks|km|ps|hp|bhp)\b""").find(all)?.let { m ->
            p = p.copy(powerKw = horse(m.groupValues[1].toDouble(), m.groupValues[2]))
        }
        if (p.displacementL == null) Regex("""(\d{3,4})\s*(cm3|cm³|ccm|cc)\b""").find(all)?.let { p = p.copy(displacementL = displacement(it.value, "")) }
            ?: Regex("""\b(\d[.,]\d)\s*(l|litr)""").find(all)?.let { p = p.copy(displacementL = it.groupValues[1].replace(',', '.').toDouble().takeIf { d -> d in 0.5..9.0 }) }
        if (p.turbo == null && Regex("turbo|tdi|tsi|tfsi|biturbo|crdi|dci|hdi").containsMatchIn(all)) p = p.copy(turbo = true)
        return p
    }

    private fun displacement(v: String, key: String): Double? {
        val n = firstNum(v) ?: return null
        val litres = when {
            Regex("cm3|cm³|ccm|cc\\b").containsMatchIn(v) || n >= 400 -> n / 1000
            Regex("""\bl\b|litr""").containsMatchIn(v) || n < 10 -> n
            key.contains("cm") || key.contains("cc") -> n / 1000
            else -> null
        }
        return litres?.takeIf { it in 0.5..9.0 }?.let { floor(it * 10 + 0.5) / 10.0 }
    }

    private fun power(v: String, key: String): Double? {
        Regex("""(\d+(?:[.,]\d+)?)\s*kw""").find(v)?.let { return it.groupValues[1].replace(',', '.').toDouble().takeIf { k -> k in 20.0..800.0 } }
        Regex("""(\d+(?:[.,]\d+)?)\s*(ks|km|ps|hp|bhp)\b""").find(v)?.let { return horse(it.groupValues[1].replace(',', '.').toDouble(), it.groupValues[2]) }
        val n = firstNum(v) ?: return null
        return when {
            key.contains("kw") -> n
            Regex("ks|km|ps|hp").containsMatchIn(key) -> horse(n, "ps") ?: return null
            else -> n
        }.takeIf { it in 20.0..800.0 }
    }

    /** konjske moči → kW (KM/PS metrične, hp angleške) */
    private fun horse(n: Double, unit: String): Double? =
        (if (unit.startsWith("hp") || unit == "bhp") n * 0.7457 else n * 0.7355).takeIf { it in 20.0..800.0 }?.let { floor(it + 0.5) }

    private fun boost(v: String): Double? {
        val n = firstNum(v) ?: return null
        val bar = when {
            v.contains("psi") -> n * 0.0689476
            v.contains("kpa") -> n / 100
            else -> n
        }
        return bar.takeIf { it > 0.1 && it < 4.0 }?.let { floor(it * 100 + 0.5) / 100.0 }
    }
}
