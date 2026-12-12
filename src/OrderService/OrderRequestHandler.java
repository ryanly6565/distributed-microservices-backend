package OrderService;

import OrderService.DTOs.Requests.PlaceOrderRequest;
import OrderService.DTOs.Responses.PlaceOrderResponse;
import OrderService.Data.Order;
import OrderService.Data.OrderRepository;
import Utilities.Data.DuplicateEntityException;
import Utilities.Data.EntityAuthenticationException;
import Utilities.Data.EntityNotFoundException;
import Utilities.Http.Exceptions.*;
import Utilities.Http.ServiceRequestHandler;
import Utilities.Pair;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.util.Optional;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Handles requests sent to the /order endpoint.
 */
public class OrderRequestHandler extends ServiceRequestHandler {
    private final OrderRepository repository;
    private final Pattern userPurchasedPattern = Pattern.compile("/user/purchased/(\\d+)");

    /**
     * Create a OrderRequestHandler that consumes the given order repository.
     * @param repository order repository to use
     */
    public OrderRequestHandler(OrderRepository repository) {
        this.repository = repository;
    }

    @Override
    protected void handlePost(HttpExchange exchange) throws IOException, HttpException {
        var rawBody = readBody(exchange);
        var postBody = decodeString(rawBody, PlaceOrderRequest.class);

        // Parse command and perform appropriate action
        switch (postBody.command.toLowerCase()) {
            case "place order" -> handleCreation(exchange, rawBody);
            default -> sendResponse(exchange, 400, "Unrecognized command.");
        }
    }
    
    @Override
    // We never expect a get request for orders, so this method is for the user/purchased endpoint
    // Assumes user validation is done through OrderGateway
    protected void handleGet(HttpExchange exchange) throws IOException, HttpException {
        String path = exchange.getRequestURI().getPath();
        Matcher matcher = userPurchasedPattern.matcher(path);
        
        if (matcher.matches()) {
                int userId = Integer.parseInt(matcher.group(1));
                Map<Integer, Integer> purchases = repository.getPurchases(userId);
                // Send response
                sendResponse(exchange, 200, purchases);
        }
        else {
                // Send response
                sendResponse(exchange, 500, "Failed to parse header.");
        }
    }

    /**
     * Handles a request to place a new order.
     * @param exchange exchange through which to communicate
     * @param rawBody full request body converted into string
     * @throws IOException if unable to parse body or return response
     * @throws HttpException if there is an issue processing the request
     */
    private void handleCreation(HttpExchange exchange, String rawBody) throws IOException, HttpException {
        var input = decodeString(rawBody, PlaceOrderRequest.class);
        Order order;
        try {
            order = repository.create(input.productId, input.userId, input.quantity);
        } catch (Exception e) {
            throw new ConflictException(String.format("SQL failure %s.", e.getMessage()));
	}
        var dto = new PlaceOrderResponse(order.id, order.productId, order.userId, order.quantity, "Success");
        sendResponse(exchange, 200, dto);
    }


}

