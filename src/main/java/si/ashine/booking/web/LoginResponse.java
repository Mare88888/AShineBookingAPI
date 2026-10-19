package si.ashine.booking.web;

public record LoginResponse(String token, String tokenType, long expiresInSeconds) {
}
