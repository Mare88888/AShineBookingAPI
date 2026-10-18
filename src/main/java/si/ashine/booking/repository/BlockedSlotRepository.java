package si.ashine.booking.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import si.ashine.booking.domain.BlockedSlot;

public interface BlockedSlotRepository extends JpaRepository<BlockedSlot, Long> {
}
