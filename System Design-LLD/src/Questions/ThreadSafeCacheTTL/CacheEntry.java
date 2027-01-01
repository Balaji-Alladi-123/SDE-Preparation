package Questions.ThreadSafeCacheTTL;

/**
 * This class represents one cache entry.
 * Each entry stores:
 * - Key's value.
 * - Expiration timestamp.
 * @param <V>
 */
public class CacheEntry<V> {
    //<V> It means we can use the same class with different data types without writing separate classes for each type.
    private final V value;
    private final long expiryTime;

 public CacheEntry(V value, long ttlMillis) {
     this.value = value;
     this.expiryTime = System.currentTimeMillis() + ttlMillis;
 }

 public V getValue() {
     return value;
 }

 public boolean isExpired() {
     return System.currentTimeMillis() >= expiryTime;
 }
}
