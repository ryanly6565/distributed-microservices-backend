package ProductService.DTOs.Requests;

import Utilities.Parsing.NonEmptyStringDeserializer;
import Utilities.Parsing.NonNegativeFloatFilter;
import Utilities.Parsing.NonNegativeIntegerFilter;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

/**
 * DTO representing the body expected in an update product request.
 */
public class UpdateProductRequest {
    @JsonDeserialize(using = NonEmptyStringDeserializer.class)
    public final String command;
    public final int id;

    @JsonDeserialize(using = NonEmptyStringDeserializer.class)
    public final String name;

    @JsonDeserialize(using = NonEmptyStringDeserializer.class)
    public final String description;

    @JsonInclude(value = JsonInclude.Include.NON_ABSENT, valueFilter = NonNegativeFloatFilter.class)
    public final Float price;

    @JsonInclude(value = JsonInclude.Include.CUSTOM, valueFilter = NonNegativeIntegerFilter.class)
    public final Integer quantity;

    public UpdateProductRequest(
            @JsonProperty(value = "command", required = true) String command,
            @JsonProperty(value = "id", required = true) int id,
            @JsonProperty(value = "name") String name,
            @JsonProperty(value = "description") String description,
            @JsonProperty(value = "price") Float price,
            @JsonProperty(value = "quantity") Integer quantity
    ) {
        if (price != null && price < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }
        if (quantity != null && quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative");
        }

        this.command = command;
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.quantity = quantity;
    }
}
