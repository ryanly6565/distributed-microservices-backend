package Utilities.Http;

import Utilities.Http.Exceptions.BadRequestException;
import Utilities.Http.Exceptions.HttpException;
import Utilities.Pair;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * Abstract class representing a Request Handler for a microservice. This class handles and provides methods
 * corresponding to parsing the Http method, the JSON body, and handling exceptions.
 */
abstract public class ServiceRequestHandler implements HttpHandler {
    protected final JsonMapper mapper;

    public ServiceRequestHandler() {
        mapper = JsonMapper.builder()
                .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .enable(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT)
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .disable(DeserializationFeature.ACCEPT_FLOAT_AS_INT)
                .disable(SerializationFeature.FAIL_ON_EMPTY_BEANS)
                .build();
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        var method = exchange.getRequestMethod();
        try {
            switch (method.toLowerCase()) {
                case "get" -> handleGet(exchange);
                case "post" -> handlePost(exchange);
                default -> sendResponse(exchange, 404, "Unexpected method provided");
            }
        } catch (Exception e) {
            handleException(e, exchange);
        } finally {
            exchange.close();
            System.out.printf("[%s] %s %s - [%d]\n", new Date(), method, exchange.getRequestURI(), exchange.getResponseCode());
        }
    }

    /**
     * Called when a GET request is received.
     * @param exchange HttpExchange to work with
     * @throws HttpException if processing the request results in a 400+ error
     * @throws IOException
     */
    protected abstract void handleGet(HttpExchange exchange) throws IOException, HttpException;

    /**
     * Called when a POST request is received.
     * @param exchange HttpExchange to work with
     * @throws HttpException if processing the request results in a 400+ error
     * @throws IOException
     */
    protected abstract void handlePost(HttpExchange exchange) throws IOException, HttpException;

    /**
     * Handles an exception thrown during the exchange process.
     * @param e The exception that was thrown.
     * @param exchange The HttpExchange being handled when the exception was thrown.
     */
    protected void handleException(Exception e, HttpExchange exchange) {
        try {
            if (e instanceof HttpException httpException) {
                // NOTE: Currently ignoring error details and returning empty JSON
                sendResponse(exchange, httpException.statusCode, null);
            } else {
                // Unexpected exception, return 500 Internal Server Error
                // NOTE: For now return an empty body as specified, can be changed later
                e.printStackTrace(System.out);
                sendResponse(exchange, 500, null);
            }
        } catch (Exception e1) {
            System.err.println("Error handling exception: " + e1.getMessage());
        }
    }

    /**
     * Reads the body from the request stream and converts it into a String.
     * @param exchange Exchange from which to read body.
     * @return A string representing the entire request body.
     * @throws IOException if there is an issue reading from the request stream.
     */
    protected String readBody(HttpExchange exchange) throws IOException {
        var bytes = exchange.getRequestBody().readAllBytes();
        return new String(bytes, StandardCharsets.UTF_8);
    }

    /**
     * Attempts to decode the provided JSON string into the provided type.
     * @param text The JSON string to decode.
     * @param type The type reference of the type to decode to.
     * @return The object decoded from the JSON string
     * @param <T> The type of object expected
     * @throws IOException Thrown when there is an error converting the string into an object
     * @throws BadRequestException if the text is missing required fields or has invalid values from the expected type
     */
    protected <T> T decodeString(String text, Class<T> type) throws IOException, BadRequestException {
        T decoded;
        try {
            decoded = mapper.readValue(text, type);
        } catch (JsonProcessingException e) {
            throw new BadRequestException("Error parsing JSON.");
        }

        return decoded;
    }

    /**
     * Parses the id provided in the endpoint path. It is expected that the path terminates with the id argument.
     * @param exchange exchange containing request
     * @param seperator the endpoint name
     * @return the id provided in the path
     * @throws BadRequestException if an id is not provided or is not an integer
     */
    final protected int parseId(HttpExchange exchange, String seperator) throws BadRequestException {
        var parts = exchange.getRequestURI().getPath().split(seperator);
        if (parts.length != 2) {
            throw new BadRequestException(new Pair<String, String>("id", "Id must be provided in path."));
        }

        // Verify that userId matches expected type
        int id;
        try {
            id = Integer.parseInt(parts[1]);
        } catch (NumberFormatException e) {
            throw new BadRequestException(new Pair<>("id", "Id must be an integer."));
        }
        return id;
    }

    /**
     * Attempts to send an response through the given exchange with the given status code and response body message.
     * @param exchange The exchange to sent the response through
     * @param statusCode The status code to respond with
     * @param bodyObject An optional object to include in the response body, defaults to empty JSON object if null
     * @throws IOException Thrown when there is an issue sending the response
     */
    protected void sendResponse(HttpExchange exchange, int statusCode, Object bodyObject) throws IOException {
        // Set up response headers and JSON body, defaulting to empty JSON body if none provided
        String jsonBody = (bodyObject == null) ? "{}": mapper.writeValueAsString(bodyObject);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(statusCode, jsonBody.length());

        // Write JSON body and close response body stream
        var os = exchange.getResponseBody();
        os.write(jsonBody.getBytes(StandardCharsets.UTF_8));
        os.flush();
        os.close();
    }
}
