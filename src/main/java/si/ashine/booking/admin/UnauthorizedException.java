package si.ashine.booking.admin;

public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException() {
        super("Missing or invalid token");
    }
}
