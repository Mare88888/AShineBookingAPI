package si.ashine.booking.mail;

public record RenderedBookingMail(
        String ownerSubject,
        String ownerHtml,
        String customerSubject,
        String customerHtml
) {
}
