package OrderGateway;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.util.ArrayList;
import java.util.HashMap;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Entry point to the Order Gateway.
 */
public class OrderGateway {
    /**
     * Starts the Order Gateway on the host and port given by the configuration file.
     * @param args a single argument array containing the location of the JSON configuration file
     * @throws IOException if the given host:port combination are invalid or already in use
     */
    public static void main(String[] args) throws IOException {
        // Verify config file is provided
        if (args.length != 1) {
            System.out.println("Usage: OrderService <configuration file>");
            return;
        }

        // Verify file exists
        ObjectNode config;
        try {
            config = new ObjectMapper().readValue(new File(args[0]), ObjectNode.class);
        } catch (FileNotFoundException e) {
            System.out.println("File not found: " + args[0]);
            return;
        }

        // Get self configuration
        int port = config.get("OrderGateway").get("port").asInt();
        String host = config.get("OrderGateway").get("ip").asText();

        // Extract locations of services from config
        ObjectMapper mapper = new ObjectMapper();
        HashMap<Service, List<String>> serviceLocations = new HashMap<>();
        var vmConfig = config.get("VirtualMachines");

        String[] vmIps = mapper.convertValue(vmConfig.get("locations"), String[].class);
        Map<Service, Integer> servicePorts = Map.of(
                Service.USER, vmConfig.get("user_service_port").asInt(),
                Service.PRODUCT, vmConfig.get("product_service_port").asInt(),
                Service.ORDER, vmConfig.get("order_service_port").asInt()
        );

        // Combine vm ips and service ports
        serviceLocations.put(Service.USER, new ArrayList<>());
        for (String vmIp : vmIps) {
            for (Service service : Service.values()) {
                serviceLocations.putIfAbsent(service, new ArrayList<>());
                serviceLocations.get(service).add(vmIp + ":" + servicePorts.get(service));
            }
        }
        ServiceLocator serviceLocator = new ServiceLocator(serviceLocations);

        // TODO: Remove Order repository from this service, move to internal one
//        OrderRepository repository = null;
//        try {
////            repository = new SQLiteOrderRepository("jdbc:sqlite:../data/orders.db");  // dont push this
//            repository = new PostgresOrderRepository("jdbc:postgresql://localhost:5435/a2", "postgres",
//                    "testpassword");
//        } catch (SQLException e) {
//            System.err.println("Could not initialize repository: " + e);
//            e.printStackTrace(System.err);
//            System.exit(1);
//        }

        new OrderGatewayServer(host, port, serviceLocator);
    }
}
