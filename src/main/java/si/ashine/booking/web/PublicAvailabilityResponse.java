package si.ashine.booking.web;

import java.time.Instant;
import java.util.List;

public record PublicAvailabilityResponse(
        String date,
        String serviceCode,
        List<Instant> starts
) {
}
