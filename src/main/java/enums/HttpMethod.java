package enums;

public enum HttpMethod {
    GET,            // To retrieve data
    POST,           // To create new data
    PUT,            // To update data
    DELETE,         // To delete data
    PATCH,          // To apply partial updates
    HEAD,           // To retrieve headers only
    OPTIONS,        // To request supported methods from the server
    TRACE,          // To trace the path to the target server
    CONNECT         // To establish a network connection to the server (often used for tunneling protocols like HTTP over SSL)
}

