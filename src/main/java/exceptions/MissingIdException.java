package exceptions;

public class MissingIdException extends Exception {

    // Constructor accepting a message
    public MissingIdException(String message) {
        super(message);
    }

    // Constructor accepting a message and a cause
    public MissingIdException(String message, Throwable cause) {
        super(message, cause);
    }
}