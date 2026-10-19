package si.ashine.booking.web;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import si.ashine.booking.catalog.AdminCatalogService;

@RestController
@RequestMapping("/api/admin/services")
public class AdminServicesController {

    private final AdminCatalogService catalog;

    public AdminServicesController(AdminCatalogService catalog) {
        this.catalog = catalog;
    }

    @GetMapping
    public List<AdminServiceResponse> list() {
        return catalog.list().stream()
                .map(AdminServiceResponse::from)
                .toList();
    }

    @PatchMapping("/{code}")
    public AdminServiceResponse updateDuration(
            @PathVariable String code,
            @Valid @RequestBody PatchServiceDurationRequest request
    ) {
        return AdminServiceResponse.from(catalog.updateDuration(code, request.durationMinutes()));
    }
}
