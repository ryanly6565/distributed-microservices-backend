package OrderService.Data;

import java.util.Map;

/**
 * Interface for a repository responsible for handling order storage and manipulation.
 */
public interface OrderRepository {
    /**
     * Creates an order with an auto-generated id for the given data.
     * @param productId product id
     * @param userId user id
     * @param quantity quantity of the product within order
     * @return An order entity with an auto-generated id.
     */
    Order create(int productId, int userId, int quantity);

    /**
     * Gets the products that the user with the given id purchased and the amount of each product purchased.
     * @param userId user id
     * @return A Map of integer key-value pairs where the key is the productId, and the value is the quantity.
     */
    Map<Integer, Integer> getPurchases(int userId);

    /**
     * Wipes the database, since the first command was not restart.
     */
    void wipe();
}
