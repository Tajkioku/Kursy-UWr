package workshop.exercises.checkout;

/** Answer of the payment provider. Create with PaymentResult.approved("tx-1") or PaymentResult.declined("insufficient funds"). */
public record PaymentResult(boolean approved, String transactionId, String declineReason) {

    public static PaymentResult approved(String transactionId) {
        return new PaymentResult(true, transactionId, null);
    }

    public static PaymentResult declined(String reason) {
        return new PaymentResult(false, null, reason);
    }
}
