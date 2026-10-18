package si.ashine.booking.web;

import java.time.Instant;

public record CreateBookingResponse(
        Long id,
        String status,
        Instant startsAt,
        Instant endsAt,
        String serviceCode
) {
}
