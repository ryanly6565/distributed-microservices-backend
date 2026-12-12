package ProductService;

import ProductService.Data.ProductRepository;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

/**
 * A server for the Product Service.
 */
public class ProductServiceServer {
    private final HttpServer server;

    /**
     * Start up an HttpServer for the UserService on the given host and port.
     * @param host Host to run server on
     * @param port Port to run server on
     * @param repository Product repository to use
     * @throws IOException
     */
    public ProductServiceServer(String host, int port, ProductRepository repository) throws IOException {
        server = HttpServer.create(new InetSocketAddress(host, port), 0);
        server.setExecutor(Executors.newFixedThreadPool(64));
        server.createContext("/product", new ProductRequestHandler(repository));
        server.createContext("/shutdown", new ShutdownProductRequestHandler(this));
        server.start();
    }

    /**
     * Stops the currently running server.
     */
    public void stop() {
        this.server.stop(0);
    }
}
