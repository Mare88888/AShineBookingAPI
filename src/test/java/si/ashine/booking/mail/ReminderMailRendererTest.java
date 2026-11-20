package si.ashine.booking.mail;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalTime;

import org.junit.jupiter.api.Test;

import si.ashine.booking.availability.AvailabilityCalculator;
import si.ashine.booking.domain.Appointment;
import si.ashine.booking.domain.AppointmentStatus;

class ReminderMailRendererTest {

    private final ReminderMailRenderer renderer = new ReminderMailRenderer();

    @Test
    void englishConfirmedReminderIsTomorrow() {
        RenderedReminderMail mail = renderer.render(
                appointment("en", AppointmentStatus.CONFIRMED, "our-location"),
                "Premium Care",
                ReminderDay.DAY_BEFORE
        );

        assertTrue(mail.subject().contains("tomorrow"));
        assertTrue(mail.html().contains("Hi Ana,"));
        assertTrue(mail.html().contains("tomorrow"));
        assertTrue(mail.html().contains("Premium Care"));
        assertTrue(mail.html().contains("At our location"));
        assertTrue(mail.html().contains("02/11/2026 10:00"));
        assertFalse(mail.html().contains("held for you"));
    }

    @Test
    void slovenianPendingReminderSaysTheTimeIsHeld() {
        RenderedReminderMail mail = renderer.render(
                appointment("sl", AppointmentStatus.PENDING, "mobile"),
                "Premium Care",
                ReminderDay.DAY_BEFORE
        );

        assertTrue(mail.subject().contains("Jutri"));
        assertTrue(mail.html().contains("Pozdravljeni Ana,"));
        assertTrue(mail.html().contains("jutri"));
        assertTrue(mail.html().contains("zadržan"));
        assertTrue(mail.html().contains("25"));
    }

    @Test
    void sameDayCopyDoesNotSayTomorrow() {
        RenderedReminderMail mail = renderer.render(
                appointment("en", AppointmentStatus.CONFIRMED, "our-location"),
                "Wash",
                ReminderDay.SAME_DAY
        );

        assertTrue(mail.subject().contains("today"));
        assertFalse(mail.subject().contains("tomorrow"));
        assertTrue(mail.html().contains("today"));
    }

    @Test
    void nameIsEscaped() {
        Appointment appointment = appointment("en", AppointmentStatus.CONFIRMED, "our-location");
        appointment.setName("<script>");

        RenderedReminderMail mail = renderer.render(appointment, "Wash", ReminderDay.DAY_BEFORE);

        assertFalse(mail.html().contains("<script>"));
        assertTrue(mail.html().contains("&lt;script&gt;"));
    }

    private static Appointment appointment(String locale, AppointmentStatus status, String locationType) {
        Appointment appointment = new Appointment();
        appointment.setName("Ana");
        appointment.setEmail("ana@example.com");
        appointment.setServiceCategory("detailing");
        appointment.setServiceCode("detail-deepshine");
        appointment.setLocationType(locationType);
        appointment.setDistance("mobile".equals(locationType) ? "25" : null);
        appointment.setStartsAt(LocalDate.of(2026, 11, 2)
                .atTime(LocalTime.of(10, 0))
                .atZone(AvailabilityCalculator.ZONE)
                .toInstant());
        appointment.setEndsAt(appointment.getStartsAt().plusSeconds(3600));
        appointment.setStatus(status);
        appointment.setLocale(locale);
        return appointment;
    }
}
