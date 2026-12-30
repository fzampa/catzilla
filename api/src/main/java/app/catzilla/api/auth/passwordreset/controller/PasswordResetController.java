package app.catzilla.api.auth.passwordreset.controller;

import app.catzilla.api.auth.passwordreset.service.PasswordResetService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** "Forgot password": ask for a link, then choose a new password with it. Public: the person can't sign in. */
@RestController
@RequestMapping("/v1/auth")
class PasswordResetController {

    private final PasswordResetService passwordReset;

    PasswordResetController(PasswordResetService passwordReset) {
        this.passwordReset = passwordReset;
    }

    /** Always 204, whether or not the email has an account; 429 after too many requests. */
    @PostMapping("/forgot-password")
    ResponseEntity<Void> forgotPassword(@Valid @RequestBody ForgotPasswordRequest body, HttpServletRequest request) {
        passwordReset.requestLink(body.email(), request.getRemoteAddr());
        return ResponseEntity.noContent().build();
    }

    /** 204 when the password is changed; 400 when the link is invalid, expired or already used. Doesn't sign in. */
    @PostMapping("/reset-password")
    ResponseEntity<Void> resetPassword(@Valid @RequestBody ResetPasswordRequest body) {
        passwordReset.resetPassword(body.token(), body.password());
        return ResponseEntity.noContent().build();
    }
}
