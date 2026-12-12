package OrderService.Data;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;

/**
 * A PostgreSQL implementation of an order repository.
 */
public class PostgresOrderRepository implements OrderRepository {
    private final HikariDataSource dataSource;

    /**
     * Initialize the repository with a database located at the given URL.
     * @param url The URL of the database
     * @param username PostgreSQL username
     * @param password Password for given user
     * @throws SQLException If there was an issue initializing or connecting to the database.
     */
    public PostgresOrderRepository(String url, String username, String password) throws SQLException {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(url);
        config.setUsername(username);
        config.setPassword(password);
        dataSource = new HikariDataSource(config);
        initializeDB();
    }

    /**
     * Attempts to establish a connection to the user database.
     * @return A connection to the user database
     * @throws SQLException if a database access error occurs
     */
    private Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    /**
     * Initializes the Users database if it does not exist.
     * @throws SQLException If there was an issue initializing or connecting to the database.
     */
    protected void initializeDB() throws SQLException {
        // Create table if it doesn't exist
        String sql = """
            CREATE TABLE IF NOT EXISTS orders(
            id SERIAL PRIMARY KEY ,
            product_id INTEGER NOT NULL,
            user_id INTEGER NOT NULL,
            quantity INTEGER NOT NULL
            );
            """;
        try (var conn = getConnection()) {
            var stmt = conn.createStatement();
            stmt.execute(sql);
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
            if (resultSet.next()) {
                return new Order(resultSet.getInt(1), productId, userId, quantity);
            } else {
                throw new SQLException("Creating order did not generate id.");
            }
        } catch (SQLException e) {
            System.err.println(e.getMessage());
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
