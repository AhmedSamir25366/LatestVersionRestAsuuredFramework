package enums;

public enum RequestHeader {

    // Common Request Headers
    AUTHORIZATION("Authorization"),
    CONTENT_TYPE("Content-Type"),
    ACCEPT("Accept"),
    USER_AGENT("User-Agent"),
    CACHE_CONTROL("Cache-Control"),
    ACCEPT_ENCODING("Accept-Encoding"),
    CONTENT_LENGTH("Content-Length"),
    COOKIE("Cookie"),
    REFERER("Referer"),
    ORIGIN("Origin"),
    X_REQUEST_ID("X-Request-ID");

    private final String header;

    // Constructor
    RequestHeader(String header) {
        this.header = header;
    }

    // Getter for the header value
    public String getRequestHeader() {
        return header;
    }

    @Override
    public String toString() {
        return header;
    }

    // Optionally, if you want to return Content-Type as an enum constant
    public static String getContentTypeHeader(ContentType contentType) {
        return CONTENT_TYPE.getRequestHeader() + ": " + contentType.getContentType();
    }
}
