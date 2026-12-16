package workshop.exercises.checkout;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * EXERCISE 1 - see "Exercise 1: Checkout" in README.html for the full specification.
 *
 * Test this class against the SPECIFICATION, not against what the code below does.
 * The implementation may contain bugs.
 */
public class CheckoutService {

    private final Inventory inventory;
    private final PaymentGateway payments;
    private final Notifier notifier;
    private final Clock clock;

    public CheckoutService(Inventory inventory, PaymentGateway payments, Notifier notifier, Clock clock) {
        this.inventory = inventory;
        this.payments = payments;
        this.notifier = notifier;
        this.clock = clock;
    }

    public Receipt checkout(Order order, String cardToken) {
        if (order.lines().isEmpty()) {
            throw new IllegalArgumentException("order has no lines");
        }

        List<OrderLine> reserved = new ArrayList<>();
        for (OrderLine line : order.lines()) {
            reserved.add(line);
            if (!inventory.reserve(line.sku(), line.quantity())) {
                releaseAll(reserved);
                throw new CheckoutException(CheckoutException.Reason.OUT_OF_STOCK, "out of stock: " + line.sku());
            }
        }

        long total = order.totalCents();
        PaymentResult result;
        try {
            result = chargeWithRetry(cardToken, total);
        } catch (PaymentGatewayException e) {
            releaseAll(reserved);
            throw new CheckoutException(CheckoutException.Reason.PAYMENT_UNAVAILABLE, "payment provider unavailable");
        }

        if (!result.approved()) {
            throw new CheckoutException(CheckoutException.Reason.PAYMENT_DECLINED, "declined: " + result.declineReason());
        }

        notifier.sendOrderConfirmation(order.customerEmail(), order.orderId(), total);
        return new Receipt(order.orderId(), result.transactionId(), total, Instant.now());
    }

    private PaymentResult chargeWithRetry(String cardToken, long amountCents) {
        PaymentResult result;
        try {
            result = payments.charge(cardToken, amountCents);
        } catch (PaymentGatewayException e) {
            return payments.charge(cardToken, amountCents);
        }
        if (!result.approved()) {
            result = payments.charge(cardToken, amountCents);
        }
        return result;
    }

    private void releaseAll(List<OrderLine> lines) {
        for (OrderLine line : lines) {
            inventory.release(line.sku(), line.quantity());
        }
    }
}
