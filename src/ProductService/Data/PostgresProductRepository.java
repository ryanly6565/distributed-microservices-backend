package ProductService.Data;

import Utilities.Data.DuplicateEntityException;
import Utilities.Data.EntityAuthenticationException;
import Utilities.Data.EntityNotFoundException;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Product repository implementation that stores data in PostgreSQL database.
 */
public class PostgresProductRepository implements ProductRepository {
    private final HikariDataSource dataSource;

    // Error codes
    private static final int DUPLICATE_KEY_ERROR_CODE = 0;

    /**
     * Initialize the repository with a DB located at the given URL.
     * @param url The URL of the database
     * @param username PostgreSQL username
     * @param password Password for given user
     * @throws SQLException If there was an issue initializing or connecting to the database.
     */
    public PostgresProductRepository(String url, String username, String password) throws SQLException {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(url);
        config.setUsername(username);
        config.setPassword(password);
        dataSource = new HikariDataSource(config);
        initializeDB();
    }

    /**
     * Attempts to establish a connection to the database.
     * @return A connection to the database
     * @throws SQLException if there is an issue connecting to the database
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
        // TODO: Prevent price and quantity from being negative
        String sql = """
            CREATE TABLE IF NOT EXISTS products(
            id INTEGER PRIMARY KEY,
            name TEXT NOT NULL,
            description TEXT NOT NULL,
            price REAL NOT NULL,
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
    public Optional<Product> getById(int id) {
        try (var conn = getConnection()) {
            return getById(conn, id);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Overload for fetching a product with an existing connection.
     * @param conn Connection to database
     * @param id User id
     * @return The product with the given id if found, otherwise an empty optional
     */
    private Optional<Product> getById(Connection conn, int id) throws SQLException {
        String sql = "SELECT * FROM products WHERE id = ?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, id);

        // Fetch results and check if user exists
        ResultSet rs = ps.executeQuery();
        if (!rs.next()) {
            return Optional.empty();
        }

        return Optional.of(new Product(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("description"),
                rs.getFloat("price"),
                rs.getInt("quantity")
        ));
    }

    @Override
    public Product create(int id, String name, String description, float price, int quantity) throws DuplicateEntityException {
        try (var conn = getConnection()) {
            // Set up statement
            String sql = "INSERT INTO products(id, name, description, price, quantity) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            ps.setString(2, name);
            ps.setString(3, description);
            ps.setFloat(4, price);
            ps.setInt(5, quantity);

            ps.executeUpdate();
            return new Product(id, name, description, price, quantity);
        } catch (SQLException e) {
            if (e.getErrorCode() == DUPLICATE_KEY_ERROR_CODE) {
                throw new DuplicateEntityException();
            } else {
                throw new RuntimeException(e);
            }
        }
    }

    @Override
    public Product update(int id, String name, String description, Float price, Integer quantity) throws EntityNotFoundException {
        // If no updates are provided, simply return the product as is
        if (name == null && description == null && price == null && quantity == null) {
            Optional<Product> productOpt = getById(id);
            if (productOpt.isEmpty()) {
                throw new EntityNotFoundException();
            }
            return productOpt.get();
        }

        try (var conn = getConnection()) {
            PreparedStatement ps = buildUpdateStatement(conn, id, name, description, price, quantity);

            // Execute update, if no affected rows -> user doesn't exist
            int rowsAffected = ps.executeUpdate();
            if (rowsAffected == 0) {
                throw new EntityNotFoundException();
            }

            // Return updated user data
            var productOpt = getById(conn, id);
            if (productOpt.isEmpty()) {
                throw new EntityNotFoundException();
            }
            return productOpt.get();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void delete(int id, String name, float price, int quantity) throws EntityNotFoundException, EntityAuthenticationException {
        try (var conn = getConnection()) {
            // Verify user exists
            Optional<Product> productOpt = getById(conn, id);
            if (productOpt.isEmpty()) {
                throw new EntityNotFoundException();
            }

            // Verify data matches
            var product = productOpt.get();
            if (!product.name.equals(name) || product.quantity != quantity || product.price != price) {
                throw new EntityAuthenticationException();
            }

            // Perform deletion
            String sql = "DELETE FROM products WHERE id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Builds the prepared statement for an update call.
     * @param conn The database connection
     * @param id product id
     * @param name updated name (if provided)
     * @param description updated description (if provided)
     * @param price updated price (if provided)
     * @param quantity updated quantity
     * @return The prepared SQL statement for the update operation
     * @throws SQLException If the statement was invalid
     */
    private PreparedStatement buildUpdateStatement(Connection conn, int id, String name, String description, Float price, Integer quantity) throws SQLException {
        List<String> updates = new ArrayList<>();
        List<Object> params = new ArrayList<>();

        // Add non-empty parameters
        if (name != null && !name.isBlank()) {
            updates.add("name = ?");
            params.add(name);
        }
        if (description != null && !description.isBlank()) {
            updates.add("description = ?");
            params.add(description);
        }
        if (price != null && price >= 0) {
            updates.add("price = ?");
            params.add(price);
        }
        if (quantity != null && quantity >= 0) {
            updates.add("quantity = ?");
            params.add(quantity);
        }

        // Construct SQL statement
        String sql = "UPDATE products SET " + String.join(", ", updates) + " WHERE id = ?";
        params.add(id);

        // Prepare statement
        PreparedStatement ps = conn.prepareStatement(sql);
        for (int i = 0; i < params.size(); i++) {
            ps.setObject(i + 1, params.get(i));
        }
        return ps;
    }

    @Override
    public void wipe() {
        String sql = "DELETE FROM products";
        try {
            var conn = getConnection();
            var ps = conn.prepareStatement(sql);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
