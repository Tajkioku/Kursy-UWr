package workshop.exercises.checkout;

/** One line of an order: a product (SKU = stock keeping unit), how many, and the price of one piece in cents. */
public record OrderLine(String sku, int quantity, long unitPriceCents) {}
