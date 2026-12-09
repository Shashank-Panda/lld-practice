package RateLimiter.RateLimitStrategy;

import java.time.Duration;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicBoolean;

public class SlidingWindowLogStrategy implements LimitingStrategy {

    private final long windowSizeMillis;

    private final ConcurrentMap<String, Deque<Long>> userRequests =
            new ConcurrentHashMap<>();

    public SlidingWindowLogStrategy(Duration windowSize) {
        this.windowSizeMillis = windowSize.toMillis();

        if (windowSizeMillis <= 0) {
            throw new IllegalArgumentException("Invalid window size");
        }
    }

    @Override
    public boolean allowRequest(String userId, int requestLimit) {

        if (requestLimit <= 0) {
            throw new IllegalArgumentException("Invalid request limit");
        }

        long currentTime = System.currentTimeMillis();
        long windowStart = currentTime - windowSizeMillis;

        AtomicBoolean allowed = new AtomicBoolean(false);

        userRequests.compute(userId, (key, timestamps) -> {

            if (timestamps == null) {
                timestamps = new ArrayDeque<>();
            }

            // Remove requests outside the current sliding window.
            while (!timestamps.isEmpty()
                    && timestamps.peekFirst() <= windowStart) {

                timestamps.pollFirst();
            }

            // Check whether the user has remaining capacity.
            if (timestamps.size() < requestLimit) {

                timestamps.offerLast(currentTime);
                allowed.set(true);
            }

            return timestamps;
        });

        return allowed.get();
    }
}
