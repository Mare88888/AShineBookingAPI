package si.ashine.booking.appointments;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import si.ashine.booking.availability.AvailabilityCalculator;
import si.ashine.booking.domain.Appointment;
import si.ashine.booking.domain.AppointmentStatus;
import si.ashine.booking.repository.AppointmentRepository;

@Service
public class AdminAppointmentService {

    private final AppointmentRepository appointments;

    public AdminAppointmentService(AppointmentRepository appointments) {
        this.appointments = appointments;
    }

    @Transactional(readOnly = true)
    public List<Appointment> list(LocalDate from, LocalDate to, AppointmentStatus status) {
        Instant rangeStart = from == null ? null : from.atStartOfDay(AvailabilityCalculator.ZONE).toInstant();
        Instant rangeEnd = to == null ? null : to.plusDays(1).atStartOfDay(AvailabilityCalculator.ZONE).toInstant();
        return appointments.findFiltered(status, rangeStart, rangeEnd);
    }

    @Transactional(readOnly = true)
    public Appointment get(long id) {
        return appointments.findById(id)
                .orElseThrow(() -> new AppointmentNotFoundException(id));
    }
}
