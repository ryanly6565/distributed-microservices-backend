package ProductService.DTOs.Responses;

/**
 * DTO containing product details in a response.
 */
public record ProductResponseDTO(int id, String name, String description, float price, int quantity) {

}
