package UserService.DTOs.Responses;

/**
 * Represents the data transfer object of a User that is sent back in a response.
 */
public record UserResponseDTO(int id, String username, String email, String password) { }
