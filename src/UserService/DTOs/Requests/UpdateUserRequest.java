package UserService.DTOs.Requests;

import Utilities.Parsing.NonEmptyStringDeserializer;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

/**
 * DTO representing the expected body for an update user request.
 */
public class UpdateUserRequest {
    @JsonDeserialize(using = NonEmptyStringDeserializer.class)
    public final String command;
    public final int id;

    @JsonDeserialize(using = NonEmptyStringDeserializer.class)
    public final String username;

    @JsonDeserialize(using = NonEmptyStringDeserializer.class)
    public final String email;

    @JsonDeserialize(using = NonEmptyStringDeserializer.class)
    public final String password;

    public UpdateUserRequest(
            @JsonProperty(value = "command", required = true) String command,
            @JsonProperty(value = "id", required = true) int id,
            @JsonProperty(value = "username") String username,
            @JsonProperty(value = "email") String email,
            @JsonProperty(value = "password") String password
    ) {
        this.command = command;
        this.id = id;
        this.username = username;
        this.email = email;
        this.password = password;
    }
}
