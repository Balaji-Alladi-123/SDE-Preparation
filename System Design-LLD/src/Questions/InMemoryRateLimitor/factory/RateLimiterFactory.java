package Questions.InMemoryRateLimitor.factory;

import Questions.InMemoryRateLimitor.RateLimiterConfig;
import Questions.InMemoryRateLimitor.implementations.FixedWindowStrategy;
import Questions.InMemoryRateLimitor.implementations.SlidingWindowStrategy;
import Questions.InMemoryRateLimitor.implementations.TokenBucketStrategy;
import Questions.InMemoryRateLimitor.interfaces.RateLimitStrategy;

//The factory creates the correct strategy based on the requested algorithm.
public class RateLimiterFactory {

    public static RateLimitStrategy create(RateLimiterAlgorithm algorithm, RateLimiterConfig config) {
         switch (algorithm) {
             case TOKEN_BUCKET -> {
                 return new TokenBucketStrategy(config);
             }
             case FIXED_WINDOW -> {
                 return new FixedWindowStrategy(config);
             }
             case SLIDING_WINDOW -> {
                 return new SlidingWindowStrategy(config);
             }
             default -> throw new IllegalArgumentException(
                     "Unsupported rate limit algorithm");
         }
    }
}
