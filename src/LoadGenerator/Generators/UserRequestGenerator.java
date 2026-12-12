package LoadGenerator.Generators;

import LoadGenerator.ServiceCommand;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.net.URI;
import java.net.http.HttpRequest;
import java.util.Random;

/**
 * Generates requests for the User service.
 */
public class UserRequestGenerator extends RequestGenerator {
    private final String baseURL;

    public UserRequestGenerator(String baseURL, Random rand) {
        super(rand);
        this.baseURL = baseURL + "/user";
    }

    /**
     * Constructs a request to the User service of the given command type with randomly generated values.
     * @param command The command/method to generate a request for
     * @return A constructed request with random values for the given command/method type.
     */
    public HttpRequest buildRequest(ServiceCommand command) {
        return switch (command) {
            case GET -> buildGetRequest();
            case CREATE, UPDATE, DELETE -> buildPostRequest(command);
            default -> throw new IllegalStateException("Unexpected command: " + command);
        };
    }

    /**
     * Builds a GET request for a random userId to the User service.
     * @return A GET request for a random user id.
     */
    private HttpRequest buildGetRequest() {
        var req = HttpRequest.newBuilder()
                .uri(URI.create(baseURL + "/" + randInt()))
                .headers("Content-Type", "application/json")
                .build();

        // Align random sequence with POST request to ensure same userIds are used
        randString();
        randString();
        randString();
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
        body.put("command", command.name().toLowerCase());
        body.put("id", randInt());
        body.put("username", randString());
        body.put("email", randString() + "@email.com");
        body.put("password", randString());
        return body;
    }
}
