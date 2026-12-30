package app.catzilla.api.auth.passwordreset.service;

import static app.catzilla.api.shared.security.OpaqueTokens.hash;

import app.catzilla.api.auth.passwordreset.exception.InvalidPasswordResetLinkException;
import app.catzilla.api.auth.passwordreset.model.PasswordResetToken;
import app.catzilla.api.auth.passwordreset.model.PasswordResetTokenRepository;
import app.catzilla.api.auth.service.AuthService;
import app.catzilla.api.auth.service.LoginRateLimiter;
import app.catzilla.api.auth.service.RefreshTokenService;
import app.catzilla.api.shared.security.OpaqueTokens;
import app.catzilla.api.user.model.EmailAddresses;
import app.catzilla.api.user.model.User;
import app.catzilla.api.user.service.UserService;
import java.net.URI;
import java.time.Clock;
import java.time.Instant;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.util.UriComponentsBuilder;

/** Creates password reset links and changes the password of whoever opens one. */
@Service
@EnableConfigurationProperties(PasswordResetProperties.class)
public class PasswordResetService {

    private final PasswordResetTokenRepository tokens;
    private final UserService users;
    private final AuthService auth;
    private final RefreshTokenService refreshTokens;
    private final PasswordResetRateLimiter requestLimiter;
    private final LoginRateLimiter loginLimiter;
    private final PasswordResetLinkSender sender;
    private final ApplicationEventPublisher events;
    private final PasswordResetProperties properties;
    private final Clock clock;

    PasswordResetService(
            PasswordResetTokenRepository tokens,
            UserService users,
            AuthService auth,
            RefreshTokenService refreshTokens,
            PasswordResetRateLimiter requestLimiter,
            LoginRateLimiter loginLimiter,
            PasswordResetLinkSender sender,
            ApplicationEventPublisher events,
            PasswordResetProperties properties,
            Clock clock) {
        this.tokens = tokens;
        this.users = users;
        this.auth = auth;
        this.refreshTokens = refreshTokens;
        this.requestLimiter = requestLimiter;
        this.loginLimiter = loginLimiter;
        this.sender = sender;
        this.events = events;
        this.properties = properties;
        this.clock = clock;
    }

    /**
     * Sends a link if the email has an account, replacing any earlier link. The caller isn't told whether it does. The
     * link is sent after the transaction commits.
     */
    @Transactional
    public void requestLink(String email, String clientIp) {
        String normalizedEmail = EmailAddresses.normalize(email);
        requestLimiter.recordRequest(normalizedEmail, clientIp);
        users.findByEmail(normalizedEmail).ifPresent(this::createLinkFor);
    }

    /**
     * Sets the new password and ends all of the user's sessions, in case someone else knew the old one. The link was
     * sent to the user's email, so using it verifies the email as well.
     */
    @Transactional
    public void resetPassword(String rawToken, String newPassword) {
        Instant now = clock.instant();
        PasswordResetToken token =
                tokens.findByTokenHash(hash(rawToken)).orElseThrow(InvalidPasswordResetLinkException::new);
        User user = users.findById(token.userId()).orElseThrow(InvalidPasswordResetLinkException::new);
        if (token.isExpired(now) || !user.getEmail().equals(token.email())) {
            throw new InvalidPasswordResetLinkException();
        }
        users.markEmailVerified(user.getId());
        auth.setPassword(user.getId(), newPassword);
        refreshTokens.revokeAllSessions(user.getId());
        tokens.deleteAllForUser(user.getId());
        // Wrong guesses before the reset shouldn't block the first sign-in after it.
        loginLimiter.recordSuccess(user.getEmail());
    }

    @TransactionalEventListener
    void sendAfterCommit(PasswordResetLinkCreated created) {
        sender.send(created.email(), created.displayName(), created.link());
    }

    private void createLinkFor(User user) {
        String raw = OpaqueTokens.generate();
        Instant now = clock.instant();
        tokens.deleteAllForUser(user.getId());
        tokens.save(
                new PasswordResetToken(user.getId(), user.getEmail(), hash(raw), now, now.plus(properties.tokenTtl())));
        events.publishEvent(new PasswordResetLinkCreated(user.getEmail(), user.getDisplayName(), linkFor(raw)));
    }

    private URI linkFor(String rawToken) {
        return UriComponentsBuilder.fromUri(properties.appBaseUrl())
                .path("/reset-password")
                .queryParam("token", rawToken)
                .build()
                .toUri();
    }
}
