package OrderGateway.Handlers;

import OrderService.DTOs.Responses.ErrorStatusResponse;
import OrderGateway.OrderGatewayServer;
import Utilities.Http.Exceptions.HttpException;
import Utilities.Http.Exceptions.NotFoundException;
import Utilities.Http.ServiceRequestHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.net.http.HttpClient;

/**
 * Handles requests to the order endpoint.
 */
public class RestartHandler extends ServiceRequestHandler {
    private final HttpClient client;
    private final OrderGatewayServer server;

    /**
     * Creates an OrderHandler that forwards request to the ISCS located at the given host and port, using the provided
     * HttpClient.
     * @param client client to use for forwarding requests
     * @param server server this handler is running for
     */
    public RestartHandler(HttpClient client, OrderGatewayServer server) {
        this.client = client;
        this.server = server;
    }

    @Override
    protected void handleGet(HttpExchange exchange) throws IOException, HttpException {
        throw new NotFoundException("");
    }

    @Override
    protected void handlePost(HttpExchange exchange) throws IOException, HttpException {
        // if restart is not the first request
        if (server.isFirstRequest) {
            server.isFirstRequest = false;
        }
        sendResponse(exchange, 200, "{}");
    }

    @Override
    protected void handleException(Exception e, HttpExchange exchange) {
        try {
            if (e instanceof HttpException httpException) {
                System.out.printf("[Exception] %s: %s\n", e.getClass().getName(), httpException.errorDetails);
                sendResponse(exchange, httpException.statusCode, new ErrorStatusResponse("Invalid Request."));
            } else {
                sendResponse(exchange, 500, null);
            }
        } catch (Exception e1) {
            System.err.println("Error handling exception: " + e1.getMessage());
        }
    }
}
