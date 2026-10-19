package si.ashine.booking.settings;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import si.ashine.booking.domain.CalendarSettings;
import si.ashine.booking.repository.CalendarSettingsRepository;

@Service
public class CalendarSettingsService {

    static final int SINGLETON_ID = 1;

    private final CalendarSettingsRepository settings;

    public CalendarSettingsService(CalendarSettingsRepository settings) {
        this.settings = settings;
    }

    @Transactional(readOnly = true)
    public int bufferMinutes() {
        return get().getBufferMinutes();
    }

    @Transactional(readOnly = true)
    public CalendarSettings get() {
        return settings.findById(SINGLETON_ID)
                .orElseThrow(() -> new IllegalStateException("calendar_settings row is missing"));
    }

    @Transactional
    public CalendarSettings updateBufferMinutes(int bufferMinutes) {
        CalendarSettings row = get();
        row.setBufferMinutes(bufferMinutes);
        return settings.save(row);
    }
}
