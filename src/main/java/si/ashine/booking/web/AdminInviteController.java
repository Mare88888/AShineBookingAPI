package si.ashine.booking.web;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import si.ashine.booking.admin.AdminAuthService;

@RestController
@RequestMapping("/api/admin/invites")
public class AdminInviteController {

    private final AdminAuthService auth;

    public AdminInviteController(AdminAuthService auth) {
        this.auth = auth;
    }

    @PostMapping
    public InviteCreatedResponse create(HttpServletRequest request) {
        String email = (String) request.getAttribute(JwtAuthInterceptor.ADMIN_EMAIL_ATTR);
        var created = auth.createInvite(email);
        return new InviteCreatedResponse(created.token(), created.expiresAt());
    }
}
