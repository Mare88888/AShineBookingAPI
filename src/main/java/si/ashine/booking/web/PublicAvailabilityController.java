package si.ashine.booking.web;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.DateTimeFormat.ISO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import si.ashine.booking.availability.PublicAvailabilityService;

@RestController
@RequestMapping("/api/public/availability")
public class PublicAvailabilityController {

    private final PublicAvailabilityService availability;

    public PublicAvailabilityController(PublicAvailabilityService availability) {
        this.availability = availability;
    }

    @GetMapping
    public PublicAvailabilityResponse get(
            @RequestParam @DateTimeFormat(iso = ISO.DATE) LocalDate date,
            @RequestParam String serviceCode
    ) {
        String code = serviceCode.trim();
        return new PublicAvailabilityResponse(
                date.toString(),
                code,
                availability.findFreeStarts(date, code)
        );
    }
}
