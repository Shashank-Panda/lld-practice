package RateLimiter;

import java.util.EnumMap;
import java.util.Map;

import RateLimiter.UserTier;

public class RateLimitPolicy {
    private final Map<UserTier, Integer> requestLimits;

        public RateLimitPolicy(Map<UserTier, Integer> requestLimits) {
        this.requestLimits = new EnumMap<>(UserTier.class);
        this.requestLimits.putAll(requestLimits);
    }

    public int getRequestLimit(UserTier tier) {
        Integer limit = requestLimits.get(tier);

        if (limit == null) {
            throw new IllegalArgumentException(
                "No rate limit configured for " + tier
            );
        }

        return limit;
    }
}
