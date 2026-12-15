package si.ashine.booking.appointments;

public class PastRescheduleException extends RuntimeException {

    public PastRescheduleException() {
        super("Cannot reschedule an appointment to a time in the past");
    }
}
