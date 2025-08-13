package tests.product.dataHardcodingApproach.admin;
import auditlogging.AuditLogger;
import base.TestBase;
import endpoints.product.ProductEndpoints;
import enums.HttpMethod;
import exceptions.AuthorizationException;
import exceptions.DtoConversionFailureException;
import exceptions.JwtTokenException;
import io.restassured.response.Response;
import mapper.JsonConverter;
import models.dtos.ProductDto;
import org.junit.Before;
import org.testng.annotations.Test;
import retry.RetryAnalyzer;
import security.SecurityManager;
import validations.ApiValidator;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.testng.AssertJUnit.assertFalse;



public class CreateProductTest extends TestBase {

    private ProductDto productDto;
    private String jsonRequestBody;
    public static String productId;  // Make it static to be shared between tests

    @Before
    public void setUp() throws JwtTokenException, DtoConversionFailureException {
        AuditLogger.logInfo("Setting up CreateProductTest...");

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

        // Initialize ProductDto object
        productDto = new ProductDto(
                "Gaming Laptop",                    // Product Name
                "High-end gaming laptop with RTX 3080 GPU and 32GB RAM", // Description
                2499.99,                            // Price
                50,                                 // Quantity
                "Electronics",                      // Category
                "http://example.com/gaming-laptop.jpg", // Image URL
                "GLAP123"                           // SKU
        );

        // Convert ProductDto to JSON using JsonConverter
        try {
            jsonRequestBody = JsonConverter.fromDtoToJson(productDto);
            AuditLogger.logInfo("Successfully converted ProductDto to JSON.");
        } catch (JsonConverter.JsonConverterException e) {
            AuditLogger.logError("Error converting ProductDto to JSON: " + e.getMessage());
            throw new DtoConversionFailureException("Error converting ProductDto to JSON", e);
        }
    }

    // Positive Scenario: Admin should be able to create the product
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testCreateProduct_AdminAuthorization_Success() {
        AuditLogger.logInfo("Executing testCreateProduct_AdminAuthorization_Success...");

        // Ensure the user is an admin by checking the role from the setup
        String userRole = getUserRole();
        if (!"admin".equals(userRole)) {
            AuditLogger.logError("User is not authorized to create product. Admin role is required.");
            throw new AuthorizationException("User is not authorized to create product. Admin role is required.");
        }

        // Execute the HTTP POST request to create the product and pass the JWT token
        AuditLogger.logInfo("Executing POST request to create product...");
        Response response = getHttpRequestExecutor().executeRequest(HttpMethod.POST, ProductEndpoints.CREATE_PRODUCT, jsonRequestBody, getJwtToken());

        // Log the response details
        AuditLogger.logInfo("Received response for POST create product request.");
        AuditLogger.logInfo("Response Status Code: " + response.getStatusCode());

        // Validate the status code (should be 201 for successful creation)
        ApiValidator.validateStatusCode(response, 201);

        // Extract the productId from the response and store it for later use
        productId = response.jsonPath().getString("data.id");  // Assuming the productId is in "data.id"

        // Validate that the productId is extracted correctly
        assertNotNull("Product ID should not be null", productId);
        assertFalse("Product ID should not be empty", productId.isEmpty());

        // Validate the content type (should be JSON)
        ApiValidator.validateContentType(response, "application/json");

        // Validate the response body using matchers
        response.then().body("data.productName", equalTo("Gaming Laptop"));
        response.then().body("data.productDescription", equalTo("High-end gaming laptop with RTX 3080 GPU and 32GB RAM"));
        response.then().body("data.price", equalTo(2499.99));
        response.then().body("data.quantity", equalTo(50));
        response.then().body("data.category", equalTo("Electronics"));
        response.then().body("data.sku", equalTo("GLAP123"));

        // Ensure the response contains specific fields (e.g., "data.id" should be present)
        response.then().body("data.id", notNullValue());

        // Optionally, validate the response against a JSON schema for structure (optional but recommended)
        ApiValidator.validateSchema(response, "create_product_response_schema.json");

        AuditLogger.logInfo("Test passed. Admin successfully created the product.");
    }

    // Negative Scenario: Customer should not be able to create the product
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testCreateProduct_UnauthorizedAccess() {
        AuditLogger.logInfo("Executing testCreateProduct_UnauthorizedAccess...");

        // Simulate unauthorized access if the user is a customer
        String userRole = getUserRole();
        if ("customer".equals(userRole)) {
            AuditLogger.logInfo("Customer role detected. Simulating unauthorized access to POST create product...");

            // Execute the HTTP POST request and expect unauthorized response (403 Forbidden)
            Response response = getHttpRequestExecutor().executeRequest(HttpMethod.POST, ProductEndpoints.CREATE_PRODUCT, jsonRequestBody, getJwtToken());

            // Log the response details
            AuditLogger.logInfo("Received response for POST create product request.");
            AuditLogger.logInfo("Response Status Code: " + response.getStatusCode());

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only admin can create products");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");

            AuditLogger.logInfo("Test passed. Customer was denied access as expected.");
        }
    }
}
