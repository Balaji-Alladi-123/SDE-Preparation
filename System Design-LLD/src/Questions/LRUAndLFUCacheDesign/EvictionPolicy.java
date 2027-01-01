package Questions.LRUAndLFUCacheDesign;
//This is the most important abstraction for extensibility.
//In cache design, an eviction policy (also called a replacement policy) is the rule
// that decides which existing entry to remove when the cache is full and a new entry
// needs to be stored.
public interface EvictionPolicy<K> {
    void onInsert(K key);
    void onAccess(K key);
    void onRemove(K key);
    K evictKey();
}
