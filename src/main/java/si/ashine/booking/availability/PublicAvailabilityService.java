package si.ashine.booking.availability;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import si.ashine.booking.domain.ServiceOffering;
import si.ashine.booking.repository.AppointmentRepository;
import si.ashine.booking.repository.BlockedSlotRepository;
import si.ashine.booking.repository.ServiceOfferingRepository;
import si.ashine.booking.settings.CalendarSettingsService;
import si.ashine.booking.web.PublicAvailabilityDayResponse;

@Service
public class PublicAvailabilityService {

    /** Inclusive day span cap for public day-availability queries. */
    public static final int MAX_DAY_SPAN = 93;

    private final ServiceOfferingRepository services;
    private final AppointmentRepository appointments;
    private final BlockedSlotRepository blockedSlots;
    private final AvailabilityCalculator calculator;
    private final CalendarSettingsService calendarSettings;

    public PublicAvailabilityService(
            ServiceOfferingRepository services,
            AppointmentRepository appointments,
            BlockedSlotRepository blockedSlots,
            AvailabilityCalculator calculator,
            CalendarSettingsService calendarSettings
    ) {
        this.services = services;
        this.appointments = appointments;
        this.blockedSlots = blockedSlots;
        this.calculator = calculator;
        this.calendarSettings = calendarSettings;
    }

    public List<Instant> findFreeStarts(LocalDate date, String serviceCode) {
        ServiceOffering offering = requireActiveService(serviceCode);
        Instant rangeStart = date.atStartOfDay(AvailabilityCalculator.ZONE).toInstant();
        Instant rangeEnd = date.plusDays(1).atStartOfDay(AvailabilityCalculator.ZONE).toInstant();
        List<TimeRange> occupied = loadOccupied(rangeStart, rangeEnd);
        return freeStartsForDay(date, offering, occupied, Instant.now());
    }

    /**
     * Day-level availability for a service across an inclusive date range.
     * A day is available when at least one free start remains (same rules as
     * {@link #findFreeStarts}). Covers Sundays, vacation/travel blocks, and
     * days already full for this service duration.
     */
    public List<PublicAvailabilityDayResponse> findDays(
            LocalDate from,
            LocalDate to,
            String serviceCode
    ) {
        if (to.isBefore(from)) {
            throw new InvalidAvailabilityRangeException("to must be on or after from");
        }
        long span = ChronoUnit.DAYS.between(from, to) + 1;
        if (span > MAX_DAY_SPAN) {
            throw new InvalidAvailabilityRangeException(
                    "Date range cannot exceed " + MAX_DAY_SPAN + " days"
            );
        }

        ServiceOffering offering = requireActiveService(serviceCode);
        Instant rangeStart = from.atStartOfDay(AvailabilityCalculator.ZONE).toInstant();
        Instant rangeEnd = to.plusDays(1).atStartOfDay(AvailabilityCalculator.ZONE).toInstant();
        List<TimeRange> appointmentRanges = new ArrayList<>();
        appointments.findOccupying(rangeStart, rangeEnd)
                .forEach(row -> appointmentRanges.add(new TimeRange(row.getStartsAt(), row.getEndsAt())));
        List<TimeRange> blockRanges = new ArrayList<>();
        blockedSlots.findOccupying(rangeStart, rangeEnd)
                .forEach(row -> blockRanges.add(new TimeRange(row.getStartsAt(), row.getEndsAt())));
        Instant now = Instant.now();
        int buffer = calendarSettings.bufferMinutes();

        List<PublicAvailabilityDayResponse> days = new ArrayList<>((int) span);
        for (LocalDate date = from; !date.isAfter(to); date = date.plusDays(1)) {
            Instant dayStart = date.atStartOfDay(AvailabilityCalculator.ZONE).toInstant();
            Instant dayEnd = date.plusDays(1).atStartOfDay(AvailabilityCalculator.ZONE).toInstant();
            DayClosure closure = DayClosure.classify(
                    date,
                    offering.getDurationMinutes(),
                    buffer,
                    overlapping(appointmentRanges, dayStart, dayEnd),
                    overlapping(blockRanges, dayStart, dayEnd),
                    now,
                    calculator
            );
            days.add(new PublicAvailabilityDayResponse(
                    date.toString(),
                    closure == null,
                    closure == null ? null : closure.json()
            ));
        }
        return days;
    }

    private static List<TimeRange> overlapping(List<TimeRange> ranges, Instant dayStart, Instant dayEnd) {
        return ranges.stream().filter(range -> range.overlaps(dayStart, dayEnd)).toList();
    }

    private ServiceOffering requireActiveService(String serviceCode) {
        return services.findByCode(serviceCode)
                .filter(ServiceOffering::isActive)
                .orElseThrow(() -> new UnknownServiceCodeException(serviceCode));
    }

    private List<TimeRange> loadOccupied(Instant rangeStart, Instant rangeEnd) {
        List<TimeRange> occupied = new ArrayList<>();
        appointments.findOccupying(rangeStart, rangeEnd)
                .forEach(row -> occupied.add(new TimeRange(row.getStartsAt(), row.getEndsAt())));
        blockedSlots.findOccupying(rangeStart, rangeEnd)
                .forEach(row -> occupied.add(new TimeRange(row.getStartsAt(), row.getEndsAt())));
        return occupied;
    }

    private List<Instant> freeStartsForDay(
            LocalDate date,
            ServiceOffering offering,
            List<TimeRange> occupied,
            Instant now
    ) {
        return calculator.findFreeStarts(
                        date,
                        offering.getDurationMinutes(),
                        calendarSettings.bufferMinutes(),
                        occupied
                )
                .stream()
                .filter(start -> !start.isBefore(now))
                .toList();
    }
}
