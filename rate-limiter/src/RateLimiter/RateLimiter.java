package RateLimiter;

import RateLimiter.RateLimitStrategy.LimitingStrategy;

public class RateLimiter {

    private final RateLimitPolicy policy;
    private final LimitingStrategy strategy;

    public RateLimiter(
            RateLimitPolicy policy,
            LimitingStrategy strategy) {

        this.policy = policy;
        this.strategy = strategy;
    }

    public boolean allowRequest(String userId, UserTier userTier) {

        // 1. Retrieve the request limit for this user's tier.
        int requestLimit = policy.getRequestLimit(userTier);

        // 2. Delegate to the selected rate-limiting strategy.
        return strategy.allowRequest(userId, requestLimit);
    }
}
