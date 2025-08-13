package tests.product.dataInjectionBasedApproach.admin;
import auditlogging.AuditLogger;
import data.dataInjectorBasedApproach.ProductMapProvider;
import exceptions.*;
import io.restassured.response.Response;
import mapper.JsonConverter;
import models.pojos.Product;
import org.junit.Before;
import org.testng.annotations.Test;
import base.TestBase;
import endpoints.product.ProductEndpoints;
import enums.HttpMethod;
import retry.RetryAnalyzer;
import validations.ApiValidator;
import static org.hamcrest.Matchers.equalTo;




public class UpdateProductTest extends TestBase {

    private String jsonRequestBody;
    private String productId;  // Class-level variable to hold productId

    @Before
    public void setUp() throws JwtTokenException, PojoConversionFailureException, MissingIdException {
        // Ensure JWT token is available and not empty
        String jwtToken = getJwtToken();
        if (jwtToken == null || jwtToken.isEmpty()) {
            AuditLogger.logError("JWT token is not available. Ensure the login test is run first.");
            throw new JwtTokenException("JWT token is not available. Ensure the login test is run first.");
        }

        // Ensure productId is available (i.e., product has been created)
        productId = CreateProductTest.productId;  // Get productId from CreateProductTest
        if (productId == null || productId.isEmpty()) {
            AuditLogger.logError("Product ID is not available. Ensure the product creation test has been executed.");
            throw new MissingIdException("Product ID is not available. Ensure the product creation test has been executed.");
        }

        // Create the updated product using the ProductMapProvider
        Product updatedProduct = ProductMapProvider.updateProduct(); // Get updated product data

        // Convert Product POJO to JSON using JsonConverter
        try {
            jsonRequestBody = JsonConverter.fromDtoToJson(updatedProduct); // Serialize the updated product to JSON
        } catch (JsonConverter.JsonConverterException e) {
            AuditLogger.logError("Error converting updated Product to JSON: " + e.getMessage());
            throw new PojoConversionFailureException("Error converting updated Product to JSON", e);
        }

        AuditLogger.logInfo("Test setup completed. Product ID: " + productId);
    }

    // Positive Scenario: Admin should be able to update the product
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testUpdateProduct_AdminAuthorization_Success() {
        // Ensure the user is an admin
        String userRole = getUserRole();
        if (!"admin".equals(userRole)) {
            AuditLogger.logError("User is not authorized to update product. Admin role is required.");
            throw new AuthorizationException("User is not authorized to update product. Admin role is required.");
        }

        AuditLogger.logInfo("Admin role confirmed. Executing PUT request to update product...");

        // Execute the HTTP PUT request to update the product and pass the JWT token
        Response response = getHttpRequestExecutor().executeRequest(HttpMethod.PUT, ProductEndpoints.UPDATE_PRODUCT + "/" + productId, jsonRequestBody, getJwtToken());

        // Validate the status code (should be 200 for successful update)
        ApiValidator.validateStatusCode(response, 200);
        AuditLogger.logInfo("Product updated successfully. Status code validated.");

        // Validate the content type (should be JSON)
        ApiValidator.validateContentType(response, "application/json");
        AuditLogger.logInfo("Content type validated as JSON.");

        // Validate the response body using matchers
        response.then().body("data.productName", equalTo("Updated Test Product"));
        response.then().body("data.productDescription", equalTo("This is an updated test product"));
        response.then().body("data.price", equalTo(39.99));
        response.then().body("data.quantity", equalTo(15));
        response.then().body("data.category", equalTo("Home Appliances"));
        response.then().body("data.sku", equalTo("TEST124"));

        // Ensure the response contains specific fields (e.g., "data.id" should be present)
        response.then().body("data.id", equalTo(productId)); // Use the class-level productId

        // Optionally, validate the response against a JSON schema for structure (optional but recommended)
        ApiValidator.validateSchema(response, "update_product_response_schema.json");
        AuditLogger.logInfo("Response schema validated against 'update_product_response_schema.json'.");
    }

    // Negative Scenario: Customer should not be able to update the product
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testUpdateProduct_UnauthorizedAccess() {
        // Simulate unauthorized access if the user is a customer
        String userRole = getUserRole();
        if ("customer".equals(userRole)) {
            AuditLogger.logInfo("User is a customer. Unauthorized to update product.");

            // Execute the HTTP PUT request and expect unauthorized response (403 Forbidden)
            Response response = getHttpRequestExecutor().executeRequest(HttpMethod.PUT, ProductEndpoints.UPDATE_PRODUCT + "/" + productId, jsonRequestBody, getJwtToken());

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);
            AuditLogger.logInfo("Unauthorized response received. Status code validated.");

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only admin can update products");
            AuditLogger.logInfo("Error message validated: Unauthorized: Only admin can update products.");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");
            AuditLogger.logInfo("Error response schema validated against 'unauthorized_error_response_schema.json'.");
        }
    }
}
