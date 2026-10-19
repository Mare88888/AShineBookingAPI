package si.ashine.booking.appointments;

import si.ashine.booking.domain.AppointmentStatus;

public class RescheduleNotAllowedException extends RuntimeException {

    public RescheduleNotAllowedException(AppointmentStatus status) {
        super("Cannot reschedule a " + status + " appointment");
    }
}
