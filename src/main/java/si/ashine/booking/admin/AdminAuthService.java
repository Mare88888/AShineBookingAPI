package si.ashine.booking.admin;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import si.ashine.booking.domain.AdminInvite;
import si.ashine.booking.domain.AdminUser;
import si.ashine.booking.repository.AdminInviteRepository;
import si.ashine.booking.repository.AdminUserRepository;

@Service
public class AdminAuthService {

    static final Duration INVITE_TTL = Duration.ofDays(7);

    private final AdminUserRepository admins;
    private final AdminInviteRepository invites;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final EntityManager entityManager;
    private final SecureRandom random = new SecureRandom();

    public AdminAuthService(
            AdminUserRepository admins,
            AdminInviteRepository invites,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            EntityManager entityManager
    ) {
        this.admins = admins;
        this.invites = invites;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.entityManager = entityManager;
    }

    public LoginResult login(String email, String password) {
        AdminUser admin = admins.findByEmailIgnoreCase(normalizeEmail(email))
                .orElseThrow(InvalidLoginException::new);
        if (!passwordEncoder.matches(password, admin.getPasswordHash())) {
            throw new InvalidLoginException();
        }
        return loginResult(admin);
    }

    @Transactional(readOnly = true)
    public boolean needsSetup() {
        return admins.count() == 0;
    }

    @Transactional
    public LoginResult registerFirstAdmin(String email, String password) {
        entityManager.createNativeQuery("LOCK TABLE admin_users IN EXCLUSIVE MODE").executeUpdate();
        if (admins.count() > 0) {
            throw new SetupClosedException();
        }
        return loginResult(createAdmin(email, password));
    }

    @Transactional
    public CreatedInvite createInvite(String creatorEmail) {
        AdminUser creator = admins.findByEmailIgnoreCase(normalizeEmail(creatorEmail))
                .orElseThrow(UnauthorizedException::new);
        String token = newToken();
        Instant now = Instant.now();
        AdminInvite invite = new AdminInvite();
        invite.setTokenHash(hashToken(token));
        invite.setCreatedBy(creator.getId());
        invite.setCreatedAt(now);
        invite.setExpiresAt(now.plus(INVITE_TTL));
        invites.save(invite);
        return new CreatedInvite(token, invite.getExpiresAt());
    }

    @Transactional
    public Instant previewInvite(String rawToken) {
        return requireUsable(rawToken).getExpiresAt();
    }

    @Transactional
    public LoginResult acceptInvite(String rawToken, String email, String password) {
        AdminInvite invite = requireUsable(rawToken);
        AdminUser admin = createAdmin(email, password);
        invite.setUsedAt(Instant.now());
        invites.save(invite);
        return loginResult(admin);
    }

    private AdminInvite requireUsable(String rawToken) {
        AdminInvite invite = invites.findByTokenHash(hashToken(rawToken))
                .orElseThrow(() -> new InvalidInviteException("This invite link is not valid"));
        if (invite.getUsedAt() != null) {
            throw new InvalidInviteException("This invite link has already been used");
        }
        if (!invite.getExpiresAt().isAfter(Instant.now())) {
            throw new InvalidInviteException("This invite link has expired");
        }
        return invite;
    }

    private AdminUser createAdmin(String email, String password) {
        String normalized = normalizeEmail(email);
        if (admins.findByEmailIgnoreCase(normalized).isPresent()) {
            throw new EmailTakenException();
        }
        AdminUser admin = new AdminUser();
        admin.setEmail(normalized);
        admin.setPasswordHash(passwordEncoder.encode(password));
        return admins.save(admin);
    }

    private LoginResult loginResult(AdminUser admin) {
        return new LoginResult(jwtService.createToken(admin.getEmail()), jwtService.expirationSeconds());
    }

    private String newToken() {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    static String hashToken(String rawToken) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest((rawToken == null ? "" : rawToken).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private static String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    public record LoginResult(String token, long expiresInSeconds) {
    }

    public record CreatedInvite(String token, Instant expiresAt) {
    }
}
