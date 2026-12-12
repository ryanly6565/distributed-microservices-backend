package UserService.Data;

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
 * A User Repository implementation that stores data using PostgreSQL.
 */
public class PostgresUserRepository implements UserRepository {
    private final HikariDataSource dataSource;

    // Error codes
    private static final int DUPLICATE_KEY_ERROR_CODE = 0; //

    /**
     * Initialize the repository with a DB located at the given URL.
     * @param url The URL of the database
     * @param username PostgreSQL username
     * @param password Password for given user
     * @throws SQLException If there was an issue initializing or connecting to the database.
     */
    public PostgresUserRepository(String url, String username, String password) throws SQLException {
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
            CREATE TABLE IF NOT EXISTS users(
            id INTEGER PRIMARY KEY,
            username TEXT NOT NULL,
            email TEXT NOT NULL,
            password TEXT NOT NULL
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
    public Optional<User> getUser(int id) {
        try (var conn = getConnection()) {
            return getUser(conn, id);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Overload for getUser method to fetch a user with an existing connection.
     * @param conn Connection to database
     * @param id User id
     * @return The user with the given id if found, otherwise an empty optional
     */
    private Optional<User> getUser(Connection conn, int id) throws SQLException {
        String sql = "SELECT * FROM users WHERE id = ?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, id);

        // Fetch results and check if user exists
        ResultSet rs = ps.executeQuery();
        if (!rs.next()) {
            return Optional.empty();
        }

        return Optional.of(new User(
                rs.getInt("id"),
                rs.getString("username"),
                rs.getString("email"),
                rs.getString("password")
        ));
    }

    @Override
    public User createUser(int id, String username, String email, String password) throws DuplicateEntityException {
        try (var conn = getConnection()) {
            // Set up statement
            String sql = "INSERT INTO users(id, username, email, password) VALUES (?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            ps.setString(2, username);
            ps.setString(3, email);
            ps.setString(4, password); // TODO: Store hashed password?

            ps.executeUpdate();
            return new User(id, username, email, password);
        } catch (SQLException e) {
            if (e.getErrorCode() == DUPLICATE_KEY_ERROR_CODE) {
                throw new DuplicateEntityException();
            } else {
                throw new RuntimeException(e);
            }
        }
    }

    @Override
    public User updateUser(int id, String username, String email, String password) throws EntityNotFoundException {
        // If no updates are provided, simply return the user as is
        if (username == null && email == null && password == null) {
            Optional<User> userOpt = getUser(id);
            if (userOpt.isEmpty()) {
                throw new EntityNotFoundException();
            }
            return userOpt.get();
        }

        try (var conn = getConnection()) {
            PreparedStatement ps = buildUpdateStatement(conn, id, username, email, password);

            // Execute update, if no affected rows -> user doesn't exist
            int rowsAffected = ps.executeUpdate();
            if (rowsAffected == 0) {
                throw new EntityNotFoundException();
            }

            // Return updated user data
            var userOpt = getUser(conn, id);
            if (userOpt.isEmpty()) {
                throw new EntityNotFoundException();
            }
            return userOpt.get();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void deleteUser(int id, String username, String email, String password) throws EntityNotFoundException, EntityAuthenticationException {
        try (var conn = getConnection()) {
            // Verify user exists
            Optional<User> userOpt = getUser(conn, id);
            if (userOpt.isEmpty()) {
                throw new EntityNotFoundException();
            }

            // Verify data matches
            var user = userOpt.get();
            if (!user.username.equals(username) || !user.email.equals(email) || !user.isPasswordValid(password)) {
                throw new EntityAuthenticationException();
            }

            // Perform deletion
            String sql = "DELETE FROM users WHERE id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    //region Prepared Statements
    /**
     * Builds the prepared statement for an update user call.
     * @param conn The database connection
     * @param id User id
     * @param username New username (if provided)
     * @param email New email (if provided)
     * @param password New password (if provided)
     * @return The prepared SQL statement for the update operation
     * @throws SQLException If the statement was invalid
     */
    private PreparedStatement buildUpdateStatement(Connection conn, int id, String username, String email, String password) throws SQLException {
        List<String> updates = new ArrayList<>();
        List<Object> params = new ArrayList<>();

        // Add non-empty parameters
        if (username != null && !username.isBlank()) {
            updates.add("username = ?");
            params.add(username);
        }
        if (email != null && !email.isBlank()) {
            updates.add("email = ?");
            params.add(email);
        }
        if (password != null && !password.isBlank()) {
            updates.add("password = ?");
            params.add(password);
        }

        // Construct SQL statement
        String sql = "UPDATE users SET " + String.join(", ", updates) + " WHERE id = ?";
        params.add(id);

        // Prepare statement
        PreparedStatement ps = conn.prepareStatement(sql);
        for (int i = 0; i < params.size(); i++) {
            ps.setObject(i + 1, params.get(i));
        }
        return ps;
    }
    //endregion

    @Override
    public void wipe() {
        String sql = "DELETE FROM users";
        try {
            var conn = getConnection();
            var ps = conn.prepareStatement(sql);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
