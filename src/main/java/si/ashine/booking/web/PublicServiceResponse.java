package si.ashine.booking.web;

public record PublicServiceResponse(
        String code,
        String nameSl,
        String nameEn,
        int durationMinutes
) {
}
