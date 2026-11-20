package si.ashine.booking.reminders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import si.ashine.booking.domain.Appointment;
import si.ashine.booking.domain.AppointmentStatus;
import si.ashine.booking.mail.MailProperties;
import si.ashine.booking.mail.ReminderDay;
import si.ashine.booking.mail.ReminderMailRenderer;
import si.ashine.booking.mail.ResendMailClient;
import si.ashine.booking.repository.AppointmentRepository;
import si.ashine.booking.repository.ServiceOfferingRepository;

@ExtendWith(MockitoExtension.class)
class AppointmentReminderServiceTest {

    @Mock
    private AppointmentRepository appointments;
    @Mock
    private ServiceOfferingRepository services;
    @Mock
    private ResendMailClient mailClient;
    @Mock
    private ReminderLedger ledger;

    private MailProperties mailProperties;
    private AppointmentReminderService reminderService;

    @BeforeEach
    void setUp() {
        mailProperties = new MailProperties();
        mailProperties.setResendApiKey("re_test");
        reminderService = new AppointmentReminderService(
                appointments,
                services,
                new ReminderMailRenderer(),
                mailClient,
                mailProperties,
                ledger
        );
    }

    @Test
    void sendsOnceAndMarksTheAppointment() {
        Appointment appointment = appointment(4L, AppointmentStatus.CONFIRMED);
        when(appointments.findDueForReminder(any(), any(), any())).thenReturn(List.of(appointment));
        when(services.findByCode("detail-deepshine")).thenReturn(Optional.empty());

        int sent = reminderService.sendFor(LocalDate.of(2026, 11, 2), ReminderDay.DAY_BEFORE, Instant.parse("2026-11-01T07:15:00Z"));

        assertEquals(1, sent);
        verify(mailClient).sendReminder(eq("ana@example.com"), eq("Your A-Shine appointment is tomorrow"), any());
        verify(ledger).markSent(4L, Instant.parse("2026-11-01T07:15:00Z"));
    }

    @Test
    void doesNotMarkSentWhenMailFails() {
        Appointment appointment = appointment(4L, AppointmentStatus.PENDING);
        when(appointments.findDueForReminder(any(), any(), any())).thenReturn(List.of(appointment));
        when(services.findByCode("detail-deepshine")).thenReturn(Optional.empty());
        org.mockito.Mockito.doThrow(new IllegalStateException("resend down"))
                .when(mailClient).sendReminder(any(), any(), any());

        int sent = reminderService.sendFor(LocalDate.of(2026, 11, 2), ReminderDay.DAY_BEFORE, Instant.now());

        assertEquals(0, sent);
        verify(ledger, never()).markSent(any(), any());
    }

    @Test
    void skipsWhenResendIsNotConfigured() {
        mailProperties.setResendApiKey("");

        int sent = reminderService.sendFor(LocalDate.of(2026, 11, 2), ReminderDay.DAY_BEFORE, Instant.now());

        assertEquals(0, sent);
        verify(appointments, never()).findDueForReminder(any(), any(), any());
        verify(mailClient, never()).sendReminder(any(), any(), any());
    }

    private static Appointment appointment(Long id, AppointmentStatus status) {
        Appointment appointment = new Appointment();
        setId(appointment, id);
        appointment.setName("Ana");
        appointment.setEmail("ana@example.com");
        appointment.setServiceCode("detail-deepshine");
        appointment.setLocationType("our-location");
        appointment.setStartsAt(LocalDate.of(2026, 11, 2)
                .atTime(LocalTime.of(10, 0))
                .atZone(AppointmentReminderService.ZONE)
                .toInstant());
        appointment.setStatus(status);
        appointment.setLocale("en");
        return appointment;
    }

    private static void setId(Appointment appointment, Long id) {
        try {
            var field = Appointment.class.getDeclaredField("id");
            field.setAccessible(true);
            field.set(appointment, id);
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException(ex);
        }
    }
}
