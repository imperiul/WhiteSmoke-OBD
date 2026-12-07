package si.whitesmoke.obd.platform

// Platformno odvisni drobci (Android: Java, iPhone: Foundation). Vse ostalo je skupna koda.

/** Ključavnica, ki jo ista nit lahko vzame večkrat (kot Javin `synchronized`). */
expect class Lock() {
    fun lock()
    fun unlock()
}

inline fun <T> Lock.withLock(block: () -> T): T {
    lock()
    try {
        return block()
    } finally {
        unlock()
    }
}

/** Monotoni čas v nanosekundah (za merjenje trajanja; ne ura). */
expect fun nanoTime(): Long

/** Trenutni čas v milisekundah od 1. 1. 1970. */
expect fun currentTimeMillis(): Long

/** Tekoče koledarsko leto. */
expect fun currentYear(): Int

/** Slovar, varen za hkratno uporabo iz več niti. */
expect fun <K, V> concurrentMap(): MutableMap<K, V>
