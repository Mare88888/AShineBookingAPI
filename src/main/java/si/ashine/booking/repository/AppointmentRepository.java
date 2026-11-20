package si.ashine.booking.repository;

import java.time.Instant;
import java.util.Collection;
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
            where a.endsAt > :rangeStart
              and a.startsAt < :rangeEnd
            order by a.startsAt asc
            """)
    List<Appointment> findInRange(
            @Param("rangeStart") Instant rangeStart,
            @Param("rangeEnd") Instant rangeEnd);

    @Query("""
            select a from Appointment a
            where a.status = :status
              and a.endsAt > :rangeStart
              and a.startsAt < :rangeEnd
            order by a.startsAt asc
            """)
    List<Appointment> findInRangeWithStatus(
            @Param("status") AppointmentStatus status,
            @Param("rangeStart") Instant rangeStart,
            @Param("rangeEnd") Instant rangeEnd);

    @Query("""
            select a from Appointment a
            where a.reminderSentAt is null
              and a.status in :statuses
              and a.startsAt >= :from
              and a.startsAt < :to
            order by a.startsAt asc
            """)
    List<Appointment> findDueForReminder(
            @Param("from") Instant from,
            @Param("to") Instant to,
            @Param("statuses") Collection<AppointmentStatus> statuses);
}
