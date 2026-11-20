package si.ashine.booking.reminders;

import java.time.Instant;
import java.time.LocalDate;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import si.ashine.booking.mail.ReminderDay;

@Component
@Profile("!test")
@ConditionalOnProperty(prefix = "app.reminders", name = "enabled", havingValue = "true", matchIfMissing = true)
public class AppointmentReminderJob {

    private static final Logger log = LoggerFactory.getLogger(AppointmentReminderJob.class);

    private final AppointmentReminderService reminders;

    public AppointmentReminderJob(AppointmentReminderService reminders) {
        this.reminders = reminders;
    }

    /** 12:00 Maribor local time. Slovenia's zone id is Europe/Ljubljana. */
    @Scheduled(cron = "${app.reminders.day-before-cron:0 0 12 * * *}", zone = "Europe/Ljubljana")
    public void dayBefore() {
        int sent = reminders.sendFor(
                LocalDate.now(AppointmentReminderService.ZONE).plusDays(1),
                ReminderDay.DAY_BEFORE,
                Instant.now()
        );
        if (sent > 0) {
            log.info("Sent {} day-before reminder(s)", sent);
        }
    }
}
