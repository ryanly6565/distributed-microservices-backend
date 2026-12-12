package OrderService.Data;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;

/**
 * An SQLite implementation of an order repository.
 */
public class SQLiteOrderRepository implements OrderRepository {
    private final String DB_URL;

    /**
     * Initialize the repository with a database located at the given URL.
     * @param url The URL of the database.
     * @throws SQLException If there was an issue initializing or connecting to the database.
     */
    public SQLiteOrderRepository(String url) throws SQLException {
        DB_URL = url;
        initializeDB();
    }

    /**
     * Attempts to establish a connection to the user database.
     * @return A connection to the user database
     * @throws SQLException if a database access error occurs
     */
    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    /**
     * Initializes the Users database if it does not exist.
     * @throws SQLException If there was an issue initializing or connecting to the database.
     */
    protected void initializeDB() throws SQLException {
        // Create table if it doesn't exist
        String sql = """
            CREATE TABLE IF NOT EXISTS orders(
            id INTEGER PRIMARY KEY AUTOINCREMENT ,
            product_id INTEGER NOT NULL,
            user_id INTEGER NOT NULL,
            quantity INTEGER NOT NULL
            );
            """;
        try (var conn = getConnection()) {
            var stmt = conn.createStatement();
            stmt.execute(sql);
            stmt.execute("pragma synchronous = normal; pragma journal_mode = WAL;");
        } catch (SQLException e) {
            throw new SQLException("Failed to initialize database", e);
        }
    }

    @Override
    public Order create(int productId, int userId, int quantity) {
        String sql = "INSERT INTO orders(product_id, user_id, quantity) VALUES (?, ?, ?)";
        try (
                var conn = getConnection();
                var ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)
        ) {
            ps.setInt(1, productId);
            ps.setInt(2, userId);
            ps.setInt(3, quantity);
            ps.executeUpdate();

            // Get auto-generated id and construct order entity
            var resultSet = ps.getGeneratedKeys();
            return new Order(resultSet.getInt(1), productId, userId, quantity);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Map<Integer, Integer> getPurchases(int userId) {
        String sql = "SELECT product_id, SUM(quantity) as quantity FROM orders WHERE user_id = ? GROUP BY product_id";
        try (var conn = getConnection(); var ps = conn.prepareStatement(sql)) {
            // Accumulate results into Map of (productId, quantity)
            HashMap<Integer, Integer> purchases = new HashMap<>();
            ps.setInt(1, userId);
            var resultSet = ps.executeQuery();
            while (resultSet.next()) {
                int productId = resultSet.getInt("product_id");
                int quantity = resultSet.getInt("quantity");
                purchases.put(productId, quantity);
            }

            return purchases;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void wipe() {
        String sql = "DELETE FROM orders";
        try {
            var conn = getConnection();
            var ps = conn.prepareStatement(sql);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
