package si.whitesmoke.obd.ui

/**
 * Pot po zaslonih (FS-NVG-01): prvi v seznamu je vedno zavihek spodnje vrstice, za njim odprte podstrani.
 * »Nazaj« zapre eno podstran; dotik zavihka zapre vse.
 */
object NavPath {
    val HOME = listOf(Tab.DASHBOARD)

    fun go(path: List<Tab>, to: Tab): List<Tab> = when {
        to.inBar -> listOf(to)
        to in path -> path.take(path.indexOf(to) + 1)
        else -> path.ifEmpty { HOME } + to
    }

    fun back(path: List<Tab>): List<Tab> = if (path.size > 1) path.dropLast(1) else path
}

/** Iskanje po menijih (FS-NVG-03): brez strešic in velikih črk; vse vpisane besede se morajo ujemati. */
object Finder {
    private const val FROM = "čćšśžźżđáàâãäåąéèêëęíìîïóòôõöøúùûüñńçłýÿ"
    private const val TO = "ccsszzzdaaaaaaaeeeeeiiiioooooouuuunnclyy"

    fun fold(s: String): String = buildString {
        for (c in s.lowercase()) {
            val i = FROM.indexOf(c)
            if (i >= 0) append(TO[i]) else if (c == 'ß') append("ss") else append(c)
        }
    }

    /** Zadetki, najprej tisti, pri katerih se z iskano besedo začne naslov. [text]: naslov, nato ostalo besedilo. */
    fun <T> find(query: String, items: List<T>, text: (T) -> List<String>): List<T> {
        val words = fold(query).split(' ').filter { it.isNotEmpty() }
        if (words.isEmpty()) return emptyList()
        return items.mapNotNull { item ->
            val all = text(item).map(::fold)
            if (!words.all { w -> all.any { w in it } }) return@mapNotNull null
            val title = all.firstOrNull().orEmpty()
            item to when {
                title.startsWith(words[0]) -> 0
                words.all { w -> (" $title").contains(" $w") } -> 1
                words.all { it in title } -> 2
                else -> 3
            }
        }.sortedBy { it.second }.map { it.first }
    }
}
