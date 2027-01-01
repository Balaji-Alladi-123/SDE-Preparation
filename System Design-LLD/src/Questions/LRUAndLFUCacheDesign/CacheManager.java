package Questions.LRUAndLFUCacheDesign;

import java.util.Optional;

public class CacheManager<K, V> {

    private final Cache<K, V> cache;

    public CacheManager(Cache<K, V> cache) {
        this.cache = cache;
    }

    public Optional<V> get(K key) {
        return cache.get(key);
    }

    public void put(K key, V value) {
        cache.put(key, value);
    }

    public void delete(K key) {
        cache.delete(key);
    }
}
