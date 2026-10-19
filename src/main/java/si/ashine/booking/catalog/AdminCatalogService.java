package si.ashine.booking.catalog;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import si.ashine.booking.availability.UnknownServiceCodeException;
import si.ashine.booking.domain.ServiceOffering;
import si.ashine.booking.repository.ServiceOfferingRepository;

@Service
public class AdminCatalogService {

    private final ServiceOfferingRepository services;

    public AdminCatalogService(ServiceOfferingRepository services) {
        this.services = services;
    }

    @Transactional(readOnly = true)
    public List<ServiceOffering> list() {
        return services.findAllByOrderByIdAsc();
    }

    @Transactional
    public ServiceOffering updateDuration(String code, int durationMinutes) {
        ServiceOffering offering = services.findByCode(code)
                .orElseThrow(() -> new UnknownServiceCodeException(code));
        offering.setDurationMinutes(durationMinutes);
        return services.save(offering);
    }
}
