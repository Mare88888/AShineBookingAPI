package si.ashine.booking.admin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import si.ashine.booking.domain.AdminInvite;
import si.ashine.booking.domain.AdminUser;
import si.ashine.booking.repository.AdminInviteRepository;
import si.ashine.booking.repository.AdminUserRepository;

@ExtendWith(MockitoExtension.class)
class AdminAuthServiceTest {

    @Mock
    private AdminUserRepository admins;

    @Mock
    private AdminInviteRepository invites;

    @Mock
    private JwtService jwtService;

    @Mock
    private EntityManager entityManager;

    @Mock
    private Query lockQuery;

    private AdminAuthService auth;

    @BeforeEach
    void setUp() {
        auth = new AdminAuthService(admins, invites, new BCryptPasswordEncoder(), jwtService, entityManager);
    }

    @Test
    void firstRegistrationCreatesTheOnlyAdminAndSignsThemIn() {
        when(entityManager.createNativeQuery(anyString())).thenReturn(lockQuery);
        when(admins.count()).thenReturn(0L);
        when(admins.findByEmailIgnoreCase("owner@ashine.si")).thenReturn(Optional.empty());
        when(admins.save(any(AdminUser.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(jwtService.createToken("owner@ashine.si")).thenReturn("jwt");
        when(jwtService.expirationSeconds()).thenReturn(3600L);

        AdminAuthService.LoginResult result = auth.registerFirstAdmin(" Owner@Ashine.si ", "password1");

        assertEquals("jwt", result.token());
        ArgumentCaptor<AdminUser> saved = ArgumentCaptor.forClass(AdminUser.class);
        verify(admins).save(saved.capture());
        assertEquals("owner@ashine.si", saved.getValue().getEmail());
        assertTrue(saved.getValue().getPasswordHash().startsWith("$2"));
    }

    @Test
    void registrationClosesOnceAnAdminExists() {
        when(entityManager.createNativeQuery(anyString())).thenReturn(lockQuery);
        when(admins.count()).thenReturn(1L);

        assertThrows(SetupClosedException.class, () -> auth.registerFirstAdmin("owner@ashine.si", "password1"));
        verify(admins, never()).save(any());
    }

    @Test
    void inviteCanBeAcceptedOnce() {
        AdminUser owner = admin("owner@ashine.si");
        when(admins.findByEmailIgnoreCase("owner@ashine.si")).thenReturn(Optional.of(owner));
        when(invites.save(any(AdminInvite.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(jwtService.createToken("new@ashine.si")).thenReturn("jwt");
        when(jwtService.expirationSeconds()).thenReturn(3600L);
        when(admins.findByEmailIgnoreCase("new@ashine.si")).thenReturn(Optional.empty());
        when(admins.save(any(AdminUser.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AdminAuthService.CreatedInvite created = auth.createInvite("owner@ashine.si");
        ArgumentCaptor<AdminInvite> stored = ArgumentCaptor.forClass(AdminInvite.class);
        verify(invites).save(stored.capture());
        AdminInvite invite = stored.getValue();
        when(invites.findByTokenHash(invite.getTokenHash())).thenReturn(Optional.of(invite));

        AdminAuthService.LoginResult result = auth.acceptInvite(created.token(), "new@ashine.si", "password1");

        assertEquals("jwt", result.token());
        assertNotNull(invite.getUsedAt());
        assertTrue(invite.getExpiresAt().isAfter(Instant.now().plus(6, ChronoUnit.DAYS)));
        assertThrows(InvalidInviteException.class, () -> auth.acceptInvite(created.token(), "other@ashine.si", "password1"));
    }

    @Test
    void expiredInviteIsRejected() {
        AdminInvite invite = new AdminInvite();
        invite.setTokenHash(AdminAuthService.hashToken("raw-token"));
        invite.setExpiresAt(Instant.now().minusSeconds(5));
        when(invites.findByTokenHash(invite.getTokenHash())).thenReturn(Optional.of(invite));

        assertThrows(InvalidInviteException.class, () -> auth.previewInvite("raw-token"));
        verify(admins, never()).save(any());
    }

    private static AdminUser admin(String email) {
        AdminUser admin = new AdminUser();
        admin.setEmail(email);
        return admin;
    }
}
