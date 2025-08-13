package tests.product.dataHardcodingApproach.customer;
import auditlogging.AuditLogger;
import base.TestBase;
import endpoints.product.ProductEndpoints;
import enums.HttpMethod;
import exceptions.JwtTokenException;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import retry.RetryAnalyzer;
import validations.ApiValidator;
import security.SecurityManager;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.equalTo;




public class GetAllProductsTest extends TestBase {

    @BeforeClass
    public void setUp() throws JwtTokenException {
        AuditLogger.logInfo("Setting up test environment for GetAllProductsTest...");

        // Ensure JWT token is available and not empty
        String jwtToken = getJwtToken();
        if (jwtToken == null || jwtToken.isEmpty()) {
            AuditLogger.logError("JWT token is not available. Ensure the login test is run first.");
            throw new JwtTokenException("JWT token is not available. Ensure the login test is run first.");
        }

        // Extract the user role from the JWT token if not already set
        String userRole = getUserRole();
        if (userRole == null || userRole.isEmpty()) {
            userRole = SecurityManager.getInstance().getUserRole();
        }

        AuditLogger.logInfo("User role has been set to: " + userRole);
    }

    // Positive Scenario: Both Admin and Customer should be able to get all products
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testGetAllProducts_AccessByAdminAndCustomer_Success() {
        AuditLogger.logInfo("Starting testGetAllProducts_AccessByAdminAndCustomer_Success...");

        // Execute the HTTP GET request to fetch all products for the current role (Admin or Customer)
        AuditLogger.logInfo("Executing GET request to fetch all products...");
        Response response = getHttpRequestExecutor().executeRequest(
                HttpMethod.GET,
                ProductEndpoints.GET_ALL_PRODUCTS,
                null,  // No body needed for GET requests
                getJwtToken()  // Pass the JWT token for authorization
        );

        // Validate the status code (should be 200 for successful retrieval)
        ApiValidator.validateStatusCode(response, 200);

        // Validate the content type (should be JSON)
        ApiValidator.validateContentType(response, "application/json");

        // Validate that the response body contains a list of products (check for key "data" in the response)
        AuditLogger.logInfo("Validating the response body to ensure that the 'data' field contains a list of products...");
        response.then().body("data", notNullValue());
        response.then().body("data", hasSize(greaterThan(0)));  // Ensure that the list is not empty

        // Optionally, validate the response against a JSON schema for structure (optional but recommended)
        AuditLogger.logInfo("Validating response schema against 'get_all_products_response_schema.json'...");
        ApiValidator.validateSchema(response, "get_all_products_response_schema.json");

        // Additional check: Validate the role in the response to ensure that both roles are able to access this endpoint
        // This is optional but can provide an extra layer of validation
        AuditLogger.logInfo("Validating access role in the response body...");
        response.then().body("data[0].access", equalTo("public"));  // Assuming "access" is a field indicating visibility

        AuditLogger.logInfo("Test testGetAllProducts_AccessByAdminAndCustomer_Success passed.");
    }

    // Negative Scenario: Unauthorized user (if applicable, e.g., if there's any other role that shouldn't access this endpoint)
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testGetAllProducts_UnauthorizedAccess() {
        AuditLogger.logInfo("Starting testGetAllProducts_UnauthorizedAccess...");

        // Simulate unauthorized access if the user is not allowed to view products
        String userRole = getUserRole();
        if ("restricted".equals(userRole)) {  // Assuming there might be a restricted role
            AuditLogger.logWarn("Unauthorized user: Restricted user is not allowed to view products.");

            // Execute the HTTP GET request to fetch all products
            Response response = getHttpRequestExecutor().executeRequest(
                    HttpMethod.GET,
                    ProductEndpoints.GET_ALL_PRODUCTS,
                    null,
                    getJwtToken()  // Pass the JWT token for authorization
            );

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only admin or customer can view products");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");

            AuditLogger.logInfo("Test testGetAllProducts_UnauthorizedAccess passed.");
        } else {
            AuditLogger.logWarn("Test skipped: The user is not restricted.");
        }
    }
}
