package si.ashine.booking.appointments;

import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import si.ashine.booking.availability.AvailabilityCalculator;
import si.ashine.booking.availability.UnknownServiceCodeException;
import si.ashine.booking.domain.Appointment;
import si.ashine.booking.domain.AppointmentStatus;
import si.ashine.booking.domain.ServiceOffering;
import si.ashine.booking.mail.BookingMailRenderer;
import si.ashine.booking.mail.ResendMailClient;
import si.ashine.booking.repository.AppointmentRepository;
import si.ashine.booking.repository.BlockedSlotRepository;
import si.ashine.booking.repository.ServiceOfferingRepository;
import si.ashine.booking.settings.CalendarSettingsService;
import si.ashine.booking.web.CreateBookingRequest;

@Service
public class PublicBookingService {

    private static final Logger log = LoggerFactory.getLogger(PublicBookingService.class);

    private final ServiceOfferingRepository services;
    private final AppointmentRepository appointments;
    private final BlockedSlotRepository blockedSlots;
    private final AvailabilityCalculator calculator;
    private final CalendarSettingsService calendarSettings;
    private final BookingMailRenderer mailRenderer;
    private final ResendMailClient mailClient;

    public PublicBookingService(
            ServiceOfferingRepository services,
            AppointmentRepository appointments,
            BlockedSlotRepository blockedSlots,
            AvailabilityCalculator calculator,
            CalendarSettingsService calendarSettings,
            BookingMailRenderer mailRenderer,
            ResendMailClient mailClient
    ) {
        this.services = services;
        this.appointments = appointments;
        this.blockedSlots = blockedSlots;
        this.calculator = calculator;
        this.calendarSettings = calendarSettings;
        this.mailRenderer = mailRenderer;
        this.mailClient = mailClient;
    }

    @Transactional
    public Appointment create(CreateBookingRequest request) {
        ServiceOffering offering = services.findByCode(request.serviceCode())
                .filter(ServiceOffering::isActive)
                .orElseThrow(() -> new UnknownServiceCodeException(request.serviceCode()));

        Appointment appointment = new Appointment();
        appointment.setName(request.name().trim());
        appointment.setEmail(request.email().trim());
        appointment.setPhone(blankToNull(request.phone()));
        appointment.setCarType(blankToNull(request.carType()));
        appointment.setServiceCategory(request.serviceCategory());
        appointment.setServiceCode(offering.getCode());
        appointment.setLocationType(request.locationType());
        boolean mobile = "mobile".equals(request.locationType());
        appointment.setDistance(mobile ? request.distance() : null);
        appointment.setStreetAddress(mobile ? blankToNull(request.streetAddress()) : null);
        Instant startsAt = request.startsAt();
        Instant endsAt = calculator.endsAt(
                startsAt,
                offering.getDurationMinutes(),
                calendarSettings.bufferMinutes()
        );
        if (!appointments.findOccupying(startsAt, endsAt).isEmpty()
                || !blockedSlots.findOccupying(startsAt, endsAt).isEmpty()) {
            throw new SlotTakenException();
        }
        appointment.setStartsAt(startsAt);
        appointment.setEndsAt(endsAt);
        appointment.setStatus(AppointmentStatus.PENDING);
        appointment.setLocale(request.locale());
        appointment.setMessage(blankToNull(request.message()));
        Appointment saved;
        try {
            saved = appointments.saveAndFlush(appointment);
        } catch (DataIntegrityViolationException ex) {
            if (isAppointmentOverlapConstraint(ex)) {
                throw new SlotTakenException();
            }
            throw ex;
        }
        scheduleBookingEmails(saved, offering);
        return saved;
    }

    private void scheduleBookingEmails(Appointment appointment, ServiceOffering offering) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    sendBookingEmails(appointment, offering);
                }
            });
            return;
        }
        sendBookingEmails(appointment, offering);
    }

    private void sendBookingEmails(Appointment appointment, ServiceOffering offering) {
        String label = "en".equals(appointment.getLocale()) ? offering.getNameEn() : offering.getNameSl();
        var mail = mailRenderer.render(appointment, label);
        try {
            mailClient.sendOwner(appointment.getEmail(), mail);
        } catch (RuntimeException ex) {
            log.error("Owner email failed for appointment {}", appointment.getId(), ex);
        }
        try {
            mailClient.sendCustomer(appointment.getEmail(), mail);
        } catch (RuntimeException ex) {
            log.error("Customer email failed for appointment {}", appointment.getId(), ex);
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

    private static String blankToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
