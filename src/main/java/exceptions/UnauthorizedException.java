package exceptions;

public class UnauthorizedException extends RuntimeException {

    // Constructor that accepts only the error message
    public UnauthorizedException(String message) {
        super(message); // Pass the message to the superclass (RuntimeException)
    }

    // Constructor that accepts both message and a cause (another throwable)
    public UnauthorizedException(String message, Throwable cause) {
        super(message, cause); // Pass the message and cause to the superclass
    }
}