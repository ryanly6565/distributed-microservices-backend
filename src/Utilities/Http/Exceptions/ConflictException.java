package Utilities.Http.Exceptions;

/**
 * Exception used to represent a 409 Conflict Exception.
 */
public class ConflictException extends HttpException {
    public ConflictException(String message) {
        super(409, message);
    }
}
