package Questions.InMemoryRateLimitor.interfaces;

/*
Why do we need this interface?
Because RateLimiter should not know whether the active algorithm is Token Bucket,
Sliding Window, or Fixed Window.
 */

public interface RateLimitStrategy {
    boolean allowRequest(String key);
    int getRemainingQuota(String key);
    void cleanupStaleClients();
}
