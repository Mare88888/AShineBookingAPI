package si.ashine.booking.appointments;

public class AppointmentNotFoundException extends RuntimeException {

    public AppointmentNotFoundException(long id) {
        super("Appointment not found: " + id);
    }
}
