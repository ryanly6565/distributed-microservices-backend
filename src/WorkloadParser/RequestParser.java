package WorkloadParser;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpRequest;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parses individual workload lines and attempts to convert them into an HttpRequest to the OrderService.
 */
public class RequestParser {
    private final String[] serviceLocations;
    private final Random rand = new Random();
    private final ObjectMapper mapper = new ObjectMapper();

    /**
     * Initializes a request parser with a list of locations for the OrderService.
     * @param serviceLocations List containing locations of OrderService servers in host:port format
     */
    public RequestParser(String[] serviceLocations) {
        this.serviceLocations = serviceLocations;
    }

    /**
     * Splits a line into parts, properly handling quoted strings
     * @param line The line to split
     * @return Array of parts
     */
    private String[] splitLineWithQuotes(String line) {
        List<String> parts = new ArrayList<>();
        Pattern pattern = Pattern.compile("[^\\s\"']+|\"([^\"]*)\"|'([^']*)'");
        Matcher matcher = pattern.matcher(line);
        
        while (matcher.find()) {
            if (matcher.group(1) != null) {
                // Add quoted string without quotes
                parts.add(matcher.group(1));
            } else if (matcher.group(2) != null) {
                // Add quoted string without quotes
                parts.add(matcher.group(2));
            } else {
                // Add unquoted part
                parts.add(matcher.group());
            }
        }
        
        return parts.toArray(new String[0]);
    }

    /**
     * Attempts to parse a workload line and convert it into an HTTP request to be sent to the OrderService.
     * @param line The workload line to be parsed.
     * @return An HTTPRequest with the endpoint and parameters set from the parsed line if valid, nothing otherwise
     */
    public Optional<HttpRequest> parseLine(String line) {
        if (line.trim().isEmpty() || line.trim().startsWith("#")) {
            return Optional.empty();
        }

        var parts = splitLineWithQuotes(line);
        /*
        if (parts.length < 3) { return Optional.empty(); }
        */
	if (parts.length < 1 || ((!parts[0].toUpperCase().equals("SHUTDOWN") &&
                                  !parts[0].toUpperCase().equals("RESTART") && parts.length < 3)))
        { return Optional.empty(); }

        // Verify microservice is valid
        Service service;
        try {
            service = Service.valueOf(parts[0].toUpperCase());
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }

        String[] arguments = Arrays.copyOfRange(parts, 1, parts.length);
        return switch (service) {
            case USER -> parseUserRequest(arguments);
            case PRODUCT -> parseProductRequest(arguments);
            case ORDER -> parseOrderRequest(arguments);
            case RESTART -> parseRestartRequest();
            case SHUTDOWN -> parseShutdownRequest();
        };
    }

    /**
     * Creates a JSON request body using Jackson to ensure proper numeric types
     */
    private String createJsonBody(Map<String, Object> fields) {
        try {
            return mapper.writeValueAsString(fields);
        } catch (Exception e) {
            throw new RuntimeException("Error creating JSON body", e);
        }
    }

