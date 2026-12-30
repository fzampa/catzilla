package app.catzilla.api.user.service;

import app.catzilla.api.user.exception.EmailAlreadyRegisteredException;
import app.catzilla.api.user.model.EmailAddresses;
import app.catzilla.api.user.model.User;
import app.catzilla.api.user.model.UserRepository;
import java.time.Clock;
import java.util.Optional;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Finds, creates and changes users. Other features read and change users only through this service. */
@Service
public class UserService {

    private final UserRepository users;
    private final Clock clock;

    UserService(UserRepository users, Clock clock) {
        this.users = users;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public Optional<User> findById(UUID userId) {
        return users.findById(userId);
    }

    /** Finds the user however the email was typed, see {@link EmailAddresses}. */
    @Transactional(readOnly = true)
    public Optional<User> findByEmail(String email) {
        return users.findByEmail(EmailAddresses.normalize(email));
    }

    /** Creates a user whose email isn't verified yet. */
    @Transactional
    public User create(String email, String displayName) {
        String normalizedEmail = EmailAddresses.normalize(email);
        if (users.existsByEmail(normalizedEmail)) {
            throw new EmailAlreadyRegisteredException();
        }
        try {
            return users.saveAndFlush(new User(UUID.randomUUID(), normalizedEmail, displayName, clock.instant()));
        } catch (DataIntegrityViolationException e) {
            // Another registration with the same email won the race.
            throw new EmailAlreadyRegisteredException();
        }
    }

    /** Called once the user has opened a link sent to their current email. */
    @Transactional
    public void markEmailVerified(UUID userId) {
        users.findById(userId).orElseThrow().markEmailVerified();
    }
}
