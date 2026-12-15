package si.ashine.booking.web;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfiguration implements WebMvcConfigurer {

    private final BookingRateLimitInterceptor bookingRateLimitInterceptor;
    private final JwtAuthInterceptor jwtAuthInterceptor;

    public WebMvcConfiguration(
            BookingRateLimitInterceptor bookingRateLimitInterceptor,
            JwtAuthInterceptor jwtAuthInterceptor
    ) {
        this.bookingRateLimitInterceptor = bookingRateLimitInterceptor;
        this.jwtAuthInterceptor = jwtAuthInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(bookingRateLimitInterceptor)
                .addPathPatterns("/api/public/bookings");
        registry.addInterceptor(jwtAuthInterceptor)
                .addPathPatterns("/api/admin/**")
                .excludePathPatterns(
                        "/api/admin/auth/login",
                        "/api/admin/auth/setup",
                        "/api/admin/auth/invites/*"
                );
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOriginPatterns(
                        "https://ashine.si",
                        "https://www.ashine.si",
                        "https://admin.ashine.si",
                        "http://localhost:*",
                        "http://127.0.0.1:*"
                )
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }
}