    /**
     * Parses a command request intended for the User Service.
     * @param arguments Array of arguments excluding the service, to be parsed
     * @return A fully constructed HTTPRequest for the User Service if the arguments are valid, otherwise nothing
     */
    private Optional<HttpRequest> parseUserRequest(String[] arguments) {
        // Extract method and pick random location to direct request to
        String baseURL = pickLocation() + "/user";
        HttpRequest request = null;
        var method = arguments[0];
        if (method.equalsIgnoreCase("get")) {
            var userId = arguments[1];
            var uri = URI.create(String.format("%s/%s", baseURL, userId));
            request = HttpRequest.newBuilder()
                    .uri(uri)
                    .build();
        } else if (method.equalsIgnoreCase("purchased")) {
            // Handle the new purchased command
            var userId = arguments[1];
            var uri = URI.create(String.format("%s/purchased/%s", baseURL, userId));
            request = HttpRequest.newBuilder()
                    .uri(uri)
                    .build();
        } else if ((method.equalsIgnoreCase("create") || method.equalsIgnoreCase("delete")) && arguments.length == 5) {
            // Extract arguments
            var userId = Integer.parseInt(arguments[1]);
            var userName = arguments[2];
            var email = arguments[3];
            var password = arguments[4];

            // Initialize URI and JSON body
            var uri = URI.create(baseURL);
            var body = String.format(
                    "{ \"command\": \"%s\", \"id\": %d, \"username\": \"%s\", \"email\": \"%s\", \"password\": \"%s\" }",
                    method, userId, userName, email, password
            );
            request = HttpRequest.newBuilder()
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .header("Content-Type", "application/json")
                    .uri(uri)
                    .build();
        } else if (method.equalsIgnoreCase("update") && arguments.length <= 5) {
            var userId = arguments[1];
            Map<String, Object> updateFields = new HashMap<>();

            // Parse arguments to be updated
            arguments = Arrays.copyOfRange(arguments, 2, arguments.length);
            Set<String> allowedFields = Set.of("username", "email", "password");
            for (String argument: arguments) {
                parseUpdateArgument(argument, allowedFields, updateFields);
            }

            // If at least one field was specified, create JSON body and request
            if (!updateFields.isEmpty()) {
                updateFields.put("command", "update");
                updateFields.put("id", userId);
                var jsonString = createJsonBody(updateFields);

                // Create request with update body
                request = HttpRequest.newBuilder()
                        .POST(HttpRequest.BodyPublishers.ofString(jsonString))
                        .uri(URI.create(baseURL))
                        .build();
            }
        }

        return Optional.ofNullable(request);
    }

    /**
     * Parses a command request intended for the Product Service.
     * @param arguments Array of arguments excluding the service, to be parsed
     * @return A fully constructed HTTPRequest for the Product Service if the arguments are valid, otherwise nothing
     */
    private Optional<HttpRequest> parseProductRequest(String[] arguments) {
        // Get baseURL and extract common arguments
        String baseURL = pickLocation() + "/product";
        var command = arguments[0];
        var productId = Integer.parseInt(arguments[1]);

        // Handle parsing based on method
        HttpRequest request = null;
        if (command.equalsIgnoreCase("info")) {
            request = HttpRequest.newBuilder()
                    .uri(URI.create(baseURL + "/" + productId))
                    .build();
        } else if (command.equalsIgnoreCase("create")) {
            if (arguments.length < 6) { return Optional.empty(); }

            var name = arguments[2];
            var description = arguments[3];
            var price = Double.parseDouble(arguments[4]);
            var quantity = Integer.parseInt(arguments[5]);

            Map<String, Object> fields = new HashMap<>();
            fields.put("command", "create");
            fields.put("id", productId);
            fields.put("name", name);
            fields.put("description", description);
            fields.put("price", price);
            fields.put("quantity", quantity);

            request = HttpRequest.newBuilder()
                    .POST(HttpRequest.BodyPublishers.ofString(createJsonBody(fields)))
                    .header("Content-Type", "application/json")
                    .uri(URI.create(baseURL))
                    .build();
        } else if (command.equalsIgnoreCase("delete")) {
            if (arguments.length < 5) { return Optional.empty(); }

            var name = arguments[2];
            var price = Double.parseDouble(arguments[3]);
            var quantity = Integer.parseInt(arguments[4]);

            Map<String, Object> fields = new HashMap<>();
            fields.put("command", "delete");
            fields.put("id", productId);
            fields.put("name", name);
            fields.put("price", price);
            fields.put("quantity", quantity);

            request = HttpRequest.newBuilder()
                    .POST(HttpRequest.BodyPublishers.ofString(createJsonBody(fields)))
                    .header("Content-Type", "application/json")
                    .uri(URI.create(baseURL))
                    .build();
        } else if (command.equalsIgnoreCase("update")) {
            Map<String, Object> updateFields = new HashMap<>();
            updateFields.put("command", "update");
            updateFields.put("id", productId);

            // Parse numeric values properly for updates
            for (var argument : Arrays.copyOfRange(arguments, 2, arguments.length)) {
                var parts = argument.split(":");
                if (parts.length == 2) {
                    String field = parts[0];
                    String value = parts[1];
                    switch (field) {
                        case "price" -> updateFields.put(field, Double.parseDouble(value));
                        case "quantity" -> updateFields.put(field, Integer.parseInt(value));
                        case "name", "description" -> updateFields.put(field, value);
                    }
                }
            }

            request = HttpRequest.newBuilder()
                    .POST(HttpRequest.BodyPublishers.ofString(createJsonBody(updateFields)))
                    .header("Content-Type", "application/json")
                    .uri(URI.create(baseURL))
                    .build();
        }

        return Optional.ofNullable(request);
    }

