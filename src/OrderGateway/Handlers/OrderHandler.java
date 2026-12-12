package OrderGateway.Handlers;

import OrderGateway.Service;
import OrderService.DTOs.Requests.PlaceOrderRequest;
import OrderService.DTOs.Responses.ErrorStatusResponse;
import OrderGateway.OrderGatewayServer;
import OrderGateway.ServiceLocator;
import ProductService.DTOs.Responses.ProductResponseDTO;
import Utilities.Http.Exceptions.*;
import Utilities.Http.HttpUtils;
import Utilities.Http.ServiceRequestHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.sql.SQLException;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Handles requests to the order endpoint.
 */
public class OrderHandler extends ServiceRequestHandler {
    private final HttpClient client;
    private final OrderGatewayServer server;
    private final ServiceLocator serviceLocator;

    private final Pattern userPurchasedPattern = Pattern.compile("/user/purchased/(\\d+)");

    /**
     * Creates a ProductHandler that forwards requests directly to the appropriate OrderService using hashing.
     * @param client client to use for forwarding requests
     * @param server server this handler is running on
     * @param serviceLocator helper that handles distribution of load across instances of microservices
     */
    public OrderHandler(HttpClient client, OrderGatewayServer server, ServiceLocator serviceLocator) {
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
        String path = exchange.getRequestURI().getPath();
        Matcher matcher = userPurchasedPattern.matcher(path);

        if (matcher.matches()) {
            // Extract user ID from path
            int userId = Integer.parseInt(matcher.group(1));
            handleUserPurchased(exchange, userId);
        } else {
            throw new NotFoundException("");
        }
    }

    /**
     * Handles GET requests to /user/purchased/{userId}
     * @param exchange the HTTP exchange
     * @param userId the ID of the user
     * @throws IOException if an I/O error occurs
     * @throws HttpException if a HTTP error occurs
     */
    private void handleUserPurchased(HttpExchange exchange, int userId) throws IOException, HttpException {
        // First verify user exists
        String userServiceLocation = serviceLocator.getServiceURL(Service.USER, userId);
        String checkUserURL = String.format("http://%s/user/%d", userServiceLocation, userId);
        var checkUserRequest = HttpRequest.newBuilder()
                .GET()
                .uri(URI.create(checkUserURL))
                .build();

        // Send and verify request returns 200 status
        try {
            var response = client.send(checkUserRequest, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new NotFoundException("User not found");
            }
        } catch (InterruptedException e) {
            throw new InternalException("Error checking user existence: " + e.getMessage());
        }

        // User exists, fetch orders from internal OrderService (distributed based on userId)
        String orderServiceLocation = serviceLocator.getServiceURL(Service.ORDER, userId);
        String fetchOrdersURL = String.format("http://%s/user/purchased/%d", orderServiceLocation, userId);
        var fetchOrdersRequest = HttpRequest.newBuilder()
                .GET()
                .uri(URI.create(fetchOrdersURL))
                .build();

        try {
            var response = client.send(fetchOrdersRequest, HttpResponse.BodyHandlers.ofString());
            HttpUtils.forwardResponse(exchange, response);
        } catch (InterruptedException e) {
            throw new InternalException("Error fetching orders: " + e.getMessage());
        }
    }

    @Override
    protected void handlePost(HttpExchange exchange) throws IOException, HttpException {
        // Decode body
        var body = readBody(exchange);
        var placeOrderRequest = decodeString(body, PlaceOrderRequest.class);

        // Verify user and product both exist
        var userFuture = checkUserExists(placeOrderRequest.userId);
        var productFuture = checkProductExists(placeOrderRequest.productId);
        var userResponse = userFuture.join();
        var productResponse = productFuture.join();

        if (userResponse.statusCode() >= 400 || productResponse.statusCode() >= 400) {
            // Should only return 404 or 500
            if (userResponse.statusCode() == 404 || productResponse.statusCode() == 404) {
                throw new NotFoundException("Invalid Request");
            } else {
                throw new InternalException("Something went wrong");
            }
        }

        // Decode body and perform product update
        var productInfo = decodeString(productResponse.body(), ProductResponseDTO.class);
        performUpdateProduct(placeOrderRequest.quantity, productInfo);

        // Finally, send request to internal OrderService and return response
        var response = sendOrderRequest(placeOrderRequest);
        HttpUtils.forwardResponse(exchange, response);
    }

