package Utilities.Http.Exceptions;

/**
 * Exception representing a 401 Unauthorized error.
 */
public class UnauthorizedException extends HttpException {
    public UnauthorizedException(String message) {
        super(401, message);
    }
}
