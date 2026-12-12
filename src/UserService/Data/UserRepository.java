package UserService.Data;

import Utilities.Data.DuplicateEntityException;
import Utilities.Data.EntityAuthenticationException;
import Utilities.Data.EntityNotFoundException;

import java.util.Optional;

/**
 * Interface representing interaction with User entities.
 */
public interface UserRepository {
    /**
     * Attempts to fetch a User with the provided id.
     * @param id Identifier of the User
     * @return The User with the given id if found, otherwise empty
     */
    Optional<User> getUser(int id);

    /**
     * Create a User with the provided information.
     * @param id Unique Identifier to use
     * @param username Username to use
     * @param email Email to use
     * @param password Password to use
     * @return The newly created user
     * @throws DuplicateEntityException Thrown if a user with the given id already exists
     */
    User createUser(int id, String username, String email, String password) throws DuplicateEntityException;

    /**
     * Updates the user matching the given identifier with the provided fields, if non-empty.
     * @param id user identifier
     * @param username new username, if provided
     * @param email new email, if provided
     * @param password new password, if provided
     * @return the user entity with their information updated
     * @throws EntityNotFoundException if a user with the given id is not found
     */
    User updateUser(int id, String username, String email, String password) throws EntityNotFoundException;

    /**
     * Deletes a user with the given id if all fields match.
     * @param id the user's identifier
     * @param username the user's username
     * @param email the user's email
     * @param password the user's password
     * @throws EntityNotFoundException if no user with the given id is found
     * @throws EntityAuthenticationException if at least one of the fields do not match
     */
    void deleteUser(int id, String username, String email, String password) throws EntityNotFoundException, EntityAuthenticationException;

    /**
     * Wipes the database, since the first command was not restart.
     */
    void wipe();
}
