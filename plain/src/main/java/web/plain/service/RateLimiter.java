package web.plain.service;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Allows at most N submissions per visitor IP per time window (kept in memory). */
@Component
public class RateLimiter {

    private final int max;
    private final Duration window;
    private final Map<String, Deque<Instant>> hits = new ConcurrentHashMap<>();

    public RateLimiter(@Value("${app.rate-limit.max:5}") int max,
                       @Value("${app.rate-limit.window-minutes:60}") long windowMinutes) {
        this.max = max;
        this.window = Duration.ofMinutes(windowMinutes);
    }

    /** @return true if allowed (and counted), false if this visitor reached the limit. */
    public boolean tryAcquire(String key) {
        if (hits.size() > 10_000) {
            hits.clear();           // safety valve so the map can never grow without limit
        }
        AtomicBoolean allowed = new AtomicBoolean(false);
        Instant now = Instant.now();
        Instant cutoff = now.minus(window);
        hits.compute(key, (k, queue) -> {
            Deque<Instant> q = (queue == null) ? new ArrayDeque<>() : queue;
            while (!q.isEmpty() && q.peekFirst().isBefore(cutoff)) {
                q.pollFirst();
            }
            if (q.size() < max) {
                q.addLast(now);
                allowed.set(true);
            }
            return q;
        });
        return allowed.get();
    }
}
