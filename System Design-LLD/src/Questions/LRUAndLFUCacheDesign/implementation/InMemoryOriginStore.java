package Questions.LRUAndLFUCacheDesign.implementation;

import Questions.LRUAndLFUCacheDesign.OriginStore;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.locks.ReentrantLock;

public class InMemoryOriginStore<K, V>
        implements OriginStore<K, V> {

    private final Map<K, V> database = new HashMap<>();

    private final ReentrantLock lock = new ReentrantLock();

    @Override
    public Optional<V> get(K key) {

        lock.lock();

        try {
            return Optional.ofNullable(database.get(key));
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void put(K key, V value) {

        lock.lock();

        try {
            database.put(key, value);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void delete(K key) {

        lock.lock();

        try {
            database.remove(key);
        } finally {
            lock.unlock();
        }
    }
}
