package context;
import io.restassured.RestAssured;
import io.restassured.config.HttpClientConfig;
import io.restassured.specification.RequestSpecification;
import java.io.File;




public class RequestContext {

    private RequestSpecification request;

    public RequestContext() {
        this.request = RestAssured.given();
    }

    // Set Authorization header (JWT token, API keys, Basic Auth)
    public RequestContext authorization(String jwtToken) {
        if (jwtToken != null && !jwtToken.isEmpty()) {
            request.header("Authorization", "Bearer " + jwtToken);
        }
        return this;
    }

    // Set Basic Authentication
    public RequestContext basicAuth(String username, String password) {
        if (username != null && !username.isEmpty() && password != null && !password.isEmpty()) {
            request.auth().basic(username, password);
        }
        return this;
    }

    // Set Request Body (POST/PUT/PATCH request body)
    public RequestContext body(String requestBody) {
        if (requestBody != null && !requestBody.isEmpty()) {
            request.body(requestBody);
        }
        return this;
    }

    // Set Content-Type (data format like JSON, XML, etc.)
    public RequestContext contentType(String contentType) {
        if (contentType != null && !contentType.isEmpty()) {
            request.contentType(contentType);
        }
        return this;
    }

    // Set Accept Type (for response format like JSON, XML, etc.)
    public RequestContext accept(String acceptType) {
        if (acceptType != null && !acceptType.isEmpty()) {
            request.accept(acceptType);
        }
        return this;
    }

    // Set Query Parameters (used for filtering, pagination, etc.)
    public RequestContext queryParam(String paramName, String paramValue) {
        if (paramName != null && !paramName.isEmpty() && paramValue != null && !paramValue.isEmpty()) {
            request.queryParam(paramName, paramValue);
        }
        return this;
    }

    // Set Path Parameters (replace placeholders in the URL)
    public RequestContext pathParam(String paramName, String paramValue) {
        if (paramName != null && !paramName.isEmpty() && paramValue != null && !paramValue.isEmpty()) {
            request.pathParam(paramName, paramValue);
        }
        return this;
    }

    // Set Cookies (for session management or stateful data)
    public RequestContext cookie(String cookieName, String cookieValue) {
        if (cookieName != null && !cookieName.isEmpty() && cookieValue != null && !cookieValue.isEmpty()) {
            request.cookie(cookieName, cookieValue);
        }
        return this;
    }

    // Set Form Parameters (for form-based submissions)
    public RequestContext formParam(String paramName, String paramValue) {
        if (paramName != null && !paramName.isEmpty() && paramValue != null && !paramValue.isEmpty()) {
            request.formParam(paramName, paramValue);
        }
        return this;
    }

    // Set Multipart Data (for file uploads, image, etc.)
    public RequestContext multiPart(String paramName, File file) {
        if (paramName != null && !paramName.isEmpty() && file != null) {
            request.multiPart(paramName, file);
        }
        return this;
    }

    // Enable/Disable Redirects
    public RequestContext allowRedirects(boolean allow) {
        request.redirects().follow(allow);
        return this;
    }

    // Set SSL Configuration (e.g., trust all certificates, etc.)
    public RequestContext sslConfig() {
        request.relaxedHTTPSValidation(); // Optionally allow SSL certificates without validation
        return this;
    }

    // Set Connection and Response Timeouts
    public RequestContext timeout(long connectionTimeout, long responseTimeout) {
        request.config(RestAssured.config()
                .httpClient(HttpClientConfig.httpClientConfig()
                        .setParam("http.connection.timeout", connectionTimeout)
                        .setParam("http.socket.timeout", responseTimeout)));
        return this;
    }

    // Set Proxy Configuration
    public RequestContext proxy(String proxyHost, int proxyPort) {
        if (proxyHost != null && !proxyHost.isEmpty()) {
            request.proxy(proxyHost, proxyPort);
        }
        return this;
    }

    // Add Custom Headers
    public RequestContext header(String headerName, String headerValue) {
        if (headerName != null && !headerName.isEmpty() && headerValue != null && !headerValue.isEmpty()) {
            request.header(headerName, headerValue);
        }
        return this;
    }

    // Set Accept-Encoding header (for gzip, deflate compression)
    public RequestContext acceptEncoding(String encoding) {
        if (encoding != null && !encoding.isEmpty()) {
            request.header("Accept-Encoding", encoding);
        }
        return this;
    }

    // Get the final RequestSpecification object
    public RequestSpecification getRequest() {
        return request;
    }
}
