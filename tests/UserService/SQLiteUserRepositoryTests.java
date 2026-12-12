package UserService;

import UserService.Data.SQLiteUserRepository;
import UserService.Data.User;
import Utilities.Data.DuplicateEntityException;
import Utilities.Data.EntityAuthenticationException;
import Utilities.Data.EntityNotFoundException;
import org.junit.jupiter.api.*;

import java.io.File;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class SQLiteUserRepositoryTests {
    private static final String DB_NAME = "users_test.db";
    private final String DB_URL = "jdbc:sqlite:" + DB_NAME;
    private SQLiteUserRepository userRepository;

    @BeforeEach
    void setUp() throws SQLException {
        // NOTE: Would be better to test in-memory, but I couldn't get it to work
        userRepository = new SQLiteUserRepository(DB_URL);
    }

    @AfterEach
    void cleanUp() throws SQLException {
        // Clear DB since it's not in-memory
        try (var conn = DriverManager.getConnection(DB_URL)) {
            var stmt = conn.prepareStatement("DELETE FROM users");
            stmt.executeUpdate();
        }
    }

    @AfterAll
    static void cleanUpAll() {
        File file = new File(DB_NAME);
        file.delete();
    }

    //region getUser
    @Test
    void getUserGivenNonExistingUserReturnsEmpty() {
        var userOpt = userRepository.getUser(1);
        assertTrue(userOpt.isEmpty());
    }

    @Test
    void getUserGivenExistingUserReturnsUser() throws DuplicateEntityException {
        // Create user first
        int id = 1;
        String username = "username";
        String email = "email@email.com";
        userRepository.createUser(id, username, email, "randomPassword");

        // Fetch same user and verify details
        Optional<User> userOpt = userRepository.getUser(id);
        assertTrue(userOpt.isPresent());
        var user = userOpt.get();
        assertEquals(id, user.id);
        assertEquals(username, user.username);
        assertEquals(email, user.email);
    }
    //endregion
    //region createUser
    @Test
    void createUserReturnsUser() throws DuplicateEntityException {
        int id = 1;
        String username = "username";
        String email = "email@email.com";

        User user = userRepository.createUser(id, username, email, "randomPassword");
        assertEquals(id, user.id);
        assertEquals(username, user.username);
        assertEquals(email, user.email);
    }

    @Test
    void createUserWithDuplicateIdThrowsDuplicateEntityException() throws DuplicateEntityException {
        int id = 1;
        userRepository.createUser(id, "a", "b", "c");
        assertThrows(DuplicateEntityException.class, () -> userRepository.createUser(id, "a", "b", "c"));
    }
    //endregion
    //region updateUser
    @Test
    void updateNonExistingUserThrowsEntityNotFoundException() {
        assertThrows(EntityNotFoundException.class, () -> userRepository.updateUser(1, "a", "b", "c"));
    }

    @Test
    void updateUserWithNoChangesReturnsUser() throws EntityNotFoundException {
        int id = 1;
        String username = "username";
        String email = "email@email.com";
        String password = "randomPassword";
        assertDoesNotThrow(() -> userRepository.createUser(id, username, email, password));

        // Verify update with all null fields returns same data as before
        var user = userRepository.updateUser(id, null, null, null);
        assertEquals(id, user.id);
        assertEquals(username, user.username);
        assertEquals(email, user.email);
    }

    @Test
    void updateUserReturnsUpdatedData() throws EntityNotFoundException {
        int id = 1;
        String username = "username";
        String email = "email@email.com";
        String password = "randomPassword";
        assertDoesNotThrow(() -> userRepository.createUser(id, username, email, password));

        // Set up new data
        String newUsername = "newUsername";
        String newEmail = "newEmail@email.com";
        var user = userRepository.updateUser(id, newUsername, newEmail, password);
        assertEquals(id, user.id);
        assertEquals(newUsername, user.username);
        assertEquals(newEmail, user.email);
    }
    //endregion
    //region deleteUser
    @Test
    void deleteNonExistingUserThrowsEntityNotFoundException() {
        assertThrows(EntityNotFoundException.class, () -> userRepository.deleteUser(1, "a", "b", "c"));
    }

    @Test
    void deleteUserWithInvalidDataThrowsAuthException() {
        // Create user first
        int id = 1;
        String username = "username";
        String email = "email@email.com";
        String password = "randomPassword";
        assertDoesNotThrow(() -> userRepository.createUser(id, username, email, password));

        // Delete with non-matching data
        assertThrows(EntityAuthenticationException.class, () -> userRepository.deleteUser(id, username, email, password + "a"));
    }

    @Test
    void deleteUserWithValidDataSucceeds() {
        // Create user first
        int id = 1;
        String username = "username";
        String email = "email@email.com";
        String password = "randomPassword";
        assertDoesNotThrow(() -> userRepository.createUser(id, username, email, password));

        // Delete with exact data
        assertDoesNotThrow(() -> userRepository.deleteUser(id, username, email, password));
    }
    //endregion
}
