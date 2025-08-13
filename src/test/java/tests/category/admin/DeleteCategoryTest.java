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
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.nullValue;



public class DeleteCategoryTest extends TestBase {

    private static String categoryId;  // Make it static to be shared between tests

    // Endpoint for category deletion
    private static final String DELETE_CATEGORY_ENDPOINT = CategoryEndpoints.DELETE_CATEGORY;

    @Before
    public void setUp() throws JwtTokenException {
        // Log the start of the setup process
        AuditLogger.logInfo("Setting up test data for Delete Category test.");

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

        // Assuming a category has already been created and we have a valid categoryId to delete
        categoryId = "some-valid-category-id";  // Replace with a real category ID or use dynamic fetching
        AuditLogger.logInfo("Category ID to delete: " + categoryId);
    }

    // Positive Scenario: Admin should be able to delete the category
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testDeleteCategory_AdminAuthorization_Success() {
        // Log the start of the test case
        AuditLogger.logInfo("Starting the test: Delete Category - Admin Authorization Success.");

        // Ensure the user is an admin by checking the role from the setup
        String userRole = getUserRole();
        if (!"admin".equals(userRole)) {
            AuditLogger.logError("User is not authorized to delete category. Admin role is required.");
            throw new AuthorizationException("User is not authorized to delete category. Admin role is required.");
        }

        // Execute the HTTP DELETE request to delete the category and pass the JWT token
        Response response = getHttpRequestExecutor().executeRequest(HttpMethod.DELETE,
                DELETE_CATEGORY_ENDPOINT.replace("{categoryId}", categoryId),  // Use dynamic categoryId
                null, getJwtToken());  // Pass JWT token for authorization

        // Validate the status code (should be 200 for successful deletion)
        ApiValidator.validateStatusCode(response, 200);
        AuditLogger.logInfo("Successfully deleted category with status code 200.");

        // Validate the content type (should be JSON)
        ApiValidator.validateContentType(response, "application/json");

        // Validate the response body (assuming it contains a confirmation message)
        response.then().body("message", equalTo("Category deleted successfully"));
        AuditLogger.logInfo("Validated success message: 'Category deleted successfully'");

        // Ensure that no data is returned (since the category is deleted)
        response.then().body("data", nullValue());
        AuditLogger.logInfo("Validated that 'data' is null after category deletion.");

        // Optionally, validate the response against a JSON schema for structure (optional but recommended)
        ApiValidator.validateSchema(response, "delete_category_response_schema.json");
        AuditLogger.logInfo("Response schema validation passed.");
    }

    // Negative Scenario: Customer should not be able to delete the category
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testDeleteCategory_UnauthorizedAccess() {
        // Log the start of the test case
        AuditLogger.logInfo("Starting the test: Delete Category - Unauthorized Access for Customer.");

        // Simulate unauthorized access if the user is a customer
        String userRole = getUserRole();
        if ("customer".equals(userRole)) {
            // Execute the HTTP DELETE request and expect unauthorized response (403 Forbidden)
            Response response = getHttpRequestExecutor().executeRequest(HttpMethod.DELETE,
                    DELETE_CATEGORY_ENDPOINT.replace("{categoryId}", categoryId),  // Use dynamic categoryId
                    null, getJwtToken());

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);
            AuditLogger.logInfo("Received 403 Forbidden response for customer attempting to delete category.");

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only admin can delete categories");
            AuditLogger.logInfo("Validated error message: Unauthorized access for customer.");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");
            AuditLogger.logInfo("Error response schema validation passed.");
        }
    }
}

