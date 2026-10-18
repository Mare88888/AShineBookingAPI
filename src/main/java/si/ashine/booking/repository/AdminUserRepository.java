package si.ashine.booking.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import si.ashine.booking.domain.AdminUser;

public interface AdminUserRepository extends JpaRepository<AdminUser, Long> {

    Optional<AdminUser> findByEmailIgnoreCase(String email);
}
