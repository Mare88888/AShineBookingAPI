package si.ashine.booking.appointments;

import si.ashine.booking.domain.AppointmentStatus;

public class InvalidStatusTransitionException extends RuntimeException {

    public InvalidStatusTransitionException(AppointmentStatus from, AppointmentStatus to) {
        super("Cannot change status from " + from + " to " + to);
    }
}
