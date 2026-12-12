package LoadGenerator.Generators;

import LoadGenerator.ServiceCommand;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.net.URI;
import java.net.http.HttpRequest;
import java.util.Random;

/**
 * Generates requests for the Order service.
 */
public class OrderRequestGenerator extends RequestGenerator {
    private final String orderServiceURL; // Store since getting orders is directed at /user endpoint
    private final String baseURL;
    private final Random productRandom; // Use for generating/aligning product ids

    public OrderRequestGenerator(String baseURL, Random rand, int seed) {
        super(rand);
        this.orderServiceURL = baseURL;
        this.baseURL = baseURL + "/order/";
        this.productRandom = new Random(seed);
    }

    /**
     * Constructs a request to the Order service of the given command type with randomly generated values.
     * @param command The command/method to generate a request for
     * @return A constructed request with random values for the given command/method type.
     */
    public HttpRequest buildRequest(ServiceCommand command) {
        return switch (command) {
            case GET -> buildGetRequest();
            case PLACE -> buildPlaceRequest();
            default -> throw new IllegalStateException("Command must be one of GET, PLACE");
        };
    }

    /**
     * Builds a GET request for a random user's orders.
     * @return A constructed request directed at the get orders endpoint.
     */
    private HttpRequest buildGetRequest() {
        String url = String.format("%s/user/purchased/%d", orderServiceURL, randInt());
        return HttpRequest.newBuilder()
                .uri(URI.create(url))
                .headers("Content-Type", "application/json")
                .build();
    }

    /**
     * Builds a Place Order request using randomly generated values.
     * @return A HttpRequest directed at the place order endpoint.
     */
    private HttpRequest buildPlaceRequest() {
        ObjectNode bodyNode = createPlaceOrderBody();
        try {
            return HttpRequest.newBuilder()
                    .uri(URI.create(baseURL))
                    .headers("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(bodyNode)))
                    .build();
        } catch (JsonProcessingException e) {
            return null;
        }
    }

    /**
     * Creates the body for a place order request.
     * @return An ObjectNode representing the body of a place order request.
     */
    private ObjectNode createPlaceOrderBody() {
        ObjectNode body = mapper.createObjectNode();
        body.put("command", "place order");
        body.put("user_id", randInt());
        body.put("product_id", randInt(productRandom));
        body.put("quantity", (int) (Math.random() * 50)); // Use Math.random to avoid moving sequence in Random

        // Align Randoms for user and product generation to match POST requests
        // user_id alignment: 3x randString
        for (int i = 0; i < 3; i++) { randString(); }

        // product_id alignment: 2x randString, 1x randFloat, 1x randInt
        randString(productRandom);
        randString(productRandom);
        randFloat(productRandom);
        randInt(productRandom);

        return body;
    }
}
