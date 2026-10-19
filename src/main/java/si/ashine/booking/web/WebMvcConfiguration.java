package si.ashine.booking.web;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfiguration implements WebMvcConfigurer {

    private final BookingRateLimitInterceptor bookingRateLimitInterceptor;

    public WebMvcConfiguration(BookingRateLimitInterceptor bookingRateLimitInterceptor) {
        this.bookingRateLimitInterceptor = bookingRateLimitInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(bookingRateLimitInterceptor)
                .addPathPatterns("/api/public/bookings");
    }
}
