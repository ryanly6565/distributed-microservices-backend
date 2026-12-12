package Utilities.Http.Exceptions;

/**
 * Class representing a 404 Not Found exception
 */
public class NotFoundException extends HttpException {
    public NotFoundException(String message) {
        super(404, message);
    }
}
