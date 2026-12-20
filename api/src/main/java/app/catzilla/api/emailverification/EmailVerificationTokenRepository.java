package app.catzilla.api.emailverification;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

interface EmailVerificationTokenRepository extends JpaRepository<EmailVerificationToken, UUID> {

    /** Locks the row so two concurrent confirmations of the same link are handled one after the other. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<EmailVerificationToken> findByTokenHash(String tokenHash);
}
