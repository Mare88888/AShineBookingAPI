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

    /**
     * Day grid for the public date picker. {@code available=false} means the day
     * cannot be selected (Sunday, fully blocked vacation/travel, or no free starts
     * left for this service duration).
     */
    @GetMapping("/days")
    public PublicAvailabilityDaysResponse days(
            @RequestParam @DateTimeFormat(iso = ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = ISO.DATE) LocalDate to,
            @RequestParam String serviceCode
    ) {
        String code = serviceCode.trim();
        return new PublicAvailabilityDaysResponse(
                code,
                from.toString(),
                to.toString(),
                availability.findDays(from, to, code)
        );
    }
}
