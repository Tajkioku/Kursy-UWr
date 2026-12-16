package workshop.examples;

import java.time.Instant;

/** A one-time password reset code issued to a user, valid until {@code expiresAt}. */
public record ResetToken(String code, String userId, Instant expiresAt) {}
