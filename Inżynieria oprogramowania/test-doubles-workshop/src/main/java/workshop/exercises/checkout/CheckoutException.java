package workshop.exercises.checkout;

/** Checkout did not succeed. {@link #reason()} says why. */
public class CheckoutException extends RuntimeException {

    public enum Reason {
        OUT_OF_STOCK,
        PAYMENT_DECLINED,
        PAYMENT_UNAVAILABLE
    }

    private final Reason reason;

    public CheckoutException(Reason reason, String message) {
        super(message);
        this.reason = reason;
    }

    public Reason reason() {
        return reason;
    }
}
