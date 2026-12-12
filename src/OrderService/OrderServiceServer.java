package OrderService;

import OrderService.Data.OrderRepository;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

/**
 * A server for the internal Order Service.
 */
public class OrderServiceServer {
    private final HttpServer server;

    /**
     * Start up an HttpServer for the internal OrderService on the given host and port.
     * @param host Host to run server on
     * @param port Port to run server on
     * @param repository Order repository to use
     * @throws IOException
     */
    public OrderServiceServer(String host, int port, OrderRepository repository) throws IOException {
	OrderRequestHandler orderRequestHandler = new OrderRequestHandler(repository);
        server = HttpServer.create(new InetSocketAddress(host, port), 0);
        server.setExecutor(Executors.newFixedThreadPool(64));
        server.createContext("/order", orderRequestHandler);
	server.createContext("/user/purchased", orderRequestHandler);
        server.start();
    }

    /**
     * Stops the currently running server.
     */
    public void stop() {
        this.server.stop(0);
    }
}

