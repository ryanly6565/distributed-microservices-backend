package OrderGateway;

import OrderGateway.Handlers.*;
import com.sun.net.httpserver.HttpServer;

import java.net.InetAddress;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.http.HttpClient;
import java.sql.SQLException;
import java.time.Duration;
import java.util.concurrent.Executors;

/**
 * A server for the Order Gateway.
 */
public class OrderGatewayServer {
    private final HttpServer server;
    private final HttpClient client;
    public boolean isFirstRequest = true;
    private final ServiceLocator serviceLocator;

    /**
     * Starts a server running the Order Gateway on the given host and port, with requests forwarded to the ISC service
     * located at the given host and port.
     * @param host host to run server on
     * @param port port to run server on
     * @param serviceLocator service locator to help locate instances of services
     * @throws IOException if there is an error starting the server
     */
    public OrderGatewayServer(String host, int port, ServiceLocator serviceLocator) throws IOException {
        client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        // Create the OrderHandler that will handle both /order and /user/purchased endpoints
        this.serviceLocator = serviceLocator;
        OrderHandler orderHandler = new OrderHandler(client, this, serviceLocator);

        server = HttpServer.create(new InetSocketAddress(InetAddress.getByName(host), port), 0);
        server.setExecutor(Executors.newFixedThreadPool(164));
        server.createContext("/user", new UserHandler(client, this, serviceLocator));
        server.createContext("/product", new ProductHandler(client, this, serviceLocator));
        server.createContext("/order", orderHandler);
        server.createContext("/user/purchased/", orderHandler);
        server.createContext("/restart", new RestartHandler(client, this));
        server.createContext("/shutdown", new ShutdownHandler(client, this, serviceLocator));

        server.start();
    }

    /**
     * Reset the database.
     */
    public void reset() throws SQLException {
        // TODO: Needs to be refactored to work with multiple instances on VMs, perhaps add /reset endpoint to internal services?
//        PostgresUserRepository userRepository = new PostgresUserRepository("jdbc:postgresql://localhost:5433/a2", "postgres",
//                "testpassword");
//        userRepository.wipe();
//        PostgresProductRepository productRepository = new PostgresProductRepository("jdbc:postgresql://localhost:5434/a2", "postgres",
//                "testpassword");
//        productRepository.wipe();
//        orderRepository.wipe();
    }

    /**
     * Stops the currently running server.
     */
    public void stop() {
        this.server.stop(0);
    }
}
