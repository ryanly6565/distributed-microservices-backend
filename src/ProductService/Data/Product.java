package ProductService.Data;

/**
 * Class representing a stored Product entity.
 */
public class Product {
    public int id;
    public String name;
    public String description;
    public float price;
    public int quantity;

    public Product(int id, String name, String description, float price, int quantity) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.quantity = quantity;
    }
}
