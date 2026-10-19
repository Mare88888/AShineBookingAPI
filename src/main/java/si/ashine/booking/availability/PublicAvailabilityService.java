package si.ashine.booking.availability;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import si.ashine.booking.domain.ServiceOffering;
import si.ashine.booking.repository.AppointmentRepository;
import si.ashine.booking.repository.BlockedSlotRepository;
import si.ashine.booking.repository.ServiceOfferingRepository;
import si.ashine.booking.settings.CalendarSettingsService;

@Service
public class PublicAvailabilityService {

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
        ServiceOffering offering = services.findByCode(serviceCode)
                .filter(ServiceOffering::isActive)
                .orElseThrow(() -> new UnknownServiceCodeException(serviceCode));

        Instant rangeStart = date.atStartOfDay(AvailabilityCalculator.ZONE).toInstant();
        Instant rangeEnd = date.plusDays(1).atStartOfDay(AvailabilityCalculator.ZONE).toInstant();

        List<TimeRange> occupied = new ArrayList<>();
        appointments.findOccupying(rangeStart, rangeEnd)
                .forEach(row -> occupied.add(new TimeRange(row.getStartsAt(), row.getEndsAt())));
        blockedSlots.findOccupying(rangeStart, rangeEnd)
                .forEach(row -> occupied.add(new TimeRange(row.getStartsAt(), row.getEndsAt())));

        Instant now = Instant.now();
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
