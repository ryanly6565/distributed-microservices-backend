package LoadGenerator;

/**
 * Represents a command (to a service) or a permitted HttpMethod for which a load can be generated.
 */
public enum ServiceCommand {
    GET,
    CREATE, // User, Product
    UPDATE, // User, Product
    DELETE, // User, Product
    PLACE, // Place order
}
