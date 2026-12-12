package ProductService.Data;

import Utilities.Data.DuplicateEntityException;
import Utilities.Data.EntityAuthenticationException;
import Utilities.Data.EntityNotFoundException;

import java.util.Optional;

/**
 * Interface representing interaction with Product entities.
 */
public interface ProductRepository {
    /**
     * Fetch a Product with the provided id.
     * @param id product identifier
     * @return The product with the given id if found, otherwise nothing
     */
    Optional<Product> getById(int id);

    /**
     * Create a product with the given details.
     * @param id unique product id
     * @param name name of product
     * @param description description of product
     * @param price price of product
     * @param quantity quantity of product initially available
     * @return the newly created Product entity
     * @throws DuplicateEntityException if given id is already in use
     */
    Product create(int id, String name, String description, float price, int quantity) throws DuplicateEntityException;

    /**
     * Updates the product identified by the given id with the newly provided information (if non-null).
     * @param id product id
     * @param name new name, if non-null
     * @param description new description, if non-null
     * @param price new price, if non-null
     * @param quantity new quantity, if non-null
     * @return the product with the newly updated information
     * @throws EntityNotFoundException if a product with the given id does not exist
     */
    Product update(int id, String name, String description, Float price, Integer quantity) throws EntityNotFoundException;

    /**
     * Deletes the product with the given id if the provided information matches exactly.
     * @param id product id
     * @param name product name
     * @param price product price
     * @param quantity product quantity
     * @throws EntityNotFoundException if product with given id does not exist
     * @throws EntityAuthenticationException if provided data does not match actual data
     */
    void delete(int id, String name, float price, int quantity) throws EntityNotFoundException, EntityAuthenticationException;

    /**
     * Wipes the database, since the first command was not restart.
     */
    void wipe();
}
