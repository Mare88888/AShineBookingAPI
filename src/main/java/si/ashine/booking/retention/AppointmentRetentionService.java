package si.ashine.booking.retention;

import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import si.ashine.booking.repository.AppointmentRepository;

@Service
public class AppointmentRetentionService {

    private final AppointmentRepository appointments;

    public AppointmentRetentionService(AppointmentRepository appointments) {
        this.appointments = appointments;
    }

    @Transactional
    public int deleteExpired(Instant now) {
        return appointments.deleteExpired(AppointmentRetention.cutoff(now));
    }
}
