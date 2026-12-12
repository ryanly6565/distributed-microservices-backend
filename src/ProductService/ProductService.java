package ProductService;

import ProductService.Data.PostgresProductRepository;
import ProductService.Data.ProductRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.sql.SQLException;

/**
 * Entry point for the Product Service.
 */
public class ProductService {
    /**
     * Starts the ProductService on the host and port given by the configuration file.
     * @param args a single argument array containing the location of the JSON configuration file
     * @throws IOException if the given host:port combination are invalid or already in use
     */
    public static void main(String[] args) throws IOException {
        if (args.length != 1) {
            System.out.println("Usage: UserService <configuration file>");
            return;
        }

        // TODO: Set up shared method for configuration
        // Verify file exists
        ObjectNode config;
        try {
            config = new ObjectMapper().readValue(new File(args[0]), ObjectNode.class);
        } catch (FileNotFoundException e) {
            System.out.println("File not found: " + args[0]);
            return;
        }

        // Parse configuration
        int port = config.get("ProductService").get("port").asInt();
        String host = config.get("ProductService").get("ip").asText();
        int dbPort = config.get("VirtualMachines").get("product_db_port").asInt();

	// Set up repository
        ProductRepository repository = null;
        try {
//            repository = new SQLiteProductRepository("jdbc:sqlite:../data/products.db");
            String dbURL = String.format("jdbc:postgresql://localhost:%d/a2", dbPort);
            repository = new PostgresProductRepository(dbURL, "postgres",
                    "testpassword");
        } catch (SQLException e) {
            System.err.println("Could not initialize repository: " + e);
            e.printStackTrace(System.err);
            System.exit(1);
        }

        new ProductServiceServer(host, port, repository);
    }
}
