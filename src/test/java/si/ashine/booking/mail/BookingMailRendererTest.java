package si.ashine.booking.mail;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalTime;

import org.junit.jupiter.api.Test;

import si.ashine.booking.availability.AvailabilityCalculator;
import si.ashine.booking.domain.Appointment;
import si.ashine.booking.domain.AppointmentStatus;

class BookingMailRendererTest {

    private final BookingMailRenderer renderer = new BookingMailRenderer();

    @Test
    void englishOwnerMailMatchesCurrentTone() {
        RenderedBookingMail mail = renderer.render(appointment("en", "our-location", null), "Premium Care");

        assertTrue(mail.ownerSubject().startsWith("Booking request from Ana"));
        assertTrue(mail.ownerHtml().contains("New booking request"));
        assertTrue(mail.customerSubject().contains("A-Shine"));
        assertTrue(mail.customerHtml().contains("Hi Ana,"));
        assertTrue(mail.customerHtml().contains("At our location"));
    }

    @Test
    void slovenianCustomerMailMatchesCurrentTone() {
        RenderedBookingMail mail = renderer.render(appointment("sl", "mobile", "25"), "Premium Care");

        assertTrue(mail.ownerSubject().startsWith("Novo povpraševanje od Ana"));
        assertTrue(mail.customerHtml().contains("Pozdravljeni Ana,"));
        assertTrue(mail.customerHtml().contains("Pridevamo do vas"));
        assertTrue(mail.ownerHtml().contains("25"));
    }

    @Test
    void mobileMailIncludesStreetAddress() {
        Appointment appointment = appointment("en", "mobile", "100");
        appointment.setStreetAddress("Cesta 12, 2000 Maribor");

        RenderedBookingMail mail = renderer.render(appointment, "Premium Care");

        assertTrue(mail.ownerHtml().contains("Cesta 12, 2000 Maribor"));
        assertTrue(mail.customerHtml().contains("Cesta 12, 2000 Maribor"));
    }

    @Test
    void userInputIsHtmlEscaped() {
        Appointment appointment = appointment("en", "our-location", null);
        appointment.setName("<script>alert(1)</script>");
        appointment.setMessage("hello <b>x</b>");

        RenderedBookingMail mail = renderer.render(appointment, "Service");

        assertFalse(mail.ownerHtml().contains("<script>"));
        assertTrue(mail.ownerHtml().contains("&lt;script&gt;"));
        assertTrue(mail.ownerHtml().contains("&lt;b&gt;"));
    }

    private static Appointment appointment(String locale, String locationType, String distance) {
        Appointment appointment = new Appointment();
        appointment.setName("Ana");
        appointment.setEmail("ana@example.com");
        appointment.setServiceCategory("detailing");
        appointment.setServiceCode("detail-deepshine");
        appointment.setLocationType(locationType);
        appointment.setDistance(distance);
        appointment.setStartsAt(LocalDate.of(2026, 11, 2)
                .atTime(LocalTime.of(10, 0))
                .atZone(AvailabilityCalculator.ZONE)
                .toInstant());
        appointment.setEndsAt(appointment.getStartsAt().plusSeconds(3600));
        appointment.setStatus(AppointmentStatus.PENDING);
        appointment.setLocale(locale);
        return appointment;
    }
}
