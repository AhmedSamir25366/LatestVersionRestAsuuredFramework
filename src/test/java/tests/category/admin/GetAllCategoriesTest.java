package tests.category.admin;
import auditlogging.AuditLogger;
import base.TestBase;
import endpoints.category.CategoryEndpoints;
import enums.HttpMethod;
import exceptions.AuthorizationException;
import exceptions.JwtTokenException;
import io.restassured.response.Response;
import retry.RetryAnalyzer;
import security.SecurityManager;
import org.junit.Before;
import org.testng.annotations.Test;
import validations.ApiValidator;
import static org.hamcrest.Matchers.*;




public class GetAllCategoriesTest extends TestBase {

    private static final String GET_ALL_CATEGORIES_ENDPOINT = CategoryEndpoints.GET_ALL_CATEGORIES; // Store endpoint in a variable

    @Before
    public void setUp() throws JwtTokenException {
        // Log the start of the setup process
        AuditLogger.logInfo("Setting up test data for Get All Categories test.");

        // Ensure JWT token is available and not empty
        String jwtToken = getJwtToken();
        if (jwtToken == null || jwtToken.isEmpty()) {
            AuditLogger.logError("JWT token is not available. Ensure the login test is run first.");
            throw new JwtTokenException("JWT token is not available. Ensure the login test is run first.");
        }

        // Log the token for debugging
        AuditLogger.logInfo("JWT Token: " + jwtToken);

        // Extract the user role from the JWT token if not already set
        String userRole = getUserRole();
        if (userRole == null || userRole.isEmpty()) {
            userRole = SecurityManager.getInstance().getUserRole();
        }

        // Log the user role for debugging
        AuditLogger.logInfo("User Role: " + userRole);
    }

    // Positive Scenario: Admin and Customer should be able to get all categories
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testGetAllCategories_AccessByAdminAndCustomer_Success() {
        // Log the start of the test case
        AuditLogger.logInfo("Starting the test: Get All Categories - Admin and Customer Access Success.");

        // Ensure the user role is either Admin or Customer, both should be able to access this endpoint
        String userRole = getUserRole();
        if (!(userRole.equals("admin") || userRole.equals("customer"))) {
            AuditLogger.logError("User is not authorized to get all categories. Admin or Customer role is required.");
            throw new AuthorizationException("User is not authorized to get all categories. Admin or Customer role is required.");
        }

        // Execute the HTTP GET request to fetch all categories using the separate endpoint variable
        Response response = getHttpRequestExecutor().executeRequest(HttpMethod.GET, GET_ALL_CATEGORIES_ENDPOINT, null, getJwtToken());

        // Validate the status code (should be 200 for successful retrieval)
        ApiValidator.validateStatusCode(response, 200);
        AuditLogger.logInfo("Successfully retrieved categories with status code 200.");

        // Validate the content type (should be JSON)
        ApiValidator.validateContentType(response, "application/json");

        // Validate the response body using matchers
        response.then().body("data", notNullValue());  // Ensure the 'data' field exists
        response.then().body("data", hasSize(greaterThan(0)));  // Ensure that at least one category is returned
        AuditLogger.logInfo("Validated that 'data' exists and contains at least one category.");

        // Optionally, validate the response against a JSON schema for structure (optional but recommended)
        ApiValidator.validateSchema(response, "get_all_categories_response_schema.json");
        AuditLogger.logInfo("Response schema validation passed.");
    }

    // Negative Scenario: Unauthorized user should not be able to get all categories
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testGetAllCategories_AccessDeniedForUnauthorizedUser() {
        // Log the start of the test case
        AuditLogger.logInfo("Starting the test: Get All Categories - Unauthorized Access for Guest.");

        // Simulate unauthorized access if the user is not Admin or Customer
        String userRole = getUserRole();
        if ("guest".equals(userRole)) {
            // Execute the HTTP GET request and expect unauthorized response (403 Forbidden)
            Response response = getHttpRequestExecutor().executeRequest(HttpMethod.GET, GET_ALL_CATEGORIES_ENDPOINT, null, getJwtToken());

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);
            AuditLogger.logInfo("Received 403 Forbidden response for guest attempting to access categories.");

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Access denied");
            AuditLogger.logInfo("Validated error message: Unauthorized access for guest.");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");
            AuditLogger.logInfo("Error response schema validation passed.");
        }
    }
}
