package workshop.exercises.checkout;

/** The payment provider could not be reached. The card was not charged; trying again may work. */
public class PaymentGatewayException extends RuntimeException {

    public PaymentGatewayException(String message) {
        super(message);
    }
}
