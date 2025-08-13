package exceptions;

public class InvalidCsvDataException extends Exception {

    public InvalidCsvDataException(String message) {
        super(message);
    }

    public InvalidCsvDataException(String message, Throwable cause) {
        super(message, cause);
    }
}
