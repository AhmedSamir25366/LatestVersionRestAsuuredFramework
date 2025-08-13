package tests.product.dataInjectionBasedApproach.customer;
import auditlogging.AuditLogger;
import exceptions.JwtTokenException;
import io.restassured.response.Response;
import org.junit.Before;
import org.testng.annotations.Test;
import base.TestBase;
import endpoints.product.ProductEndpoints;
import enums.HttpMethod;
import exceptions.AuthorizationException;
import retry.RetryAnalyzer;
import validations.ApiValidator;
import static org.hamcrest.Matchers.*;

public class GetAllProductsTest extends TestBase {

    private String jwtToken;
    private String userRole;

    @Before
    public void setUp() throws JwtTokenException {
        // Ensure JWT token is available
        jwtToken = getJwtToken();
        if (jwtToken == null || jwtToken.isEmpty()) {
            AuditLogger.logError("JWT token is not available. Ensure the login test is run first.");
            throw new JwtTokenException("JWT token is not available. Ensure the login test is run first.");
        }

        // Ensure userRole is set correctly
        userRole = getUserRole();
        if (userRole == null || userRole.isEmpty()) {
            userRole = security.SecurityManager.getInstance().getUserRole();
        }

        AuditLogger.logInfo("Test setup completed. JWT token and user role are initialized.");
    }

    // Positive Scenario: Customer should be able to get all products
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testGetAllProducts_CustomerAuthorization_Success() {
        // Ensure the user is a customer
        if (!"customer".equals(userRole)) {
            AuditLogger.logError("User is not authorized to access GetAllProductsTest. Customer role is required.");
            throw new AuthorizationException("User is not authorized to access GetAllProductsTest. Customer role is required.");
        }

        AuditLogger.logInfo("Customer role confirmed. Executing GET request to retrieve all products...");

        // Execute the HTTP GET request to fetch all products
        Response response = getHttpRequestExecutor().executeRequest(HttpMethod.GET, ProductEndpoints.GET_ALL_PRODUCTS, null, jwtToken);

        // Validate the status code (should be 200 for successful retrieval)
        ApiValidator.validateStatusCode(response, 200);
        AuditLogger.logInfo("Status code validated. 200 OK received.");

        // Validate the content type (should be JSON)
        ApiValidator.validateContentType(response, "application/json");
        AuditLogger.logInfo("Content type validated as JSON.");

        // Validate the response body to ensure that a list of products is returned
        response.then().body("data", not(empty()));  // Ensure there is at least one product in the response
        AuditLogger.logInfo("Response body validated. Products list is not empty.");

        // Optionally, validate the response against a JSON schema for structure (optional but recommended)
        ApiValidator.validateSchema(response, "get_all_products_response_schema.json");
        AuditLogger.logInfo("Response schema validated against 'get_all_products_response_schema.json'.");
    }

    // Negative Scenario: Admin should not be able to access GetAllProductsTest API
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testGetAllProducts_AdminAuthorization_Failure() {
        // Ensure the user is an admin
        if ("admin".equals(userRole)) {
            AuditLogger.logInfo("User is an admin. Unauthorized to access GetAllProductsTest.");

            // Execute the HTTP GET request and expect unauthorized response (403 Forbidden)
            Response response = getHttpRequestExecutor().executeRequest(HttpMethod.GET, ProductEndpoints.GET_ALL_PRODUCTS, null, jwtToken);

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);
            AuditLogger.logInfo("Unauthorized response received. Status code 403 validated.");

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only customer can access the product list");
            AuditLogger.logInfo("Error message validated: Unauthorized: Only customer can access the product list.");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");
            AuditLogger.logInfo("Error response schema validated against 'unauthorized_error_response_schema.json'.");
        }
    }

    // Negative Scenario: Unauthenticated user should not be able to access GetAllProductsTest API
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testGetAllProducts_UnauthenticatedAccess_Failure() {
        // Nullify the jwtToken to simulate unauthenticated access
        String unauthenticatedToken = null;
        AuditLogger.logInfo("JWT token is nullified to simulate unauthenticated access.");

        // Execute the HTTP GET request and expect unauthorized response (401 Unauthorized)
        Response response = getHttpRequestExecutor().executeRequest(HttpMethod.GET, ProductEndpoints.GET_ALL_PRODUCTS, null, unauthenticatedToken);

        // Validate the status code (should be 401 Unauthorized)
        ApiValidator.validateStatusCode(response, 401);
        AuditLogger.logInfo("Unauthorized response received. Status code 401 validated.");

        // Validate the error message indicating unauthorized access
        ApiValidator.validateErrorMessage(response, "Unauthorized: Missing or invalid JWT token");
        AuditLogger.logInfo("Error message validated: Unauthorized: Missing or invalid JWT token.");

        // Optionally, validate the error response against a JSON schema
        ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");
        AuditLogger.logInfo("Error response schema validated against 'unauthorized_error_response_schema.json'.");
    }
}
