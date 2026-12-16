package workshop.examples;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * EXAMPLE 2 - the same service, with doubles created by MOCKITO.
 *
 * A Mockito "mock" is an object that implements an interface and, by default, does nothing:
 * void methods do nothing, methods return "empty" values (null, 0, false, Optional.empty(), empty list).
 * Then you:
 *   1. STUB it:   when(mock.method(args)).thenReturn(value)    -> it becomes a stub
 *   2. VERIFY it: verify(mock).method(args)                    -> you use it as a mock / spy
 *
 * The same Mockito object can play the role of a stub, a spy or a mock - what matters is how the test USES it.
 *
 * @ExtendWith(MockitoExtension.class) creates a fresh mock for every field annotated with @Mock before each test,
 * and checks afterwards that you did not stub anything the test never used ("strict stubs", see the last test).
 *
 * Run only this class:   ./gradlew test --tests "*Example2*"
 */
@ExtendWith(MockitoExtension.class)
class Example2_MockitoBasicsTest {

    static final User ALICE = new User("u-1", "alice@example.com", "Alice");
    static final Instant TEN_O_CLOCK = Instant.parse("2026-01-15T10:00:00Z");

    @Mock UserRepository users;
    @Mock ResetTokenStore tokens;
    @Mock TokenGenerator generator;
    @Mock EmailSender email;

    // Clock is NOT mocked - the JDK's own Clock.fixed() is a perfect stub already.
    Clock clock = Clock.fixed(TEN_O_CLOCK, ZoneOffset.UTC);

    PasswordResetService service;

    // @BeforeEach runs before every test. Mocks are already created at this point.
    @BeforeEach
    void createService() {
        service = new PasswordResetService(users, tokens, generator, email, clock);
    }

    // --- 1. Stubbing + verifying ---------------------------------------------------------------------------------

    @Test
    void requestingAResetEmailsTheCodeToTheUser() {
        // Arrange: STUB the inputs coming from dependencies
        when(users.findByEmail("alice@example.com")).thenReturn(Optional.of(ALICE));
        when(generator.newCode()).thenReturn("ABC123");

        // Act
        service.requestReset("alice@example.com");

        // Assert: VERIFY the outgoing call happened, with exactly these arguments
        verify(email).send(
                "alice@example.com", "Password reset", "Hi Alice, your reset code is ABC123. It is valid for 30 minutes.");
    }

    // --- 2. Verifying something did NOT happen -------------------------------------------------------------------

    @Test
    void unknownEmailSendsNothingAndSavesNothing() {
        when(users.findByEmail("mallory@example.com")).thenReturn(Optional.empty());

        service.requestReset("mallory@example.com");

        // never() = times(0). any() / anyString() are ARGUMENT MATCHERS: "any value".
        verify(email, never()).send(anyString(), anyString(), anyString());
        verify(tokens, never()).save(any());
    }

    @Test
    void blankEmailIsRejectedBeforeTouchingAnyDependency() {
        assertThrows(IllegalArgumentException.class, () -> service.requestReset(" "));

        verifyNoInteractions(users, tokens, generator, email);
    }

    // --- 3. Capturing an argument to inspect it in detail --------------------------------------------------------

    // @Captor creates an ArgumentCaptor: it grabs the argument a mock was called with.
    @Captor ArgumentCaptor<ResetToken> savedToken;

    @Test
    void savedTokenExpiresIn30Minutes() {
        when(users.findByEmail("alice@example.com")).thenReturn(Optional.of(ALICE));
        when(generator.newCode()).thenReturn("ABC123");

        service.requestReset("alice@example.com");

        verify(tokens).save(savedToken.capture());
        assertEquals(Instant.parse("2026-01-15T10:30:00Z"), savedToken.getValue().expiresAt());
        assertEquals("u-1", savedToken.getValue().userId());
    }

    // --- 4. Matchers: when you only care about PART of the call -------------------------------------------------

