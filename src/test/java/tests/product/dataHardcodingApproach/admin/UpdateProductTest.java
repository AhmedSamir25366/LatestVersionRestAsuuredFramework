package tests.product.dataHardcodingApproach.admin;
import auditlogging.AuditLogger;
import base.TestBase;
import endpoints.product.ProductEndpoints;
import enums.HttpMethod;
import exceptions.*;
import io.restassured.response.Response;
import mapper.JsonConverter;
import models.dtos.ProductDto;
import org.junit.Before;
import org.testng.annotations.Test;
import retry.RetryAnalyzer;
import security.SecurityManager;
import validations.ApiValidator;
import static org.hamcrest.Matchers.equalTo;





public class UpdateProductTest extends TestBase {

    private ProductDto updatedProductDto;
    private String jsonRequestBody;
    private String productId;

    @Before
    public void setUp() throws JwtTokenException, DtoConversionFailureException, MissingIdException {
        AuditLogger.logInfo("Setting up test environment for UpdateProductTest...");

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

        // Use the static productId from CreateProductTest class
        productId = CreateProductTest.productId;  // Fetch the productId created in CreateProductTest

        if (productId == null || productId.isEmpty()) {
            AuditLogger.logError("Product ID not available. Ensure that the product was created first.");
            throw new MissingIdException("Product ID not available. Ensure that the product was created first.");
        }

        // Log the productId fetched from CreateProductTest
        AuditLogger.logInfo("Fetched productId from CreateProductTest: " + productId);

        // Directly assign updated values to the ProductDto object (you may change any value to simulate an update)
        updatedProductDto = new ProductDto(
                "Updated Gaming Laptop",  // Updated product name
                "Updated high-end gaming laptop with RTX 3090 GPU and 64GB RAM",  // Updated description
                2999.99,  // Updated price
                30,  // Updated quantity
                "Electronics",  // Updated category
                "http://example.com/updated-gaming-laptop.jpg",  // Updated image URL
                "GLAP123"  // SKU remains the same, assuming it's a fixed identifier
        );

        // Convert updated ProductDto to JSON using JsonConverter
        try {
            jsonRequestBody = JsonConverter.fromDtoToJson(updatedProductDto);
            AuditLogger.logInfo("Converted updatedProductDto to JSON successfully.");
        } catch (JsonConverter.JsonConverterException e) {
            AuditLogger.logError("Error converting ProductDto to JSON", e);
            throw new DtoConversionFailureException("Error converting ProductDto to JSON", e);
        }
    }

    // Positive Scenario: Admin should be able to update the product
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testUpdateProduct_AdminAuthorization_Success() {
        AuditLogger.logInfo("Starting testUpdateProduct_AdminAuthorization_Success...");

        // Ensure the user is an admin by checking the role from the setup
        String userRole = getUserRole();
        if (!"admin".equals(userRole)) {
            AuditLogger.logError("Authorization failed: User is not an admin.");
            throw new AuthorizationException("User is not authorized to update product. Admin role is required.");
        }

        // Execute the HTTP PUT request to update the product (using the existing product ID)
        AuditLogger.logInfo("Executing API request to update product with ID: " + productId);
        Response response = getHttpRequestExecutor().executeRequest(
                HttpMethod.PUT,
                ProductEndpoints.UPDATE_PRODUCT.replace("{id}", productId),
                jsonRequestBody,
                getJwtToken()  // Pass the JWT token here
        );

        // Validate the status code (should be 200 for successful update)
        ApiValidator.validateStatusCode(response, 200);

        // Validate the content type (should be JSON)
        ApiValidator.validateContentType(response, "application/json");

        // Validate the response body using matchers
        AuditLogger.logInfo("Validating response body...");
        response.then().body("data.productName", equalTo("Updated Gaming Laptop"));
        response.then().body("data.productDescription", equalTo("Updated high-end gaming laptop with RTX 3090 GPU and 64GB RAM"));
        response.then().body("data.price", equalTo(2999.99));
        response.then().body("data.quantity", equalTo(30));
        response.then().body("data.category", equalTo("Electronics"));
        response.then().body("data.sku", equalTo("GLAP123"));

        // Ensure the response contains specific fields (e.g., "data.id" should be present)
        response.then().body("data.id", equalTo(productId));

        // Optionally, validate the response against a JSON schema for structure (optional but recommended)
        ApiValidator.validateSchema(response, "update_product_response_schema.json");

        AuditLogger.logInfo("Test testUpdateProduct_AdminAuthorization_Success passed.");
    }

    // Negative Scenario: Customer should not be able to update the product
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testUpdateProduct_UnauthorizedAccess() {
        AuditLogger.logInfo("Starting testUpdateProduct_UnauthorizedAccess...");

        // Simulate unauthorized access if the user is a customer
        String userRole = getUserRole();
        if ("customer".equals(userRole)) {
            AuditLogger.logWarn("Unauthorized user: Customer is not allowed to update products.");

            // Execute the HTTP PUT request and expect unauthorized response (403 Forbidden)
            Response response = getHttpRequestExecutor().executeRequest(
                    HttpMethod.PUT,
                    ProductEndpoints.UPDATE_PRODUCT.replace("{id}", productId),
                    jsonRequestBody,
                    getJwtToken()  // Pass the JWT token here
            );

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only admin can update products");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");

            AuditLogger.logInfo("Test testUpdateProduct_UnauthorizedAccess passed.");
        } else {
            AuditLogger.logWarn("Test skipped: The user is not a customer.");
        }
    }
}
