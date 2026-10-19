package si.ashine.booking.web;

import si.ashine.booking.domain.CalendarSettings;

public record CalendarSettingsResponse(int bufferMinutes) {

    public static CalendarSettingsResponse from(CalendarSettings settings) {
        return new CalendarSettingsResponse(settings.getBufferMinutes());
    }
}
