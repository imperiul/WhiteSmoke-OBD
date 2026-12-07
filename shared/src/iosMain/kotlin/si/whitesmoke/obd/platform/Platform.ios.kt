package si.whitesmoke.obd.platform

import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarUnitYear
import platform.Foundation.NSDate
import platform.Foundation.NSRecursiveLock
import platform.Foundation.timeIntervalSince1970
import kotlin.time.TimeSource

actual class Lock actual constructor() {
    private val l = NSRecursiveLock()
    actual fun lock() = l.lock()
    actual fun unlock() = l.unlock()
}

private val origin = TimeSource.Monotonic.markNow()

actual fun nanoTime(): Long = origin.elapsedNow().inWholeNanoseconds

actual fun currentTimeMillis(): Long = (NSDate().timeIntervalSince1970 * 1000.0).toLong()

actual fun currentYear(): Int = NSCalendar.currentCalendar.component(NSCalendarUnitYear, fromDate = NSDate()).toInt()

actual fun <K, V> concurrentMap(): MutableMap<K, V> = LockedMap()

/** Slovar z ključavnico; pogledi (keys, values, entries) so posnetki stanja. */
private class LockedMap<K, V> : MutableMap<K, V> {
    private val lock = Lock()
    private val map = LinkedHashMap<K, V>()
    override val size get() = lock.withLock { map.size }
    override fun isEmpty() = lock.withLock { map.isEmpty() }
    override fun containsKey(key: K) = lock.withLock { map.containsKey(key) }
    override fun containsValue(value: V) = lock.withLock { map.containsValue(value) }
    override fun get(key: K) = lock.withLock { map[key] }
    override fun put(key: K, value: V) = lock.withLock { map.put(key, value) }
    override fun remove(key: K) = lock.withLock { map.remove(key) }
    override fun putAll(from: Map<out K, V>) = lock.withLock { map.putAll(from) }
    override fun clear() = lock.withLock { map.clear() }
    override val keys: MutableSet<K> get() = lock.withLock { LinkedHashSet(map.keys) }
    override val values: MutableCollection<V> get() = lock.withLock { ArrayList(map.values) }
    override val entries: MutableSet<MutableMap.MutableEntry<K, V>> get() = lock.withLock { LinkedHashMap(map).entries }
}
