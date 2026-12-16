package workshop.examples;

import java.time.Clock;
import java.time.Duration;
import java.util.Optional;

/**
 * The class used in all EXAMPLES. It has no bugs (as far as we know).
 *
 * Specification
 *   requestReset(email)
 *     - email null or blank                -> IllegalArgumentException, nothing else happens
 *     - no user with that email            -> nothing happens (no token, no e-mail - we do not reveal who has an account)
 *     - otherwise: generate a new code, save a ResetToken(code, userId, now + 30 minutes)
 *       and e-mail the user:  to = user's email, subject = "Password reset",
 *                             body = "Hi <name>, your reset code is <code>. It is valid for 30 minutes."
 *
 *   isCodeValid(code)
 *     - true if a token with that code exists and now is BEFORE its expiry time, false otherwise
 *
 * Notice that every dependency comes in through the constructor ("dependency injection").
 * That is what makes the class testable: a test can pass in anything that implements the interfaces.
 * Even the current time comes in, as a java.time.Clock - the class never calls Instant.now() on its own.
 */
public class PasswordResetService {

    static final Duration VALIDITY = Duration.ofMinutes(30);

    private final UserRepository users;
    private final ResetTokenStore tokens;
    private final TokenGenerator generator;
    private final EmailSender email;
    private final Clock clock;

    public PasswordResetService(
            UserRepository users, ResetTokenStore tokens, TokenGenerator generator, EmailSender email, Clock clock) {
        this.users = users;
        this.tokens = tokens;
        this.generator = generator;
        this.email = email;
        this.clock = clock;
    }

    public void requestReset(String emailAddress) {
        if (emailAddress == null || emailAddress.isBlank()) {
            throw new IllegalArgumentException("email must not be blank");
        }
        Optional<User> user = users.findByEmail(emailAddress);
        if (user.isEmpty()) {
            return;
        }
        String code = generator.newCode();
        tokens.save(new ResetToken(code, user.get().id(), clock.instant().plus(VALIDITY)));
        email.send(
                user.get().email(),
                "Password reset",
                "Hi " + user.get().name() + ", your reset code is " + code + ". It is valid for 30 minutes.");
    }

    public boolean isCodeValid(String code) {
        return tokens.findByCode(code)
                .map(token -> clock.instant().isBefore(token.expiresAt()))
                .orElse(false);
    }
}
