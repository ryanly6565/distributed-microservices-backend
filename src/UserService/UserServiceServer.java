package UserService;

import UserService.Data.InMemoryUserRepository;
import UserService.Data.SQLiteUserRepository;
import UserService.Data.UserRepository;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.sql.SQLException;
import java.util.concurrent.Executors;
import java.net.InetAddress;

/**
 * Class used to instantiate a User Service server on the given host and port.
 */
public class UserServiceServer {
    private final HttpServer server;

    /**
     * Start up an HttpServer for the UserService on the given host and port.
     * @param host Host to run server on
     * @param port Port to run server on
     * @param repository User repository to use
     * @throws IOException
     */
    public UserServiceServer(String host, int port, UserRepository repository) throws IOException {
        server = HttpServer.create(new InetSocketAddress(InetAddress.getByName("0.0.0.0"), port), 0);
        server.setExecutor(Executors.newFixedThreadPool(64));
        server.createContext("/user", new UserRequestHandler(repository));
        server.createContext("/shutdown", new ShutdownUserRequestHandler(this));
        server.start();
    }

    /**
     * Stops the currently running server.
     */
    public void stop() {
        this.server.stop(0);
    }
}
