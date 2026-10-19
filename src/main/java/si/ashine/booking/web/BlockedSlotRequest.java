package si.ashine.booking.web;

import java.time.Instant;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record BlockedSlotRequest(
        @NotNull Instant startsAt,
        @NotNull Instant endsAt,
        @Size(max = 255) String reason
) {

    @AssertTrue(message = "endsAt must be after startsAt")
    public boolean isValidRange() {
        return startsAt == null || endsAt == null || endsAt.isAfter(startsAt);
    }
}
