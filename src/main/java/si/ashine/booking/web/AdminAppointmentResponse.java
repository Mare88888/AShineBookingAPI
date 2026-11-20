package si.ashine.booking.web;

import java.time.Instant;

import si.ashine.booking.domain.Appointment;

public record AdminAppointmentResponse(
        Long id,
        String name,
        String email,
        String phone,
        String carType,
        String serviceCategory,
        String serviceCode,
        String locationType,
        String distance,
        String streetAddress,
        Instant startsAt,
        Instant endsAt,
        String status,
        String locale,
        String message
) {

    public static AdminAppointmentResponse from(Appointment appointment) {
        return new AdminAppointmentResponse(
                appointment.getId(),
                appointment.getName(),
                appointment.getEmail(),
                appointment.getPhone(),
                appointment.getCarType(),
                appointment.getServiceCategory(),
                appointment.getServiceCode(),
                appointment.getLocationType(),
                appointment.getDistance(),
                appointment.getStreetAddress(),
                appointment.getStartsAt(),
                appointment.getEndsAt(),
                appointment.getStatus().name(),
                appointment.getLocale(),
                appointment.getMessage()
        );
    }
}
