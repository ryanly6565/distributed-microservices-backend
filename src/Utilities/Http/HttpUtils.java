package Utilities.Http;

import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/**
 * Contains utilities for working with Http requests and responses.
 */
public class HttpUtils {
    /**
     * Creates a new request from the current one, directed at the provided URL.
     * @param exchange exchange containing request to be copied
     * @param targetURL destination of new request
     * @return copied request target at targetURL
     * @throws IOException if there is an issue reading the request body
     */
    public static HttpRequest copyRequest(HttpExchange exchange, String targetURL) throws IOException {
        byte[] body = exchange.getRequestBody().readAllBytes();
        return HttpRequest.newBuilder()
                .method(exchange.getRequestMethod(), HttpRequest.BodyPublishers.ofByteArray(body))
                .uri(URI.create(targetURL))
                .build();
    }

    /**
     * Forwards the provided HttpResponse to the response associated with the given HttpExchange.
     * @param exchange exchange to which response is to be forwarded
     * @param response the response to forward
     * @throws IOException if there is an issue interacting with the exchange
     */
    public static void forwardResponse(HttpExchange exchange, HttpResponse<String> response) throws IOException {
        // Set/copy headers
        String body = response.body();
        exchange.getResponseHeaders().putAll(response.headers().map());
        exchange.sendResponseHeaders(response.statusCode(), body.length());

        // Copy response body
        var outputStream = exchange.getResponseBody();
        outputStream.write(body.getBytes());
        outputStream.close();
    }
}
