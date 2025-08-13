package filters;
import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import io.restassured.response.Response;
import java.util.logging.Logger;
import org.apache.logging.log4j.LogManager;




public class RequestFilter implements Filter {

    private static final Logger logger = (Logger) LogManager.getLogger(RequestFilter.class);

    @Override
    public Response filter(FilterableRequestSpecification requestSpec,
                           FilterableResponseSpecification responseSpec,
                           FilterContext filterContext) {

        // Log Request URL
        logger.info("Request URL: " + requestSpec.getBaseUri() + requestSpec.getBasePath());

        // Log Request Headers
        logger.info("Request Headers: " + requestSpec.getHeaders().toString());

        // Log Request Body if available
        if (requestSpec.getBody() != null) {
            logger.info("Request Body: " + requestSpec.getBody().toString());
        }

        // You can modify the request here if needed (e.g., add headers, params)
        // Example: Add a custom header to every request
        requestSpec.header("Custom-Header", "Value");

        // Proceed with the request
        return filterContext.next(requestSpec, responseSpec);
    }
}
