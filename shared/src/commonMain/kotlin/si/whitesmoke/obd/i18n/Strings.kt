package si.whitesmoke.obd.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Besedila vmesnika za skupni vmesnik (Android + iPhone). Vir so app/src/main/res/values…/strings.xml; iz njih
 * gradnja ustvari R.string.* in tabele po jezikih (shared/build.gradle.kts, naloga generateStrings).
 * Jezik izbere uporabnik v Nastavitvah (privzeto angleščina), ne glede na jezik telefona (URS-JEZ-01).
 */
val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.EN }

private fun table(lang: AppLanguage) = when (lang) {
    AppLanguage.SL -> StringsSL.strings
    AppLanguage.EN -> StringsEN.strings
    AppLanguage.DE -> StringsDE.strings
    AppLanguage.FR -> StringsFR.strings
    AppLanguage.ES -> StringsES.strings
    AppLanguage.IT -> StringsIT.strings
    AppLanguage.PT -> StringsPT.strings
    AppLanguage.PL -> StringsPL.strings
}

private fun arrays(lang: AppLanguage) = when (lang) {
    AppLanguage.SL -> StringsSL.arrays
    AppLanguage.EN -> StringsEN.arrays
    AppLanguage.DE -> StringsDE.arrays
    AppLanguage.FR -> StringsFR.arrays
    AppLanguage.ES -> StringsES.arrays
    AppLanguage.IT -> StringsIT.arrays
    AppLanguage.PT -> StringsPT.arrays
    AppLanguage.PL -> StringsPL.arrays
}

/** Besedilo v izbranem jeziku (brez Compose) – kot Androidov getString. */
fun stringFor(lang: AppLanguage, id: Int, vararg args: Any?): String {
    val raw = table(lang)[id]
    return if (args.isEmpty()) raw else formatString(raw, *args)
}

/** Besedilo v trenutnem jeziku aplikacije (za kodo zunaj Compose). */
fun string(id: Int, vararg args: Any?): String = stringFor(Lang.current, id, *args)

@Composable
@ReadOnlyComposable
fun stringResource(id: Int, vararg formatArgs: Any?): String = stringFor(LocalAppLanguage.current, id, *formatArgs)

@Composable
@ReadOnlyComposable
fun stringArrayResource(id: Int): Array<String> = arrays(LocalAppLanguage.current)[id]

/**
 * Oblikovanje kot Javin String.format za vzorce v besedilih in kodi: %s, %d, %N$s, %N$d, %0Nd, %.Nf, %%.
 * (Android ob argumentih uporabi String.format – rezultat je enak.)
 */
fun formatString(template: String, vararg args: Any?): String {
    val sb = StringBuilder()
    var i = 0
    var next = 0
    while (i < template.length) {
        val c = template[i]
        if (c != '%' || i + 1 >= template.length) { sb.append(c); i++; continue }
        var j = i + 1
        if (template[j] == '%') { sb.append('%'); i = j + 1; continue }
        // %[N$][0][width][.prec]conv
        var argIndex = -1
        val numStart = j
        while (j < template.length && template[j].isDigit()) j++
        if (j < template.length && template[j] == '$' && j > numStart) {
            argIndex = template.substring(numStart, j).toInt() - 1; j++
        } else j = numStart
        var zero = false
        if (j < template.length && template[j] == '0') { zero = true; j++ }
        val wStart = j
        while (j < template.length && template[j].isDigit()) j++
        val width = if (j > wStart) template.substring(wStart, j).toInt() else 0
        var prec = -1
        if (j < template.length && template[j] == '.') {
            j++; val pStart = j
            while (j < template.length && template[j].isDigit()) j++
            prec = template.substring(pStart, j).toIntOrNull() ?: 0
        }
        if (j >= template.length) { sb.append(template.substring(i)); break }
        val conv = template[j]
        if (conv !in "sdf") { sb.append(template.substring(i, j + 1)); i = j + 1; continue }
        val arg = args.getOrNull(if (argIndex >= 0) argIndex else next++)
        var text = when (conv) {
            'f' -> si.whitesmoke.obd.platform.formatNumber((arg as Number).toDouble(), if (prec < 0) 6 else prec)
            'd' -> (arg as Number).toLong().toString()
            else -> arg.toString()
        }
        if (text.length < width) {
            text = if (zero && conv != 's') {
                val neg = text.startsWith("-")
                (if (neg) "-" else "") + text.removePrefix("-").padStart(width - (if (neg) 1 else 0), '0')
            } else text.padStart(width, ' ')
        }
        sb.append(text)
        i = j + 1
    }
    return sb.toString()
}
