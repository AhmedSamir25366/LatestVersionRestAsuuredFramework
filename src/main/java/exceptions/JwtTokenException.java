package exceptions;

public class JwtTokenException extends Exception {

    // Constructor that accepts a message
    public JwtTokenException(String message) {
        super(message);
    }

    // Constructor that accepts both a message and a cause
    public JwtTokenException(String message, Throwable cause) {
        super(message, cause);
    }
}