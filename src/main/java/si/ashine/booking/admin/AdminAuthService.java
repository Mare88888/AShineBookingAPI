package si.ashine.booking.admin;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import si.ashine.booking.domain.AdminUser;
import si.ashine.booking.repository.AdminUserRepository;

@Service
public class AdminAuthService {

    private final AdminUserRepository admins;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AdminAuthService(
            AdminUserRepository admins,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.admins = admins;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public LoginResult login(String email, String password) {
        AdminUser admin = admins.findByEmailIgnoreCase(email.trim())
                .orElseThrow(InvalidLoginException::new);
        if (!passwordEncoder.matches(password, admin.getPasswordHash())) {
            throw new InvalidLoginException();
        }
        return new LoginResult(jwtService.createToken(admin.getEmail()), jwtService.expirationSeconds());
    }

    public record LoginResult(String token, long expiresInSeconds) {
    }
}
