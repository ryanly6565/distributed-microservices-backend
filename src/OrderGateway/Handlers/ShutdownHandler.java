package OrderGateway.Handlers;

import OrderGateway.OrderGatewayServer;
import OrderGateway.ServiceLocator;
import Utilities.Http.Exceptions.HttpException;
import Utilities.Http.Exceptions.NotFoundException;
import Utilities.Http.ServiceRequestHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.net.http.HttpClient;

/**
 * Handles requests to the order endpoint.
 */
public class ShutdownHandler extends ServiceRequestHandler {
    private final HttpClient client;
    private final OrderGatewayServer server;
    private final ServiceLocator serviceLocator;

    /**
     * Creates an OrderHandler that forwards request to the ISCS located at the given host and port, using the provided
     * HttpClient.
     * @param client client to use for forwarding requests
     * @param server server this handler is running for
     * @param serviceLocator helper that handles distribution of load across instances of microservices
     */
    public ShutdownHandler(HttpClient client, OrderGatewayServer server, ServiceLocator serviceLocator) {
        this.client = client;
        this.server = server;
        this.serviceLocator = serviceLocator;
    }

    @Override
    protected void handleGet(HttpExchange exchange) throws IOException, HttpException {
        throw new NotFoundException("");
    }

    @Override
    protected void handlePost(HttpExchange exchange) throws IOException, HttpException {
        // TODO: Needs slight refactoring since ISCS doesn't exist anymore, can pretty much copy ISCS logic to here

//        byte[] requestBodyBytes = exchange.getRequestBody().readAllBytes();  // Read all bytes at once
//        var i = new String(requestBodyBytes);
//
//        var targetURL = String.format("http://%s:%d/shutdown", iscHost, iscPort);
//        var request = HttpUtils.copyRequest(exchange, targetURL);
//        try {
//            var res = client.send(request, HttpResponse.BodyHandlers.ofString());
//            HttpUtils.forwardResponse(exchange, res);
//        } catch (InterruptedException e) {
//            throw new RuntimeException(e);
//        }
//
//        this.server.stop();
    }
}
