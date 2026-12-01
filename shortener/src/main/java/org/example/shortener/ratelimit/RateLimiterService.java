package org.example.shortener.ratelimit;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class RateLimiterService {

    public record Result(boolean allowed, long retryAfterSeconds) {}

    private final ConcurrentHashMap<String, Deque<Long>> hits = new ConcurrentHashMap<>();

    public Result tryAcquire(String key, int limit, Duration window) {
        long now = System.currentTimeMillis();
        long windowMs = window.toMillis();
        Deque<Long> q = hits.computeIfAbsent(key, k -> new ArrayDeque<>());

        synchronized (q) {
            // drop timestamps that fell out of the window
            while (!q.isEmpty() && now - q.peekFirst() >= windowMs) {
                q.pollFirst();
            }
            if (q.size() >= limit) {
                long retryMs = windowMs - (now - q.peekFirst());
                return new Result(false, Math.max(1, (retryMs + 999) / 1000));
            }
            q.addLast(now);
            return new Result(true, 0);
        }
    }

    // Keeps the map from growing forever with one-off visitors
    @Scheduled(fixedRate = 600_000)
    void evictStale() {
        long cutoff = System.currentTimeMillis() - 3_600_000;
        hits.entrySet().removeIf(e -> {
            Deque<Long> q = e.getValue();
            synchronized (q) {
                return q.isEmpty() || q.peekLast() < cutoff;
            }
        });
    }
}
