package si.ashine.booking.web;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record PatchServiceDurationRequest(
        @NotNull @Min(1) @Max(480) Integer durationMinutes
) {
}
