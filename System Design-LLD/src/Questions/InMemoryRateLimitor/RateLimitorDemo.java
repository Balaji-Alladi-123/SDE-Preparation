package Questions.InMemoryRateLimitor;

import Questions.InMemoryRateLimitor.facade.RateLimiter;
import Questions.InMemoryRateLimitor.factory.RateLimiterAlgorithm;
import Questions.InMemoryRateLimitor.factory.RateLimiterFactory;
import Questions.InMemoryRateLimitor.interfaces.RateLimitStrategy;

public class RateLimitorDemo {
    public static void main(String[] args) throws InterruptedException {
        RateLimiterConfig config = new RateLimiterConfig(5, 10_000, 30_000);

        // Create Token Bucket strategy using Factory
        RateLimitStrategy tokenBucket = RateLimiterFactory.create(RateLimiterAlgorithm.TOKEN_BUCKET, config);

        // Create RateLimiter
        RateLimiter rateLimiter = new RateLimiter(tokenBucket);

        String client = "client-101";

        // Test Token Bucket
        System.out.println("TOKEN BUCKET");

        for (int i = 1; i <= 7; i++) {

            boolean allowed = rateLimiter.allowRequest(client);

            System.out.println("Request " + i + " : " + allowed);
        }

        System.out.println("Remaining quota: " + rateLimiter.getRemainingQuota(client));

        // Change to Fixed Window at runtime
        RateLimitStrategy fixedWindow = RateLimiterFactory.create(RateLimiterAlgorithm.FIXED_WINDOW, config);

        rateLimiter.changeStrategy(fixedWindow);

        System.out.println("\nFIXED WINDOW");

        for (int i = 1; i <= 7; i++) {

            boolean allowed = rateLimiter.allowRequest(client);

            System.out.println("Request " + i + " : " + allowed);
        }

        System.out.println("Remaining quota: " + rateLimiter.getRemainingQuota(client));

        // Change to Sliding Window at runtime
        System.out.println("\nSLIDING WINDOW - 8 REQUESTS / 5 SECONDS");

// Configuration: 8 requests per 5 seconds
        RateLimiterConfig slidingConfig1 = new RateLimiterConfig(8, 5_000, 30_000);

        RateLimitStrategy slidingWindow1 = RateLimiterFactory.create(RateLimiterAlgorithm.SLIDING_WINDOW, slidingConfig1);

        RateLimiter slidingLimiter1 = new RateLimiter(slidingWindow1);

        String client1 = "client-101";

// Send 10 requests
        for (int i = 1; i <= 10; i++) {

            boolean allowed = slidingLimiter1.allowRequest(client1);

            System.out.println("Request " + i + " : " + (allowed ? "ALLOWED" : "REJECTED"));
        }

        System.out.println("Remaining quota: " + slidingLimiter1.getRemainingQuota(client1));

// Wait for previous requests to expire
        System.out.println("\nWaiting for 5 seconds...");

        Thread.sleep(5100);

        System.out.println("After 5 seconds:");

        boolean allowed = slidingLimiter1.allowRequest(client1);

        System.out.println("New Request : " + (allowed ? "ALLOWED" : "REJECTED"));

        // Cleanup inactive clients
        rateLimiter.cleanupStaleClients();
    }
}
