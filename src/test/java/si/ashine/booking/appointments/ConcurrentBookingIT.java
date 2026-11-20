package si.ashine.booking.appointments;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import si.ashine.booking.availability.AvailabilityCalculator;
import si.ashine.booking.web.CreateBookingRequest;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
class ConcurrentBookingIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16")
            .withDatabaseName("booking")
            .withUsername("booking")
            .withPassword("booking");

    @Autowired
    TestRestTemplate rest;

    @Test
    void oneOfTwoConcurrentBookingsForTheSameSlotSucceeds() throws Exception {
        Instant startsAt = LocalDate.of(2026, 11, 2)
                .atTime(LocalTime.of(10, 0))
                .atZone(AvailabilityCalculator.ZONE)
                .toInstant();

        CreateBookingRequest first = booking("ana@example.com", startsAt);
        CreateBookingRequest second = booking("bojan@example.com", startsAt);

        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch go = new CountDownLatch(1);
        AtomicInteger created = new AtomicInteger();
        AtomicInteger conflict = new AtomicInteger();

        ExecutorService pool = Executors.newFixedThreadPool(2);
        pool.submit(post(first, ready, go, created, conflict));
        pool.submit(post(second, ready, go, created, conflict));

        assertTrue(ready.await(15, TimeUnit.SECONDS));
        go.countDown();
        pool.shutdown();
        assertTrue(pool.awaitTermination(30, TimeUnit.SECONDS));

        assertEquals(1, created.get(), "exactly one booking should be stored");
        assertEquals(1, conflict.get(), "the other request should be SLOT_TAKEN");
    }

    private Runnable post(
            CreateBookingRequest body,
            CountDownLatch ready,
            CountDownLatch go,
            AtomicInteger created,
            AtomicInteger conflict
    ) {
        return () -> {
            try {
                ready.countDown();
                go.await(15, TimeUnit.SECONDS);
                ResponseEntity<String> response = rest.postForEntity("/api/public/bookings", body, String.class);
                if (response.getStatusCode() == HttpStatus.CREATED) {
                    created.incrementAndGet();
                } else if (response.getStatusCode() == HttpStatus.CONFLICT
                        && response.getBody() != null
                        && response.getBody().contains("SLOT_TAKEN")) {
                    conflict.incrementAndGet();
                }
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
        };
    }

    private static CreateBookingRequest booking(String email, Instant startsAt) {
        return new CreateBookingRequest(
                "Ana",
                email,
                null,
                null,
                "detailing",
                "detail-standard",
                "our-location",
                null,
                null,
                LocalDate.of(2026, 11, 2),
                startsAt,
                null,
                "sl"
        );
    }
}
