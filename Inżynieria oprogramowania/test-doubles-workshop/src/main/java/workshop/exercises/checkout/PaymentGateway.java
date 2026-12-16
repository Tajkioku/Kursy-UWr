package workshop.exercises.checkout;

/** Dependency: an external payment provider (in production: an HTTP call to a bank / Stripe / PayU ...). */
public interface PaymentGateway {

    /**
     * Charges the card. Returns approved or declined.
     *
     * @throws PaymentGatewayException if the provider could not be reached (timeout, network error) -
     *     in that case the card was NOT charged.
     */
    PaymentResult charge(String cardToken, long amountCents);
}
