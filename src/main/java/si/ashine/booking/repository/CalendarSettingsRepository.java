package si.ashine.booking.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import si.ashine.booking.domain.CalendarSettings;

public interface CalendarSettingsRepository extends JpaRepository<CalendarSettings, Integer> {
}
