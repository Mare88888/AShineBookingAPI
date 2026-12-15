package si.ashine.booking.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import si.ashine.booking.domain.AdminInvite;

public interface AdminInviteRepository extends JpaRepository<AdminInvite, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select invite from AdminInvite invite where invite.tokenHash = :tokenHash")
    Optional<AdminInvite> findByTokenHash(@Param("tokenHash") String tokenHash);
}
