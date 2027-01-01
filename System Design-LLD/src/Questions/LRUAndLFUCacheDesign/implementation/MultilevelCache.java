package Questions.LRUAndLFUCacheDesign.implementation;

import Questions.LRUAndLFUCacheDesign.Cache;
import Questions.LRUAndLFUCacheDesign.OriginStore;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.locks.ReentrantLock;

public class MultilevelCache<K, V> implements Cache<K, V> {

    private final List<CacheLevel<K, V>> cacheLevels;
    private final OriginStore<K, V> originStore;
    // Coordinates operations across cache levels
    private final ReentrantLock lock = new ReentrantLock();

    public MultilevelCache(
            List<CacheLevel<K, V>> cacheLevels,
            OriginStore<K, V> originStore) {

        if (cacheLevels == null || cacheLevels.isEmpty()) {
            throw new IllegalArgumentException(
                    "At least one cache level is required"
            );
        }
        this.cacheLevels = new ArrayList<>(cacheLevels);
        this.originStore = originStore;
    }

    @Override
    public Optional<V> get(K key) {

        lock.lock();

        try {
            // Search from L1 to LN
            for (int i = 0; i < cacheLevels.size(); i++) {
                Optional<V> value = cacheLevels.get(i).get(key);
                if (value.isPresent()) {
                    // Promote value to all upper levels
                    for (int j = 0; j < i; j++) {
                        cacheLevels.get(j).put(key, value.get());
                    }
                    return value;
                }
            }

            // All cache levels missed
            Optional<V> value = originStore.get(key);

            if (value.isEmpty()) {
                return Optional.empty();
            }

            // Populate all cache levels
            for (CacheLevel<K, V> level : cacheLevels) {

                level.put(key, value.get());
            }

            return value;

        } finally {
            lock.unlock();
        }
    }

    @Override
    public void put(K key, V value) {

        lock.lock();
        try {
            // Write to source of truth first
            originStore.put(key, value);
            // Write through all cache levels
            for (CacheLevel<K, V> level : cacheLevels) {
                level.put(key, value);
            }

        } finally {
            lock.unlock();
        }
    }

    @Override
    public void delete(K key) {
        lock.lock();
        try {
            // Delete from source of truth
            originStore.delete(key);
            // Delete from all cache levels
            for (CacheLevel<K, V> level : cacheLevels) {
                level.delete(key);
            }
        } finally {
            lock.unlock();
        }
    }
}

