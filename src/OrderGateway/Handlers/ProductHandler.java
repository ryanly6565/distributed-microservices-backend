package OrderGateway.Handlers;

import OrderGateway.OrderGatewayServer;
import OrderGateway.Service;
import OrderGateway.ServiceLocator;
import ProductService.DTOs.Requests.CreateProductRequest;
import ProductService.DTOs.Requests.DeleteProductRequest;
import ProductService.DTOs.Requests.ProductPostRequest;
import ProductService.DTOs.Requests.UpdateProductRequest;
import Utilities.Http.Exceptions.BadRequestException;
import Utilities.Http.Exceptions.HttpException;
import Utilities.Http.HttpUtils;
import Utilities.Http.ServiceRequestHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.sql.SQLException;

/**
 * Handles requests directed at the /product endpoint.
 */
public class ProductHandler extends ServiceRequestHandler {
    private final HttpClient client;
    private final OrderGatewayServer server;
    private final ServiceLocator serviceLocator;

    /**
     * Creates a ProductHandler that forwards requests directly to the appropriate ProductService based on productId hash.
     * @param client client to use for forwarding requests
     * @param server server this handler is running on
     * @param serviceLocator helper that handles distribution of load across instances of microservices
     */
    public ProductHandler(HttpClient client, OrderGatewayServer server, ServiceLocator serviceLocator) {
        this.client = client;
        this.server = server;
        this.serviceLocator = serviceLocator;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if (server.isFirstRequest) {
            server.isFirstRequest = false;
            try {
                server.reset();
            } catch(SQLException e)
            {
                throw new IOException("");
            }
        }

        super.handle(exchange);
    }

    @Override
    protected void handleGet(HttpExchange exchange) throws IOException, HttpException {
        int id = parseId(exchange, "/product/");

        // Determine which UserService to contact based on userId hash
        String serviceLocation = serviceLocator.getServiceURL(Service.PRODUCT, id);

        // Create request to the appropriate UserService
        String targetURL = String.format("http://%s/product/%d", serviceLocation, id);
        var request = HttpRequest.newBuilder()
                .uri(URI.create(targetURL))
                .header("Content-Type", "application/json")
                .build();

        // Forward request directly to the appropriate UserService
        try {
            var res = client.send(request, HttpResponse.BodyHandlers.ofString());
            HttpUtils.forwardResponse(exchange, res);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    protected void handlePost(HttpExchange exchange) throws IOException, HttpException {
        // Parse the request body for valid format and extract the product ID
        String rawBody = readBody(exchange);
        var postRequestDTO = decodeString(rawBody, ProductPostRequest.class);
        validatePostBody(rawBody, postRequestDTO);

        // ProductId provided, determine which instance to send to
        String serviceLocation = serviceLocator.getServiceURL(Service.PRODUCT, postRequestDTO.id);

        // Create request to the appropriate UserService
        String targetURL = String.format("http://%s/product", serviceLocation);
        var request = HttpRequest.newBuilder()
                .POST(HttpRequest.BodyPublishers.ofString(rawBody))
                .uri(URI.create(targetURL))
                .header("Content-Type", "application/json")
                .build();

        // Process request and forward response
        try {
            var res = client.send(request, HttpResponse.BodyHandlers.ofString());
            HttpUtils.forwardResponse(exchange, res);
        } catch (InterruptedException e) {
            System.err.println(e.getMessage());
            sendResponse(exchange, 500, null);
        }
    }


    /**
     * Validates that the request POST body contains the necessary fields
     * @param rawBody Entire body as string
     * @param postRequestDTO The shared fields of a POST request extracted
     */
    private void validatePostBody(String rawBody, ProductPostRequest postRequestDTO) throws IOException, BadRequestException {
        switch (postRequestDTO.command.toLowerCase()) {
            case "create" -> decodeString(rawBody, CreateProductRequest.class);
            case "update" -> decodeString(rawBody, UpdateProductRequest.class);
            case "delete" -> decodeString(rawBody, DeleteProductRequest.class);
            default -> throw new BadRequestException("Invalid command");
        }
    }
}
