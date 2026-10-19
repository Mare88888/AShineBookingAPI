package si.ashine.booking.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import si.ashine.booking.settings.CalendarSettingsService;

@RestController
@RequestMapping("/api/admin/settings")
public class AdminSettingsController {

    private final CalendarSettingsService calendarSettings;

    public AdminSettingsController(CalendarSettingsService calendarSettings) {
        this.calendarSettings = calendarSettings;
    }

    @GetMapping
    public CalendarSettingsResponse get() {
        return CalendarSettingsResponse.from(calendarSettings.get());
    }

    @PatchMapping
    public CalendarSettingsResponse update(@Valid @RequestBody PatchCalendarSettingsRequest request) {
        return CalendarSettingsResponse.from(calendarSettings.updateBufferMinutes(request.bufferMinutes()));
    }
}
