package si.whitesmoke.obd.obd.elm

/** Diagnostika povezave (URS-FUN-05): odzivni čas, uspešni / neuspešni paketi. Varno za več niti. */
class LinkStats {
    private var okCount = 0L
    private var failCount = 0L
    private var avgMs = 0.0

    @Synchronized
    fun record(reply: ElmReply) {
        if (reply.status == ElmStatus.OK) okCount++ else failCount++
        if (reply.status != ElmStatus.TIMEOUT) {
            // drseče povprečje – zadnjih ~20 odgovorov ima največjo težo
            avgMs = if (avgMs == 0.0) reply.elapsedMs.toDouble() else avgMs * 0.95 + reply.elapsedMs * 0.05
        }
    }

    @Synchronized
    fun snapshot() = Snapshot(okCount, failCount, avgMs)

    @Synchronized
    fun reset() { okCount = 0; failCount = 0; avgMs = 0.0 }

    data class Snapshot(val ok: Long, val failed: Long, val avgResponseMs: Double)
}
