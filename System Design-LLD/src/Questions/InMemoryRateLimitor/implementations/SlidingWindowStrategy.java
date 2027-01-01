package Questions.InMemoryRateLimitor.implementations;

import Questions.InMemoryRateLimitor.RateLimiterConfig;
import Questions.InMemoryRateLimitor.clientClasses.SlidingWindowState;
import Questions.InMemoryRateLimitor.interfaces.RateLimitStrategy;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class SlidingWindowStrategy implements RateLimitStrategy {

    private final RateLimiterConfig config;
    private final Map<String, SlidingWindowState> clients = new ConcurrentHashMap<>();

   public  SlidingWindowStrategy(RateLimiterConfig config) {
        this.config = config;
    }

    @Override
    public boolean allowRequest(String key) {
       long now = System.currentTimeMillis();
       boolean[]  allowed = new boolean[1];
       clients.compute(key, (k, state) -> {
           if(state == null) {
               state = new SlidingWindowState();
           }

           long windStart = now - config.getWindowSizeMs();

           while(!state.timestamps.isEmpty() && state.timestamps.peekFirst() <= windStart) {
               state.timestamps.pollFirst();
           }

           if(state.timestamps.size() < config.getMaxRequests()) {
               state.timestamps.offer(now);
               allowed[0] = true;
           }
           return state;
       });
       return allowed[0];
    }

    @Override
    public int getRemainingQuota(String key) {
        long now = System.currentTimeMillis();
        int[] remaining = new int[1];

        clients.computeIfPresent(key, (k, state) -> {
            long windowStart = now - config.getWindowSizeMs();
            while (!state.timestamps.isEmpty()
                    && state.timestamps.peekFirst() <= windowStart) {

                state.timestamps.pollFirst();
            }
            remaining[0] = Math.max(
                    0, config.getMaxRequests() - state.timestamps.size());
            state.lastAccessTime = now;
            return state;
        });
        return remaining[0];
    }

    @Override
    public void cleanupStaleClients() {
        long now =  System.currentTimeMillis();
        clients.forEach((key, state) -> {
            clients.computeIfPresent(key, (k, curr) -> {
                if(now - curr.lastAccessTime > config.getIdleTimeoutMs()) {
                    return null;
                }
                return curr;
            });
        });
    }
}
