package si.ashine.booking.web;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record PatchCalendarSettingsRequest(
        @NotNull @Min(0) @Max(180) Integer bufferMinutes
) {
}
