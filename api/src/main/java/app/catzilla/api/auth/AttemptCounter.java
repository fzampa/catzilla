package app.catzilla.api.auth;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Counts attempts per key in a fixed window, for the auth rate limiters. In memory, which is enough while the API runs
 * as a single instance (ADR-004).
 */
final class AttemptCounter {

    private static final int CLEANUP_THRESHOLD = 10_000;

    private final ConcurrentMap<String, Window> windows = new ConcurrentHashMap<>();
    private final Duration length;
    private final Clock clock;

    AttemptCounter(Duration length, Clock clock) {
        this.length = length;
        this.clock = clock;
    }

    /** Adds an attempt and returns how many the key now has in its window. */
    int increment(String key) {
        Instant now = clock.instant();
        int count = windows.compute(
                        key,
                        (k, window) -> window == null || window.isOver(now, length)
                                ? new Window(now, 1)
                                : new Window(window.start(), window.count() + 1))
                .count();
        if (windows.size() > CLEANUP_THRESHOLD) {
            windows.values().removeIf(window -> window.isOver(now, length));
        }
        return count;
    }

    /** How long until the key may try again, or empty when it has made fewer than {@code max} attempts. */
    Optional<Duration> retryAfter(String key, int max) {
        Instant now = clock.instant();
        Window window = windows.get(key);
        if (window == null || window.isOver(now, length) || window.count() < max) {
            return Optional.empty();
        }
        return Optional.of(Duration.between(now, window.start().plus(length)));
    }

    void clear(String key) {
        windows.remove(key);
    }

    private record Window(Instant start, int count) {
        boolean isOver(Instant now, Duration length) {
            return !now.isBefore(start.plus(length));
        }
    }
}
