package workshop.examples;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import workshop.support.MutableClock;

/**
 * EXAMPLE 1 - test doubles written BY HAND, without any library.
 *
 * PasswordResetService talks to a user database, a token store, a random generator, an e-mail server and the clock.
 * In a unit test we want none of those for real: they are slow, random, have side effects, or are not there at all.
 * So we replace each of them with a TEST DOUBLE - an object that implements the same interface, written for the test.
 *
 * The five kinds of test doubles (names from Gerard Meszaros, "xUnit Test Patterns"):
 *
 *   DUMMY  - passed in only to fill a parameter; never actually used.
 *   STUB   - returns canned answers that we choose  -> controls the INPUTS the code gets from dependencies.
 *   SPY    - a stub that also RECORDS how it was called; the test checks the recording afterwards.
 *   MOCK   - pre-programmed with EXPECTED calls, fails if they don't happen (usually created with a library, see Example 2).
 *   FAKE   - a working, simplified implementation (in-memory database, a clock you can move).
 *
 * Nothing here is magic: every double below is 3-10 lines of plain code. Libraries like Mockito (Example 2) only save typing.
 *
 * Run only this class:   ./gradlew test --tests "*Example1*"
 */
class Example1_HandWrittenDoublesTest {

    // ------------------------------------------------------------------------------------------------------------
    // The doubles. Normally they'd live in their own files; here they are nested classes so everything is in one place.
    // ------------------------------------------------------------------------------------------------------------

    /** STUB: always answers with the user we gave it (or with nobody). */
    static class StubUserRepository implements UserRepository {
        private final User user;

        StubUserRepository(User userToReturn) {
            this.user = userToReturn;
        }

        @Override
        public Optional<User> findByEmail(String email) {
            return Optional.ofNullable(user).filter(u -> u.email().equals(email));
        }
    }

    /** STUB: "random" codes that are known in advance - so the test can predict the e-mail body. */
    static class FixedTokenGenerator implements TokenGenerator {
        private final String code;

        FixedTokenGenerator(String code) {
            this.code = code;
        }

        @Override
        public String newCode() {
            return code;
        }
    }

    /** SPY: does not send anything, just remembers every e-mail so the test can look at them afterwards. */
    static class SpyEmailSender implements EmailSender {
        record SentEmail(String to, String subject, String body) {}

        final List<SentEmail> sent = new ArrayList<>();

        @Override
        public void send(String to, String subject, String body) {
            sent.add(new SentEmail(to, subject, body));
        }
    }

    /** FAKE: a real, working token store - just in memory instead of in a database. */
    static class InMemoryResetTokenStore implements ResetTokenStore {
        final Map<String, ResetToken> byCode = new HashMap<>();

        @Override
        public void save(ResetToken token) {
            byCode.put(token.code(), token);
        }

        @Override
        public Optional<ResetToken> findByCode(String code) {
            return Optional.ofNullable(byCode.get(code));
        }
    }

    /** DUMMY: must be passed to the constructor, but the scenario never uses it. Fails loudly if it is used after all. */
    static class DummyEmailSender implements EmailSender {
        @Override
        public void send(String to, String subject, String body) {
            throw new AssertionError("e-mail sender should not be used in this test");
        }
    }

    // ------------------------------------------------------------------------------------------------------------
    // The tests.
    // ------------------------------------------------------------------------------------------------------------

    static final User ALICE = new User("u-1", "alice@example.com", "Alice");

    // A STUB for time: the JDK has one built in. Clock.fixed() always returns the same instant -> repeatable tests.
    static final Clock TEN_O_CLOCK = Clock.fixed(Instant.parse("2026-01-15T10:00:00Z"), ZoneOffset.UTC);

    @Test
    void requestingAResetEmailsTheCodeToTheUser() {
        // Arrange: build the object under test from doubles. We control every input it can receive.
        SpyEmailSender email = new SpyEmailSender();
        PasswordResetService service = new PasswordResetService(
                new StubUserRepository(ALICE),
                new InMemoryResetTokenStore(),
                new FixedTokenGenerator("ABC123"),
                email,
                TEN_O_CLOCK);

        // Act
        service.requestReset("alice@example.com");

        // Assert: requestReset returns nothing - its effect is the e-mail. The spy recorded it, so we can check it.
        assertEquals(
                List.of(new SpyEmailSender.SentEmail(
                        "alice@example.com",
                        "Password reset",
                        "Hi Alice, your reset code is ABC123. It is valid for 30 minutes.")),
                email.sent);
    }

    @Test
    void requestingAResetSavesATokenThatExpiresIn30Minutes() {
        InMemoryResetTokenStore tokens = new InMemoryResetTokenStore();
        PasswordResetService service = new PasswordResetService(
                new StubUserRepository(ALICE), tokens, new FixedTokenGenerator("ABC123"), new SpyEmailSender(), TEN_O_CLOCK);

        service.requestReset("alice@example.com");

        // Thanks to the fixed clock we know EXACTLY what the expiry time must be.
        assertEquals(
                new ResetToken("ABC123", "u-1", Instant.parse("2026-01-15T10:30:00Z")),
                tokens.findByCode("ABC123").orElseThrow());
    }

    @Test
    void unknownEmailSendsNothingAndSavesNothing() {
        SpyEmailSender email = new SpyEmailSender();
        InMemoryResetTokenStore tokens = new InMemoryResetTokenStore();
        PasswordResetService service = new PasswordResetService(
                new StubUserRepository(null), tokens, new FixedTokenGenerator("ABC123"), email, TEN_O_CLOCK);

        service.requestReset("mallory@example.com");

        // Checking that something did NOT happen is just as important as checking that it did.
        assertEquals(List.of(), email.sent);
        assertTrue(tokens.byCode.isEmpty());
    }

    @Test
    void blankEmailIsRejected() {
        // Nothing is reached before the validation fails, so all collaborators are dummies here.
        PasswordResetService service = new PasswordResetService(null, null, null, new DummyEmailSender(), TEN_O_CLOCK);

        assertThrows(IllegalArgumentException.class, () -> service.requestReset("  "));
    }

    // A FAKE clock lets time pass inside a test - see workshop/support/MutableClock.java.
    // The fake token store is real enough that requestReset() and isCodeValid() work together, like in production.
    @Test
    void codeIsValidJustBeforeExpiryAndInvalidExactlyAtExpiry() {
        MutableClock clock = MutableClock.at("2026-01-15T10:00:00Z");
        PasswordResetService service = new PasswordResetService(
                new StubUserRepository(ALICE),
                new InMemoryResetTokenStore(),
                new FixedTokenGenerator("ABC123"),
                new SpyEmailSender(),
                clock);
        service.requestReset("alice@example.com");

        clock.advance(Duration.ofMinutes(30).minusSeconds(1)); // 10:29:59 - boundary value analysis is back!
        assertTrue(service.isCodeValid("ABC123"));

        clock.advance(Duration.ofSeconds(1)); // 10:30:00 - "now is BEFORE expiry" is no longer true
        assertFalse(service.isCodeValid("ABC123"));
    }
}
