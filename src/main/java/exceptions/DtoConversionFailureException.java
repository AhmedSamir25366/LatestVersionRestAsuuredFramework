package exceptions;

public class DtoConversionFailureException extends Exception {

    // Constructor with a message
    public DtoConversionFailureException(String message) {
        super(message);
    }

    // Constructor with a message and the original cause
    public DtoConversionFailureException(String message, Throwable cause) {
        super(message, cause);
    }
}

