package si.ashine.booking.retention;

import java.time.Instant;

import si.ashine.booking.availability.AvailabilityCalculator;

/**
 * Appointments are kept for 24 months after the scheduled start.
 * If the appointment was cancelled before that start, the 24 months run from the cancellation instead.
 */
public final class AppointmentRetention {

    public static final int MONTHS = 24;

    private AppointmentRetention() {
    }

    public static Instant cutoff(Instant now) {
        return now.atZone(AvailabilityCalculator.ZONE).minusMonths(MONTHS).toInstant();
    }

    public static boolean isDue(Instant startsAt, Instant cancelledAt, Instant now) {
        Instant anchor = startsAt;
        if (cancelledAt != null && cancelledAt.isBefore(startsAt)) {
            anchor = cancelledAt;
        }
        return !anchor.isAfter(cutoff(now));
    }
}
