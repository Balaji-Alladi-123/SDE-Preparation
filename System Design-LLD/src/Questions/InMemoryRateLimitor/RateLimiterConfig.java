package Questions.InMemoryRateLimitor;

public class RateLimiterConfig {
    private final int maxRequests;
    private final long windowSizeMs;
    private final long idleTimeoutMs; //ex-cleanup after 5 minutes inactive

    public RateLimiterConfig(
            int maxRequests,
            long windowSizeMs,
            long idleTimeoutMs) {

        if (maxRequests <= 0 || windowSizeMs <= 0 || idleTimeoutMs <= 0) {
            throw new IllegalArgumentException("Configuration values must be positive");
        }

        this.maxRequests = maxRequests;
        this.windowSizeMs = windowSizeMs;
        this.idleTimeoutMs = idleTimeoutMs;
    }

    public int getMaxRequests() {
        return maxRequests;
    }

    public long getWindowSizeMs() {
        return windowSizeMs;
    }

    public long getIdleTimeoutMs() {
        return idleTimeoutMs;
    }
}
