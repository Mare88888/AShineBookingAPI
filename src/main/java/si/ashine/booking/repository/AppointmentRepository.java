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

    @Query("""
            select a from Appointment a
            where a.status <> :cancelled
              and a.id <> :id
              and a.startsAt < :rangeEnd
              and a.endsAt > :rangeStart
            """)
    List<Appointment> findOccupyingExcluding(
            @Param("id") Long id,
            @Param("rangeStart") Instant rangeStart,
            @Param("rangeEnd") Instant rangeEnd,
            @Param("cancelled") AppointmentStatus cancelled);

    default List<Appointment> findOccupyingExcluding(Long id, Instant rangeStart, Instant rangeEnd) {
        return findOccupyingExcluding(id, rangeStart, rangeEnd, AppointmentStatus.CANCELLED);
    }

    @Query("""
            select a from Appointment a
            where (:status is null or a.status = :status)
              and (:rangeStart is null or a.endsAt > :rangeStart)
              and (:rangeEnd is null or a.startsAt < :rangeEnd)
            order by a.startsAt asc
            """)
    List<Appointment> findFiltered(
            @Param("status") AppointmentStatus status,
            @Param("rangeStart") Instant rangeStart,
            @Param("rangeEnd") Instant rangeEnd);
}
