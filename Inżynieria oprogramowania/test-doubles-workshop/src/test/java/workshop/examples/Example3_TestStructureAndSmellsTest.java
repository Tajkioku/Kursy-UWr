package workshop.examples;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * EXAMPLE 3 - keeping tests with many dependencies readable, and what NOT to do with mocks.
 *
 *  - @Nested groups tests by scenario; each group's @BeforeEach holds the setup shared by that scenario ("Given ...").
 *  - A TEST DATA BUILDER creates objects with sensible defaults; a test only spells out the values it cares about.
 *  - The last group shows a BRITTLE (over-specified) test next to a ROBUST one that checks the same behaviour.
 *
 * Run only this class:   ./gradlew test --tests "*Example3*"
 */
@ExtendWith(MockitoExtension.class)
class Example3_TestStructureAndSmellsTest {

    // --- A test data builder ------------------------------------------------------------------------------------
    // Defaults are valid and boring. Tests override only what matters to them:  aUser().named("Bob").build()

    static UserBuilder aUser() {
        return new UserBuilder();
    }

    static class UserBuilder {
        private String id = "u-1";
        private String email = "alice@example.com";
        private String name = "Alice";

        UserBuilder named(String name) {
            this.name = name;
            return this;
        }

        UserBuilder withEmail(String email) {
            this.email = email;
            return this;
        }

        User build() {
            return new User(id, email, name);
        }
    }

    // Note: User is a VALUE (a record). We never mock values - we just create them. Mock only things with behaviour.

    @Mock UserRepository users;
    @Mock ResetTokenStore tokens;
    @Mock TokenGenerator generator;
    @Mock EmailSender email;

    Clock clock = Clock.fixed(Instant.parse("2026-01-15T10:00:00Z"), ZoneOffset.UTC);
    PasswordResetService service;

    @BeforeEach
    void createService() {
        service = new PasswordResetService(users, tokens, generator, email, clock);
    }

    @Nested
    @DisplayName("given a registered user")
    class GivenARegisteredUser {

        @BeforeEach
        void userExists() {
            when(users.findByEmail("bob@example.com"))
                    .thenReturn(Optional.of(aUser().named("Bob").withEmail("bob@example.com").build()));
            when(generator.newCode()).thenReturn("ABC123");
        }

        @Test
        @DisplayName("the e-mail greets the user by name")
        void emailGreetsTheUserByName() {
            service.requestReset("bob@example.com");

            verify(email).send(eq("bob@example.com"), anyString(), contains("Hi Bob,"));
        }

        @Test
        @DisplayName("a token is stored for that user")
        void tokenIsStored() {
            service.requestReset("bob@example.com");

            verify(tokens).save(new ResetToken("ABC123", "u-1", Instant.parse("2026-01-15T10:30:00Z")));
        }
    }

    @Nested
    @DisplayName("given no such user")
    class GivenNoSuchUser {

        @BeforeEach
        void noUser() {
            when(users.findByEmail(anyString())).thenReturn(Optional.empty());
        }

        @Test
        @DisplayName("nothing is e-mailed")
        void nothingIsEmailed() {
            service.requestReset("nobody@example.com");

            verify(email, never()).send(anyString(), anyString(), anyString());
        }
    }

    @Nested
    @DisplayName("brittle vs. robust")
    class BrittleVsRobust {

        // SMELL: this test passes today, but it is over-specified. It breaks on harmless refactorings:
        //   - verify(users).findByEmail(...)      verifies a call we STUBBED. If the stub was not used, the
        //                                          result would be wrong anyway - so this adds nothing.
        //   - verify(generator, times(1))          cares HOW the code is produced, not WHAT is sent.
        //   - verifyNoMoreInteractions(...)        fails as soon as the class makes any new, harmless call
        //                                          (e.g. a cache lookup, a log/metrics call).
        // When a test breaks although the behaviour did not change, people stop trusting tests.
        @Test
        void brittle() {
            when(users.findByEmail("alice@example.com")).thenReturn(Optional.of(aUser().build()));
            when(generator.newCode()).thenReturn("ABC123");

            service.requestReset("alice@example.com");

            verify(users).findByEmail("alice@example.com");
            verify(generator, times(1)).newCode();
            verify(tokens).save(any());
            verify(email).send(anyString(), anyString(), anyString());
            verifyNoMoreInteractions(users, generator, tokens, email);
        }

        // BETTER: stub the inputs, verify only the OUTCOMES the specification talks about:
        // the user gets an e-mail with the code, and the code is stored for that user.
        @Test
        void robust() {
            when(users.findByEmail("alice@example.com")).thenReturn(Optional.of(aUser().build()));
            when(generator.newCode()).thenReturn("ABC123");

            service.requestReset("alice@example.com");

            verify(email).send(eq("alice@example.com"), eq("Password reset"), contains("ABC123"));
            verify(tokens).save(new ResetToken("ABC123", "u-1", Instant.parse("2026-01-15T10:30:00Z")));
        }
    }

    // A rule of thumb that summarises the above:
    //   QUERIES (calls that return data: findByEmail, newCode)        -> STUB them, don't verify them
    //   COMMANDS (calls that change the world: send, save, charge)     -> VERIFY them (they are the outcome)
    @Test
    void stubQueriesVerifyCommands() {
        when(users.findByEmail("alice@example.com")).thenReturn(Optional.of(aUser().build()));
        when(generator.newCode()).thenReturn("ABC123");

        service.requestReset("alice@example.com");

        // requestReset returns nothing, so there is no state to assert on: the command IS the result.
        verify(email).send(anyString(), anyString(), contains("ABC123"));
    }
}
