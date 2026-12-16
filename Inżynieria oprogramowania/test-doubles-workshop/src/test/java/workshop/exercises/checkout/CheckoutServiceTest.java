package workshop.exercises.checkout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * EXERCISE 1 - Checkout. Specification: README.html, section "Exercise 1".
 *
 * Suggested steps:
 *  1. Take the scenario table you made in part 1 (scenario | what the stubs return | expected result | expected calls).
 *  2. One test per row:  STUB the dependencies (when / thenReturn / thenThrow),  ACT (checkout),
 *     ASSERT the result or the exception,  VERIFY the commands (charge, release, sendOrderConfirmation)
 *     - and the ones that must NOT happen (never(), verifyNoInteractions).
 *  3. Don't forget the failure paths: out of stock on the 2nd line, declined, gateway timeouts, notifier failure.
 *
 * Useful:
 *   CheckoutException e = assertThrows(CheckoutException.class, () -> service.checkout(order, "card"));
 *   assertEquals(CheckoutException.Reason.OUT_OF_STOCK, e.reason());
 *
 *   when(payments.charge("card", 2500)).thenThrow(new PaymentGatewayException("timeout"))
 *                                      .thenReturn(PaymentResult.approved("tx-2"));   // 1st call throws, 2nd succeeds
 *   doThrow(new RuntimeException("smtp down")).when(notifier).sendOrderConfirmation(any(), any(), anyLong());
 *
 * Run only this class:   ./gradlew test --tests "*CheckoutServiceTest*"
 */
@ExtendWith(MockitoExtension.class)
class CheckoutServiceTest {

    static final Instant NOW = Instant.parse("2026-12-01T12:00:00Z");

    // Two lines: 2 x 10.00 + 1 x 5.00 = 25.00 -> 2500 cents.
    static final Order ORDER = new Order(
            "order-1",
            "ann@example.com",
            List.of(new OrderLine("BOOK", 2, 1000), new OrderLine("PEN", 1, 500)));

    @Mock Inventory inventory;
    @Mock PaymentGateway payments;
    @Mock Notifier notifier;
    Clock clock = Clock.fixed(NOW, ZoneOffset.UTC);

    CheckoutService service;

    @BeforeEach
    void createService() {
        service = new CheckoutService(inventory, payments, notifier, clock);
    }

    // Starter test - this one passes. Use it as a template.
    @Test
    void successfulCheckoutChargesTheTotalOnce() {
        when(inventory.reserve("BOOK", 2)).thenReturn(true);
        when(inventory.reserve("PEN", 1)).thenReturn(true);
        when(payments.charge("card-1", 2500)).thenReturn(PaymentResult.approved("tx-1"));

        Receipt receipt = service.checkout(ORDER, "card-1");

        assertEquals("tx-1", receipt.transactionId());
        verify(payments).charge("card-1", 2500);
    }

    // TODO successful checkout: the whole receipt (paidAt!), the confirmation, nothing released

    // TODO empty order

    // TODO out of stock (first line? second line?) - what is released, what is never called?

    // TODO payment declined

    // TODO payment gateway unavailable: once (then OK / then declined), twice

    // TODO notifier fails
}
