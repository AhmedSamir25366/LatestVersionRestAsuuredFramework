package enums;

public enum ResponseHeader {

    // Common Response Headers
    CONTENT_TYPE("Content-Type"),
    CONTENT_LENGTH("Content-Length"),
    CACHE_CONTROL("Cache-Control"),
    SET_COOKIE("Set-Cookie"),
    LOCATION("Location"),
    WWW_AUTHENTICATE("WWW-Authenticate"),
    X_RATE_LIMIT_LIMIT("X-RateLimit-Limit"),
    X_RATE_LIMIT_REMAINING("X-RateLimit-Remaining"),
    SERVER("Server"),
    X_POWERED_BY("X-Powered-By");

    private final String header;

    // Constructor
    ResponseHeader(String header) {
        this.header = header;
    }

    // Getter for the header value
    public String getHeader() {
        return header;
    }

    @Override
    public String toString() {
        return header;
    }

    // Optionally, if you want to return Content-Type as an enum constant
    public static String getContentTypeHeader(ContentType contentType) {
        return CONTENT_TYPE.getHeader() + ": " + contentType.getContentType();
    }
}
