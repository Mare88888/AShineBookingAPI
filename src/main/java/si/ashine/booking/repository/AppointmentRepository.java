package si.ashine.booking.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import si.ashine.booking.domain.Appointment;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
}
