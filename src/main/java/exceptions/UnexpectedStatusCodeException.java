package exceptions;

public class UnexpectedStatusCodeException extends RuntimeException {
    public UnexpectedStatusCodeException(String message) {
        super(message);
    }
}