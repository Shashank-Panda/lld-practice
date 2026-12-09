package RateLimiter.RateLimitStrategy;

public interface LimitingStrategy {
    boolean allowRequest(String userId, int requestLimit);
}
