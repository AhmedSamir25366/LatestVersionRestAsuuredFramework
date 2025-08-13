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
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.testng.AssertJUnit.assertFalse;


public class CreateCategoryTest extends TestBase {

    private CategoryDto categoryDto;
    private String jsonRequestBody;
    public static String categoryId;  // Make it static to be shared between tests

    @Before
    public void setUp() throws JwtTokenException, DtoConversionFailureException {
        // Log the start of the setup process
        AuditLogger.logInfo("Setting up test data for Create Category test.");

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

        // Initialize CategoryDto object
        categoryDto = new CategoryDto(
                "Gaming Laptops",                   // Category Name
                "All products related to gaming laptops", // Description
                "http://example.com/gaming-laptops-category.jpg", // Image URL
                null,                                // Parent category (null means no parent category)
                true,                                // Is Active flag
                "admin",                             // Created by (user performing the action)
                System.currentTimeMillis()           // Created at timestamp
        );

        // Convert CategoryDto to JSON using JsonConverter
        try {
            jsonRequestBody = JsonConverter.fromDtoToJson(categoryDto);
            AuditLogger.logInfo("Successfully converted CategoryDto to JSON.");
        } catch (JsonConverter.JsonConverterException e) {
            AuditLogger.logError("Error converting CategoryDto to JSON", e);
            throw new DtoConversionFailureException("Error converting CategoryDto to JSON", e);
        }
    }

    // Positive Scenario: Admin should be able to create the category
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testCreateCategory_AdminAuthorization_Success() {
        // Log the start of the test case
        AuditLogger.logInfo("Starting the test: Create Category - Admin Authorization Success.");

        // Ensure the user is an admin by checking the role from the setup
        String userRole = getUserRole();
        if (!"admin".equals(userRole)) {
            AuditLogger.logError("User is not authorized to create category. Admin role is required.");
            throw new AuthorizationException("User is not authorized to create category. Admin role is required.");
        }

        // Execute the HTTP POST request to create the category and pass the JWT token
        Response response = getHttpRequestExecutor().executeRequest(HttpMethod.POST, CategoryEndpoints.CREATE_CATEGORY, jsonRequestBody, getJwtToken());

        // Validate the status code (should be 201 for successful creation)
        ApiValidator.validateStatusCode(response, 201);
        AuditLogger.logInfo("Category created successfully with status code 201.");

        // Extract the categoryId from the response and store it for later use
        categoryId = response.jsonPath().getString("data.id");  // Assuming the categoryId is in "data.id"
        AuditLogger.logInfo("Extracted Category ID: " + categoryId);

        // Validate that the categoryId is extracted correctly
        assertNotNull("Category ID should not be null", categoryId);
        assertFalse("Category ID should not be empty", categoryId.isEmpty());

        // Validate the content type (should be JSON)
        ApiValidator.validateContentType(response, "application/json");

        // Validate the response body using matchers
        response.then().body("data.categoryName", equalTo("Gaming Laptops"));
        response.then().body("data.description", equalTo("All products related to gaming laptops"));
        response.then().body("data.imageUrl", equalTo("http://example.com/gaming-laptops-category.jpg"));
        response.then().body("data.isActive", equalTo(true));
        response.then().body("data.createdBy", equalTo("admin"));
        AuditLogger.logInfo("Validated the response body.");

        // Ensure the response contains specific fields (e.g., "data.id" should be present)
        response.then().body("data.id", notNullValue());
        AuditLogger.logInfo("Response contains 'data.id' field.");

        // Optionally, validate the response against a JSON schema for structure (optional but recommended)
        ApiValidator.validateSchema(response, "create_category_response_schema.json");
        AuditLogger.logInfo("Response schema validation passed.");
    }

    // Negative Scenario: Customer should not be able to create the category
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testCreateCategory_UnauthorizedAccess() {
        // Log the start of the test case
        AuditLogger.logInfo("Starting the test: Create Category - Unauthorized Access for Customer.");

        // Simulate unauthorized access if the user is a customer
        String userRole = getUserRole();
        if ("customer".equals(userRole)) {
            // Execute the HTTP POST request and expect unauthorized response (403 Forbidden)
            Response response = getHttpRequestExecutor().executeRequest(HttpMethod.POST, CategoryEndpoints.CREATE_CATEGORY, jsonRequestBody, getJwtToken());

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);
            AuditLogger.logInfo("Received 403 Forbidden response for customer attempting to create category.");

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only admin can create categories");
            AuditLogger.logInfo("Validated error message: Unauthorized access for customer.");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");
            AuditLogger.logInfo("Error response schema validation passed.");
        }
    }
}
