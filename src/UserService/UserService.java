package UserService;

import UserService.Data.PostgresUserRepository;
import UserService.Data.SQLiteUserRepository;
import UserService.Data.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.sql.SQLException;

/**
 * Serves as the User Service entry point.
 */
public class UserService {
    /**
     * Starts the UserService on the host and port given by the configuration file.
     * @param args a single argument array containing the location of the JSON configuration file
     * @throws IOException if the given host:port combination are invalid or already in use
     */
    public static void main(String[] args) throws IOException {
        // Verify config file is provided
        if (args.length != 1) {
            System.out.println("Usage: UserService <configuration file>");
            return;
        }

        // Verify file exists
        ObjectNode config;
        try {
            config = new ObjectMapper().readValue(new File(args[0]), ObjectNode.class);
        } catch (FileNotFoundException e) {
            System.out.println("File not found: " + args[0]);
            return;
        }

        // Parse configuration
        int port = config.get("UserService").get("port").asInt();
        String host = config.get("UserService").get("ip").asText();
        int dbPort = config.get("VirtualMachines").get("user_db_port").asInt();

	    // Set up repository
        UserRepository repository = null;
        try {
            //repository = new SQLiteUserRepository("jdbc:sqlite:../data/users.db");
            String dbURL = String.format("jdbc:postgresql://localhost:%d/a2", dbPort);
            repository = new PostgresUserRepository(dbURL, "postgres",
                    "testpassword");
        } catch (SQLException e) {
            System.err.println("Could not initialize repository: " + e);
            e.printStackTrace(System.err);
            System.exit(1);
        }

        new UserServiceServer(host, port, repository);
    }
}
