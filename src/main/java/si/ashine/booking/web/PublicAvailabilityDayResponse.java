package si.ashine.booking.web;

public record PublicAvailabilityDayResponse(String date, boolean available, String reason) {
}
