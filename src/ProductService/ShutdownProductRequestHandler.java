package ProductService;

import ProductService.DTOs.Requests.UpdateProductRequest;
import ProductService.DTOs.Responses.ProductResponseDTO;
import ProductService.Data.Product;
import Utilities.Data.EntityNotFoundException;
import Utilities.Http.Exceptions.HttpException;
import Utilities.Http.Exceptions.NotFoundException;
import Utilities.Http.ServiceRequestHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;

/**
 * Handles requests to the order endpoint.
 */
public class ShutdownProductRequestHandler extends ServiceRequestHandler {
    private final ProductServiceServer server;

    /**
     * Creates an OrderHandler that forwards request to the ISCS located at the given host and port, using the provided
     * HttpClient.
     * @param server server this handler is running for
     */
    public ShutdownProductRequestHandler(ProductServiceServer server) {
        this.server = server;
    }

    @Override
    protected void handleGet(HttpExchange exchange) throws IOException, HttpException {
        throw new NotFoundException("");
    }

    @Override
    protected void handlePost(HttpExchange exchange) throws IOException, HttpException {
        sendResponse(exchange, 200, "{}");
        this.server.stop();
    }
}
