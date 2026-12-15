package si.ashine.booking.appointments;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import si.ashine.booking.availability.AvailabilityCalculator;
import si.ashine.booking.availability.UnknownServiceCodeException;
import si.ashine.booking.domain.Appointment;
import si.ashine.booking.domain.AppointmentStatus;
import si.ashine.booking.domain.ServiceOffering;
import si.ashine.booking.repository.AppointmentRepository;
import si.ashine.booking.repository.BlockedSlotRepository;
import si.ashine.booking.repository.ServiceOfferingRepository;
import si.ashine.booking.settings.CalendarSettingsService;

@Service
public class AdminAppointmentService {

    private final AppointmentRepository appointments;
    private final ServiceOfferingRepository services;
    private final BlockedSlotRepository blockedSlots;
    private final AvailabilityCalculator calculator;
    private final CalendarSettingsService calendarSettings;

    public AdminAppointmentService(
            AppointmentRepository appointments,
            ServiceOfferingRepository services,
            BlockedSlotRepository blockedSlots,
            AvailabilityCalculator calculator,
            CalendarSettingsService calendarSettings
    ) {
        this.appointments = appointments;
        this.services = services;
        this.blockedSlots = blockedSlots;
        this.calculator = calculator;
        this.calendarSettings = calendarSettings;
    }

    @Transactional(readOnly = true)
    public List<Appointment> list(LocalDate from, LocalDate to, AppointmentStatus status) {
        Instant rangeStart = startOf(from);
        Instant rangeEnd = endOf(to);
        if (status == null) {
            return appointments.findInRange(rangeStart, rangeEnd);
        }
        return appointments.findInRangeWithStatus(status, rangeStart, rangeEnd);
    }

    private static Instant startOf(LocalDate from) {
        return from == null
                ? Instant.EPOCH
                : from.atStartOfDay(AvailabilityCalculator.ZONE).toInstant();
    }

    private static Instant endOf(LocalDate to) {
        return to == null
                ? Instant.parse("9999-01-01T00:00:00Z")
                : to.plusDays(1).atStartOfDay(AvailabilityCalculator.ZONE).toInstant();
    }

    @Transactional(readOnly = true)
    public Appointment get(long id) {
        return appointments.findById(id)
                .orElseThrow(() -> new AppointmentNotFoundException(id));
    }

    @Transactional
    public Appointment updateStatus(long id, AppointmentStatus target) {
        Appointment appointment = get(id);
        AppointmentStatus current = appointment.getStatus();
        if (current == target) {
            return appointment;
        }
        if (!isAllowedTransition(current, target)) {
            throw new InvalidStatusTransitionException(current, target);
        }
        if (target == AppointmentStatus.CANCELLED) {
            appointment.setCancelledAt(Instant.now());
        }
        appointment.setStatus(target);
        return appointments.save(appointment);
    }

    @Transactional
    public Appointment reschedule(long id, Instant startsAt) {
        Appointment appointment = get(id);
        AppointmentStatus status = appointment.getStatus();
        if (status == AppointmentStatus.CANCELLED || status == AppointmentStatus.DONE) {
            throw new RescheduleNotAllowedException(status);
        }
        if (startsAt.isBefore(Instant.now())) {
            throw new PastRescheduleException();
        }
        ServiceOffering offering = services.findByCode(appointment.getServiceCode())
                .orElseThrow(() -> new UnknownServiceCodeException(appointment.getServiceCode()));
        Instant endsAt = calculator.endsAt(
                startsAt,
                offering.getDurationMinutes(),
                calendarSettings.bufferMinutes()
        );
        if (!appointments.findOccupyingExcluding(appointment.getId(), startsAt, endsAt).isEmpty()
                || !blockedSlots.findOccupying(startsAt, endsAt).isEmpty()) {
            throw new SlotTakenException();
        }
        if (!startsAt.equals(appointment.getStartsAt())) {
            appointment.setReminderSentAt(null);
        }
        appointment.setStartsAt(startsAt);
        appointment.setEndsAt(endsAt);
        try {
            return appointments.saveAndFlush(appointment);
        } catch (DataIntegrityViolationException ex) {
            if (isAppointmentOverlapConstraint(ex)) {
                throw new SlotTakenException();
            }
            throw ex;
        }
    }

    private static boolean isAppointmentOverlapConstraint(Throwable error) {
        while (error != null) {
            String message = error.getMessage();
            if (message != null && message.contains("appointments_no_overlap")) {
                return true;
            }
            error = error.getCause();
        }
        return false;
    }

    static boolean isAllowedTransition(AppointmentStatus from, AppointmentStatus to) {
        return switch (to) {
            case CONFIRMED -> from == AppointmentStatus.PENDING;
            case DONE -> from == AppointmentStatus.PENDING || from == AppointmentStatus.CONFIRMED;
            case CANCELLED -> from == AppointmentStatus.PENDING || from == AppointmentStatus.CONFIRMED;
            case PENDING -> false;
        };
    }
}
