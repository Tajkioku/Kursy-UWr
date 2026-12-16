package workshop.exercises.checkout;

import java.time.Instant;

/** Returned by a successful checkout. */
public record Receipt(String orderId, String transactionId, long amountCents, Instant paidAt) {}