    @Test
    void emailBodyContainsTheCode() {
        when(users.findByEmail("alice@example.com")).thenReturn(Optional.of(ALICE));
        when(generator.newCode()).thenReturn("XYZ999");

        service.requestReset("alice@example.com");

        // Rule: if ONE argument uses a matcher, ALL arguments must be matchers -> eq("...") for exact values.
        verify(email).send(eq("alice@example.com"), anyString(), contains("XYZ999"));
    }

    // --- 5. Failure injection: make a dependency throw -----------------------------------------------------------

    @Test
    void ifSavingTheTokenFailsNoEmailIsSent() {
        when(users.findByEmail("alice@example.com")).thenReturn(Optional.of(ALICE));
        when(generator.newCode()).thenReturn("ABC123");
        // For methods returning a value:  when(mock.m()).thenThrow(...)
        // For VOID methods the order is reversed:  doThrow(...).when(mock).m(...)
        doThrow(new IllegalStateException("database is down")).when(tokens).save(any());

        assertThrows(IllegalStateException.class, () -> service.requestReset("alice@example.com"));

        // We must not e-mail a code that was never stored - the user could never use it.
        verifyNoInteractions(email);
    }

    // --- 6. Order of calls and number of calls -------------------------------------------------------------------

    @Test
    void tokenIsSavedBeforeTheEmailIsSent() {
        when(users.findByEmail("alice@example.com")).thenReturn(Optional.of(ALICE));
        when(generator.newCode()).thenReturn("ABC123");

        service.requestReset("alice@example.com");

        InOrder inOrder = inOrder(tokens, email);
        inOrder.verify(tokens).save(any());
        inOrder.verify(email).send(anyString(), anyString(), anyString());
    }

    @Test
    void everyRequestGetsAFreshCode() {
        when(users.findByEmail("alice@example.com")).thenReturn(Optional.of(ALICE));
        // Several values: first call returns "FIRST", second "SECOND" (and any later call "SECOND" again).
        when(generator.newCode()).thenReturn("FIRST", "SECOND");

        service.requestReset("alice@example.com");
        service.requestReset("alice@example.com");

        verify(generator, times(2)).newCode();
        verify(email).send(anyString(), anyString(), contains("FIRST"));
        verify(email).send(anyString(), anyString(), contains("SECOND"));
    }

    // --- 7. State verification with a stub ------------------------------------------------------------------------

    @Test
    void codeIsValidBeforeExpiryAndInvalidAtExpiry() {
        when(tokens.findByCode("OK")).thenReturn(Optional.of(new ResetToken("OK", "u-1", TEN_O_CLOCK.plusSeconds(1))));
        when(tokens.findByCode("OLD")).thenReturn(Optional.of(new ResetToken("OLD", "u-1", TEN_O_CLOCK)));

        // Here nothing needs verifying: the RESULT is what we check. Don't verify calls you only stubbed!
        assertTrue(service.isCodeValid("OK"));
        assertFalse(service.isCodeValid("OLD"));
        assertFalse(service.isCodeValid("NOPE")); // not stubbed -> the mock returns Optional.empty()
    }

    // --- 8. Strict stubs: Mockito tells you about useless setup ---------------------------------------------------

    // Remove @Disabled and run: Mockito fails the test with UnnecessaryStubbingException,
    // because the stub for generator.newCode() is never used (an unknown user never gets a code).
    // Unused stubs make tests misleading ("why is this here?") - Mockito forces you to delete them.
    @Disabled("demo: remove this line to see an UnnecessaryStubbingException")
    @Test
    void demoOfAnUnnecessaryStub() {
        when(users.findByEmail("mallory@example.com")).thenReturn(Optional.empty());
        when(generator.newCode()).thenReturn("ABC123"); // never used!

        service.requestReset("mallory@example.com");

        verifyNoInteractions(email);
    }

    // Remove @Disabled and run: read how Mockito explains a failed verification (wanted vs. actual invocations).
    @Disabled("demo: remove this line to see a failed verification")
    @Test
    void demoOfAFailedVerification() {
        when(users.findByEmail("alice@example.com")).thenReturn(Optional.of(ALICE));
        when(generator.newCode()).thenReturn("ABC123");

        service.requestReset("alice@example.com");

        verify(email).send("alice@example.com", "Password reset", "a different body");
    }
}
