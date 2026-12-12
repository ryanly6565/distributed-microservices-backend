package OrderGateway.Handlers;

import OrderGateway.OrderGatewayServer;
import OrderGateway.Service;
import OrderGateway.ServiceLocator;
import UserService.DTOs.Requests.CreateUserRequest;
import UserService.DTOs.Requests.DeleteUserRequest;
import UserService.DTOs.Requests.UpdateUserRequest;
import UserService.DTOs.Requests.UserPostRequest;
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
 * Handles requests directed at the /user endpoint, routing to the appropriate VM based on userId hash.
 */
public class UserHandler extends ServiceRequestHandler {
    private final HttpClient client;
    private final OrderGatewayServer server;
    private final ServiceLocator serviceLocator;

    /**
     * Creates a UserHandler that forwards requests directly to the appropriate UserService based on userId hash.
     * @param client client to use for forwarding requests
     * @param server the OrderServiceServer instance containing VM mapping information
     * @param serviceLocator helper that handles distribution of load across instances of microservices
     */
    public UserHandler(HttpClient client, OrderGatewayServer server, ServiceLocator serviceLocator) {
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
            } catch(SQLException e) {
                throw new IOException("Failed to reset database");
            }
        }

        super.handle(exchange);
    }

    @Override
    protected void handleGet(HttpExchange exchange) throws IOException, HttpException {
        int userId = parseId(exchange, "/user/");

        // Determine which UserService to contact based on userId hash
        String serviceLocation = serviceLocator.getServiceURL(Service.USER, userId);

        // Create request to the appropriate UserService
        String targetURL = String.format("http://%s/user/%d", serviceLocation, userId);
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
        // Parse the request body for valid format and extract the user ID
        String rawBody = readBody(exchange);
        var postRequestDTO = decodeString(rawBody, UserPostRequest.class);
        validatePostRequestBody(rawBody, postRequestDTO);

        // UserId provided, determine which instance to send to
        String serviceLocation = serviceLocator.getServiceURL(Service.USER, postRequestDTO.id);

        // Create request to the appropriate UserService
        String targetURL = String.format("http://%s/user", serviceLocation);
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
     * @param postRequest The basic fields of a POST request including command
     */
    private void validatePostRequestBody(String rawBody, UserPostRequest postRequest) throws IOException, BadRequestException {
        switch (postRequest.command.toLowerCase()) {
            case "create" -> decodeString(rawBody, CreateUserRequest.class);
            case "update" -> decodeString(rawBody, UpdateUserRequest.class);
            case "delete" -> decodeString(rawBody, DeleteUserRequest.class);
            default -> throw new BadRequestException("Invalid command");
        }
    }
}