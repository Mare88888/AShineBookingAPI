package si.ashine.booking.web;

import java.time.Instant;

import jakarta.validation.constraints.NotNull;

public record RescheduleAppointmentRequest(
        @NotNull Instant startsAt
) {
}
