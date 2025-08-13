package tests.category.admin;
import auditlogging.AuditLogger;
import base.TestBase;
import endpoints.category.CategoryEndpoints;
import enums.HttpMethod;
import exceptions.AuthorizationException;
import exceptions.JwtTokenException;
import exceptions.ResourceNotFoundException;
import io.restassured.response.Response;
import retry.RetryAnalyzer;
import security.SecurityManager;
import org.junit.Before;
import org.testng.annotations.Test;
import validations.ApiValidator;
import static org.hamcrest.Matchers.*;




public class GetCategoryByIdTest extends TestBase {

    private String categoryId;  // Category ID to be used for retrieval

    @Before
    public void setUp() throws JwtTokenException {
        // Log the start of the setup process
        AuditLogger.logInfo("Setting up test data for Get Category By ID test.");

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

        // Set the categoryId based on the previously created category
        categoryId = CreateCategoryTest.categoryId;  // Use the categoryId from CreateCategoryTest

        if (categoryId == null || categoryId.isEmpty()) {
            AuditLogger.logError("Category ID is not available. Ensure that category creation test was successful.");
            throw new ResourceNotFoundException("Category ID is not available. Ensure that category creation test was successful.");
        }
        AuditLogger.logInfo("Category ID set to: " + categoryId);
    }

    // Positive Scenario: Admin and Customer should be able to get category by ID
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testGetCategoryById_AccessByAdminAndCustomer_Success() {
        // Log the start of the test case
        AuditLogger.logInfo("Starting the test: Get Category By ID - Admin and Customer Access Success.");

        // Ensure the user role is either Admin or Customer, both should be able to access this endpoint
        String userRole = getUserRole();
        if (!(userRole.equals("admin") || userRole.equals("customer"))) {
            AuditLogger.logError("User is not authorized to get category by ID. Admin or Customer role is required.");
            throw new AuthorizationException("User is not authorized to get category by ID. Admin or Customer role is required.");
        }

        // Execute the HTTP GET request to fetch category by ID
        Response response = getHttpRequestExecutor().executeRequest(HttpMethod.GET,
                CategoryEndpoints.GET_CATEGORY_BY_ID.replace("{categoryId}", categoryId), null, getJwtToken());

        // Validate the status code (should be 200 for successful retrieval)
        ApiValidator.validateStatusCode(response, 200);
        AuditLogger.logInfo("Successfully retrieved category with status code 200.");

        // Validate the content type (should be JSON)
        ApiValidator.validateContentType(response, "application/json");

        // Validate that the category data is returned
        response.then().body("data", notNullValue());  // Ensure the 'data' field exists
        response.then().body("data.id", equalTo(categoryId));  // Ensure the category ID matches

        // Validate the response body using matchers
        response.then().body("data.categoryName", equalTo("Gaming Laptops"));
        response.then().body("data.description", equalTo("All products related to gaming laptops"));
        response.then().body("data.imageUrl", equalTo("http://example.com/gaming-laptops-category.jpg"));
        response.then().body("data.isActive", equalTo(true));
        response.then().body("data.createdBy", equalTo("admin"));

        // Ensure the response contains specific fields (e.g., "data.id" should be present)
        response.then().body("data.id", notNullValue());

        // Optionally, validate the response against a JSON schema for structure (optional but recommended)
        ApiValidator.validateSchema(response, "get_category_by_id_response_schema.json");
        AuditLogger.logInfo("Response schema validation passed.");
    }

    // Negative Scenario: Unauthorized user should not be able to get category by ID
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testGetCategoryById_UnauthorizedAccess_Fail() {
        // Log the start of the test case
        AuditLogger.logInfo("Starting the test: Get Category By ID - Unauthorized Access for Guest.");

        // Simulate unauthorized access if the user is not Admin or Customer
        String userRole = getUserRole();
        if ("guest".equals(userRole)) {
            // Execute the HTTP GET request and expect unauthorized response (403 Forbidden)
            Response response = getHttpRequestExecutor().executeRequest(HttpMethod.GET,
                    CategoryEndpoints.GET_CATEGORY_BY_ID.replace("{categoryId}", categoryId), null, getJwtToken());

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);
            AuditLogger.logInfo("Received 403 Forbidden response for guest attempting to access category.");

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Access denied");
            AuditLogger.logInfo("Validated error message: Unauthorized access for guest.");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");
            AuditLogger.logInfo("Error response schema validation passed.");
        }
    }

    // Negative Scenario: Invalid Category ID should return an error
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testGetCategoryById_InvalidCategoryId_Fail() {
        // Log the start of the test case
        AuditLogger.logInfo("Starting the test: Get Category By ID - Invalid Category ID.");

        // Use an invalid category ID for testing
        String invalidCategoryId = "invalid-category-id";

        // Execute the HTTP GET request to fetch category by invalid ID
        Response response = getHttpRequestExecutor().executeRequest(HttpMethod.GET,
                CategoryEndpoints.GET_CATEGORY_BY_ID.replace("{categoryId}", invalidCategoryId), null, getJwtToken());

        // Validate the status code (should be 404 Not Found for an invalid category ID)
        ApiValidator.validateStatusCode(response, 404);
        AuditLogger.logInfo("Received 404 Not Found response for invalid category ID.");

        // Validate the error message indicating the category was not found
        ApiValidator.validateErrorMessage(response, "Category not found");
        AuditLogger.logInfo("Validated error message: Category not found for invalid ID.");

        // Optionally, validate the error response against a JSON schema
        ApiValidator.validateSchema(response, "category_not_found_error_response_schema.json");
        AuditLogger.logInfo("Error response schema validation passed.");
    }
}
