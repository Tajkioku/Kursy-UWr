package workshop.exercises.checkout;

import java.util.List;

/** An order placed by a customer. */
public record Order(String orderId, String customerEmail, List<OrderLine> lines) {

    /** Sum of quantity x unit price over all lines, in cents. */
    public long totalCents() {
        return lines.stream().mapToLong(line -> line.quantity() * line.unitPriceCents()).sum();
    }
}
