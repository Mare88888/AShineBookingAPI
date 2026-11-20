package si.ashine.booking.web;

import java.util.List;

public record PublicAvailabilityDaysResponse(
        String serviceCode,
        String from,
        String to,
        List<PublicAvailabilityDayResponse> days
) {
}
