package si.ashine.booking.availability;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

public class AvailabilityCalculator {

    /** Maribor local time. Slovenia has one zone id, Europe/Ljubljana. */
    public static final ZoneId ZONE = ZoneId.of("Europe/Ljubljana");

    private final LocalTime open;
    private final LocalTime close;
    private final int slotMinutes;
    private final int bufferMinutes;

    public AvailabilityCalculator() {
        this(LocalTime.of(8, 0), LocalTime.of(18, 0), 30, 15);
    }

    public AvailabilityCalculator(LocalTime open, LocalTime close, int slotMinutes, int bufferMinutes) {
        this.open = open;
        this.close = close;
        this.slotMinutes = slotMinutes;
        this.bufferMinutes = bufferMinutes;
    }

    public List<Instant> findFreeStarts(LocalDate date, int durationMinutes, List<TimeRange> occupied) {
        return findFreeStarts(date, durationMinutes, bufferMinutes, occupied);
    }

    public List<Instant> findFreeStarts(
            LocalDate date,
            int durationMinutes,
            int bufferMinutes,
            List<TimeRange> occupied
    ) {
        if (date.getDayOfWeek() == DayOfWeek.SUNDAY || durationMinutes <= 0) {
            return List.of();
        }

        Instant closeAt = date.atTime(close).atZone(ZONE).toInstant();
        int occupiedMinutes = durationMinutes + bufferMinutes;
        List<Instant> starts = new ArrayList<>();

        for (LocalTime time = open; time.isBefore(close); time = time.plusMinutes(slotMinutes)) {
            Instant start = date.atTime(time).atZone(ZONE).toInstant();
            Instant end = start.plus(Duration.ofMinutes(occupiedMinutes));
            if (end.isAfter(closeAt)) {
                continue;
            }
            boolean taken = occupied.stream().anyMatch(range -> range.overlaps(start, end));
            if (!taken) {
                starts.add(start);
            }
        }
        return List.copyOf(starts);
    }

    public Instant endsAt(Instant startsAt, int durationMinutes) {
        return endsAt(startsAt, durationMinutes, bufferMinutes);
    }

    public Instant endsAt(Instant startsAt, int durationMinutes, int bufferMinutes) {
        return startsAt.plus(Duration.ofMinutes((long) durationMinutes + bufferMinutes));
    }
}
