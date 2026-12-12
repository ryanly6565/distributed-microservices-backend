package ProductService.DTOs.Requests;

import Utilities.Parsing.NonEmptyStringDeserializer;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

/**
 * A DTO containing the basic fields required for any valid product POST request.
 */
public class ProductPostRequest {
    @JsonDeserialize(using = NonEmptyStringDeserializer.class)
    public String command;
    public int id;

    public ProductPostRequest(
            @JsonProperty(value = "command", required = true) String command,
            @JsonProperty(value = "id", required = true) int id
    ) {
        this.command = command;
        this.id = id;
    }
}
