package si.ashine.booking.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import si.ashine.booking.domain.ServiceOffering;

public interface ServiceOfferingRepository extends JpaRepository<ServiceOffering, Long> {

    Optional<ServiceOffering> findByCode(String code);

    List<ServiceOffering> findByActiveTrueOrderByIdAsc();

    List<ServiceOffering> findAllByOrderByIdAsc();
}
