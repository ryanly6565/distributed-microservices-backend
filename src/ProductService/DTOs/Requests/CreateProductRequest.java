package ProductService.DTOs.Requests;

import Utilities.Parsing.NonEmptyStringDeserializer;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

/**
 * DTO representing the body of a product creation request.
 */
public class CreateProductRequest {
    @JsonDeserialize(using = NonEmptyStringDeserializer.class)
    public final String command;
    public final int id;

    @JsonDeserialize(using = NonEmptyStringDeserializer.class)
    public final String name;

    @JsonDeserialize(using = NonEmptyStringDeserializer.class)
    public final String description;

    public final float price;
    public final int quantity;

    public CreateProductRequest(
            @JsonProperty(value = "command", required = true) String command,
            @JsonProperty(value = "id", required = true) int id,
            @JsonProperty(value = "name", required = true) String name,
            @JsonProperty(value = "description", required = true) String description,
            @JsonProperty(value = "price", required = true) float price,
            @JsonProperty(value = "quantity", required = true) int quantity
    ) {
        if (quantity < 0) { throw new IllegalArgumentException("Quantity must be non-negative"); }
        if (price < 0) { throw new IllegalArgumentException("Price must be non-negative"); }

        this.command = command;
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.quantity = quantity;
    }
}
