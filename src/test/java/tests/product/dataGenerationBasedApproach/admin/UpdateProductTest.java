package tests.product.dataGenerationBasedApproach.admin;
import auditlogging.AuditLogger;
import data.dataGeneratorBasedApproach.ProductFakerProvider;
import exceptions.JwtTokenException;
import exceptions.MissingIdException;
import io.restassured.response.Response;
import mapper.JsonConverter;
import models.dtos.ProductDto;
import org.junit.Before;
import org.junit.Test;
import base.TestBase;
import endpoints.product.ProductEndpoints;
import enums.HttpMethod;
import exceptions.AuthorizationException;
import validations.ApiValidator;
import static org.hamcrest.Matchers.equalTo;




public class UpdateProductTest extends TestBase {

    private String jwtToken;
    private String userRole;
    private String jsonRequestBody;
    private ProductFakerProvider productFakerProvider;
    private ProductDto randomProduct;
    private String productId;

    @Before
    public void setUp() throws JsonConverter.JsonConverterException, JwtTokenException, MissingIdException {
        AuditLogger.logInfo("Setting up UpdateProductTest...");

        // Ensure the JWT token is available
        jwtToken = getJwtToken();
        if (jwtToken == null || jwtToken.isEmpty()) {
            AuditLogger.logError("JWT token is not available. Ensure the login test is run first.");
            throw new JwtTokenException("JWT token is not available. Ensure the login test is run first.");
        }

        // Ensure the user role is available
        userRole = getUserRole();

        // Initialize the ProductFakerProvider to generate random product data
        productFakerProvider = new ProductFakerProvider();
        randomProduct = productFakerProvider.generateRandomProduct();

        // Convert the ProductDto object to JSON (using a utility method like Jackson or Gson)
        jsonRequestBody = JsonConverter.fromDtoToJson(randomProduct);

        // Access productId from CreateProductTest
        this.productId = new CreateProductTest().productId;  // Directly accessing the productId from CreateProductTest
        if (this.productId == null || this.productId.isEmpty()) {
            AuditLogger.logError("Product ID is not available. Ensure the product creation test has run first.");
            throw new MissingIdException("Product ID is not available. Ensure the product creation test has run first.");
        }

        AuditLogger.logInfo("Product ID: " + this.productId + " and User Role: " + userRole + " fetched successfully.");
    }

    // Positive Scenario: Admin should be able to update the product
    @Test
    public void testUpdateProduct_AdminAuthorization_Success() {
        AuditLogger.logInfo("Executing testUpdateProduct_AdminAuthorization_Success...");

        // Ensure the user is an admin by checking the role from the setup
        if (!"admin".equals(userRole)) {
            AuditLogger.logError("User is not authorized to update product. Admin role is required.");
            throw new AuthorizationException("User is not authorized to update product. Admin role is required.");
        }

        // Execute the HTTP PUT request to update the product
        AuditLogger.logInfo("Executing PUT request to update product with ID: " + productId);
        Response response = getHttpRequestExecutor().executeRequest(
                HttpMethod.PUT,
                ProductEndpoints.UPDATE_PRODUCT.replace("{productId}", productId),
                jsonRequestBody,
                jwtToken
        );

        // Log the response details
        AuditLogger.logInfo("Received response for PUT request.");
        AuditLogger.logInfo("Response Status Code: " + response.getStatusCode());

        // Validate the status code (should be 200 for successful update)
        ApiValidator.validateStatusCode(response, 200);

        // Validate the content type (should be JSON)
        ApiValidator.validateContentType(response, "application/json");

        // Validate the updated product details in the response body
        response.then().body("data.productName", equalTo(randomProduct.getProductName()));
        response.then().body("data.productDescription", equalTo(randomProduct.getProductDescription()));
        response.then().body("data.price", equalTo(randomProduct.getPrice()));
        response.then().body("data.quantity", equalTo(randomProduct.getQuantity()));
        response.then().body("data.category", equalTo(randomProduct.getCategory()));
        response.then().body("data.sku", equalTo(randomProduct.getSku()));
        response.then().body("data.id", equalTo(productId));

        // Optionally, validate the response against a JSON schema for structure
        ApiValidator.validateSchema(response, "update_product_response_schema.json");

        AuditLogger.logInfo("Test passed. Product updated successfully.");
    }

    // Negative Scenario: Customer should not be able to update the product
    @Test
    public void testUpdateProduct_UnauthorizedAccess() {
        AuditLogger.logInfo("Executing testUpdateProduct_UnauthorizedAccess...");

        // Simulate unauthorized access if the user is a customer
        if ("customer".equals(userRole)) {
            AuditLogger.logInfo("Customer role detected. Simulating unauthorized access...");

            // Execute the HTTP PUT request and expect unauthorized response (403 Forbidden)
            Response response = getHttpRequestExecutor().executeRequest(
                    HttpMethod.PUT,
                    ProductEndpoints.UPDATE_PRODUCT.replace("{productId}", productId),
                    jsonRequestBody,
                    jwtToken
            );

            // Log the response details
            AuditLogger.logInfo("Received response for PUT request.");
            AuditLogger.logInfo("Response Status Code: " + response.getStatusCode());

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only admin can update products");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");

            AuditLogger.logInfo("Test passed. Customer was denied access to update product as expected.");
        }
    }
}
