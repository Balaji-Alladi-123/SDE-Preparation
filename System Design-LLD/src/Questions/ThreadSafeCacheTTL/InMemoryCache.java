package Questions.ThreadSafeCacheTTL;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryCache<V> implements AutoCloseable {

    private final ConcurrentHashMap<String, CacheEntry<V>> cache;
    private final CacheStats cacheStats;
    private final CacheCleanUpService<V> cacheCleanUpService;

    public InMemoryCache(long cleanUpIntervalMills) {
        this.cache = new ConcurrentHashMap<>();
        this.cacheStats = new CacheStats();
        this.cacheCleanUpService = new CacheCleanUpService<>(cache, cleanUpIntervalMills);
    }

    public void putCacheEntry(String key, V value, long timeMills) {

        if(key  == null || value == null) {
            throw new IllegalArgumentException("key and value must not be null");
        }

        if(timeMills<0) {
             throw new IllegalArgumentException("TTL must be greater than zero");
        }

        CacheEntry<V> cacheEntry = new CacheEntry<>(value, timeMills);

        cache.put(key, cacheEntry);
    }

    public Optional<V> getValue(String key) {
        CacheEntry<V> cacheEntry = cache.get(key);

        if(cacheEntry == null) {
            cacheStats.recordMiss();
            return Optional.empty();
        }
        cacheStats.recordHit(key);
        return Optional.of(cacheEntry.getValue());
    }

    // Manually remove an entry
    public void remove(String key) {
        cache.remove(key);
    }

    // Get the frequency of a particular key
    public long getFrequency(String key) {
        return cacheStats.getFrequency(key);
    }

    // Get cache statistics
    public CacheStats getStats() {
        return cacheStats;
    }

    // Stop background cleanup
    @Override
    public void close() {
        cacheCleanUpService.shutdown();
    }
}
