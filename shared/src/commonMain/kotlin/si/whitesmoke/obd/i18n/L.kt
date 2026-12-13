package si.whitesmoke.obd.i18n

import kotlin.concurrent.Volatile

/**
 * Jezik vmesnika (URS-JEZ-01): privzeto angleščina, izbira v Nastavitvah ne glede na jezik telefona. Od 2.0.0 tudi
 * nemščina, francoščina, španščina, italijanščina, portugalščina in poljščina (odločitev lastnika 7. 12. 2026).
 * [native] = ime jezika v tem jeziku (za izbiro v Nastavitvah).
 */
enum class AppLanguage(val code: String, val native: String) {
    EN("en", "English"), DE("de", "Deutsch"), FR("fr", "Français"), ES("es", "Español"),
    IT("it", "Italiano"), PT("pt", "Português"), PL("pl", "Polski"), SL("sl", "Slovenščina");

    companion object {
        fun of(name: String?) = entries.firstOrNull { it.name == name } ?: EN
    }
}

object Lang {
    @Volatile var current: AppLanguage = AppLanguage.EN
}

/**
 * Dvojezično besedilo za podatke v kodi (katalog senzorjev, opisi napak). Besedila zaslonov so v
 * res/values/strings.xml (sl), res/values-en … values-pl – preizkus parnosti ključev: I18nParityTest.
 * Dolge razlage kataloga so (še) samo v slovenščini in angleščini; drugi jeziki prikažejo angleško besedilo.
 */
data class L(val sl: String, val en: String) {
    fun get(lang: AppLanguage = Lang.current) = if (lang == AppLanguage.SL) sl else en
    override fun toString() = get()
}

/** Sporočilo iz logike (napaka, dnevnik) v izbranem jeziku. */
fun tr(sl: String, en: String): String = L(sl, en).get()
