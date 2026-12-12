package WorkloadParser;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.net.http.HttpRequest;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class WorkloadParserTests {
    private static final String serviceLocation = "localhost:8100";
    private static RequestParser parser;

    @BeforeAll
    static void initAll() {
        parser = new RequestParser(new String[]{serviceLocation});
    }

    @Test
    void testWorkload3u20cFile() throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader("workload3u20c.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                Optional<HttpRequest> request = parser.parseLine(line);
                assertTrue(request.isPresent(), "Failed to parse valid line: " + line);
            }
        }
    }

    @Test
    void testWorkloadOrderFile() throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader("workloadOrder.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                Optional<HttpRequest> request = parser.parseLine(line);
                assertTrue(request.isPresent(), "Failed to parse valid line: " + line);
            }
        }
    }

    @Test
    void testWorkLoadTemplateFile() throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader("WorkLoadTemplate.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty() || line.startsWith("#") || line.startsWith("For")) continue;

                Optional<HttpRequest> request = parser.parseLine(line.replace("<id>", "1")
                        .replace("<username>", "testUser")
                        .replace("<email>", "test@domain.com")
                        .replace("<password>", "password123")
                        .replace("<name>", "productName")
                        .replace("<description>", "productDescription")
                        .replace("<price>", "19.99")
                        .replace("<quantity>", "10"));

                assertTrue(request.isPresent(), "Failed to parse valid line: " + line);
            }
        }
    }

    @Test
    void testInvalidLines() {
        String[] invalidLines = {
                "", // empty line
                "INVALIDCOMMAND get 1", // invalid service
                "USER", // missing command and arguments
                "USER create", // missing arguments
                "ORDER place 1", // missing required arguments
        };

        for (String line : invalidLines) {
            Optional<HttpRequest> request = parser.parseLine(line);
            assertTrue(request.isEmpty(), "Parsed invalid line: " + line);
        }
    }

    @Test
    void testValidOrderPlaceCommand() {
        String line = "ORDER place 3 1 10";
        Optional<HttpRequest> request = parser.parseLine(line);
        assertTrue(request.isPresent(), "Failed to parse valid line: " + line);
        assertEquals("POST", request.get().method());
        assertEquals("/order", request.get().uri().getPath());
    }

    @Test
    void testValidUserCreateCommand() {
        String line = "USER create 1 testUser test@domain.com password123";
        Optional<HttpRequest> request = parser.parseLine(line);
        assertTrue(request.isPresent(), "Failed to parse valid line: " + line);
        assertEquals("POST", request.get().method());
        assertEquals("/user", request.get().uri().getPath());
    }
}

/*
package WorkloadParser;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.*;

class WorkloadParserTests {
    private static final String serviceLocation = "localhost:8100";
    private static String workload3u20cFile;
    private static String workloadOrderFile;
    private static String workloadTemplateFile;

    @BeforeAll
    static void initAll() {
        workload3u20cFile = Paths.get("workload3u20c.txt").toAbsolutePath().toString();
        workloadOrderFile = Paths.get("workloadOrder.txt").toAbsolutePath().toString();
        workloadTemplateFile = Paths.get("WorkLoadTemplate.txt").toAbsolutePath().toString();
    }

    @Test
    void testWorkload3u20cFile() {
        String[] args = {workload3u20cFile, serviceLocation};
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));

        WorkloadParser.main(args);

        String outputString = output.toString();
        assertTrue(outputString.contains("Response"), "Expected responses for workload3u20c commands.");
    }

    @Test
    void testWorkloadOrderFile() {
        String[] args = {workloadOrderFile, serviceLocation};
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));

        WorkloadParser.main(args);

        String outputString = output.toString();
        assertTrue(outputString.contains("Response"), "Expected responses for workloadOrder commands.");
        assertTrue(outputString.contains("Invalid Request"), "Expected invalid request handling for certain commands.");
    }

    @Test
    void testWorkLoadTemplateFile() {
        String[] args = {workloadTemplateFile, serviceLocation};
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));

        WorkloadParser.main(args);

        String outputString = output.toString();
        assertTrue(outputString.contains("Response"), "Expected responses for WorkLoadTemplate commands.");
    }

    @Test
    void testInvalidArguments() {
        String[] args = {};
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));

        WorkloadParser.main(args);

        String outputString = output.toString();
        assertTrue(outputString.contains("Usage"), "Expected usage message when no arguments are provided.");
    }
}

*/
