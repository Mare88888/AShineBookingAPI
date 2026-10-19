package si.ashine.booking.admin;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import si.ashine.booking.domain.AdminUser;
import si.ashine.booking.repository.AdminUserRepository;

@Component
public class AdminUserSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminUserSeeder.class);

    private final AdminProperties properties;
    private final AdminUserRepository admins;
    private final PasswordEncoder passwordEncoder;

    public AdminUserSeeder(
            AdminProperties properties,
            AdminUserRepository admins,
            PasswordEncoder passwordEncoder
    ) {
        this.properties = properties;
        this.admins = admins;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!properties.isSeedConfigured()) {
            log.warn("ADMIN_EMAIL or ADMIN_PASSWORD is not set; skipping admin seed");
            return;
        }
        String email = properties.getEmail().toLowerCase();
        if (admins.findByEmailIgnoreCase(email).isPresent()) {
            log.info("Admin user already exists for {}", email);
            return;
        }
        AdminUser admin = new AdminUser();
        admin.setEmail(email);
        admin.setPasswordHash(passwordEncoder.encode(properties.getPassword()));
        admins.save(admin);
        log.info("Seeded admin user {}", email);
    }
}
