package tests.category.admin;
import auditlogging.AuditLogger;
import base.TestBase;
import endpoints.category.CategoryEndpoints;
import enums.HttpMethod;
import exceptions.AuthorizationException;
import exceptions.DtoConversionFailureException;
import exceptions.JwtTokenException;
import io.restassured.response.Response;
import mapper.JsonConverter;
import models.dtos.CategoryDto;
import retry.RetryAnalyzer;
import security.SecurityManager;
import org.junit.Before;
import org.testng.annotations.Test;
import validations.ApiValidator;
import static org.hamcrest.Matchers.equalTo;




public class UpdateCategoryTest extends TestBase {

    private CategoryDto categoryDto;
    private String jsonRequestBody;
    public static String categoryId;  // Make it static to be shared between tests

    // Category endpoint for updating
    private static final String UPDATE_CATEGORY_ENDPOINT = CategoryEndpoints.UPDATE_CATEGORY;

    @Before
    public void setUp() throws JwtTokenException, DtoConversionFailureException {
        // Log the start of the setup process
        AuditLogger.logInfo("Starting setup for UpdateCategoryTest.");

        // Ensure JWT token is available and not empty
        String jwtToken = getJwtToken();
        if (jwtToken == null || jwtToken.isEmpty()) {
            AuditLogger.logError("JWT token is not available. Ensure the login test is run first.");
            throw new JwtTokenException("JWT token is not available. Ensure the login test is run first.");
        }

        // Log the JWT token (optional for debugging, avoid in production)
        AuditLogger.logInfo("JWT Token: " + jwtToken);

        // Extract the user role from the JWT token if not already set
        String userRole = getUserRole();
        if (userRole == null || userRole.isEmpty()) {
            userRole = SecurityManager.getInstance().getUserRole();
        }

        // Log the user role
        AuditLogger.logInfo("User Role: " + userRole);

        // Initialize CategoryDto object for the update
        categoryDto = new CategoryDto(
                "Updated Gaming Laptops",           // Updated Category Name
                "All updated products related to gaming laptops", // Updated Description
                "http://example.com/updated-gaming-laptops-category.jpg", // Updated Image URL
                null,                               // Parent category (null means no parent category)
                true,                               // Is Active flag
                "admin",                            // Updated By (user performing the action)
                System.currentTimeMillis()          // Updated At timestamp
        );

        // Convert CategoryDto to JSON using JsonConverter
        try {
            jsonRequestBody = JsonConverter.fromDtoToJson(categoryDto);
            AuditLogger.logInfo("CategoryDto converted to JSON successfully.");
        } catch (JsonConverter.JsonConverterException e) {
            AuditLogger.logError("Error converting CategoryDto to JSON: " + e.getMessage());
            throw new DtoConversionFailureException("Error converting CategoryDto to JSON", e);
        }

        // Assuming a category has already been created and we have a valid categoryId to update
        categoryId = "some-valid-category-id";  // Replace with a real category ID or set from a prior test
        AuditLogger.logInfo("Category ID set for update: " + categoryId);
    }

    // Positive Scenario: Admin should be able to update the category
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testUpdateCategory_AdminAuthorization_Success() {
        // Log the start of the test case
        AuditLogger.logInfo("Starting test: Update Category - Admin Authorization Success.");

        // Ensure the user is an admin by checking the role from the setup
        String userRole = getUserRole();
        if (!"admin".equals(userRole)) {
            AuditLogger.logError("User is not authorized to update category. Admin role is required.");
            throw new AuthorizationException("User is not authorized to update category. Admin role is required.");
        }

        // Execute the HTTP PUT request to update the category and pass the JWT token
        Response response = getHttpRequestExecutor().executeRequest(HttpMethod.PUT,
                UPDATE_CATEGORY_ENDPOINT.replace("{categoryId}", categoryId),  // Replace with dynamic categoryId
                jsonRequestBody, getJwtToken());  // Passing JWT token for authorization

        // Log response status and validation
        ApiValidator.validateStatusCode(response, 200);
        AuditLogger.logInfo("Successfully updated category with status code 200.");

        // Validate the content type (should be JSON)
        ApiValidator.validateContentType(response, "application/json");

        // Validate the response body using matchers
        response.then().body("data.categoryName", equalTo("Updated Gaming Laptops"));
        response.then().body("data.description", equalTo("All updated products related to gaming laptops"));
        response.then().body("data.imageUrl", equalTo("http://example.com/updated-gaming-laptops-category.jpg"));
        response.then().body("data.isActive", equalTo(true));
        response.then().body("data.updatedBy", equalTo("admin"));

        // Ensure the response contains specific fields (e.g., "data.id" should be present)
        response.then().body("data.id", equalTo(categoryId));

        // Optionally, validate the response against a JSON schema for structure (optional but recommended)
        ApiValidator.validateSchema(response, "update_category_response_schema.json");
        AuditLogger.logInfo("Response schema validation passed.");
    }

    // Negative Scenario: Customer should not be able to update the category
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testUpdateCategory_UnauthorizedAccess() {
        // Log the start of the test case
        AuditLogger.logInfo("Starting test: Update Category - Unauthorized Access for Customer.");

        // Simulate unauthorized access if the user is a customer
        String userRole = getUserRole();
        if ("customer".equals(userRole)) {
            // Execute the HTTP PUT request and expect unauthorized response (403 Forbidden)
            Response response = getHttpRequestExecutor().executeRequest(HttpMethod.PUT,
                    UPDATE_CATEGORY_ENDPOINT.replace("{categoryId}", categoryId),  // Replace with dynamic categoryId
                    jsonRequestBody, getJwtToken());

            // Log the status code and check for failure
            ApiValidator.validateStatusCode(response, 403);
            AuditLogger.logInfo("Received 403 Forbidden response for customer attempting to update category.");

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only admin can update categories");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");
            AuditLogger.logInfo("Error response schema validation passed.");
        }
    }
}
