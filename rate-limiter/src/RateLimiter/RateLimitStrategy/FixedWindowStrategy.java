package RateLimiter.RateLimitStrategy;


import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicBoolean;

public class FixedWindowStrategy implements LimitingStrategy {

    private final long windowSizeMillis;

    // Each user maintains an independent window state.
    private final ConcurrentMap<String, WindowState> userWindows =
            new ConcurrentHashMap<>();

    public FixedWindowStrategy(Duration windowSize) {
        this.windowSizeMillis = windowSize.toMillis();

        if (windowSizeMillis <= 0) {
            throw new IllegalArgumentException("Invalid window size");
        }
    }

    private static class WindowState {
        private final long windowNumber;
        private final int requestCount;

        WindowState(long windowNumber, int requestCount) {
            this.windowNumber = windowNumber;
            this.requestCount = requestCount;
        }
    }

    @Override
    public boolean allowRequest(String userId, int requestLimit) {

        if (requestLimit <= 0) {
            throw new IllegalArgumentException("Invalid request limit");
        }

        long currentTime = System.currentTimeMillis();
        long currentWindow = currentTime / windowSizeMillis;

        AtomicBoolean allowed = new AtomicBoolean(false);

        userWindows.compute(userId, (key, state) -> {

            // First request or a new window.
            if (state == null ||
                    state.windowNumber != currentWindow) {

                allowed.set(true);

                return new WindowState(currentWindow, 1);
            }

            // We still have room for another request.
            if (state.requestCount < requestLimit) {

                allowed.set(true);

                return new WindowState(
                        currentWindow,
                        state.requestCount + 1
                );
            }

            // Limit exceeded. Preserve existing state.
            return state;
        });

        return allowed.get();
    }
}

