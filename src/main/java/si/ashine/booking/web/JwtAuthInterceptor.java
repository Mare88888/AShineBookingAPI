package si.ashine.booking.web;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import si.ashine.booking.admin.JwtService;
import si.ashine.booking.admin.UnauthorizedException;

@Component
public class JwtAuthInterceptor implements HandlerInterceptor {

    public static final String ADMIN_EMAIL_ATTR = "adminEmail";

    private final JwtService jwtService;

    public JwtAuthInterceptor(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (HttpMethod.OPTIONS.matches(request.getMethod())) {
            return true;
        }
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header == null || !header.startsWith("Bearer ")) {
            throw new UnauthorizedException();
        }
        String email = jwtService.parseSubject(header.substring("Bearer ".length()).trim());
        if (email == null || email.isBlank()) {
            throw new UnauthorizedException();
        }
        request.setAttribute(ADMIN_EMAIL_ATTR, email);
        return true;
    }
}
