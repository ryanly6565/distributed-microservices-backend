package ProductService;

import ProductService.DTOs.Requests.*;
import ProductService.DTOs.Responses.*;
import ProductService.Data.InMemoryProductRepository;
import ProductService.Data.Product;
import Utilities.Data.DuplicateEntityException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.*;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;

public class ProductServiceIntegrationTests {
    private static ProductServiceServer server;
    private static InMemoryProductRepository repository;

    private static final String host = "localhost";
    private static final int port = 8092;
    private static String baseURL = "http://" + host + ":" + port + "/product";

    private static HttpClient client;
    private static ObjectMapper mapper;

    @BeforeAll
    static void initAll() {
        mapper = new ObjectMapper();
        mapper.disable(SerializationFeature.FAIL_ON_EMPTY_BEANS);
    }

    @BeforeEach
    public void initEach() throws IOException {
        repository = new InMemoryProductRepository();
        server = new ProductServiceServer(host, port, repository);
        client = HttpClient.newHttpClient();
    }

    @AfterEach
    public void closeEach() {
        server.stop();
    }

    /**
     * Creates a GET request for a product with the given id.
     * @param id product id
     * @return constructed HttpRequest directed at the GET endpoint
     */
    private HttpRequest createGetRequest(String id) {
        return HttpRequest.newBuilder()
                .uri(URI.create(baseURL + "/" + id))
                .build();
    }

