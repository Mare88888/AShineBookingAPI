package si.ashine.booking.admin;

public class SetupClosedException extends RuntimeException {

    public SetupClosedException() {
        super("An admin account already exists");
    }
}
