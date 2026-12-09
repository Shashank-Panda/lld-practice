package RateLimiter.RateLimitStrategy;


import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicBoolean;

public class TokenBucketStrategy implements LimitingStrategy {

    private final long refillPeriodMillis;

    // Each user maintains an independent token bucket.
    private final ConcurrentMap<String, BucketState> userBuckets =
            new ConcurrentHashMap<>();

    public TokenBucketStrategy(Duration refillPeriod) {
        this.refillPeriodMillis = refillPeriod.toMillis();

        if (refillPeriodMillis <= 0) {
            throw new IllegalArgumentException("Invalid refill period");
        }
    }

    private static class BucketState {
        private final double tokens;
        private final long lastRefillTime;

        BucketState(double tokens, long lastRefillTime) {
            this.tokens = tokens;
            this.lastRefillTime = lastRefillTime;
        }
    }

    @Override
    public boolean allowRequest(String userId, int requestLimit) {

        if (requestLimit <= 0) {
            throw new IllegalArgumentException("Invalid request limit");
        }

        long currentTime = System.nanoTime() / 1_000_000;

        int capacity = requestLimit;

        // Tokens replenished per millisecond.
        double refillRate =
                (double) capacity / refillPeriodMillis;

        AtomicBoolean allowed = new AtomicBoolean(false);

        userBuckets.compute(userId, (key, state) -> {

            double currentTokens;
            long lastRefillTime;

            // First request: initialize bucket as full.
            if (state == null) {

                currentTokens = capacity;
                lastRefillTime = currentTime;

            } else {

                long elapsedTime = Math.max(
                        0,
                        currentTime - state.lastRefillTime
                );

                // Replenish tokens based on elapsed time.
                currentTokens = Math.min(
                        capacity,
                        state.tokens + elapsedTime * refillRate
                );

                lastRefillTime = Math.max(
                        currentTime,
                        state.lastRefillTime
                );
            }

            // Consume one token if available.
            if (currentTokens >= 1.0) {

                currentTokens -= 1.0;
                allowed.set(true);
            }

            // Persist updated bucket state.
            return new BucketState(
                    currentTokens,
                    lastRefillTime
            );
        });

        return allowed.get();
    }
}

