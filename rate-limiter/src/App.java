import java.util.Map;

import RateLimiter.RateLimitPolicy;
import RateLimiter.RateLimiter;
import RateLimiter.UserTier;
import RateLimiter.RateLimitStrategy.RateLimitStrategyFactory;
import RateLimiter.RateLimitStrategy.RateLimitStrategyType;
import RateLimiter.RateLimitStrategy.LimitingStrategy;

import java.time.Duration;

public class App {
    public static void main(String[] args) throws Exception {
        // Configure tier limits
        RateLimitPolicy policy = new RateLimitPolicy(
                Map.of(
                        UserTier.BASIC, 100,
                        UserTier.PRO, 500,
                        UserTier.ENTERPRISE, 2000
                )
        );

        // Create factory
        RateLimitStrategyFactory factory =
                new RateLimitStrategyFactory();

        // Select algorithm once
        LimitingStrategy strategy = factory.create(
                RateLimitStrategyType.TOKEN_BUCKET,
                Duration.ofMinutes(1)
        );

        // Create RateLimiter
        RateLimiter rateLimiter =
                new RateLimiter(policy, strategy);

        // Test requests
        System.out.println(
                rateLimiter.allowRequest("user-1", UserTier.BASIC)
        );

        System.out.println(
                rateLimiter.allowRequest("user-2", UserTier.PRO)
        );
    }
}
