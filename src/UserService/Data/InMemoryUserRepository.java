package UserService.Data;

import Utilities.Data.DuplicateEntityException;
import Utilities.Data.EntityAuthenticationException;
import Utilities.Data.EntityNotFoundException;

import java.sql.SQLException;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * A User Repository that stores its data in-memory.
 */
public class InMemoryUserRepository implements UserRepository {
    private final ConcurrentHashMap<Integer, User> users = new ConcurrentHashMap<>();

    @Override
    public Optional<User> getUser(int id) {
        var user = users.get(id);
        return Optional.ofNullable(user);
    }

    @Override
    public User createUser(int id, String username, String email, String password) throws DuplicateEntityException {
        // Check if user already exists
        var existingUser = users.get(id);
        if (existingUser != null) { throw new DuplicateEntityException(); }

        var newUser = new User(id, username, email, password);
        users.put(newUser.id, newUser);
        return newUser;
    }

    @Override
    public User updateUser(int id, String username, String email, String password) throws EntityNotFoundException {
        var user = users.get(id);
        if (user == null) { throw new EntityNotFoundException(); }

        // Update only provided fields
        if (username != null && !username.isBlank()) {
            user.username = username;
        }
        if (email != null && !email.isBlank()) {
            user.email = email;
        }
        if (password != null && !password.isBlank()) {
            user.setPassword(password);
        }

        return user;
    }

    @Override
    public void deleteUser(int id, String username, String email, String password) throws EntityNotFoundException, EntityAuthenticationException {
        var user = users.get(id);
        if (user == null) { throw new EntityNotFoundException(); }

        // Verify all fields match
        if (!user.username.equals(username) || !user.email.equals(email) || !user.isPasswordValid(password)) {
            throw new EntityAuthenticationException();
        }

        users.remove(id);
    }

    @Override
    public void wipe() {
        users.clear();
    }
}
