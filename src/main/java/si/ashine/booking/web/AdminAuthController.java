package si.ashine.booking.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import si.ashine.booking.admin.AdminAuthService;

@RestController
@RequestMapping("/api/admin/auth")
public class AdminAuthController {

    private final AdminAuthService auth;

    public AdminAuthController(AdminAuthService auth) {
        this.auth = auth;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        var result = auth.login(request.email(), request.password());
        return new LoginResponse(result.token(), "Bearer", result.expiresInSeconds());
    }

    @GetMapping("/setup")
    public SetupStatusResponse setupStatus() {
        return new SetupStatusResponse(auth.needsSetup());
    }

    @PostMapping("/setup")
    public LoginResponse setup(@Valid @RequestBody RegisterRequest request) {
        var result = auth.registerFirstAdmin(request.email(), request.password());
        return new LoginResponse(result.token(), "Bearer", result.expiresInSeconds());
    }

    @GetMapping("/invites/{token}")
    public InvitePreviewResponse previewInvite(@PathVariable String token) {
        return new InvitePreviewResponse(auth.previewInvite(token));
    }

    @PostMapping("/invites/{token}")
    public LoginResponse acceptInvite(@PathVariable String token, @Valid @RequestBody RegisterRequest request) {
        var result = auth.acceptInvite(token, request.email(), request.password());
        return new LoginResponse(result.token(), "Bearer", result.expiresInSeconds());
    }
}