    /**
     * Performs the POST request to the product service to update the product quantity.
     * @param orderQuantity the desired quantity for the order
     * @param productData data from product GET request
     * @throws HttpException if the quantity exceeds the limit or if the product service responds with an error
     * @throws IOException if there is an error encoding the request body
     */
    private void performUpdateProduct(int orderQuantity, ProductResponseDTO productData) throws HttpException, IOException {
        if (orderQuantity > productData.quantity()) {
            throw new ConflictException("Exceeded quantity limit");
        }

        // Get location of product service and URL
        String serviceLocation = serviceLocator.getServiceURL(Service.PRODUCT, productData.id());
        String targetURL = String.format("http://%s/product/", serviceLocation);

        // Set up request body
        int newQuantity = productData.quantity() - orderQuantity;
        var reqBody = mapper.createObjectNode();
        reqBody.put("command", "update");
        reqBody.put("id", productData.id());
        reqBody.put("quantity", newQuantity);

        // Set up and send request
        HttpRequest request = HttpRequest.newBuilder()
                .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(reqBody)))
                .uri(URI.create(targetURL))
                .header("Content-Type", "application/json")
                .build();
        try {
            var response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 400) {
                throw new InternalException("Product service responded with error");
            }
        } catch (InterruptedException e) {
            throw new InternalException("Error sending update product request");
        }

    }

    /**
     * Sends a place order request to the internal OrderService. This should only be called after all the steps for
     * confirming an order is valid have been completed.
     * @param orderData data from place order request
     * @throws HttpException if the order service responds with an error
     * @throws IOException if there is an issue encoding the request body
     * @return the response from the OrderService
     */
    private HttpResponse<String> sendOrderRequest(PlaceOrderRequest orderData) throws HttpException, IOException {
        // NOTE: Will currently distribute load using userId of request to determine which OrderService
        String serviceLocation = serviceLocator.getServiceURL(Service.ORDER, orderData.userId);
        String targetURL = String.format("http://%s/order/", serviceLocation);
        HttpRequest request = HttpRequest.newBuilder()
                .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(orderData)))
                .uri(URI.create(targetURL))
                .build();

        // Send place order request to internal OrderService
        try {
            return client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (InterruptedException e) {
            throw new InternalException("Error sending order request");
        }
    }

    /**
     * Returns a future containing the response from a GET request for the given user.
     * @param userId id of user to check
     * @return A future containing the HttpResponse from the UserService
     */
    private CompletableFuture<HttpResponse<String>> checkUserExists(int userId) {
        String serviceLocation = serviceLocator.getServiceURL(Service.USER, userId);
        String targetURL = String.format("http://%s/user/%d", serviceLocation, userId);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(targetURL))
                .build();
        return client.sendAsync(request, HttpResponse.BodyHandlers.ofString());
    }

    /**
     * Returns a future containing the response from a GET request for the given product.
     * @param productId id of product to check
     * @return A future containing the response from a GET request for the given product.
     */
    private CompletableFuture<HttpResponse<String>> checkProductExists(int productId) {
        String serviceLocation = serviceLocator.getServiceURL(Service.PRODUCT, productId);
        String targetURL = String.format("http://%s/product/%d", serviceLocation, productId);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(targetURL))
                .build();
        return client.sendAsync(request, HttpResponse.BodyHandlers.ofString());
    }

    @Override
    protected void handleException(Exception e, HttpExchange exchange) {
        try {
            if (e instanceof HttpException httpException) {
                System.out.println(httpException.getMessage());
                String message = (e instanceof BadRequestException) ? "Invalid Request" : e.getMessage();
                sendResponse(exchange, httpException.statusCode, new ErrorStatusResponse(message));
            } else {
                System.err.println(e.getMessage());
                sendResponse(exchange, 500, new ErrorStatusResponse("Something went wrong"));
            }
        } catch (Exception e1) {
            System.err.println("Error handling exception: " + e1.getMessage());
        }
    }
}
