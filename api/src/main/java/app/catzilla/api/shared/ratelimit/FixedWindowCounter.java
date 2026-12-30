package app.catzilla.api.shared.ratelimit;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Counts events per key in a fixed time window, for rate limiting. In memory, which is enough while the API runs as a
 * single instance (ADR-004).
 */
public class FixedWindowCounter {

    private static final int CLEANUP_THRESHOLD = 10_000;

    private final ConcurrentMap<String, Window> windows = new ConcurrentHashMap<>();
    private final Duration length;
    private final Clock clock;

    public FixedWindowCounter(Duration length, Clock clock) {
        this.length = length;
        this.clock = clock;
    }

    public void increment(String key) {
        Instant now = clock.instant();
        windows.compute(
                key,
                (k, window) -> window == null || isOver(window, now)
                        ? new Window(now, 1)
                        : new Window(window.start(), window.count() + 1));
        if (windows.size() > CLEANUP_THRESHOLD) {
            windows.values().removeIf(window -> isOver(window, now));
        }
    }

    public void reset(String key) {
        windows.remove(key);
    }

    /** How long until the key may be used again, or empty when it hasn't reached {@code max} in this window. */
    public Optional<Duration> retryAfter(String key, int max) {
        Instant now = clock.instant();
        Window window = windows.get(key);
        if (window == null || isOver(window, now) || window.count() < max) {
            return Optional.empty();
        }
        return Optional.of(Duration.between(now, window.start().plus(length)));
    }

    private boolean isOver(Window window, Instant now) {
        return !now.isBefore(window.start().plus(length));
    }

    private record Window(Instant start, int count) {}
}
