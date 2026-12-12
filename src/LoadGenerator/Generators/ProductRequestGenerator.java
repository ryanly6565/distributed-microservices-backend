package LoadGenerator.Generators;

import LoadGenerator.ServiceCommand;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.net.URI;
import java.net.http.HttpRequest;
import java.util.Random;

/**
 * Generates requests for the Product service.
 */
public class ProductRequestGenerator extends RequestGenerator {
    private final String baseURL;

    public ProductRequestGenerator(String baseURL, Random rand) {
        super(rand);
        this.baseURL = baseURL + "/product/";
    }

    public HttpRequest buildRequest(ServiceCommand command) {
        return switch (command) {
            case GET -> buildGetRequest();
            case CREATE, UPDATE, DELETE -> buildPostRequest(command);
            default -> throw new IllegalStateException("Unexpected command: " + command);
        };
    }

    /**
     * Builds a GET request for a random product to the Product service.
     * @return A GET request for a random product id.
     */
    private HttpRequest buildGetRequest() {
        var req = HttpRequest.newBuilder()
                .uri(URI.create(baseURL + randInt()))
                .headers("Content-Type", "application/json")
                .build();

        // Align random sequence with POST request to ensure same values are used
        randString();
        randString();
        randFloat();
        randInt();
        return req;
    }

    /**
     * Builds a request for one of the POST commands (Create, Update, Delete).
     * @return A constructed request with random data of the given command type.
     */
    private HttpRequest buildPostRequest(ServiceCommand command) {
        ObjectNode bodyNode = createPostBody(command);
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
     * Creates a body using randomly generated values for a POST request of the given command.
     * @param command A command relating to a POST request
     * @return An ObjectNode containing all the fields required for a validly formatted request.
     */
    private ObjectNode createPostBody(ServiceCommand command) {
        ObjectNode body = mapper.createObjectNode();
        body.put("command", command.name());
        body.put("id", randInt());
        body.put("name", randString());
        body.put("description", randString());
        body.put("price", randFloat());
        body.put("quantity", randInt());
        return body;
    }
}
