package si.ashine.booking.availability;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;

import org.junit.jupiter.api.Test;

class AvailabilityCalculatorTest {

    private static final ZoneId ZONE = AvailabilityCalculator.ZONE;
    private static final LocalDate MONDAY = LocalDate.of(2026, 10, 19);
    private static final LocalDate SUNDAY = LocalDate.of(2026, 10, 18);
    private static final LocalDate SATURDAY = LocalDate.of(2026, 10, 24);

    private final AvailabilityCalculator calculator = new AvailabilityCalculator();

    @Test
    void sundayHasNoSlots() {
        assertTrue(calculator.findFreeStarts(SUNDAY, 45, List.of()).isEmpty());
    }

    @Test
    void saturdayIsOpen() {
        assertFalse(calculator.findFreeStarts(SATURDAY, 45, List.of()).isEmpty());
    }

    @Test
    void gridStartsAtEightOnTheHalfHour() {
        List<Instant> starts = calculator.findFreeStarts(MONDAY, 45, List.of());

        assertEquals(at(MONDAY, 8, 0), starts.getFirst());
        assertEquals(at(MONDAY, 8, 30), starts.get(1));
        assertEquals(30, java.time.Duration.between(starts.get(0), starts.get(1)).toMinutes());
    }

    @Test
    void lastStartFitsDurationAndBufferInsideClosingTime() {
        // 45 min job + 15 min buffer = 60 min, so last start is 17:00.
        List<Instant> starts = calculator.findFreeStarts(MONDAY, 45, List.of());

        assertEquals(at(MONDAY, 17, 0), starts.getLast());
        assertFalse(starts.contains(at(MONDAY, 17, 30)));
    }

    @Test
    void longJobLeavesOnlyStartsThatFinishByClose() {
        // 300 min + 15 buffer = 315 min. 12:30 + 315 = 17:45; 13:00 + 315 = 18:15.
        List<Instant> starts = calculator.findFreeStarts(MONDAY, 300, List.of());

        assertEquals(at(MONDAY, 8, 0), starts.getFirst());
        assertEquals(at(MONDAY, 12, 30), starts.getLast());
        assertFalse(starts.contains(at(MONDAY, 13, 0)));
    }

    @Test
    void overlappingOccupiedRangeRemovesIntersectingStarts() {
        TimeRange booked = new TimeRange(at(MONDAY, 10, 0), at(MONDAY, 11, 0));
        List<Instant> starts = calculator.findFreeStarts(MONDAY, 45, List.of(booked));

        assertFalse(starts.contains(at(MONDAY, 9, 30)));
        assertFalse(starts.contains(at(MONDAY, 10, 0)));
        assertFalse(starts.contains(at(MONDAY, 10, 30)));
        assertTrue(starts.contains(at(MONDAY, 9, 0)));
        assertTrue(starts.contains(at(MONDAY, 11, 0)));
    }

    @Test
    void adjacentHalfOpenRangesDoNotBlockTheNextStart() {
        TimeRange booked = new TimeRange(at(MONDAY, 10, 0), at(MONDAY, 11, 0));
        List<Instant> starts = calculator.findFreeStarts(MONDAY, 45, List.of(booked));

        assertTrue(starts.contains(at(MONDAY, 11, 0)));
    }

    private static Instant at(LocalDate date, int hour, int minute) {
        return date.atTime(LocalTime.of(hour, minute)).atZone(ZONE).toInstant();
    }
}
