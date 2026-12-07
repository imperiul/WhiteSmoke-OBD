package si.whitesmoke.obd.data

import android.content.Context

/**
 * Podpri razvoj (FS-KAV-01, Temelj GR-SKR-10, odločitev lastnika 7. 12. 2026): povezava na Buy Me a Coffee kot pri
 * drugih aplikacijah avtorja (DictaCart, Nirvaza …). Odpre jo brskalnik telefona; aplikacija sama ničesar ne pošlje.
 *
 * Občasna prošnja (kot DictaCart FS-063a): ne prepogosto – šele ≥ 5 dni po prvi uporabi, po ≥ 3 povezavah z vozilom,
 * nato največ na 30 dni (po kliku na kavo na 120 dni). Števci so samo na telefonu.
 */
object Coffee {
    const val URL = "https://buymeacoffee.com/tsallu"

    private const val DAY = 24L * 3600 * 1000
    const val MIN_DAYS = 5L
    const val MIN_CONNECTS = 3
    const val REPEAT_DAYS = 30L
    const val AFTER_CLICK_DAYS = 120L

    /** Čista odločitev (preizkus CoffeeTest). [lastAsk]/[clickedAt] = 0, če se še ni zgodilo. */
    fun shouldAsk(now: Long, firstUse: Long, connects: Int, lastAsk: Long, clickedAt: Long): Boolean {
        if (firstUse <= 0 || now - firstUse < MIN_DAYS * DAY) return false
        if (connects < MIN_CONNECTS) return false
        if (lastAsk > 0 && now - lastAsk < REPEAT_DAYS * DAY) return false
        if (clickedAt > 0 && now - clickedAt < AFTER_CLICK_DAYS * DAY) return false
        return true
    }

    /** Števci v SharedPreferences `whitesmoke` (ključi `coffee.*`, CS §5). */
    class Store(context: Context) {
        private val p = context.getSharedPreferences("whitesmoke", Context.MODE_PRIVATE)

        init { if (p.getLong("coffee.first", 0) == 0L) p.edit().putLong("coffee.first", System.currentTimeMillis()).apply() }

        fun countConnect() = p.edit().putInt("coffee.connects", p.getInt("coffee.connects", 0) + 1).apply()

        fun due(now: Long = System.currentTimeMillis()) = shouldAsk(
            now, p.getLong("coffee.first", 0), p.getInt("coffee.connects", 0), p.getLong("coffee.lastAsk", 0), p.getLong("coffee.clicked", 0),
        )

        fun asked() = p.edit().putLong("coffee.lastAsk", System.currentTimeMillis()).apply()
        fun clicked() = p.edit().putLong("coffee.clicked", System.currentTimeMillis()).apply()
    }
}
