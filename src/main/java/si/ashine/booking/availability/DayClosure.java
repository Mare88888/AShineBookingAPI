package si.ashine.booking.availability;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Why a public calendar day has no bookable start for one service.
 * {@code null} from {@link #classify} means the day still has a start.
 */
public enum DayClosure {
    CLOSED,
    BLOCKED,
    FULL,
    PASSED;

    public String json() {
        return name().toLowerCase(Locale.ROOT);
    }

    /**
     * @param appointments occupied by bookings, already clipped to this day
     * @param blocks       occupied by admin blocks, already clipped to this day
     * @return null when at least one start is still bookable
     */
    public static DayClosure classify(
            LocalDate date,
            int durationMinutes,
            int bufferMinutes,
            List<TimeRange> appointments,
            List<TimeRange> blocks,
            Instant now,
            AvailabilityCalculator calculator
    ) {
        if (date.getDayOfWeek() == DayOfWeek.SUNDAY) {
            return CLOSED;
        }

        List<TimeRange> both = new ArrayList<>(appointments.size() + blocks.size());
        both.addAll(appointments);
        both.addAll(blocks);

        List<Instant> together = calculator.findFreeStarts(date, durationMinutes, bufferMinutes, both);
        boolean anyStillOpen = together.stream().anyMatch(start -> !start.isBefore(now));
        if (anyStillOpen) {
            return null;
        }
        if (!together.isEmpty()) {
            return PASSED;
        }

        boolean appointmentsAloneClose = calculator
                .findFreeStarts(date, durationMinutes, bufferMinutes, appointments)
                .isEmpty();
        if (appointmentsAloneClose) {
            return FULL;
        }

        boolean blocksAloneClose = calculator
                .findFreeStarts(date, durationMinutes, bufferMinutes, blocks)
                .isEmpty();
        if (blocksAloneClose) {
            return BLOCKED;
        }

        return FULL;
    }
}
