package Utilities.Http.Exceptions;

public class InternalException extends HttpException {
    /**
     * Creates an HttpException with a specific status code and error details.
     *
     * @param errorDetails object describing the issue
     */
    public InternalException(Object errorDetails) {
        super(500, errorDetails);
    }
}
