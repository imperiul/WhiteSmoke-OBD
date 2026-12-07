package si.whitesmoke.obd.platform

import java.util.Calendar
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.locks.ReentrantLock

actual class Lock actual constructor() {
    private val l = ReentrantLock()
    actual fun lock() = l.lock()
    actual fun unlock() = l.unlock()
}

actual fun nanoTime(): Long = System.nanoTime()

actual fun currentTimeMillis(): Long = System.currentTimeMillis()

actual fun currentYear(): Int = Calendar.getInstance().get(Calendar.YEAR)

actual fun <K, V> concurrentMap(): MutableMap<K, V> = ConcurrentHashMap()
