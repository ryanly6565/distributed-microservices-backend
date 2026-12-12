package Utilities.Http.Exceptions;

/**
 * A class representing a Http error.
 */
public abstract class HttpException extends Exception {
    public final int statusCode;
    public final Object errorDetails;

    /**
     * Creates an HttpException with a specific status code and error details.
     * @param statusCode associated http error status code
     * @param errorDetails object describing the issue
     */
    public HttpException(int statusCode, Object errorDetails) {
        super(errorDetails.toString());
        this.statusCode = statusCode;
        this.errorDetails = errorDetails;
    }
}
