package si.whitesmoke.obd.obd

import si.whitesmoke.obd.i18n.L

/**
 * Profil hitrosti osveževanja (FS-ELM-05). Varčen profil je za najcenejše klone: daljši čas čakanja,
 * premor med ukazi, brez neobveznih AT ukazov.
 */
enum class PollingProfile(
    val title: L,
    val description: L,
    /** največje čakanje na '>' za ukaz Mode 01 */
    val timeoutMs: Long,
    /** premor po vsakem ukazu (nekateri kloni izgubijo ukaz, če pride prehitro) */
    val interCommandDelayMs: Long,
    /** pošlji neobvezne ukaze za hitrejši odziv (ATAT1/2) – če klon vrne "?", se preskočijo */
    val optionalAtCommands: List<String>,
    /** pripni števko "1" (en odgovor) – adapter ne čaka na dodatne krmilnike */
    val singleResponseSuffix: Boolean,
    /** kako pogosto (ms) prebere napetost (ATRV) */
    val voltageEveryMs: Long,
) {
    ECONOMY(
        L("Varčen / združljiv", "Economy / compatible"),
        L(
            "Za poceni ELM327 klone (v1.5 / v2.1): daljše čakanje, premor med poizvedbami, bere samo vidne senzorje.",
            "For cheap ELM327 clones: longer timeouts, pauses between requests, reads only visible sensors.",
        ),
        timeoutMs = 1_500, interCommandDelayMs = 120, optionalAtCommands = emptyList(),
        singleResponseSuffix = false, voltageEveryMs = 10_000,
    ),
    STANDARD(
        L("Standardni", "Standard"),
        L("Uravnotežen način za večino adapterjev.", "Balanced mode for most adapters."),
        timeoutMs = 1_000, interCommandDelayMs = 40, optionalAtCommands = listOf("ATAT1"),
        singleResponseSuffix = false, voltageEveryMs = 5_000,
    ),
    FAST(
        L("Hitri", "Fast"),
        L(
            "Za kakovostne adapterje: minimalna zakasnitev, prilagodljivo čakanje (ATAT2) in en odgovor na ukaz.",
            "For quality adapters: minimal delay, adaptive timing (ATAT2), single response per request.",
        ),
        timeoutMs = 600, interCommandDelayMs = 0, optionalAtCommands = listOf("ATAT2"),
        singleResponseSuffix = true, voltageEveryMs = 5_000,
    ),
}
