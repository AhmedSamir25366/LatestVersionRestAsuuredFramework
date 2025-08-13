package http;
import context.RequestContext;
import enums.HttpMethod;
import filters.RequestFilter;
import filters.ResponseFilter;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import network.UrlBuilder;
import io.restassured.filter.Filter;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import java.util.ArrayList;
import java.util.List;


public class HttpRequestExecutor {

    private final UrlBuilder urlBuilder;

    public HttpRequestExecutor(UrlBuilder urlBuilder) {
        this.urlBuilder = urlBuilder;
    }

    public Response executeRequest(HttpMethod method, String endpoint, String requestBody, String jwtToken) {

        // Build the full URL for the request
        String fullUrl = urlBuilder.getFullUrl(endpoint);

        // Create a RequestSpecification instance using RequestContext
        RequestSpecification request = new RequestContext()
                .authorization(jwtToken)
                .body(requestBody)
                .getRequest();  // Return the RequestSpecification object from RequestContext

        // Add Filters for logging and retries
        List<Filter> filters = new ArrayList<>();
        filters.add(new RequestLoggingFilter());  // For logging the request
        filters.add(new ResponseLoggingFilter()); // For logging the response

        // Add the custom RequestFilter and ResponseFilter
        filters.add(new RequestFilter());
        filters.add(new ResponseFilter());

        // Apply the filters to the request
        request.filters(filters);


        // Execute the HTTP request based on the HTTP method
        switch (method) {
            case GET:
                return request.get(fullUrl);
            case POST:
                return request.post(fullUrl);
            case PUT:
                return request.put(fullUrl);
            case DELETE:
                return request.delete(fullUrl);
            default:
                throw new UnsupportedOperationException("Unsupported HTTP method: " + method);
        }
    }


}
