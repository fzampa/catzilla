package app.catzilla.api.auth.emailverification.service;

import static app.catzilla.api.shared.security.OpaqueTokens.hash;

import app.catzilla.api.auth.emailverification.exception.InvalidVerificationLinkException;
import app.catzilla.api.auth.emailverification.model.EmailVerificationToken;
import app.catzilla.api.auth.emailverification.model.EmailVerificationTokenRepository;
import app.catzilla.api.shared.security.OpaqueTokens;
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

/** Creates verification links for new accounts and confirms them. */
@Service
@EnableConfigurationProperties(EmailVerificationProperties.class)
public class EmailVerificationService {

    private final EmailVerificationTokenRepository tokens;
    private final UserService users;
    private final VerificationLinkSender sender;
    private final ApplicationEventPublisher events;
    private final EmailVerificationProperties properties;
    private final Clock clock;

    EmailVerificationService(
            EmailVerificationTokenRepository tokens,
            UserService users,
            VerificationLinkSender sender,
            ApplicationEventPublisher events,
            EmailVerificationProperties properties,
            Clock clock) {
        this.tokens = tokens;
        this.users = users;
        this.sender = sender;
        this.events = events;
        this.properties = properties;
        this.clock = clock;
    }

    /** Creates a link for the user's current email. It is sent after the surrounding transaction commits. */
    @Transactional
    public void createLinkFor(User user) {
        String raw = OpaqueTokens.generate();
        Instant now = clock.instant();
        tokens.save(new EmailVerificationToken(
                user.getId(), user.getEmail(), hash(raw), now, now.plus(properties.tokenTtl())));
        events.publishEvent(new VerificationLinkCreated(user.getEmail(), user.getDisplayName(), linkFor(raw)));
    }

    /**
     * Marks the user's email as verified. Confirming a link again after it worked succeeds too, so a second click
     * doesn't show an error.
     */
    @Transactional
    public void verify(String rawToken) {
        Instant now = clock.instant();
        EmailVerificationToken token =
                tokens.findByTokenHash(hash(rawToken)).orElseThrow(InvalidVerificationLinkException::new);
        User user = users.findById(token.userId()).orElseThrow(InvalidVerificationLinkException::new);
        if (!user.getEmail().equals(token.email())) {
            throw new InvalidVerificationLinkException();
        }
        if (token.wasUsed()) {
            if (user.isEmailVerified()) {
                return;
            }
            throw new InvalidVerificationLinkException();
        }
        if (token.isExpired(now)) {
            throw new InvalidVerificationLinkException();
        }
        token.markUsed(now);
        users.markEmailVerified(user.getId());
    }

    @TransactionalEventListener
    void sendAfterCommit(VerificationLinkCreated created) {
        sender.send(created.email(), created.displayName(), created.link());
    }

    private URI linkFor(String rawToken) {
        return UriComponentsBuilder.fromUri(properties.appBaseUrl())
                .path("/verify-email")
                .queryParam("token", rawToken)
                .build()
                .toUri();
    }
}
