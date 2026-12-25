package si.whitesmoke.obd.data

import si.whitesmoke.obd.platform.Prefs
import si.whitesmoke.obd.platform.currentTimeMillis

/**
 * Podpri razvoj (FS-KAV-01, Temelj GR-SKR-10, odločitev lastnika 7. 12. 2026): povezava na Buy Me a Coffee kot pri
 * drugih aplikacijah avtorja (DictaCart, Nirvaza …). Odpre jo brskalnik telefona; aplikacija sama ničesar ne pošlje.
 *
 * Občasna prošnja (kot DictaCart FS-063a): ne prepogosto – šele ≥ 3 dni po prvi uporabi, po ≥ 3 povezavah z vozilom,
 * nato največ na 21 dni (po kliku na kavo na 120 dni). Števci so samo na telefonu.
 */
object Coffee {
    const val URL = "https://buymeacoffee.com/tsallu"

    private const val DAY = 24L * 3600 * 1000
    const val MIN_DAYS = 3L
    const val MIN_CONNECTS = 3
    const val REPEAT_DAYS = 21L
    const val AFTER_CLICK_DAYS = 120L

    /** Čista odločitev (preizkus CoffeeTest). [lastAsk]/[clickedAt] = 0, če se še ni zgodilo. */
    fun shouldAsk(now: Long, firstUse: Long, connects: Int, lastAsk: Long, clickedAt: Long): Boolean {
        if (firstUse <= 0 || now - firstUse < MIN_DAYS * DAY) return false
        if (connects < MIN_CONNECTS) return false
        if (lastAsk > 0 && now - lastAsk < REPEAT_DAYS * DAY) return false
        if (clickedAt > 0 && now - clickedAt < AFTER_CLICK_DAYS * DAY) return false
        return true
    }

    fun cardVisible(now: Long, clickedAt: Long): Boolean = clickedAt <= 0 || now - clickedAt >= AFTER_CLICK_DAYS * DAY

    /** Števci v hrambi nastavitev `whitesmoke` (ključi `coffee.*`, CS §5). */
    class Store(private val p: Prefs) {

        init { if (p.getLong("coffee.first", 0) == 0L) p.edit().putLong("coffee.first", currentTimeMillis()).apply() }

        fun countConnect() = p.edit().putInt("coffee.connects", p.getInt("coffee.connects", 0) + 1).apply()

        fun due(now: Long = currentTimeMillis()) = shouldAsk(
            now, p.getLong("coffee.first", 0), p.getInt("coffee.connects", 0), p.getLong("coffee.lastAsk", 0), p.getLong("coffee.clicked", 0),
        )

        /** Kartica na dnu prve strani (FS-KAV-03): vedno, le po kliku na kavo nekaj časa ne več. */
        fun showCard(now: Long = currentTimeMillis()) = cardVisible(now, p.getLong("coffee.clicked", 0))

        fun asked() = p.edit().putLong("coffee.lastAsk", currentTimeMillis()).apply()
        fun clicked() = p.edit().putLong("coffee.clicked", currentTimeMillis()).apply()
    }
}
