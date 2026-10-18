package si.ashine.booking.appointments;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import si.ashine.booking.availability.AvailabilityCalculator;
import si.ashine.booking.availability.UnknownServiceCodeException;
import si.ashine.booking.domain.Appointment;
import si.ashine.booking.domain.AppointmentStatus;
import si.ashine.booking.domain.ServiceOffering;
import si.ashine.booking.repository.AppointmentRepository;
import si.ashine.booking.repository.ServiceOfferingRepository;
import si.ashine.booking.web.CreateBookingRequest;

@Service
public class PublicBookingService {

    private final ServiceOfferingRepository services;
    private final AppointmentRepository appointments;
    private final AvailabilityCalculator calculator;

    public PublicBookingService(
            ServiceOfferingRepository services,
            AppointmentRepository appointments,
            AvailabilityCalculator calculator
    ) {
        this.services = services;
        this.appointments = appointments;
        this.calculator = calculator;
    }

    @Transactional
    public Appointment create(CreateBookingRequest request) {
        ServiceOffering offering = services.findByCode(request.serviceCode())
                .filter(ServiceOffering::isActive)
                .orElseThrow(() -> new UnknownServiceCodeException(request.serviceCode()));

        Appointment appointment = new Appointment();
        appointment.setName(request.name().trim());
        appointment.setEmail(request.email().trim());
        appointment.setPhone(blankToNull(request.phone()));
        appointment.setCarType(blankToNull(request.carType()));
        appointment.setServiceCategory(request.serviceCategory());
        appointment.setServiceCode(offering.getCode());
        appointment.setLocationType(request.locationType());
        appointment.setDistance("mobile".equals(request.locationType()) ? request.distance() : null);
        appointment.setStartsAt(request.startsAt());
        appointment.setEndsAt(calculator.endsAt(request.startsAt(), offering.getDurationMinutes()));
        appointment.setStatus(AppointmentStatus.PENDING);
        appointment.setLocale(request.locale());
        appointment.setMessage(blankToNull(request.message()));
        return appointments.save(appointment);
    }

    private static String blankToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
