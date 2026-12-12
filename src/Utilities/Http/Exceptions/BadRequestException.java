package Utilities.Http.Exceptions;

import Utilities.Pair;

import java.util.List;

/**
 * Class representing a 400 Bad Request exception.
 */
public class BadRequestException extends HttpException {
    /**
     * Initialize with an array of parameterized errors.
     * @param errors Array containing parameterized errors.
     */
    public BadRequestException(List<Pair<String, String>> errors) {
        super(400, errors);
    }

    /**
     * Initialize with a single parameterized error.
     * @param error The parameterized error.
     */
    public BadRequestException(Pair<String, String> error) {
        super(400, error);
    }

    /**
     * Initialize with a non parameterized error message.
     * @param message The error message describing the exception.
     */
    public BadRequestException(String message) {
        super(400, message);
    }
}