    /**
     * Creates a POST request with the given body.
     * @param body request body
     * @return constructed request directed at POST endpoint
     * @throws JsonProcessingException if body is unable to be converted into JSON
     */
    private HttpRequest createPostRequest(Object body) throws JsonProcessingException {
        return HttpRequest.newBuilder()
                .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body)))
                .uri(URI.create(baseURL))
                .build();
    }

    //region Fetching Products
    @Test
    void getGivenInvalidIdTypeReturns400() throws InterruptedException, IOException {
        var req = createGetRequest("abcd");
        var res = client.send(req, HttpResponse.BodyHandlers.ofString());
        assertEquals(400, res.statusCode());
    }

    @Test
    void getGivenNonExistingIdReturns404() throws InterruptedException, IOException {
        var req = createGetRequest("1001");
        var res = client.send(req, HttpResponse.BodyHandlers.ofString());
        assertEquals(404, res.statusCode());
    }

    @Test
    void getGivenExistingIdReturns200() throws InterruptedException, IOException, DuplicateEntityException {
        int id = 1;
        repository.create(id, "name", "description", 2.49f, 100);
        var req = createGetRequest(String.valueOf(id));
        var res = client.send(req, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, res.statusCode());
    }

    @Test
    void getGivenExistingIdReturnsProductDetails() throws InterruptedException, IOException, DuplicateEntityException  {
        var product = new Product(1, "name", "description", 2.49f, 100);
        repository.create(product.id, product.name, product.description, product.price, product.quantity);
        var req = createGetRequest(String.valueOf(product.id));
        var res = client.send(req, HttpResponse.BodyHandlers.ofString());

        // Parse response for fields
        var resBody = mapper.readValue(res.body(), ProductResponseDTO.class);
        assertEquals(product.id, resBody.id());
        assertEquals(product.name, resBody.name());
        assertEquals(product.description, resBody.description());
        assertEquals(product.price, resBody.price());
        assertEquals(product.quantity, resBody.quantity());
    }
    //endregion
    //region Creation
    @Test
    void createWithEmptyNameReturns400() throws InterruptedException, IOException {
        var body = new CreateProductRequest("create", 1, "", "description", 2.3f, 4);
        var req = createPostRequest(body);
        var res = client.send(req, HttpResponse.BodyHandlers.ofString());
        assertEquals(400, res.statusCode());
    }

    @Test
    void createWithMissingDescriptionReturns400() throws InterruptedException, IOException {
        ObjectNode body = mapper.createObjectNode();
        body.put("command", "create");
        body.put("id", 1);
        body.put("name", "pName");
        body.put("price", 2.3f);
        body.put("quantity", 4);

        var req = createPostRequest(body);
        var res = client.send(req, HttpResponse.BodyHandlers.ofString());
        assertEquals(400, res.statusCode());
    }

    @Test
    void createWithInvalidQuantityTypeReturns400() throws InterruptedException, IOException {
        ObjectNode body = mapper.createObjectNode();
        body.put("command", "create");
        body.put("id", 1);
        body.put("name", "pName");
        body.put("description", "This is a product");
        body.put("price", 2.3f);
        body.put("quantity", 0.546f);

        var req = createPostRequest(body);
        var res = client.send(req, HttpResponse.BodyHandlers.ofString());
        assertEquals(400, res.statusCode());
    }

    @Test
    void createWithNegativeQuantityReturns400() throws InterruptedException, IOException {
        ObjectNode body = mapper.createObjectNode();
        body.put("command", "create");
        body.put("id", 1);
        body.put("name", "pName");
        body.put("description", "This is a product");
        body.put("price", 2.3f);
        body.put("quantity", -3);

        var req = createPostRequest(body);
        var res = client.send(req, HttpResponse.BodyHandlers.ofString());
        assertEquals(400, res.statusCode());
    }

    @Test
    void createWithNegativePriceReturns400() throws InterruptedException, IOException {
        ObjectNode body = mapper.createObjectNode();
        body.put("command", "create");
        body.put("id", 1);
        body.put("name", "pName");
        body.put("description", "This is a product");
        body.put("price", -2.3f);
        body.put("quantity", 5);

        var req = createPostRequest(body);
        var res = client.send(req, HttpResponse.BodyHandlers.ofString());
        assertEquals(400, res.statusCode());
    }

    @Test
    void createWithDuplicateIdReturns409() throws InterruptedException, IOException, DuplicateEntityException {
        int id = 1;
        repository.create(id, "name", "desc", 2.5f, 100);
        var body = new CreateProductRequest("create", id, "product1", "description", 2.5f, 100);
        var req = createPostRequest(body);
        var res = client.send(req, HttpResponse.BodyHandlers.ofString());
        assertEquals(409, res.statusCode());
    }
    //endregion
    //region Updating
    @Test
    void updateWithMissingIdReturns400() throws InterruptedException, IOException {
        ObjectNode body = mapper.createObjectNode();
        body.put("command", "update");
        body.put("name", "product1");
        var req = createPostRequest(body);
        var res = client.send(req, HttpResponse.BodyHandlers.ofString());
        assertEquals(400, res.statusCode());
    }

    @Test
    void updateWithEmptyDescriptionReturns400() throws InterruptedException, IOException {
        ObjectNode body = mapper.createObjectNode();
        body.put("command", "update");
        body.put("id", 1);
        body.put("description", "");
        var req = createPostRequest(body);
        var res = client.send(req, HttpResponse.BodyHandlers.ofString());
        assertEquals(400, res.statusCode());
    }

    @Test
    void updateWithEmptyNameReturns400() throws InterruptedException, IOException {
        ObjectNode body = mapper.createObjectNode();
        body.put("command", "update");
        body.put("id", 1);
        body.put("name", "");
        var req = createPostRequest(body);
        var res = client.send(req, HttpResponse.BodyHandlers.ofString());
        assertEquals(400, res.statusCode());
    }

    @Test
    void updateWithNegativePriceReturns400() throws InterruptedException, IOException {
        ObjectNode body = mapper.createObjectNode();
        body.put("command", "update");
        body.put("id", 1);
        body.put("price", -1f);
        var req = createPostRequest(body);
        var res = client.send(req, HttpResponse.BodyHandlers.ofString());
        assertEquals(400, res.statusCode());
    }

    @Test
    void updateWithNegativeQuantityReturns400() throws InterruptedException, IOException {
        ObjectNode body = mapper.createObjectNode();
        body.put("command", "update");
        body.put("id", 1);
        body.put("quantity", -6);
        var req = createPostRequest(body);
        var res = client.send(req, HttpResponse.BodyHandlers.ofString());
        assertEquals(400, res.statusCode());
    }

    @Test
    void updateWithInvalidQuantityTypeReturns400() throws InterruptedException, IOException {
        ObjectNode body = mapper.createObjectNode();
        body.put("command", "update");
        body.put("id", 1);
        body.put("quantity", "abcd");
        var req = createPostRequest(body);
        var res = client.send(req, HttpResponse.BodyHandlers.ofString());
        assertEquals(400, res.statusCode());
    }

    @Test
    void updateNonExistingProductReturns404() throws InterruptedException, IOException {
        ObjectNode body = mapper.createObjectNode();
        body.put("command", "update");
        body.put("id", 1);
        var req = createPostRequest(body);
        var res = client.send(req, HttpResponse.BodyHandlers.ofString());
        assertEquals(404, res.statusCode());
    }

    @Test
    void updateWithOnlyRequiredFieldsReturns200() throws InterruptedException, IOException, DuplicateEntityException {
        int id = 1;
        repository.create(id, "product1", "desc", 2.5f, 5);
        ObjectNode body = mapper.createObjectNode();
        body.put("command", "update");
        body.put("id", id);
        var req = createPostRequest(body);
        var res = client.send(req, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, res.statusCode());
    }

    @Test
    void updateWithNewDataUpdatesEntity() throws InterruptedException, IOException, DuplicateEntityException {
        var product = new Product(1, "product1", "desc", 2.5f, 5);
        repository.create(product.id, product.name, product.description, product.price, product.quantity);
        var updateBody = new UpdateProductRequest("update", product.id, "newName", "newDesc", 1f, 100);
        var req = createPostRequest(updateBody);

        var res = client.send(req, HttpResponse.BodyHandlers.ofString());
        var updatedProduct = mapper.readValue(res.body(), ProductResponseDTO.class);
        assertEquals(updatedProduct.id(), updateBody.id);
        assertEquals(updatedProduct.name(), updateBody.name);
        assertEquals(updatedProduct.description(), updateBody.description);
        assertEquals(updatedProduct.price(), updateBody.price);
        assertEquals(updatedProduct.quantity(), updateBody.quantity);
    }

    //endregion
    //region Deletion
    @Test
    void deleteWithMissingFieldReturns400() throws InterruptedException, IOException {
        ObjectNode body = mapper.createObjectNode();
        body.put("command", "delete");
        body.put("id", 1);
        body.put("name", "pName");
        body.put("description", "This is a product");
        body.put("price", 2.3f);

        var req = createPostRequest(body);
        var res = client.send(req, HttpResponse.BodyHandlers.ofString());
        assertEquals(400, res.statusCode());
    }

    @Test
    void deleteWithEmptyFieldReturns400() throws InterruptedException, IOException {
        var body = new DeleteProductRequest("delete", 1, "", 2.3f, 4);
        var req = createPostRequest(body);
        var res = client.send(req, HttpResponse.BodyHandlers.ofString());
        assertEquals(400, res.statusCode());
    }

    @Test
    void deleteWithNonExistingIdReturns404() throws InterruptedException, IOException {
        var body = new DeleteProductRequest("delete", 1, "product1", 2.3f, 4);
        var req = createPostRequest(body);
        var res = client.send(req, HttpResponse.BodyHandlers.ofString());
        assertEquals(404, res.statusCode());
    }

    @Test
    void deleteWithMismatchingFieldsReturns401() throws InterruptedException, IOException, DuplicateEntityException {
        var product = new Product(1, "product1", "desc", 2.9f, 50);
        repository.create(product.id, product.name, product.description, product.price, product.quantity);
        var body = new DeleteProductRequest("delete", product.id, product.name + "abc", product.price, product.quantity);
        var req = createPostRequest(body);
        var res = client.send(req, HttpResponse.BodyHandlers.ofString());
        assertEquals(401, res.statusCode());
    }

    @Test
    void deleteWithMatchingDataReturns200() throws InterruptedException, IOException, DuplicateEntityException {
        var product = new Product(1, "product1", "desc", 2.9f, 50);
        repository.create(product.id, product.name, product.description, product.price, product.quantity);
        var body = new DeleteProductRequest("delete", product.id, product.name, product.price, product.quantity);
        var req = createPostRequest(body);
        var res = client.send(req, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, res.statusCode());
    }
    //endregion
}
