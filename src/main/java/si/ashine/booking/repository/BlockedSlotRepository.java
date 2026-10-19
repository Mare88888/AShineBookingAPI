package si.ashine.booking.repository;

import java.time.Instant;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import si.ashine.booking.domain.BlockedSlot;

public interface BlockedSlotRepository extends JpaRepository<BlockedSlot, Long> {

    @Query("""
            select b from BlockedSlot b
            where b.startsAt < :rangeEnd
              and b.endsAt > :rangeStart
            """)
    List<BlockedSlot> findOccupying(
            @Param("rangeStart") Instant rangeStart,
            @Param("rangeEnd") Instant rangeEnd);

    @Query("""
            select b from BlockedSlot b
            where (:rangeStart is null or b.endsAt > :rangeStart)
              and (:rangeEnd is null or b.startsAt < :rangeEnd)
            order by b.startsAt asc
            """)
    List<BlockedSlot> findFiltered(
            @Param("rangeStart") Instant rangeStart,
            @Param("rangeEnd") Instant rangeEnd);
}
