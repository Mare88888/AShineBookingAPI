package si.ashine.booking.web;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import si.ashine.booking.catalog.PublicCatalogService;

@RestController
@RequestMapping("/api/public/services")
public class PublicServicesController {

    private final PublicCatalogService catalog;

    public PublicServicesController(PublicCatalogService catalog) {
        this.catalog = catalog;
    }

    @GetMapping
    public List<PublicServiceResponse> list() {
        return catalog.listActive().stream()
                .map(offering -> new PublicServiceResponse(
                        offering.getCode(),
                        offering.getNameSl(),
                        offering.getNameEn(),
                        offering.getDurationMinutes()
                ))
                .toList();
    }
}
