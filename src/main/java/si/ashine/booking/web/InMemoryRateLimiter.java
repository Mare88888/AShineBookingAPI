package si.ashine.booking.web;

import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

@Component
public class InMemoryRateLimiter {

    static final int MAX_REQUESTS = 5;
    static final Duration WINDOW = Duration.ofMinutes(15);

    private final ConcurrentHashMap<String, Window> store = new ConcurrentHashMap<>();

    public boolean isRateLimited(String key) {
        long now = System.currentTimeMillis();
        cleanup(now);
        Window window = store.compute(key, (ignored, existing) -> {
            if (existing == null || now >= existing.windowEnd()) {
                return new Window(1, now + WINDOW.toMillis());
            }
            return new Window(existing.count() + 1, existing.windowEnd());
        });
        return window.count() > MAX_REQUESTS;
    }

    private void cleanup(long now) {
        if (store.size() < 1000) {
            return;
        }
        store.entrySet().removeIf(entry -> entry.getValue().windowEnd() < now);
    }

    private record Window(int count, long windowEnd) {
    }
}
