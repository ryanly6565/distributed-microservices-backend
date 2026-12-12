package WorkloadParser;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.io.*;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Optional;

public class WorkloadParser {

    /**
     * Reads workload file and processes each command line by creating and sending HTTP requests
     * to specified service locations.
     * @param args Command-line arguments: 
     *             args[0] is the path to the workload file.
     *             args[1] is the configuration file for all services
     */
    public static void main(String[] args) {
        if (args.length < 2) {
            System.err.println("Usage: java WorkloadParser <workload_file> <config_file>");
            return;
        }

        // Read in locations of OrderService from config file
        String workloadFile = args[0];
        String[] serviceLocations;
        try {
            ObjectNode config = new ObjectMapper().readValue(new File(args[1]), ObjectNode.class);
            int servicePort = config.get("OrderGateway").get("port").asInt();
            String serviceHost = config.get("OrderGateway").get("ip").asText();
            serviceLocations = new String[] { serviceHost + ":" + servicePort };
        } catch (FileNotFoundException e) {
            System.err.println("File not found: " + args[1]);
            return;
        } catch (IOException e) {
            System.err.println("Error parsing file: " + e.getMessage());
            return;
        }

        // one parser instance per workload file
        RequestParser parser = new RequestParser(serviceLocations);
        HttpClient client = HttpClient.newHttpClient();

        try (BufferedReader reader = new BufferedReader(new FileReader(workloadFile))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty() || line.trim().startsWith("#")) {
                    continue; 
                }

                Optional<HttpRequest> requestOpt = parser.parseLine(line);

                if (requestOpt.isPresent()) {
                    HttpRequest request = requestOpt.get();
                    try {
                        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
                        
                        validateResponse(response, line, lineNumber);
                        
                    } catch (IOException | InterruptedException e) {
                        System.err.printf("Error sending request (line %d): %s%n", lineNumber, e.getMessage());
                        System.err.printf("Request: %s %s%n", request.method(), request.uri());
                    }
                } else {
                    System.err.printf("Invalid workload line %d: %s%n", lineNumber, line);
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading workload file: " + e.getMessage());
        }
    }

    /**
     * Validates the response from the server and logs any issues.
     * @param response The HTTP response from the server
     * @param line The original workload line that generated the request
     * @param lineNumber The line number in the workload file
     */
    private static void validateResponse(HttpResponse<String> response, String line, int lineNumber) {
        String contentType = response.headers().firstValue("Content-Type").orElse("");
        
        // Check if response is JSON for endpoints that should return JSON
        if (response.statusCode() == 200 && !line.toLowerCase().contains("delete")) {
            if (!contentType.toLowerCase().contains("application/json")) {
                System.err.printf("Warning (line %d): Expected JSON response but got Content-Type: %s%n", 
                    lineNumber, contentType);
            }
            
            try {
                new ObjectMapper().readTree(response.body());
            } catch (IOException e) {
                System.err.printf("Warning (line %d): Response body is not valid JSON: %s%n", 
                    lineNumber, response.body());
            }
        }

        // Log unexpected status codes
        if (response.statusCode() >= 500) {
            System.err.printf("Error (line %d): Server error %d - %s%n", 
                lineNumber, response.statusCode(), response.body());
        }
        
        // Debug logging
        System.out.printf("Line %d: %s -> Status: %d%n", 
            lineNumber, line.trim(), response.statusCode());
    }
}

