package si.ashine.booking.reminders;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import si.ashine.booking.availability.AvailabilityCalculator;
import si.ashine.booking.domain.Appointment;
import si.ashine.booking.domain.AppointmentStatus;
import si.ashine.booking.domain.ServiceOffering;
import si.ashine.booking.mail.MailProperties;
import si.ashine.booking.mail.ReminderDay;
import si.ashine.booking.mail.ReminderMailRenderer;
import si.ashine.booking.mail.ResendMailClient;
import si.ashine.booking.repository.AppointmentRepository;
import si.ashine.booking.repository.ServiceOfferingRepository;

@Service
public class AppointmentReminderService {

    static final ZoneId ZONE = AvailabilityCalculator.ZONE;
    private static final Logger log = LoggerFactory.getLogger(AppointmentReminderService.class);
    private static final List<AppointmentStatus> REMINDABLE = List.of(
            AppointmentStatus.PENDING,
            AppointmentStatus.CONFIRMED
    );

    private final AppointmentRepository appointments;
    private final ServiceOfferingRepository services;
    private final ReminderMailRenderer renderer;
    private final ResendMailClient mailClient;
    private final MailProperties mailProperties;
    private final ReminderLedger ledger;

    public AppointmentReminderService(
            AppointmentRepository appointments,
            ServiceOfferingRepository services,
            ReminderMailRenderer renderer,
            ResendMailClient mailClient,
            MailProperties mailProperties,
            ReminderLedger ledger
    ) {
        this.appointments = appointments;
        this.services = services;
        this.renderer = renderer;
        this.mailClient = mailClient;
        this.mailProperties = mailProperties;
        this.ledger = ledger;
    }

    public int sendFor(LocalDate appointmentDate, ReminderDay day, Instant now) {
        if (!mailProperties.isConfigured()) {
            log.info("Reminders skipped; RESEND_API_KEY is not set");
            return 0;
        }
        Instant from = appointmentDate.atStartOfDay(ZONE).toInstant();
        Instant to = appointmentDate.plusDays(1).atStartOfDay(ZONE).toInstant();
        if (day == ReminderDay.SAME_DAY && now.isAfter(from)) {
            from = now;
        }
        if (!from.isBefore(to)) {
            return 0;
        }
        List<Appointment> due = appointments.findDueForReminder(from, to, REMINDABLE);
        int sent = 0;
        for (Appointment appointment : due) {
            if (sendOne(appointment, day, now)) {
                sent++;
            }
        }
        return sent;
    }

    private boolean sendOne(Appointment appointment, ReminderDay day, Instant now) {
        if (appointment.getReminderSentAt() != null) {
            return false;
        }
        if (appointment.getStatus() != AppointmentStatus.PENDING
                && appointment.getStatus() != AppointmentStatus.CONFIRMED) {
            return false;
        }
        String label = services.findByCode(appointment.getServiceCode())
                .map(offering -> labelFor(appointment, offering))
                .orElse(appointment.getServiceCode());
        var mail = renderer.render(appointment, label, day);
        try {
            mailClient.sendReminder(appointment.getEmail(), mail.subject(), mail.html());
        } catch (RuntimeException ex) {
            log.error("Reminder failed for appointment {}", appointment.getId(), ex);
            return false;
        }
        ledger.markSent(appointment.getId(), now);
        return true;
    }

    private static String labelFor(Appointment appointment, ServiceOffering offering) {
        return "en".equals(appointment.getLocale()) ? offering.getNameEn() : offering.getNameSl();
    }
}
