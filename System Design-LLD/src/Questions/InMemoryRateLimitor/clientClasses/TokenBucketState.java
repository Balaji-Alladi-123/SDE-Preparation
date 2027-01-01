package Questions.InMemoryRateLimitor.clientClasses;

public class TokenBucketState {

    public double tokens;
    public long lastRefillTime; //Last time we calculated token refill
    public long lastAccessTime; //Last time the client accessed the limiter

    public TokenBucketState(int capacity, long currentTime) {
        this.tokens = capacity;
        this.lastRefillTime = currentTime;
        this.lastAccessTime = currentTime;
    }
}
