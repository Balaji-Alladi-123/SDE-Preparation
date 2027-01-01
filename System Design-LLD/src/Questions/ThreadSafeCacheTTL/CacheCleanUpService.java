package Questions.ThreadSafeCacheTTL;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class CacheCleanUpService<V> {

    private final ConcurrentHashMap<String, CacheEntry<V>>  cache;

    private final ScheduledExecutorService scheduler;

    public CacheCleanUpService(ConcurrentHashMap<String, CacheEntry<V>>  cache, long cleanUpMills) {
       this.cache = cache;
        /**
          * It creates a scheduler that uses one background thread to execute scheduled tasks.
         * Because we want to execute cleanup automatically without requiring the main application thread to call cleanup manually.
         * A Runnable represents a task that a thread can execute.
         * Here, the scheduler provides a runnable task to our ThreadFactory.
         * If it uses a normal non-daemon thread, it can keep the JVM alive.
         * If it uses a daemon thread, it won't prevent JVM shutdown.
          */
       this.scheduler = Executors.newSingleThreadScheduledExecutor(
               runnable -> {
                   Thread thread = new Thread(runnable);
                   thread.setDaemon(true);
                   return thread;
               }
       );

       scheduler.scheduleAtFixedRate(
               this::cleanUp,
               cleanUpMills,
               cleanUpMills,
               TimeUnit.MILLISECONDS
       );
    }

    private void cleanUp() {
        System.out.println("Clean up started");
        cache.forEach((key, entry) -> {
            if(entry.isExpired()) {
                cache.remove(key,entry);
            }
        });
        System.out.println("Clean up completed");

    }
    public void shutdown() {
        scheduler.shutdown();
    }
}
