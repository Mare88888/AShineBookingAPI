package si.ashine.booking.retention;

import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@Profile("!test")
@ConditionalOnProperty(prefix = "app.retention", name = "enabled", havingValue = "true", matchIfMissing = true)
public class AppointmentRetentionJob {

    private static final Logger log = LoggerFactory.getLogger(AppointmentRetentionJob.class);

    private final AppointmentRetentionService retention;

    public AppointmentRetentionJob(AppointmentRetentionService retention) {
        this.retention = retention;
    }

    /** 03:15 Maribor local time. A missed night is caught the next time the API is up. */
    @Scheduled(cron = "${app.retention.cron:0 15 3 * * *}", zone = "Europe/Ljubljana")
    public void deleteExpired() {
        int deleted = retention.deleteExpired(Instant.now());
        if (deleted > 0) {
            log.info("Deleted {} appointment(s) past the 24-month retention", deleted);
        }
    }
}
