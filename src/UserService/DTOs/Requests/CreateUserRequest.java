package UserService.DTOs.Requests;

import Utilities.Parsing.NonEmptyStringDeserializer;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

/**
 * Represents the DTO for an incoming request to create a user.
 */
public class CreateUserRequest {
    @JsonDeserialize(using = NonEmptyStringDeserializer.class)
    public final String command;
    public final int id;

    @JsonDeserialize(using = NonEmptyStringDeserializer.class)
    public final String username;

    @JsonDeserialize(using = NonEmptyStringDeserializer.class)
    public final String email;

    @JsonDeserialize(using = NonEmptyStringDeserializer.class)
    public final String password;

    public CreateUserRequest(
            @JsonProperty(value = "command", required = true) String command,
            @JsonProperty(value = "id", required = true) int id,
            @JsonProperty(value = "username", required = true) String username,
            @JsonProperty(value = "email", required = true) String email,
            @JsonProperty(value = "password", required = true) String password
    ) {
        this.command = command;
        this.id = id;
        this.username = username;
        this.email = email;
        this.password = password;

        if (id <= 0) {
            throw new IllegalArgumentException("User ID must be a positive integer");
        }
    }
}
