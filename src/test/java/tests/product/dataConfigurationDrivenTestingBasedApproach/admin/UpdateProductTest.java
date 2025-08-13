package tests.product.dataConfigurationDrivenTestingBasedApproach.admin;
import auditlogging.AuditLogger;
import exceptions.*;
import io.restassured.response.Response;
import enums.HttpMethod;
import mapper.JsonConverter;
import models.pojos.Product;
import base.TestBase;
import endpoints.product.ProductEndpoints;
import org.junit.Before;
import org.testng.annotations.Test;
import retry.RetryAnalyzer;
import utils.ProductUtil;
import validations.ApiValidator;
import static org.hamcrest.Matchers.equalTo;



public class UpdateProductTest extends TestBase {

    private String jsonRequestBody;
    private String productId;  // Class-level variable to hold productId

    // Create an instance of ProductUtil to load product properties
    private ProductUtil productUtil = ProductUtil.getInstance();

    @Before
    public void setUp() throws JwtTokenException, PojoConversionFailureException, MissingIdException {
        AuditLogger.logInfo("Setting up UpdateProductTest...");

        // Ensure JWT token is available and not empty
        String jwtToken = getJwtToken();
        if (jwtToken == null || jwtToken.isEmpty()) {
            AuditLogger.logError("JWT token is not available. Ensure the login test is run first.");
            throw new JwtTokenException("JWT token is not available. Ensure the login test is run first.");
        }

        // Ensure productId is available from CreateProductTest (no need to redeclare it)
        productId = tests.product.dataConfigurationDrivenTestingBasedApproach.admin.CreateProductTest.productId;  // Get productId from CreateProductTest
        if (productId == null || productId.isEmpty()) {
            AuditLogger.logError("Product ID is not available. Ensure the CreateProductTest has been run first.");
            throw new MissingIdException("Product ID is not available. Ensure the CreateProductTest has been run first.");
        }

        // Create the updated product using properties from the properties file
        Product updatedProduct = new Product();
        updatedProduct.setProductName(productUtil.getUpdateProductProperty("productName"));
        updatedProduct.setProductDescription(productUtil.getUpdateProductProperty("productDescription"));
        updatedProduct.setPrice(Double.parseDouble(productUtil.getUpdateProductProperty("price")));
        updatedProduct.setQuantity(Integer.parseInt(productUtil.getUpdateProductProperty("quantity")));
        updatedProduct.setCategory(productUtil.getUpdateProductProperty("category"));
        updatedProduct.setImageUrl(productUtil.getUpdateProductProperty("imageUrl")); // Updated image URL
        updatedProduct.setSku(productUtil.getUpdateProductProperty("sku"));

        // Convert Product POJO to JSON using JsonConverter
        try {
            jsonRequestBody = JsonConverter.fromDtoToJson(updatedProduct); // Serialize the updated product to JSON
            AuditLogger.logInfo("Successfully converted updated product to JSON.");
        } catch (JsonConverter.JsonConverterException e) {
            AuditLogger.logError("Error converting updated Product to JSON: " + e.getMessage());
            throw new PojoConversionFailureException("Error converting updated Product to JSON", e);
        }
    }

    // Positive Scenario: Admin should be able to update the product
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testUpdateProduct_AdminAuthorization_Success() {
        AuditLogger.logInfo("Executing testUpdateProduct_AdminAuthorization_Success...");

        // Ensure the user is an admin
        String userRole = getUserRole();
        if (!"admin".equals(userRole)) {
            AuditLogger.logError("User is not authorized to update product. Admin role is required.");
            throw new AuthorizationException("User is not authorized to update product. Admin role is required.");
        }

        // Execute the HTTP PUT request to update the product and pass the JWT token
        AuditLogger.logInfo("Executing PUT request to update product with ID: " + productId);
        Response response = getHttpRequestExecutor().executeRequest(HttpMethod.PUT, ProductEndpoints.UPDATE_PRODUCT + "/" + productId, jsonRequestBody, getJwtToken());

        // Log the response details
        AuditLogger.logInfo("Received response for PUT request.");
        AuditLogger.logInfo("Response Status Code: " + response.getStatusCode());

        // Validate the status code (should be 200 for successful update)
        ApiValidator.validateStatusCode(response, 200);

        // Validate the content type (should be JSON)
        ApiValidator.validateContentType(response, "application/json");

        // Validate the response body using matchers
        response.then().body("data.productName", equalTo(productUtil.getUpdateProductProperty("productName")));
        response.then().body("data.productDescription", equalTo(productUtil.getUpdateProductProperty("productDescription")));
        response.then().body("data.price", equalTo(Double.parseDouble(productUtil.getUpdateProductProperty("price"))));
        response.then().body("data.quantity", equalTo(Integer.parseInt(productUtil.getUpdateProductProperty("quantity"))));
        response.then().body("data.category", equalTo(productUtil.getUpdateProductProperty("category")));
        response.then().body("data.sku", equalTo(productUtil.getUpdateProductProperty("sku")));
        response.then().body("data.imageUrl", equalTo(productUtil.getUpdateProductProperty("imageUrl"))); // Validate image URL

        // Ensure the response contains specific fields (e.g., "data.id" should be present)
        response.then().body("data.id", equalTo(productId)); // Use the class-level productId

        // Optionally, validate the response against a JSON schema for structure (optional but recommended)
        ApiValidator.validateSchema(response, "update_product_response_schema.json");

        AuditLogger.logInfo("Test passed. Admin successfully updated the product.");
    }

    // Negative Scenario: Customer should not be able to update the product
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testUpdateProduct_UnauthorizedAccess() {
        AuditLogger.logInfo("Executing testUpdateProduct_UnauthorizedAccess...");

        // Simulate unauthorized access if the user is a customer
        String userRole = getUserRole();
        if ("customer".equals(userRole)) {
            // Execute the HTTP PUT request and expect unauthorized response (403 Forbidden)
            AuditLogger.logInfo("Simulating unauthorized access for customer to update product...");
            Response response = getHttpRequestExecutor().executeRequest(HttpMethod.PUT, ProductEndpoints.UPDATE_PRODUCT + "/" + productId, jsonRequestBody, getJwtToken());

            // Log the response details
            AuditLogger.logInfo("Received response for PUT request.");
            AuditLogger.logInfo("Response Status Code: " + response.getStatusCode());

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only admin can update products");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");

            AuditLogger.logInfo("Test passed. Unauthorized customer was denied access.");
        }
    }
}