    /**
     * Parses a command request intended for the Order Service.
     * @param arguments Array of arguments excluding the service, to be parsed
     * @return A fully constructed HTTPRequest for the Order Service if the arguments are valid, otherwise nothing
     */
    private Optional<HttpRequest> parseOrderRequest(String[] arguments) {
        String baseURL = pickLocation() + "/order";
        var command = arguments[0];

        HttpRequest request = null;
        if (command.equalsIgnoreCase("place")) {
            if (arguments.length < 4) { return Optional.empty(); }
            var productId = Integer.parseInt(arguments[1]);
            var userId = Integer.parseInt(arguments[2]);
            var quantity = Integer.parseInt(arguments[3]);
            
            Map<String, Object> fields = new HashMap<>();
            fields.put("command", "place order");
            fields.put("user_id", userId);
            fields.put("product_id", productId);
            fields.put("quantity", quantity);

            request = HttpRequest.newBuilder()
                    .POST(HttpRequest.BodyPublishers.ofString(createJsonBody(fields)))
                    .header("Content-Type", "application/json")
                    .uri(URI.create(baseURL))
                    .build();
        } else if (command.equalsIgnoreCase("purchased")) {
            if (arguments.length < 2) { return Optional.empty(); }
            var userId = Integer.parseInt(arguments[1]);
            request = HttpRequest.newBuilder()
                    .GET()
                    .uri(URI.create(baseURL + "/user/purchased/" + userId))
                    .build();
        }

        return Optional.ofNullable(request);
    }

    /**
     * Parses a command request intended for the restarting the services.
     * As of now it does nothing, since
     * @return A fully constructed HTTPRequest for the Order Service if the arguments are valid, otherwise nothing
     */
    private Optional<HttpRequest> parseRestartRequest()
    {
        String baseURL = pickLocation() + "/restart";
        Map<String, Object> fields = new HashMap<>();
        return Optional.ofNullable(HttpRequest.newBuilder()
                .POST(HttpRequest.BodyPublishers.ofString(createJsonBody(fields)))
                .header("Content-Type", "application/json")
                .uri(URI.create(baseURL))
                .build());
    }

    /**
     * Parses a command request intended for the restarting the services.
     * As of now it does nothing, since
     * @return A fully constructed HTTPRequest for the Order Service if the arguments are valid, otherwise nothing
     */
    private Optional<HttpRequest> parseShutdownRequest()
    {
        String baseURL = pickLocation() + "/shutdown";
        Map<String, Object> fields = new HashMap<>();
        return Optional.ofNullable(HttpRequest.newBuilder()
                .POST(HttpRequest.BodyPublishers.ofString(createJsonBody(fields)))
                .header("Content-Type", "application/json")
                .uri(URI.create(baseURL))
                .build());
    }

    /**
     * Parses an argument for an update command and adds it to the updateFields map if it is an allowed argument.
     * @param argument Argument to be parsed.
     * @param allowedFields The set of fields allowed in the update call.
     * @param updateFields The map of fields to values that are to be updated.
     */
    private void parseUpdateArgument(String argument, Set<String> allowedFields, Map<String, Object> updateFields) {
        var parts = argument.split(":");
        if (parts.length < 2) { return; }

        var field = parts[0];
        if (!allowedFields.contains(field)) { return; }

        updateFields.put(field, parts[1]);
    }

    /**
     * Randomly picks a Service location to which a request may be sent.
     * @return The string HTTP URL representation of the location in host:port format.
     */
    private String pickLocation() {
        return "http://" + serviceLocations[rand.nextInt(serviceLocations.length)];
    }
}
