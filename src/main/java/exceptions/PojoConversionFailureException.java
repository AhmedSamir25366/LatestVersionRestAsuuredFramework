package exceptions;

// Custom exception for POJO conversion errors
public class PojoConversionFailureException extends Exception {

    // Default constructor
    public PojoConversionFailureException() {
        super("An error occurred while converting a POJO.");
    }

    // Constructor that accepts a custom message
    public PojoConversionFailureException(String message) {
        super(message);
    }

    // Constructor that accepts a custom message and a cause (original exception)
    public PojoConversionFailureException(String message, Throwable cause) {
        super(message, cause);
    }

    // Constructor that accepts a cause (original exception)
    public PojoConversionFailureException(Throwable cause) {
        super(cause);
    }
}
