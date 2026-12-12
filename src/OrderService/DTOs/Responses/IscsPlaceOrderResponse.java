package OrderService.DTOs.Responses;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * DTO representing the response body of a successful place order request to the ISCS.
 */
public class IscsPlaceOrderResponse {
    public final int productId;
    public final int userId;
    public final int quantity;

    public IscsPlaceOrderResponse(
            @JsonProperty(value = "product_id", required = true) int productId,
            @JsonProperty(value = "user_id", required = true) int userId,
            @JsonProperty(value = "quantity", required = true) int quantity
    ) {
        this.productId = productId;
        this.userId = userId;
        this.quantity = quantity;
    }
}
