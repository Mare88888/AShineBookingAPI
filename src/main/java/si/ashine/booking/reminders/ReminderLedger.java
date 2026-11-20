package si.ashine.booking.reminders;

import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import si.ashine.booking.repository.AppointmentRepository;

@Service
public class ReminderLedger {

    private final AppointmentRepository appointments;

    public ReminderLedger(AppointmentRepository appointments) {
        this.appointments = appointments;
    }

    @Transactional
    public void markSent(Long id, Instant when) {
        appointments.findById(id).ifPresent(appointment -> {
            if (appointment.getReminderSentAt() == null) {
                appointment.setReminderSentAt(when);
            }
        });
    }
}
