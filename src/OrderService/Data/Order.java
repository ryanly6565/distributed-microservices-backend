package OrderService.Data;

/**
 * Class representing an Order entity.
 */
public class Order {
    public int id;
    public int productId;
    public int userId;
    public int quantity;

    public Order(int id, int productId, int userId, int quantity) {
        this.id = id;
        this.productId = productId;
        this.userId = userId;
        this.quantity = quantity;
    }
}
