package si.ashine.booking.web;

public class RateLimitedException extends RuntimeException {

    public RateLimitedException() {
        super("Too many requests. Please try again in a few minutes.");
    }
}
