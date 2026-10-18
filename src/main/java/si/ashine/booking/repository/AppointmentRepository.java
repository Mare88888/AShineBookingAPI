package si.ashine.booking.repository;

import java.time.Instant;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import si.ashine.booking.domain.Appointment;
import si.ashine.booking.domain.AppointmentStatus;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    @Query("""
            select a from Appointment a
            where a.status <> :cancelled
              and a.startsAt < :rangeEnd
              and a.endsAt > :rangeStart
            """)
    List<Appointment> findOccupying(
            @Param("rangeStart") Instant rangeStart,
            @Param("rangeEnd") Instant rangeEnd,
            @Param("cancelled") AppointmentStatus cancelled);

    default List<Appointment> findOccupying(Instant rangeStart, Instant rangeEnd) {
        return findOccupying(rangeStart, rangeEnd, AppointmentStatus.CANCELLED);
    }
}
