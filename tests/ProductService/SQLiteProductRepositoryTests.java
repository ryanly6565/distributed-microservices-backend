package ProductService;

import ProductService.Data.Product;
import ProductService.Data.SQLiteProductRepository;
import Utilities.Data.DuplicateEntityException;
import Utilities.Data.EntityAuthenticationException;
import Utilities.Data.EntityNotFoundException;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class SQLiteProductRepositoryTests {
    private static final String DB_NAME = "products_test.db";
    private final String DB_URL = "jdbc:sqlite:" + DB_NAME;
    private SQLiteProductRepository repository;

    @BeforeEach
    void setUp() throws SQLException {
        repository = new SQLiteProductRepository(DB_URL);
    }

    @AfterEach
    void cleanUp() throws SQLException {
        // Clear DB since it's not in-memory
        try (var conn = DriverManager.getConnection(DB_URL)) {
            var stmt = conn.prepareStatement("DELETE FROM products");
            stmt.executeUpdate();
        }
    }

    @AfterAll
    static void cleanUpAll() {
        File file = new File(DB_NAME);
        file.delete();
    }

    @Test
    void getNonExistentProductReturnsEmpty() {
        var productOpt = repository.getById(1);
        assertTrue(productOpt.isEmpty());
    }

    @Test
    void getGivenExistingIdReturnsProduct() {
        // Create product
        int id = 1;
        String name = "product1";
        String description = "desc1";
        float price = 2.5f;
        int quantity = 1;
        assertDoesNotThrow(() -> repository.create(id, name, description, price, quantity));

        Optional<Product> productOpt = repository.getById(1);
        assertTrue(productOpt.isPresent());
        var product = productOpt.get();
        assertEquals(id, product.id);
        assertEquals(name, product.name);
        assertEquals(description, product.description);
        assertEquals(price, product.price);
        assertEquals(quantity, product.quantity);
    }

    @Test
    void createProductGivenValidDataReturnsProduct() throws DuplicateEntityException {
        int id = 1;
        String name = "product1";
        String description = "description1";
        float price = 2.5f;
        int quantity = 20;
        Product product = repository.create(id, name, description, price, quantity);

        // Verify data matches
        assertEquals(id, product.id);
        assertEquals(name, product.name);
        assertEquals(description, product.description);
        assertEquals(price, product.price);
        assertEquals(quantity, product.quantity);
    }

    @Test
    void createProductWithDuplicateIdThrowsException() {
        int id = 1;
        assertDoesNotThrow(() -> repository.create(id, "a", "b", 2.4f, 20));
        assertThrows(DuplicateEntityException.class, () -> repository.create(id, "a", "b", 2.4f, 20));
    }

    @Test
    void updateNonExistingProductThrowsException() {
        assertThrows(EntityNotFoundException.class, () -> repository.update(1, "a", "b", 2.5f, 1));
    }

    @Test
    void updateExistingUserWithNoChangesReturnsProduct() throws EntityNotFoundException {
        int id = 1;
        String name = "username";
        String description = "desc1";
        float price = 1.5f;
        int quantity = 1;
        assertDoesNotThrow(() -> repository.create(id, name, description, price, quantity));

        // Verify update with all null fields returns original data
        var product = repository.update(id, name, description, price, quantity);
        assertEquals(id, product.id);
        assertEquals(name, product.name);
        assertEquals(description, product.description);
        assertEquals(price, product.price);
        assertEquals(quantity, product.quantity);
    }

    @Test
    void updateReturnsUpdatedProduct() throws EntityNotFoundException {
        int id = 1;
        String name = "product1";
        String description = "desc1";
        float price = 1.5f;
        int quantity = 1;
        assertDoesNotThrow(() -> repository.create(id, name, description, price, quantity));

        // Set up new data and verify returned product has updated data
        String newName = "product2";
        String newDescription = "desc2";
        float newPrice = 2f;
        int newQuantity = 4;
        var product = repository.update(id, newName, newDescription, newPrice, newQuantity);
        assertEquals(id, product.id);
        assertEquals(newName, product.name);
        assertEquals(newDescription, product.description);
        assertEquals(newPrice, product.price);
        assertEquals(newQuantity, product.quantity);
    }

    @Test
    void deleteNonExistingProductThrowsException() {
        assertThrows(EntityNotFoundException.class, () -> repository.delete(1, "a", 1.5f, 1));
    }

    @Test
    void deleteGivenNonMatchingDataThrowsException() {
        // Create product
        int id = 1;
        String name = "product1";
        String description = "desc1";
        float price = 2.5f;
        int quantity = 1;
        assertDoesNotThrow(() -> repository.create(id, name, description, price, quantity));

        // Now attempt to delete with mismatching data
        assertThrows(EntityAuthenticationException.class, () -> repository.delete(id, "a", 1.5f, 1));
    }

    @Test
    void deleteWithMatchingDataSucceeds() {
        int id = 1;
        String name = "product1";
        String description = "desc1";
        float price = 2.5f;
        int quantity = 1;
        assertDoesNotThrow(() -> repository.create(id, name, description, price, quantity));
        assertDoesNotThrow(() -> repository.delete(id, name, price, quantity));
    }
}
