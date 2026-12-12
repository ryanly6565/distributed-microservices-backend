package UserService.DTOs.Requests;

import Utilities.Parsing.NonEmptyStringDeserializer;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

/**
 * DTO used to represent the body of a request to delete a user.
 */
public class DeleteUserRequest {
    @JsonDeserialize(using = NonEmptyStringDeserializer.class)
    public String command;
    public int id;

    @JsonDeserialize(using = NonEmptyStringDeserializer.class)
    public String username;

    @JsonDeserialize(using = NonEmptyStringDeserializer.class)
    public String email;

    @JsonDeserialize(using = NonEmptyStringDeserializer.class)
    public String password;

    public DeleteUserRequest(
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
    }
}
