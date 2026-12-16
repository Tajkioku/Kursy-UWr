package workshop.exercises.checkout;

/** Dependency: sends e-mails / push messages to customers. */
public interface Notifier {

    void sendOrderConfirmation(String customerEmail, String orderId, long amountCents);
}
