package si.ashine.booking.retention;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import si.ashine.booking.availability.AvailabilityCalculator;

class AppointmentRetentionTest {

    private static final Instant NOW = LocalDate.of(2026, 11, 20)
            .atStartOfDay(AvailabilityCalculator.ZONE)
            .toInstant();

    @Test
    void keepsAnAppointmentInsideTwentyFourMonthsOfItsStart() {
        Instant starts = LocalDate.of(2024, 12, 1).atStartOfDay(AvailabilityCalculator.ZONE).toInstant();
        assertFalse(AppointmentRetention.isDue(starts, null, NOW));
    }

    @Test
    void deletesAnAppointmentOnceTwentyFourMonthsHavePassedSinceTheStart() {
        Instant starts = LocalDate.of(2024, 10, 1).atStartOfDay(AvailabilityCalculator.ZONE).toInstant();
        assertTrue(AppointmentRetention.isDue(starts, null, NOW));
    }

    @Test
    void countsFromCancellationWhenThatHappenedBeforeTheStart() {
        Instant starts = LocalDate.of(2026, 6, 1).atStartOfDay(AvailabilityCalculator.ZONE).toInstant();
        Instant cancelled = LocalDate.of(2024, 10, 1).atStartOfDay(AvailabilityCalculator.ZONE).toInstant();
        assertTrue(AppointmentRetention.isDue(starts, cancelled, NOW));
    }

    @Test
    void keepsACancellationThatIsStillInsideTwentyFourMonths() {
        Instant starts = LocalDate.of(2026, 6, 1).atStartOfDay(AvailabilityCalculator.ZONE).toInstant();
        Instant cancelled = LocalDate.of(2025, 1, 1).atStartOfDay(AvailabilityCalculator.ZONE).toInstant();
        assertFalse(AppointmentRetention.isDue(starts, cancelled, NOW));
    }

    @Test
    void usesTheStartWhenCancellationCameAfterIt() {
        Instant starts = LocalDate.of(2024, 10, 1).atStartOfDay(AvailabilityCalculator.ZONE).toInstant();
        Instant cancelled = LocalDate.of(2025, 6, 1).atStartOfDay(AvailabilityCalculator.ZONE).toInstant();
        assertTrue(AppointmentRetention.isDue(starts, cancelled, NOW));
    }
}
