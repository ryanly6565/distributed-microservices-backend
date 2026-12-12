package UserService;

import UserService.DTOs.Requests.*;
import UserService.DTOs.Responses.*;
import UserService.Data.User;
import UserService.Data.UserRepository;
import Utilities.Data.*;
import Utilities.Http.Exceptions.*;
import Utilities.Http.ServiceRequestHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.util.Optional;

/**
 * Handles requests to the /user endpoint.
 */
public class UserRequestHandler extends ServiceRequestHandler {
    private final UserRepository repository;

    /**
     * Creates a UserRequestHandler that consumes the given user repository.
     */
    public UserRequestHandler(UserRepository repository) {
        this.repository = repository;
    }

    @Override
    protected void handleGet(HttpExchange exchange) throws IOException, HttpException {
        // Check if id is provided and user matching it exists
        int userId = parseId(exchange, "/user/");
        Optional<User> userOpt = repository.getUser(userId);
        if (userOpt.isEmpty()) {
            throw new NotFoundException("User with given id not found.");
        }

        User user = userOpt.get();
        var dto = new UserResponseDTO(user.id, user.username, user.email, user.getPassword());
        sendResponse(exchange, 200, dto);
    }

    @Override
    protected void handlePost(HttpExchange exchange) throws IOException, HttpException {
        // First verify that valid request is given
        var rawBody = readBody(exchange);
        var postRequestDTO = decodeString(rawBody, UserPostRequest.class);

        // Basic parameters are provided, perform appropriate command
        switch (postRequestDTO.command.toLowerCase()) {
            case "create" -> handleCreation(exchange, rawBody);
            case "delete" -> handleDeletion(exchange, rawBody);
            case "update" -> handleUpdate(exchange, rawBody);
            default -> sendResponse(exchange, 400, "Invalid command.");
        }
    }

    /**
     * Handles the creation of a new user.
     * @param exchange HttpExchange to communicate with.
     * @param rawBody The full request body.
     * @throws IOException Thrown when there is an issue communicating with the exchange
     * @throws HttpException Thrown when there is an issue with the request.
     */
    private void handleCreation(HttpExchange exchange, String rawBody) throws IOException, HttpException {
        var input = decodeString(rawBody, CreateUserRequest.class);
        User user;
        try {
            user = repository.createUser(input.id, input.username, input.email, input.password);
        } catch (DuplicateEntityException e) {
            throw new ConflictException(String.format("User with id %d already exists", input.id));
        }

        UserResponseDTO responseDTO = new UserResponseDTO(user.id, user.username, user.email, user.getPassword());
        sendResponse(exchange, 200, responseDTO);
    }

    /**
     * Handles the deletion of a new user.
     * @param exchange HttpExchange to communicate with.
     * @param rawBody The full request body.
     * @throws IOException Thrown when there is an issue communicating with the exchange.
     * @throws HttpException Thrown when there is an issue with the request.
     */
    private void handleDeletion(HttpExchange exchange, String rawBody) throws IOException, HttpException {
        var input = decodeString(rawBody, DeleteUserRequest.class);
        try {
            repository.deleteUser(input.id, input.username, input.email, input.password);
        } catch (EntityNotFoundException e) {
            throw new NotFoundException(String.format("User with id %d does not exist", input.id));
        } catch (EntityAuthenticationException e) {
            throw new UnauthorizedException("One or more fields do not match.");
        }

        sendResponse(exchange, 200, null);
    }

    /**
     * Handles updating a user.
     * @param exchange exchange to communicate through
     * @param rawBody full request body
     * @throws IOException if there is an issue reading/writing with the exchange
     * @throws HttpException if there is an issue fulfilling the request
     */
    private void handleUpdate(HttpExchange exchange, String rawBody) throws IOException, HttpException {
        var input = decodeString(rawBody, UpdateUserRequest.class);
        User user;
        try {
            user = repository.updateUser(input.id, input.username, input.email, input.password);
        } catch (EntityNotFoundException e) {
            throw new NotFoundException(String.format("User with id %d does not exist", input.id));
        }

        UserResponseDTO responseDTO = new UserResponseDTO(user.id, user.username, user.email, user.getPassword());
        sendResponse(exchange, 200, responseDTO);
    }
}
