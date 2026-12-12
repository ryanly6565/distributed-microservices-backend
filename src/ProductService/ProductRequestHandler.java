package ProductService;

import ProductService.DTOs.Requests.CreateProductRequest;
import ProductService.DTOs.Requests.DeleteProductRequest;
import ProductService.DTOs.Requests.ProductPostRequest;
import ProductService.DTOs.Requests.UpdateProductRequest;
import ProductService.DTOs.Responses.ProductResponseDTO;
import ProductService.Data.Product;
import ProductService.Data.ProductRepository;
import Utilities.Data.DuplicateEntityException;
import Utilities.Data.EntityAuthenticationException;
import Utilities.Data.EntityNotFoundException;
import Utilities.Http.Exceptions.*;
import Utilities.Http.ServiceRequestHandler;
import Utilities.Pair;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.util.Optional;

/**
 * Handles requests sent to the /product endpoint.
 */
public class ProductRequestHandler extends ServiceRequestHandler {
    private final ProductRepository repository;

    /**
     * Create a ProductRequestHandler that consumes the given product repository.
     * @param repository product repository to use
     */
    public ProductRequestHandler(ProductRepository repository) {
        this.repository = repository;
    }

    @Override
    protected void handleGet(HttpExchange exchange) throws IOException, HttpException {
        // Verify productId is provided in path
        var parts = exchange.getRequestURI().getPath().split("/product/");
        if (parts.length != 2) {
            throw new BadRequestException(new Pair<String, String>("id", "Product id must be provided in path."));
        }

        // Verify that productId matches expected type
        int productId;
        try {
            productId = Integer.parseInt(parts[1]);
        } catch (NumberFormatException e) {
            throw new BadRequestException(new Pair<>("id", "Product id must be an integer."));
        }

        // Check if product with given id exists
        Optional<Product> product = repository.getById(productId);
        if (product.isEmpty()) {
            throw new NotFoundException("Product with given id not found.");
        }

        // NOTE: DTO is currently same as entity
        var dto = new ProductResponseDTO(product.get().id, product.get().name, product.get().description,
                product.get().price, product.get().quantity);
        sendResponse(exchange, 200, dto);
    }

    @Override
    protected void handlePost(HttpExchange exchange) throws IOException, HttpException {
        var rawBody = readBody(exchange);
        var postBody = decodeString(rawBody, ProductPostRequest.class);

        // Parse command and perform appropriate action
        switch (postBody.command.toLowerCase()) {
            case "create" -> handleCreation(exchange, rawBody);
            case "update" -> handleUpdate(exchange, rawBody);
            case "delete" -> handleDeletion(exchange, rawBody);
            default -> sendResponse(exchange, 400, "Unrecognized command.");
        }
    }

    /**
     * Handles a request to create a new product.
     * @param exchange exchange through which to communicate
     * @param rawBody full request body converted into string
     * @throws IOException if unable to parse body or return response
     * @throws HttpException if there is an issue processing the request
     */
    private void handleCreation(HttpExchange exchange, String rawBody) throws IOException, HttpException {
        var input = decodeString(rawBody, CreateProductRequest.class);
        Product product;
        try {
            product = repository.create(input.id, input.name, input.description, input.price, input.quantity);
        } catch (DuplicateEntityException e) {
            throw new ConflictException(String.format("Product with id %s already exists.", input.id));
        }

        var dto = new ProductResponseDTO(product.id, product.name, product.description, product.price, product.quantity);
        sendResponse(exchange, 200, dto);
    }

    /**
     * Handles a request to update an existing product.
     * @param exchange exchange through which to communicate
     * @param rawBody full request body converted into string
     * @throws IOException if unable to parse body or return response
     * @throws HttpException if there is an issue processing the request
     */
    private void handleUpdate(HttpExchange exchange, String rawBody) throws IOException, HttpException {
        var input = decodeString(rawBody, UpdateProductRequest.class);
        Product product;
        try {
            product = repository.update(input.id, input.name, input.description, input.price, input.quantity);
        } catch (EntityNotFoundException e) {
            throw new NotFoundException(String.format("Product with id %s does not exist.", input.id));
        }

        var dto = new ProductResponseDTO(product.id, product.name, product.description, product.price, product.quantity);
        sendResponse(exchange, 200, dto);
    }

    /**
     * Handles a request o delete a product.
     * @param exchange exchange through which to communicate
     * @param rawBody full request body converted into string
     * @throws IOException if unable to parse body or return response
     * @throws HttpException if there is an issue processing the request
     */
    private void handleDeletion(HttpExchange exchange, String rawBody) throws IOException, HttpException {
        var input = decodeString(rawBody, DeleteProductRequest.class);
        try {
            repository.delete(input.id, input.name, input.price, input.quantity);
        } catch (EntityAuthenticationException e) {
            throw new UnauthorizedException("One or more fields do not match");
        } catch (EntityNotFoundException e) {
            throw new NotFoundException(String.format("Product with id %s does not exist.", input.id));
        }

        sendResponse(exchange, 200, null);
    }
}
