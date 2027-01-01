package Questions.InMemoryRateLimitor.facade;

import Questions.InMemoryRateLimitor.interfaces.RateLimitStrategy;

import java.util.concurrent.atomic.AtomicReference;

public class RateLimiter {
    //AtomicReference<RateLimitStrategy> is used to safely manage and
    // replace the rate-limiting strategy at runtime in a multithreaded environment.

    private  final AtomicReference<RateLimitStrategy> strategy;

    public RateLimiter(RateLimitStrategy strategy) {
        this.strategy = new AtomicReference<>(strategy);
    }

    public boolean allowRequest(String key) {

        RateLimitStrategy currentStrategy = strategy.get();

        return currentStrategy.allowRequest(key);
    }

    public int getRemainingQuota(String key) {

        RateLimitStrategy currentStrategy = strategy.get();

        return currentStrategy.getRemainingQuota(key);
    }

    // Runtime strategy swapping
    public void changeStrategy(RateLimitStrategy newStrategy) {

        if (newStrategy == null) {
            throw new IllegalArgumentException("Strategy cannot be null");
        }

        strategy.set(newStrategy);
    }

    public void cleanupStaleClients() {

        strategy.get().cleanupStaleClients();
    }
}
