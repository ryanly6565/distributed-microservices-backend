package OrderService.DTOs.Responses;

/**
 * DTO for a request returning an error with a status message.
 * @param status status message
 */
public record ErrorStatusResponse(String status) {

}
