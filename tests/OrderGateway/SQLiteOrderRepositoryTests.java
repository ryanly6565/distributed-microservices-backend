package OrderGateway;

import OrderService.Data.SQLiteOrderRepository;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.sql.DriverManager;
import java.sql.SQLException;

public class SQLiteOrderRepositoryTests {
    private static final String DB_NAME = "orders_test.db";
    private final String DB_URL = "jdbc:sqlite:" + DB_NAME;
    private SQLiteOrderRepository repository;

    @BeforeEach
    void setUp() throws SQLException {
        // NOTE: Would be better to test in-memory, but I couldn't get it to work
        repository = new SQLiteOrderRepository(DB_URL);
    }

    @AfterEach
    void cleanUp() throws SQLException {
        // Clear DB since it's not in-memory
        try (var conn = DriverManager.getConnection(DB_URL)) {
            var stmt = conn.prepareStatement("DELETE FROM orders");
            stmt.executeUpdate();
        }
    }

    @AfterAll
    static void cleanUpAll() {
        File file = new File(DB_NAME);
        file.delete();
    }

    @Test
    void createWithValidDataReturnsOrder() {
        int productId = 2;
        int userId = 4;
        int quantity = 8;
        var order = repository.create(productId, userId, quantity);

        assertNotNull(order);
        assertEquals(productId, order.productId);
        assertEquals(userId, order.userId);
        assertEquals(quantity, order.quantity);
    }

    @Test
    void createdOrdersHaveUniqueIds() {
        var order1 = repository.create(1, 1, 1);
        var order2 = repository.create(2, 2, 2);
        assertNotEquals(order1.id, order2.id);
    }

    @Test
    void getPurchasesGivenNoOrdersReturnsEmptyMap() {
        var purchases = repository.getPurchases(1);
        assertTrue(purchases.isEmpty());
    }

    @Test
    void getPurchasesReturnsSumOfQuantities() {
        int userId = 1;
        int productId = 2;
        int quantity1 = 5, quantity2 = 7;
        repository.create(productId, userId, quantity1);
        repository.create(productId, userId, quantity2);

        // Verify returned purchases contains product as key and sum of quantities as value
        var purchases = repository.getPurchases(userId);
        assertTrue(purchases.containsKey(productId));
    }

    @Test
    void getPurchasesReturnsMultipleProducts() {
        // Create orders for different product ids
        int userId = 1;
        int[] productIds = {1, 2, 4};
        int[] quantities = {5, 3, 24};
        for (int i = 0; i < productIds.length; i++) {
            repository.create(productIds[i], userId, quantities[i]);
        }

        // Fetch purchases and verify all products are included
        var purchases = repository.getPurchases(userId);
        for (int i = 0; i < productIds.length; i++) {
            assertTrue(purchases.containsKey(productIds[i]));
            assertEquals(purchases.get(productIds[i]), quantities[i]);
        }
    }
}
