package ProductService.DTOs.Requests;

import Utilities.Parsing.NonEmptyStringDeserializer;
import Utilities.Parsing.NonNegativeFloatFilter;
import Utilities.Parsing.NonNegativeIntegerFilter;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

/**
 * DTO representing the request body for a deletion request.
 */
public class DeleteProductRequest {
    @JsonDeserialize(using = NonEmptyStringDeserializer.class)
    public final String command;
    public final int id;

    @JsonDeserialize(using = NonEmptyStringDeserializer.class)
    public final String name;

    @JsonInclude(value = JsonInclude.Include.CUSTOM, valueFilter = NonNegativeFloatFilter.class)
    public final float price;

    @JsonInclude(value = JsonInclude.Include.CUSTOM, valueFilter = NonNegativeIntegerFilter.class)
    public final int quantity;

    public DeleteProductRequest(
            @JsonProperty(value = "command", required = true) String command,
            @JsonProperty(value = "id", required = true) int id,
            @JsonProperty(value = "name", required = true) String name,
            @JsonProperty(value = "price", required = true) float price,
            @JsonProperty(value = "quantity", required = true) int quantity
    ) {
        this.command = command;
        this.id = id;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
    }
}
