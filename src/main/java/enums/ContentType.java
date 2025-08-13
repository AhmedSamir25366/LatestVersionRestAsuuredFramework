package enums;

public enum ContentType {

    // Common Content-Types
    JSON("application/json"),
    XML("application/xml"),
    FORM_URLENCODED("application/x-www-form-urlencoded"),
    MULTIPART_FORM_DATA("multipart/form-data"),
    TEXT_HTML("text/html"),
    TEXT_PLAIN("text/plain"),
    OCTET_STREAM("application/octet-stream"),
    PDF("application/pdf"),
    JAVASCRIPT("application/javascript"),
    CSV("text/csv");

    private final String contentType;

    // Constructor
    ContentType(String contentType) {
        this.contentType = contentType;
    }

    // Getter for the content type value
    public String getContentType() {
        return contentType;
    }

    @Override
    public String toString() {
        return contentType;
    }


}