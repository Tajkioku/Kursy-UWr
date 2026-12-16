package workshop.exercises.checkout;

/** Dependency: the warehouse stock system. */
public interface Inventory {

    /** Puts {@code quantity} pieces aside for an order. Returns false if there is not enough stock. */
    boolean reserve(String sku, int quantity);

    /** Gives back pieces that were reserved earlier. */
    void release(String sku, int quantity);
}
