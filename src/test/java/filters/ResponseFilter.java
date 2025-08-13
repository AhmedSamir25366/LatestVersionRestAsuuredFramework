package filters;
import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import managers.LogManager;



public class ResponseFilter implements Filter {

    @Override
    public Response filter(FilterableRequestSpecification requestSpec,
                           FilterableResponseSpecification responseSpec,
                           FilterContext filterContext) {

        // Proceed with the request to get the response
        Response response = filterContext.next(requestSpec, responseSpec);

        // Log Response Status Code
        LogManager.log("Response Status Code: " + response.getStatusCode());

        // Log Response Headers
        LogManager.log("Response Headers: " + response.getHeaders().toString());

        // Log Response Body if available
        if (response.getBody() != null) {
            LogManager.log("Response Body: " + response.getBody().asString());
        }

        // Handle server errors (5xx) and log the message
        if (response.getStatusCode() >= 500 && response.getStatusCode() <= 599) {
            LogManager.log("Server error occurred. Retrying...");
        }

        return response;
    }
}
