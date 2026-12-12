package LoadGenerator;

import LoadGenerator.Generators.OrderRequestGenerator;
import LoadGenerator.Generators.ProductRequestGenerator;
import LoadGenerator.Generators.RequestGenerator;
import LoadGenerator.Generators.UserRequestGenerator;

import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Random;
import java.util.concurrent.*;

/**
 * Load Tester that sends requests using the given arguments to the OrderService.
 */
public class LoadTest {
    private static Service service;
    private static RequestGenerator requestGenerator;

    // Configuration
    private static int numRequests;
    private static final int concurrentConnections = 256;

    // Profiling
    // Track response times for successful requests
    private static final ConcurrentLinkedQueue<Long> responseTimes = new ConcurrentLinkedQueue<>();
    private static long elapsedTime = 0;
    private static int numCompleted = 0;
    private static int numFailed = 0; // Number of requests that didn't return valid response

    private static synchronized void incrementNumFailed() {
        numFailed++;
    }

    private static synchronized void incrementNumCompleted() {
        numCompleted++;
    }

    public static void main(String[] args) {
        if(args.length != 6){
            System.err.println("usage: java LoadTest SERVICE HOST PORT SEED COMMAND NUM_REQUESTS");
            System.exit(1);
        }

        // Verify service is valid
        try {
            service = Service.valueOf(args[0]);
        } catch (IllegalArgumentException e) {
            System.err.println("Invalid service provided. Must be one of: USER, PRODUCT, ORDER");
            System.exit(1);
        }

        // Verify command is valid
        ServiceCommand command = null;
        try {
            command = ServiceCommand.valueOf(args[4]);
        } catch (IllegalArgumentException e) {
            System.err.println("Invalid command provided. Must be one of: GET, CREATE, UPDATE, DELETE, PLACE");
            System.exit(1);
        }

        // Extract remaining arguments
        String host = args[1];
        int port = Integer.parseInt(args[2]);
        String baseURL = "http://" + host + ":" + port;
        int seed = Integer.parseInt(args[3]);
        numRequests = Integer.parseInt(args[5]);

        // Set up random and request generator
        Random rand = new Random(seed);
        requestGenerator = getRequestGenerator(service, baseURL, rand, seed);

        // Start up load test
        runLoadTest(command);
        printResults();
    }

    /**
     * Constructs the request generator for the given service using the provided configuration fields.
     * @param service Microservice for which to generate requests
     * @param baseURL BaseURL of the public endpoint of the service
     * @param rand Seeded random to use for value generation
     * @param seed Seed used for <code>Random</code>
     * @return A configured request generator for the selected service.
     */
    private static RequestGenerator getRequestGenerator(Service service, String baseURL, Random rand, int seed) {
        return switch (service) {
            case USER -> new UserRequestGenerator(baseURL, rand);
            case PRODUCT -> new ProductRequestGenerator(baseURL, rand);
            case ORDER -> new OrderRequestGenerator(baseURL, rand, seed);
        };
    }

    /**
     * Run a load test of the given request type
     * @param command The type of method/command for which to send requests.
     */
    private static void runLoadTest(ServiceCommand command) {
        HttpClient client = HttpClient.newHttpClient();
        ExecutorService executor = Executors.newFixedThreadPool(concurrentConnections);

        // Loop through numRequests, create worker to send request, submit to thread pool
        long workStart = System.currentTimeMillis();
        for (int i = 0; i < numRequests; i++) {
            executor.submit(() -> {
                long tStart = System.currentTimeMillis();
                HttpRequest request = requestGenerator.buildRequest(command);
                CompletableFuture<HttpResponse<String>> future = client.sendAsync(request, HttpResponse.BodyHandlers.ofString());
                try {
                    var res = future.get(10, TimeUnit.SECONDS);
                    if (res.statusCode() < 500) {
                        incrementNumCompleted();
                    } else {
                        incrementNumFailed();
                    }
                } catch (InterruptedException | ExecutionException | TimeoutException e) {
                    incrementNumFailed();
                    if (e instanceof TimeoutException) {
                        System.err.println("Timeout while waiting for response");
                    }
//                    System.err.printf("Request to %s failed: %s\n", request.uri().toString(), e.getMessage());
                }

                long tEnd = System.currentTimeMillis();
                responseTimes.add(tEnd - tStart);
            });
        }

        // Wait for threads to finish
        executor.shutdown();
        try {
            int timeout = 60;
            if (!executor.awaitTermination(timeout, TimeUnit.SECONDS)) {
                System.err.println("Timed out waiting for request to finish after " + timeout + " seconds");
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            System.err.println("Executor was interrupted: " + e.getMessage());
        }
        long workEnd = System.currentTimeMillis();
        elapsedTime = workEnd - workStart;
    }

    private static void printResults() {
        // Print Overview
        System.out.println(" ---- Overview ----");
        System.out.printf("%-25s %10d%n", "Concurrent Connections:", concurrentConnections);
        System.out.printf("%-25s %10d ms%n", "Elapsed Time:", elapsedTime);
        System.out.printf("%-25s %10d%n", "Total Requests:", numRequests);
        System.out.printf("%-25s %10d%n", "Completed Requests:", numCompleted);
        System.out.printf("%-25s %10d%n", "Failed Requests:", numFailed);
        System.out.printf("%-25s %10d%n", "Requests Not Sent:", numRequests - (numCompleted + numFailed));

        // Compute and print Latency stats for successful requests
        if (!responseTimes.isEmpty()) {
            long latencyMin = responseTimes.stream().min(Long::compareTo).get();
            long latencyMax = responseTimes.stream().max(Long::compareTo).get();
            long parallelTime = responseTimes.stream().mapToLong(Long::longValue).sum();
            long averageTime = parallelTime / (numCompleted + numFailed);
            int requestsPerSec = (int) ((numCompleted * 1000) / (elapsedTime));

            System.out.println("\n ---- Latency Times ----");
            System.out.printf("%-25s %10d ms%n", "Best Time:", latencyMin);
            System.out.printf("%-25s %10d ms%n", "Worst Time:", latencyMax);
            System.out.printf("%-25s %10d ms%n", "Average Time:", averageTime);
            System.out.printf("%-25s %10d%n", "Requests Per Second:", requestsPerSec);
        }
    }
}
