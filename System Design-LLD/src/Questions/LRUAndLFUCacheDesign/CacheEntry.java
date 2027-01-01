package Questions.LRUAndLFUCacheDesign;

public class CacheEntry<K, V> {

    private final K key;
    private V value;

    private long createdAt;
    private final long ttlMillis;

    public CacheEntry(K key, V value, long ttlMillis) {
       this.key = key;
       this.value = value;
       this.ttlMillis = ttlMillis;
       this.createdAt = System.currentTimeMillis();
    }

    public K getKey() {
        return key;
    }

    public V getValue() {
        return value;
    }

    public void setValue(V value) {
        this.value = value;
        // Reset TTL whenever value is updated
        this.createdAt = System.currentTimeMillis();
    }

    public boolean isExpired() {
        if (ttlMillis <= 0) {
            return false;
        }
        long currentTime = System.currentTimeMillis();
        return currentTime - createdAt >= ttlMillis;
    }
}
