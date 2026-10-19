package si.ashine.booking.appointments;

public class SlotTakenException extends RuntimeException {

    public SlotTakenException() {
        super("This time slot is no longer available");
    }
}
