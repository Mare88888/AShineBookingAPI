package si.ashine.booking.availability;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AvailabilityConfiguration {

    @Bean
    AvailabilityCalculator availabilityCalculator() {
        return new AvailabilityCalculator();
    }
}
