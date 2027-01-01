package Questions.InMemoryRateLimitor.implementations;

import Questions.InMemoryRateLimitor.RateLimiterConfig;
import Questions.InMemoryRateLimitor.clientClasses.TokenBucketState;
import Questions.InMemoryRateLimitor.interfaces.RateLimitStrategy;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class TokenBucketStrategy implements RateLimitStrategy {

    private final RateLimiterConfig config;
    private final Map<String, TokenBucketState> clients = new ConcurrentHashMap<>();
    private final double refillRatePerMs;

    public TokenBucketStrategy(RateLimiterConfig config) {
        this.config  = config;
        this.refillRatePerMs = (double) config.getMaxRequests() / config.getWindowSizeMs();
    }

    @Override
    public boolean allowRequest(String key) {
        long now = System.currentTimeMillis();
        boolean[] allowed = new boolean[1];

        clients.compute(key, (k, state) -> {
            if(state == null) {
                 state = new TokenBucketState(config.getMaxRequests(), now);
            }
            refillTokens(state, now);
            if(state.tokens >=1) {
              state.tokens--;
              allowed[0] = true;
            }
            state.lastAccessTime = now;
            return state;
        });
        return allowed[0];
    }

    public void refillTokens(TokenBucketState state, long now) {
        long elapsedTime = now - state.lastRefillTime;
        double addTokens = elapsedTime * refillRatePerMs;
        state.tokens = Math.min(config.getMaxRequests(), state.tokens + addTokens);
        state.lastRefillTime = now;
    }

    /**
     * If the given key already exists in the map, execute the provided function
     and update its value based on the returned result.
     * @return
     */
    @Override
   public int getRemainingQuota(String key) {
        long now =  System.currentTimeMillis();
        int[] remaining  = new int[1];
        clients.computeIfPresent(key, (k, state)-> {
            refillTokens(state,now);
            remaining[0] = (int) Math.floor(state.tokens);
            state.lastAccessTime = now;
            return state;
        });
        return remaining[0];
   }

    /**
     * - key → Client identifier from the outer forEach().
     * - k → Same client key inside the lambda.
     * - curr → Current/latest TokenBucketState stored in the map.
     * Why do we use this instead of directly removing the entry?
     * Because we want to perform the removal or retain operation atomically for that key.
     * Also, the state captured by the outer loop might be outdated if another thread has updated the client in the meantime.
     * computeIfPresent() checks whether the given client key exists.
     */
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
