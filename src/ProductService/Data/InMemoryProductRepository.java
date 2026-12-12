package ProductService.Data;

import Utilities.Data.DuplicateEntityException;
import Utilities.Data.EntityAuthenticationException;
import Utilities.Data.EntityNotFoundException;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * An implementation of the ProductRepository that stores all data in-memory.
 */
public class InMemoryProductRepository implements ProductRepository {
    private final ConcurrentHashMap<Integer, Product> products = new ConcurrentHashMap<>();

    @Override
    public Optional<Product> getById(int id) {
        return Optional.ofNullable(products.get(id));
    }

    @Override
    public Product create(int id, String name, String description, float price, int quantity) throws DuplicateEntityException {
        // Check if id is already in use
        var existingProduct = products.get(id);
        if (existingProduct != null) {
            throw new DuplicateEntityException();
        }

        var product = new Product(id, name, description, price, quantity);
        products.put(id, product);
        return product;
    }

    @Override
    public Product update(int id, String name, String description, Float price, Integer quantity) throws EntityNotFoundException {
        var product = products.get(id);
        if (product == null) { throw new EntityNotFoundException(); }

        // Update only provided fields
        if (name != null && !name.isBlank()) {
            product.name = name;
        }
        if (description != null && !description.isBlank()) {
            product.description = description;
        }
        if (price != null && price >= 0) {
            product.price = price;
        }
        if (quantity != null && quantity >= 0) {
            product.quantity = quantity;
        }

        return product;
    }

    @Override
    public void delete(int id, String name, float price, int quantity) throws EntityNotFoundException, EntityAuthenticationException {
        var product = products.get(id);
        if (product == null) {
            throw new EntityNotFoundException();
        }

        // Verify all fields match
        if (product.id != id || !product.name.equals(name) || product.price != price || product.quantity != quantity) {
            throw new EntityAuthenticationException();
        }
        products.remove(id);
    }

    @Override
    public void wipe() {
        products.clear();
    }
}
