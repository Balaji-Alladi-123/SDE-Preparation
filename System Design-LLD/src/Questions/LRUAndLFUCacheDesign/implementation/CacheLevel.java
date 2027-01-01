package Questions.LRUAndLFUCacheDesign.implementation;

import Questions.LRUAndLFUCacheDesign.Cache;
import Questions.LRUAndLFUCacheDesign.CacheEntry;
import Questions.LRUAndLFUCacheDesign.EvictionPolicy;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

public class CacheLevel<K, V> implements Cache<K,V> {
    private final Map<K, CacheEntry<K,V>> storage = new ConcurrentHashMap<>();
    private final int capacity;
    private final long ttlMillis;
    private final EvictionPolicy<K> evictionPolicy;
    private final ReentrantLock lock = new ReentrantLock();

    public CacheLevel(
            int capacity,
            long ttlMillis,
            EvictionPolicy<K> evictionPolicy) {
        if (capacity <= 0) {
            throw new IllegalArgumentException(
                    "Capacity must be positive"
            );
        }

        if (ttlMillis < 0) {
            throw new IllegalArgumentException(
                    "TTL cannot be negative"
            );
        }
        this.capacity = capacity;
        this.ttlMillis = ttlMillis;
        this.evictionPolicy = evictionPolicy;
    }

    @Override
 public  Optional<V> get(K key) {
        lock.lock();
        try {
            CacheEntry<K, V> entry = storage.get(key);
            if (entry == null) {
                return Optional.empty();
            }

            if(entry.isExpired()) {
                storage.remove(key);
                evictionPolicy.onRemove(key);
                return Optional.empty();
            }
            evictionPolicy.onAccess(key);
            return Optional.ofNullable(entry.getValue());
        } finally {
            lock.unlock();
        }
    }

    public void put(K key, V value) {
        lock.lock();
        try {
            CacheEntry<K, V> existing = storage.get(key);
            if (existing != null) {
                if (existing.isExpired()) {
                    storage.remove(key);
                    evictionPolicy.onRemove(key);
                } else {
                    existing.setValue(value);
                    evictionPolicy.onAccess(key);
                    return;
                }
                // Evict when capacity is full
                if (storage.size() >= capacity) {
                    K evictedKey = evictionPolicy.evictKey();
                    if (evictedKey != null) {
                        storage.remove(evictedKey);
                    }
                }
                // Insert new entry
                CacheEntry<K, V> entry =
                        new CacheEntry<>(key, value, ttlMillis);
                storage.put(key, entry);
                evictionPolicy.onInsert(key);
            }
        }
        finally {
            lock.unlock();
        }
    }
    @Override
    public void delete(K key) {
        lock.lock();
        try {
            storage.remove(key);
            evictionPolicy.onRemove(key);
        } finally {
            lock.unlock();
        }
    }
}
