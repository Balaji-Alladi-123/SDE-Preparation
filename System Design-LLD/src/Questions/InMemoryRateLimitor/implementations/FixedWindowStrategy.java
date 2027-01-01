package Questions.InMemoryRateLimitor.implementations;

import Questions.InMemoryRateLimitor.RateLimiterConfig;
import Questions.InMemoryRateLimitor.clientClasses.FixedWindowState;
import Questions.InMemoryRateLimitor.clientClasses.TokenBucketState;
import Questions.InMemoryRateLimitor.interfaces.RateLimitStrategy;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class FixedWindowStrategy implements RateLimitStrategy {
    private final RateLimiterConfig config;
    private final Map<String, FixedWindowState> clients = new ConcurrentHashMap<>();

    public FixedWindowStrategy(RateLimiterConfig config) {
        this.config = config;
    }

    @Override
   public boolean allowRequest(String key) {
        long now = System.currentTimeMillis();
        boolean[] allowed = new boolean[1];

        clients.compute(key, (k, state) -> {
            if(state == null) {
                state = new FixedWindowState(now);
            }

            if(now - state.windowStart >= config.getWindowSizeMs()) {
                state.windowStart = now;
                state.requestCount=0;
            }

            if(state.requestCount < config.getMaxRequests()) {
                state.requestCount++;
                allowed[0] = true;
            }
            state.lastAccessTime = now;
            return state;
        });
        return allowed[0];
    }

    @Override
    public int getRemainingQuota(String key) {
        long now = System.currentTimeMillis();
        int[] remaining = new int[1];

        clients.computeIfPresent(key, (k, state)-> {
            if(now - state.windowStart >= config.getWindowSizeMs()) {
                state.windowStart = now;
                state.requestCount=0;
            }
            remaining[0] = config.getMaxRequests() - state.requestCount;
            state.lastAccessTime = now;
            return  state;
        });
        return remaining[0];
    }

    @Override
    public void cleanupStaleClients() {
        long now  = System.currentTimeMillis();
        clients.forEach((key, state) -> {
            clients.computeIfPresent(key, (k, curr) -> {
                if(now- state.lastAccessTime >  config.getIdleTimeoutMs()) {
                  return null;
                }
                return curr;
            });
        });
    }
}
