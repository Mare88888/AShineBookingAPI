package si.ashine.booking.admin;

public class EmailTakenException extends RuntimeException {

    public EmailTakenException() {
        super("An admin with this email already exists");
    }
}
