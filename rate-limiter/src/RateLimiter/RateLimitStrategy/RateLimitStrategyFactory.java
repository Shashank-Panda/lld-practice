package RateLimiter.RateLimitStrategy;

import java.time.Duration;

public class RateLimitStrategyFactory {

    public LimitingStrategy create(
            RateLimitStrategyType type,
            Duration interval) {

        return switch (type) {
            case FIXED_WINDOW ->
                    new FixedWindowStrategy(interval);

            case TOKEN_BUCKET ->
                    new TokenBucketStrategy(interval);

            case SLIDING_WINDOW_LOG ->
                    new SlidingWindowLogStrategy(interval);
        };
    }
}
