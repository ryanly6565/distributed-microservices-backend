package UserService;

import UserService.DTOs.Requests.*;
import UserService.DTOs.Responses.*;
import UserService.Data.InMemoryUserRepository;
import UserService.Data.UserRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class UserServiceIntegrationTests {
    private static UserServiceServer server;
    private static UserRepository repository;

    private static final String host = "localhost";
    private static final int port = 8101;

    private static HttpClient client;
    private static ObjectMapper mapper;

    @BeforeAll
    static void initAll() {
        mapper = new ObjectMapper();
        mapper.disable(SerializationFeature.FAIL_ON_EMPTY_BEANS);
    }

    @BeforeEach
    public void initEach() throws IOException {
        repository = new InMemoryUserRepository();
        server = new UserServiceServer(host, port, repository);
        client = HttpClient.newHttpClient();
    }

    @AfterEach
    public void closeEach() throws IOException {
        server.stop();
    }

    private String getBaseURL() {
        return String.format("http://%s:%d/user", host, port);
    }

    private HttpRequest createPostRequest(Object body) throws JsonProcessingException {
        return HttpRequest.newBuilder()
                .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body)))
                .uri(URI.create(getBaseURL()))
                .build();
    }

    //region Fetching Users
    @Test
    void getGivenNonNumericIdReturns400() throws InterruptedException, IOException {
        var request = HttpRequest.newBuilder()
                .uri(URI.create(getBaseURL() + "/abcd"))
                .build();
        var res = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(400, res.statusCode());
    }

    @Test
    void getGivenNonExistingUserReturns404() throws InterruptedException, IOException {
        var request = HttpRequest.newBuilder()
                .uri(URI.create(getBaseURL() + "/123"))
                .build();
        var res = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(404, res.statusCode());
    }

    //endregion
    //region Creation
    @Test
    void createWithValidBodyReturns200() throws InterruptedException, IOException {
        var body = new CreateUserRequest("create", 1000, "tester1000", "test1000@test.com", "password1000");
        var request = HttpRequest.newBuilder()
                .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body)))
                .uri(URI.create(getBaseURL()))
                .build();
        var res = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, res.statusCode());
    }

    @Test
    void createGivenEmptyBodyReturns400() throws InterruptedException, IOException {
        var request = HttpRequest.newBuilder()
                .POST(HttpRequest.BodyPublishers.ofString(""))
                .uri(URI.create(getBaseURL()))
                .build();
        var res = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(400, res.statusCode());
    }

    @Test
    void createWithEmptyUsernameReturns400() throws InterruptedException, IOException {
        var body = new CreateUserRequest("create", 4, "", "testemail@email.com", "password123");
        var request = HttpRequest.newBuilder()
                .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body)))
                .uri(URI.create("http://localhost:" + port + "/users/"))
                .build();
        var res = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(400, res.statusCode());
    }

    @Test
    void createWithMissingPasswordReturns400() throws InterruptedException, IOException {
        // Set up body without password
        ObjectNode node = mapper.createObjectNode();
        node.put("command", "create");
        node.put("id", 4);
        node.put("username", "tester1011");
        node.put("email", "test1011@test.com");
        var jsonBody = mapper.writeValueAsString(node);

        // Create and send request, verify response
        var request = HttpRequest.newBuilder()
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .uri(URI.create(getBaseURL()))
                .build();
        var res = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(400, res.statusCode());
    }

    @Test
    void createWithInvalidEmailTypeReturns400() throws InterruptedException, IOException {
        ObjectNode node = mapper.createObjectNode();
        node.put("command", "create");
        node.put("id", 4);
        node.put("username", "tester1011");
        node.put("email", 1012);
        node.put("password", "password123");
        var jsonBody = mapper.writeValueAsString(node);

        var request = HttpRequest.newBuilder()
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .uri(URI.create(getBaseURL()))
                .build();
        var res = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(400, res.statusCode());
    }

    @Test
    void createWithInvalidUserIdTypeReturns400() throws InterruptedException, IOException {
        ObjectNode node = mapper.createObjectNode();
        node.put("command", "create");
        node.put("id", "abcd");
        node.put("username", "tester1011");
        node.put("email", "test1011@test.com");
        node.put("password", "password123");
        var jsonBody = mapper.writeValueAsString(node);

        var request = HttpRequest.newBuilder()
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .uri(URI.create(getBaseURL()))
                .build();
        var res = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(400, res.statusCode());
    }

    @Test
    void createWithDuplicateUserIdReturns409() throws InterruptedException, IOException {
        var body1 = new CreateUserRequest("create", 1000, "tester1000", "test1000@test.com", "password1000");
        var request = HttpRequest.newBuilder()
                .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body1)))
                .uri(URI.create(getBaseURL()))
                .build();
        var res = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, res.statusCode());

        // Send another request with new information but same id
        var body2 = new CreateUserRequest("create", 1000, "tester1000-duplicate", "test1000-duplicate@test.com", "password1000-duplicate");
        var request2 = HttpRequest.newBuilder()
                .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body2)))
                .uri(URI.create(getBaseURL()))
                .build();
        var res2 = client.send(request2, HttpResponse.BodyHandlers.ofString());
        assertEquals(409, res2.statusCode());
    }

    @Test
    void createUserWithValidArgumentsReturns200() throws InterruptedException, IOException {
        var body = new CreateUserRequest("create", 1000, "tester1000", "test1000@test.com", "password1000");
        var request = HttpRequest.newBuilder()
                .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body)))
                .uri(URI.create(getBaseURL()))
                .build();
        var res = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, res.statusCode());
    }

    @Test
    void createUserWithValidArgumentsReturnsUserDetails() throws InterruptedException, IOException {
        var body = new CreateUserRequest("create", 1000, "tester1000", "test1000@test.com", "password1000");
        var request = HttpRequest.newBuilder()
                .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body)))
                .uri(URI.create(getBaseURL()))
                .build();
        var res = client.send(request, HttpResponse.BodyHandlers.ofString());

        // Verify response body contains correct user details
        UserResponseDTO dto = mapper.readValue(res.body(), UserResponseDTO.class);
        assertEquals(dto.id(), body.id);
        assertEquals(dto.username(), body.username);
        assertEquals(dto.email(), body.email);
    }

    //endregion
    //region Deletion
    @Test
    void deleteUserWithMissingEmailReturns400() throws InterruptedException, IOException {
        ObjectNode node = mapper.createObjectNode();
        node.put("command", "delete");
        node.put("id", 1006);
        node.put("username", "tester1006");
        node.put("password", "password1006");
        var jsonBody = mapper.writeValueAsString(node);

        var request = HttpRequest.newBuilder()
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .uri(URI.create(getBaseURL()))
                .build();
        var res = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(400, res.statusCode());
    }

    @Test
    void deleteUserWithMissingUsernameReturns400() throws InterruptedException, IOException {
        ObjectNode node = mapper.createObjectNode();
        node.put("command", "delete");
        node.put("id", 1006);
        node.put("email", "test10002@test.com");
        node.put("password", "password1006");

        var request = createPostRequest(node);
        var res = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(400, res.statusCode());
    }

    @Test
    void deleteUserWithMissingPasswordReturns400() throws InterruptedException, IOException {
        ObjectNode node = mapper.createObjectNode();
        node.put("command", "delete");
        node.put("id", 1006);
        node.put("username", "tester1006");
        node.put("email", "test10002@test.com");

        var request = createPostRequest(node);
        var res = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(400, res.statusCode());
    }

    @Test
    void deleteNonExistingUserReturns404() throws InterruptedException, IOException {
        var body = new DeleteUserRequest("delete", 10002, "myUsername", "test@email.com", "myPassword123");
        var request = createPostRequest(body);
        var res = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(404, res.statusCode());
    }

    @Test
    void deleteWithNonMatchingFieldsReturns401() throws InterruptedException, IOException {
        // First create user
        var body = new CreateUserRequest("create", 1, "myUsername", "test@email.com", "myPassword123");
        var request = createPostRequest(body);
        var res = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, res.statusCode());

        // Now delete with non matching fields
        var body2 = new CreateUserRequest("delete", body.id, body.username, "random@email.com", body.password);
        var request2 = createPostRequest(body2);
        var res2 = client.send(request2, HttpResponse.BodyHandlers.ofString());
        assertEquals(401, res2.statusCode());
    }

    @Test
    void deleteUserWithValidArgumentsReturns200() throws InterruptedException, IOException {
        // First create user
        var body = new CreateUserRequest("create", 1, "myUsername", "test@email.com", "myPassword123");
        var request = createPostRequest(body);
        var res = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, res.statusCode());

        // Now delete
        var body2 = new CreateUserRequest("delete", body.id, body.username, body.email, body.password);
        var request2 = createPostRequest(body2);
        var res2 = client.send(request2, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, res2.statusCode());
    }

    @Test
    void fetchDeletedUserReturns404() throws InterruptedException, IOException {
        // First create user
        var body = new CreateUserRequest("create", 1, "myUsername", "test@email.com", "myPassword123");
        var request = createPostRequest(body);
        var res = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, res.statusCode());

        // Now delete
        var body2 = new CreateUserRequest("delete", body.id, body.username, body.email, body.password);
        var request2 = createPostRequest(body2);
        var res2 = client.send(request2, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, res2.statusCode());

        // Now fetch and check for 404
        var getRequest = HttpRequest.newBuilder()
                .uri(URI.create(getBaseURL() + "/" + body.id))
                .build();
        var getResponse = client.send(getRequest, HttpResponse.BodyHandlers.ofString());
        assertEquals(404, getResponse.statusCode());
    }

    //endregion
    //region Update
    @Test
    void updateWithMissingIdReturns400() throws InterruptedException, IOException {
        ObjectNode data = mapper.createObjectNode();
        data.put("command", "update");
        data.put("username", "tester-update");
        data.put("email", "testupdate@test.com");

        var request = createPostRequest(data);
        var res = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(400, res.statusCode());
    }

    @Test
    void updateWithInvalidEmailTypeReturns400() throws InterruptedException, IOException {
        ObjectNode data = mapper.createObjectNode();
        data.put("command", "update");
        data.put("id", 1006);
        data.put("email", 123);

        var req = createPostRequest(data);
        var res = client.send(req, HttpResponse.BodyHandlers.ofString());
        assertEquals(400, res.statusCode());
    }

    @Test
    void updateWithEmptyEmailPasswordReturns400() throws InterruptedException, IOException {
        var body = new UpdateUserRequest("update", 1, "myUsername", "", "");
        var request = createPostRequest(body);
        var res = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(400, res.statusCode());
    }

    @Test
    void updateNonExistingUserReturns404() throws InterruptedException, IOException {
        var body = new UpdateUserRequest("update", 1, "myUsername", "test@email.com", "myPassword123");
        var request = createPostRequest(body);
        var res = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(404, res.statusCode());
    }

    @Test
    void updateWithOnlyRequiredFieldsReturns200() throws InterruptedException, IOException {
        // Create user first
        var createBody = new CreateUserRequest("create", 1, "myUsername", "test@email.com", "myPassword123");
        var request = createPostRequest(createBody);
        var res = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, res.statusCode());

        ObjectNode node = mapper.createObjectNode();
        node.put("command", "update");
        node.put("id", "1");
        var updateRequest = createPostRequest(node);
        var updateResponse = client.send(updateRequest, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, updateResponse.statusCode());
    }

    // TOOD: Test body
    @Test
    void updateWithValidFieldsReturnsUpdateData() throws InterruptedException, IOException {
        // Create user first
        var createBody = new CreateUserRequest("create", 1, "myUsername", "test@email.com", "myPassword123");
        var request = createPostRequest(createBody);
        var res = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, res.statusCode());

        // Perform update request
        var updateBody = new UpdateUserRequest("update", createBody.id, "newUsername", "newEmail@email.com", "myNewPassword");
        var updateRequest = createPostRequest(updateBody);
        var updateResponse = client.send(updateRequest, HttpResponse.BodyHandlers.ofString());
        var decodedRes = mapper.readValue(updateResponse.body(), UserResponseDTO.class);

        // Verify updated fields are provided
        assertEquals(updateBody.id, decodedRes.id());
        assertEquals(updateBody.email, decodedRes.email());
        assertEquals(updateBody.username, decodedRes.username());
    }

    //endregion
    //region POST (Other)
    @Test
    void postUserGivenInvalidCommandReturns400() throws InterruptedException, IOException {
        var body = new UserPostRequest("random", 10);
        var request = HttpRequest.newBuilder()
                .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body)))
                .uri(URI.create(getBaseURL()))
                .build();
        var res = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(400, res.statusCode());
    }

    @Test
    void postUserWithInvalidIdReturns400() throws InterruptedException, IOException {
        var body = "{ \"command\": \"create\", \"id\": \"abcd\"} }";
        var request = HttpRequest.newBuilder()
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .uri(URI.create(getBaseURL()))
                .build();
        var res = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(400, res.statusCode());
    }
    //endregion
}
