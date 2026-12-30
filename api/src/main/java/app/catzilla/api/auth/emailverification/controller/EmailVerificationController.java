package app.catzilla.api.auth.emailverification.controller;

import app.catzilla.api.auth.emailverification.service.EmailVerificationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Confirms an email verification link. Public: the person may open the link signed out or on another device. */
@RestController
@RequestMapping("/v1/auth")
class EmailVerificationController {

    private final EmailVerificationService verification;

    EmailVerificationController(EmailVerificationService verification) {
        this.verification = verification;
    }

    /** 204 when the email is verified; 400 when the link is invalid, expired or already used. */
    @PostMapping("/verify-email")
    ResponseEntity<Void> verifyEmail(@Valid @RequestBody VerifyEmailRequest body) {
        verification.verify(body.token());
        return ResponseEntity.noContent().build();
    }
}
