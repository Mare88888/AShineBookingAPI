package si.ashine.booking.availability;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.junit.jupiter.api.Test;

class DayClosureTest {

    private final AvailabilityCalculator calculator = new AvailabilityCalculator();

    @Test
    void sundayIsClosed() {
        LocalDate sunday = LocalDate.of(2026, 10, 18);

        assertEquals(DayClosure.CLOSED, classify(sunday, 45, List.of(), List.of(), at(sunday, 7, 0)));
    }

    @Test
    void openMondayHasNoReason() {
        LocalDate monday = LocalDate.of(2026, 10, 19);

        assertNull(classify(monday, 45, List.of(), List.of(), at(monday, 7, 0)));
    }

    @Test
    void wholeDayBlockIsBlocked() {
        LocalDate monday = LocalDate.of(2026, 10, 19);

        assertEquals(
                DayClosure.BLOCKED,
                classify(monday, 45, List.of(), List.of(range(monday, 8, 0, 18, 0)), at(monday, 7, 0))
        );
    }

    @Test
    void longServiceThatCannotFitAroundABookingIsFull() {
        LocalDate monday = LocalDate.of(2026, 10, 19);
        TimeRange midday = range(monday, 12, 0, 16, 15);

        assertEquals(
                DayClosure.FULL,
                classify(monday, 300, List.of(midday), List.of(), at(monday, 7, 0))
        );
    }

    @Test
    void partialBlockAndBookingThatOnlyClashTogetherAreFull() {
        LocalDate monday = LocalDate.of(2026, 10, 19);

        assertEquals(
                DayClosure.FULL,
                classify(
                        monday,
                        180,
                        List.of(range(monday, 14, 0, 18, 0)),
                        List.of(range(monday, 8, 0, 12, 0)),
                        at(monday, 7, 0)
                )
        );
    }

    @Test
    void todayWithOnlyPastStartsIsPassed() {
        LocalDate monday = LocalDate.of(2026, 10, 19);

        assertEquals(DayClosure.PASSED, classify(monday, 45, List.of(), List.of(), at(monday, 17, 30)));
    }

    private DayClosure classify(
            LocalDate date,
            int durationMinutes,
            List<TimeRange> appointments,
            List<TimeRange> blocks,
            Instant now
    ) {
        return DayClosure.classify(date, durationMinutes, 15, appointments, blocks, now, calculator);
    }

    private static TimeRange range(LocalDate date, int startHour, int startMinute, int endHour, int endMinute) {
        return new TimeRange(at(date, startHour, startMinute), at(date, endHour, endMinute));
    }

    private static Instant at(LocalDate date, int hour, int minute) {
        return date.atTime(LocalTime.of(hour, minute)).atZone(AvailabilityCalculator.ZONE).toInstant();
    }
}
