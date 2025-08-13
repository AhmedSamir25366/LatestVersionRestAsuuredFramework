package enums;

public enum ErrorMessage {

    // Generic Error Messages
    INTERNAL_SERVER_ERROR("An unexpected error occurred on the server."),
    BAD_REQUEST("The request could not be understood or was missing required parameters."),
    UNAUTHORIZED("You must be authorized to perform this action."),
    FORBIDDEN("You do not have permission to perform this action."),
    NOT_FOUND("The requested resource could not be found."),
    METHOD_NOT_ALLOWED("The HTTP method is not allowed for the requested resource."),
    CONFLICT("There was a conflict with the current state of the resource."),
    GONE("The resource is no longer available and has been permanently removed."),
    PRECONDITION_FAILED("One or more conditions specified in the request header field were not met."),
    REQUEST_TIMEOUT("The server timed out waiting for the request."),
    UNSUPPORTED_MEDIA_TYPE("The server does not support the media type transmitted in the request."),

    // Success Messages
    SUCCESS("The request was successful."),
    CREATED("The resource was successfully created."),
    NO_CONTENT("The request was successful, but there is no content to return."),

    // Validation Error Messages
    INVALID_PAYLOAD("The request payload is invalid or malformed."),
    MISSING_PARAMETERS("Required parameters are missing from the request."),
    INVALID_FORMAT("The format of the provided data is invalid."),

    // Authentication/Authorization Errors
    INVALID_CREDENTIALS("Invalid credentials provided."),
    SESSION_EXPIRED("Your session has expired. Please log in again."),
    ACCESS_DENIED("You do not have access to this resource."),
    TOKEN_EXPIRED("The provided token has expired."),

    // Database or System Errors
    DB_CONNECTION_FAILED("The server failed to connect to the database."),
    RESOURCE_NOT_FOUND_IN_DB("The requested resource could not be found in the database."),

    // Client-Side Errors
    CLIENT_ERROR("There was an error with the client-side request.");

    private final String message;

    // Constructor to initialize the error message
    ErrorMessage(String message) {
        this.message = message;
    }

    // Getter to retrieve the error message
    public String getMessage() {
        return message;
    }
}
