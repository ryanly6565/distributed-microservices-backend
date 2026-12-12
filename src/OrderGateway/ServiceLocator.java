package OrderGateway;

import java.util.HashMap;
import java.util.List;

/**
 * Helper class that uses hashing to determine which instance of a service to forward a request to.
 */
public class ServiceLocator {
    private final HashMap<Service, List<String>> serviceMap;

    /**
     * Initializes a service locator with the given mapping of services to locations.
     * @param serviceMap Services mapped to the list of their instances
     */
    public ServiceLocator(HashMap<Service, List<String>> serviceMap) {
        this.serviceMap = serviceMap;
    }

    /**
     * Get the location of the service instance responsible for the given id.
     * @param service type of service
     * @param id id of entity used in request
     * @return location of responsible instance in host:port format
     */
    public String getServiceURL(Service service, int id) {
        List<String> locations = serviceMap.get(service);
        int index = id % locations.size();
        return locations.get(index);
    }
}
