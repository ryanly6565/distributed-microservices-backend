package OrderService.DTOs.Requests;

import Utilities.Parsing.NonEmptyStringDeserializer;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

/**
 * DTO for a request to place an order.
 */
public class PlaceOrderRequest {
    @JsonDeserialize(using = NonEmptyStringDeserializer.class)
    public final String command;

    @JsonProperty("product_id")
    public final int productId;

    @JsonProperty("user_id")
    public final int userId;
    public final int quantity;

    public PlaceOrderRequest(
            @JsonProperty(value = "command", required = true) String command,
            @JsonProperty(value = "product_id", required = true) int productId,
            @JsonProperty(value = "user_id", required = true) int userId,
            @JsonProperty(value = "quantity", required = true) int quantity
    ) {
        if (!command.equalsIgnoreCase("place order")) { throw new IllegalArgumentException("Invalid command"); }
        if (productId <= 0) { throw new IllegalArgumentException("Product Id must be a positive integer"); }
        if (userId <= 0) { throw new IllegalArgumentException("User Id must be a positive integer"); }
        if (quantity <= 0) { throw new IllegalArgumentException("Quantity must be greater than 0"); }

        this.command = command;
        this.productId = productId;
        this.userId = userId;
        this.quantity = quantity;
    }
}
