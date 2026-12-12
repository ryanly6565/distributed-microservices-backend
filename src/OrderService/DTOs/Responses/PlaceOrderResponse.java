package OrderService.DTOs.Responses;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * DTO representing a response for a successful order.
 */
public record PlaceOrderResponse(
        int id,
        @JsonProperty("product_id") int productId,
        @JsonProperty("user_id") int userId,
        int quantity,
        String status
        ) {
}
