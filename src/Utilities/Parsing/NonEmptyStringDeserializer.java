package Utilities.Parsing;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;

import java.io.IOException;

/**
 * Json Deserializer that forces string values to be given as strings and be non-empty. That is, number usage where a string is
 * expected will not be accepted.
 */
public class NonEmptyStringDeserializer extends JsonDeserializer<String> {
    @Override
    public String deserialize(JsonParser jsonParser, DeserializationContext deserializationContext) throws IOException {
        if (jsonParser.getCurrentToken() != JsonToken.VALUE_STRING) {
            deserializationContext.reportWrongTokenException(
                    String.class,
                    JsonToken.VALUE_STRING,
                    "Attempted to parse token %s to string",
                    jsonParser.getCurrentToken());
        }

        var decoded = jsonParser.getValueAsString();
        if (decoded.isEmpty()) {
            deserializationContext.reportWrongTokenException(
                    String.class,
                    JsonToken.VALUE_STRING,
                    "Provided token is empty."
            );
        }

        return jsonParser.getValueAsString();
    }
}
