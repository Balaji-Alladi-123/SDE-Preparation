package Questions.ThreadSafeCacheTTL;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * This class is responsible for tracking cache statistics.
 * We need three metrics:
 * 1. Hit count – how many times the cache returned a value.
 * 2. Miss count – how many times the requested key was unavailable or expired.
 * 3. Frequency count – how many successful times a particular key was accessed.
 */
public class CacheStats {
    private final AtomicLong hitCount = new AtomicLong(0);
    private final AtomicLong missCount = new AtomicLong(0);

    private  final Map<String, AtomicLong> frequency = new ConcurrentHashMap<>();

    public void recordHit(String key) {
        hitCount.incrementAndGet();
        frequency.computeIfAbsent(key, k-> new AtomicLong(0)
        ).incrementAndGet();
    }

    public void recordMiss() {
     missCount.incrementAndGet();
    }

    public long getMissCount() {
        return missCount.get();
    }

    public long getHitCount() {
        return hitCount.get();
    }

    public long getFrequency(String key) {
        AtomicLong count = frequency.get(key);
        return  count == null ? 0: count.get();
    }

    public void printStats() {
        System.out.println("Cache Hits: " + getHitCount());
        System.out.println("Cache Misses: " + getMissCount());
    }

}
