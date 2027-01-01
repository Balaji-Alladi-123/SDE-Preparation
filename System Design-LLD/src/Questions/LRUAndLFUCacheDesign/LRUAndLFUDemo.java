package Questions.LRUAndLFUCacheDesign;

import Questions.LRUAndLFUCacheDesign.implementation.CacheLevel;
import Questions.LRUAndLFUCacheDesign.implementation.InMemoryOriginStore;
import Questions.LRUAndLFUCacheDesign.implementation.LFUCachePolicy;
import Questions.LRUAndLFUCacheDesign.implementation.LRUCachePolicy;
import Questions.LRUAndLFUCacheDesign.implementation.MultilevelCache;

import java.util.Arrays;

public class LRUAndLFUDemo {
    public static void main(String[] args) {
        // Create L1 using LRU
        CacheLevel<String, String> l1 =
                new CacheLevel<>(
                        3,
                        30_000,
                        new LRUCachePolicy<>()
                );

        // Create L2 using LFU
        CacheLevel<String, String> l2 =
                new CacheLevel<>(
                        5,
                        300_000,
                        new LFUCachePolicy<>()
                );

        // Create origin database
        OriginStore<String, String> database =
                new InMemoryOriginStore<>();

        // Create multilevel cache
        MultilevelCache<String, String> multiCache =
                new MultilevelCache<>(
                        Arrays.asList(l1, l2),
                        database
                );

        // Create facade
        CacheManager<String, String> cacheManager =
                new CacheManager<>(multiCache);

        // Write data
        cacheManager.put("A", "Apple");
        cacheManager.put("B", "Banana");
        cacheManager.put("C", "Cherry");

        // Read data
        System.out.println(
                cacheManager.get("A").orElse("Not Found")
        );

        System.out.println(
                cacheManager.get("B").orElse("Not Found")
        );

        // Insert another key
        cacheManager.put("D", "Date");
        // Delete
        cacheManager.delete("C");
        // Read deleted key
        System.out.println(
                cacheManager.get("C").orElse("Not Found")
        );
    }
}
