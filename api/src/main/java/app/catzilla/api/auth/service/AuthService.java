package app.catzilla.api.auth.service;

import app.catzilla.api.auth.emailverification.service.EmailVerificationService;
import app.catzilla.api.auth.exception.EmailNotVerifiedException;
import app.catzilla.api.auth.exception.InvalidCredentialsException;
import app.catzilla.api.auth.exception.InvalidRefreshTokenException;
import app.catzilla.api.auth.model.PasswordCredential;
import app.catzilla.api.auth.model.PasswordCredentialRepository;
import app.catzilla.api.auth.service.RefreshTokenService.IssuedRefreshToken;
import app.catzilla.api.shared.security.AccessTokenIssuer;
import app.catzilla.api.shared.security.AccessTokenIssuer.AccessToken;
import app.catzilla.api.user.model.EmailAddresses;
import app.catzilla.api.user.model.User;
import app.catzilla.api.user.service.UserService;
import java.time.Clock;
import java.util.Optional;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Email and password sign-up and sign-in, and the token lifecycle that follows (ADR-004). */
@Service
public class AuthService {

    private final UserService users;
    private final PasswordCredentialRepository credentials;
    private final RefreshTokenService refreshTokens;
    private final AccessTokenIssuer accessTokens;
    private final PasswordEncoder passwordEncoder;
    private final LoginRateLimiter rateLimiter;
    private final EmailVerificationService emailVerification;
    private final Clock clock;

    /**
     * Compared against when the email has no password, so a sign-in for an unknown email takes as long as one with a
     * wrong password and response times don't reveal which emails have accounts.
     */
    private final String timingDummyHash;

    AuthService(
            UserService users,
            PasswordCredentialRepository credentials,
            RefreshTokenService refreshTokens,
            AccessTokenIssuer accessTokens,
            PasswordEncoder passwordEncoder,
            LoginRateLimiter rateLimiter,
            EmailVerificationService emailVerification,
            Clock clock) {
        this.users = users;
        this.credentials = credentials;
        this.refreshTokens = refreshTokens;
        this.accessTokens = accessTokens;
        this.passwordEncoder = passwordEncoder;
        this.rateLimiter = rateLimiter;
        this.emailVerification = emailVerification;
        this.clock = clock;
        this.timingDummyHash = passwordEncoder.encode(UUID.randomUUID().toString());
    }

    /**
     * Creates the account and sends an email verification link. It doesn't sign in: the user signs in once the email is
     * verified.
     */
    @Transactional
    public void register(String email, String password, String displayName) {
        User user = users.create(email, displayName);
        setPassword(user.getId(), password);
        emailVerification.createLinkFor(user);
    }

    /** Sets or replaces the user's password. It doesn't end the user's sessions. */
    @Transactional
    public void setPassword(UUID userId, String password) {
        credentials.save(new PasswordCredential(userId, passwordEncoder.encode(password), clock.instant()));
    }

    @Transactional
    public SignedIn login(String email, String password, String clientIp) {
        String normalizedEmail = EmailAddresses.normalize(email);
        rateLimiter.checkAllowed(normalizedEmail, clientIp);

        Optional<User> user = users.findByEmail(normalizedEmail);
        Optional<PasswordCredential> credential = user.flatMap(found -> credentials.findById(found.getId()));
        String hash = credential.map(PasswordCredential::passwordHash).orElse(timingDummyHash);
        boolean matches = passwordEncoder.matches(password, hash) && credential.isPresent();
        if (!matches || user.isEmpty()) {
            rateLimiter.recordFailure(normalizedEmail, clientIp);
            throw new InvalidCredentialsException();
        }
        rateLimiter.recordSuccess(normalizedEmail);
        if (!user.get().isEmailVerified()) {
            throw new EmailNotVerifiedException();
        }

        if (passwordEncoder.upgradeEncoding(hash)) {
            credential.get().replaceHash(passwordEncoder.encode(password), clock.instant());
        }
        return signIn(user.get().getId());
    }

    @Transactional(noRollbackFor = InvalidRefreshTokenException.class)
    public SignedIn refresh(String rawRefreshToken) {
        RefreshTokenService.Rotation rotation = refreshTokens.rotate(rawRefreshToken);
        return new SignedIn(accessTokens.issue(rotation.userId()), rotation.next());
    }

    @Transactional
    public void logout(String rawRefreshToken) {
        refreshTokens.revokeSession(rawRefreshToken);
    }

    private SignedIn signIn(UUID userId) {
        return new SignedIn(accessTokens.issue(userId), refreshTokens.issueNewSession(userId));
    }

    public record SignedIn(AccessToken accessToken, IssuedRefreshToken refreshToken) {}
}
