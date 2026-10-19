package si.ashine.booking.web;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class InMemoryRateLimiterTest {

    @Test
    void allowsUpToFiveRequestsThenBlocks() {
        InMemoryRateLimiter limiter = new InMemoryRateLimiter();
        String ip = "203.0.113.10";

        for (int i = 0; i < InMemoryRateLimiter.MAX_REQUESTS; i++) {
            assertFalse(limiter.isRateLimited(ip));
        }
        assertTrue(limiter.isRateLimited(ip));
    }

    @Test
    void tracksKeysSeparately() {
        InMemoryRateLimiter limiter = new InMemoryRateLimiter();

        for (int i = 0; i < InMemoryRateLimiter.MAX_REQUESTS; i++) {
            assertFalse(limiter.isRateLimited("1.1.1.1"));
        }
        assertTrue(limiter.isRateLimited("1.1.1.1"));
        assertFalse(limiter.isRateLimited("9.9.9.9"));
    }
}
