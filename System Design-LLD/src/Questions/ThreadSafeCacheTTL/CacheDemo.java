package Questions.ThreadSafeCacheTTL;

public class CacheDemo {
    public static void main(String[] args) throws InterruptedException {

        // Cleanup runs every 2 seconds
        try (InMemoryCache<String> cache =
                     new InMemoryCache<>(2000)) {

            // Insert entries
            cache.putCacheEntry("user1", "Balaji", 5000);
            cache.putCacheEntry("user2", "Rahul", 10000);
            cache.putCacheEntry("user3", "John", 3000);

            // Cache hits
            System.out.println(cache.getValue("user1").orElse("Not Found"));
            System.out.println(cache.getValue("user1").orElse("Not Found"));
            System.out.println(cache.getValue("user2").orElse("Not Found"));

            // Cache miss
            System.out.println(cache.getValue("user4").orElse("Not Found"));

            // Check frequency
            System.out.println(
                    "user1 Frequency: " + cache.getFrequency("user1")
            );

            // Wait until user3 expires
            Thread.sleep(3500);

            System.out.println(
                    cache.getValue("user3").orElse("Not Found")
            );

            // Print statistics
            cache.getStats().printStats();
        }
    }
}
