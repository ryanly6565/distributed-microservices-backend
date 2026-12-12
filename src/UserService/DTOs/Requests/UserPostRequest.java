package UserService.DTOs.Requests;

import Utilities.Parsing.NonEmptyStringDeserializer;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

/**
 * Represents the basic fields required for any POST request to the user endpoint. This thus includes only the
 * command and userId, and can be used to further identify what type of specific request is being made.
 */
public class UserPostRequest {
    @JsonDeserialize(using = NonEmptyStringDeserializer.class)
    public String command;
    public int id;

    public UserPostRequest(
            @JsonProperty(value = "command", required = true) String command,
            @JsonProperty(value = "id", required = true) int id
    ) {
        this.command = command;
        this.id = id;
    }
}
