package si.ashine.booking.web;

import java.time.Instant;

public record InviteCreatedResponse(String token, Instant expiresAt) {
}
