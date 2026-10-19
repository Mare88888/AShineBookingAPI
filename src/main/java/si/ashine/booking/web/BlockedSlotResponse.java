package si.ashine.booking.web;

import java.time.Instant;

import si.ashine.booking.domain.BlockedSlot;

public record BlockedSlotResponse(
        Long id,
        Instant startsAt,
        Instant endsAt,
        String reason
) {

    public static BlockedSlotResponse from(BlockedSlot slot) {
        return new BlockedSlotResponse(
                slot.getId(),
                slot.getStartsAt(),
                slot.getEndsAt(),
                slot.getReason()
        );
    }
}
