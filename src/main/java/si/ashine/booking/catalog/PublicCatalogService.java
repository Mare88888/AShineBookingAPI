package si.ashine.booking.catalog;

import java.util.List;

import org.springframework.stereotype.Service;

import si.ashine.booking.domain.ServiceOffering;
import si.ashine.booking.repository.ServiceOfferingRepository;

@Service
public class PublicCatalogService {

    private final ServiceOfferingRepository services;

    public PublicCatalogService(ServiceOfferingRepository services) {
        this.services = services;
    }

    public List<ServiceOffering> listActive() {
        return services.findByActiveTrueOrderByIdAsc();
    }
}
