package Questions.LRUAndLFUCacheDesign;

import java.util.Optional;

public interface OriginStore<K,V> {
    Optional<V> get(K key);
    void put(K key, V value);
    void delete(K key);
}
