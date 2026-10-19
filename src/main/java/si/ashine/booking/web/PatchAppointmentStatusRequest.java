package si.ashine.booking.web;

import jakarta.validation.constraints.NotNull;
import si.ashine.booking.domain.AppointmentStatus;

public record PatchAppointmentStatusRequest(
        @NotNull AppointmentStatus status
) {
}
