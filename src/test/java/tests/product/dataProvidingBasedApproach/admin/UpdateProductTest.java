package tests.product.dataProvidingBasedApproach.admin;
import auditlogging.AuditLogger;
import exceptions.JwtTokenException;
import com.fasterxml.jackson.databind.ObjectMapper;
import exceptions.MissingIdException;
import io.restassured.response.Response;
import models.pojos.Product;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import base.TestBase;
import endpoints.product.ProductEndpoints;
import enums.HttpMethod;
import exceptions.AuthorizationException;
import data.dataProviderBasedApproach.ProductDataProvider;
import retry.RetryAnalyzer;
import validations.ApiValidator;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;



public class UpdateProductTest extends TestBase {

    // Common instance variables
    private String jwtToken;
    private String userRole;

    @BeforeClass
    public void setUp() throws JwtTokenException, MissingIdException {
        // Ensure the JWT token is available for API calls
        jwtToken = getJwtToken();
        if (jwtToken == null || jwtToken.isEmpty()) {
            AuditLogger.logError("JWT token is not available. Ensure the login test is run first.");
            throw new JwtTokenException("JWT token is not available. Ensure the login test is run first.");
        }
        AuditLogger.logInfo("JWT token retrieved successfully.");

        // Ensure the productId is available from the previous test (CreateProductTest)
        if (CreateProductTest.productId == null || CreateProductTest.productId.isEmpty()) {
            AuditLogger.logError("Product ID is not available. Ensure the CreateProductTest has been run first.");
            throw new MissingIdException("Product ID is not available. Ensure the CreateProductTest has been run first.");
        }
        AuditLogger.logInfo("Product ID retrieved successfully from CreateProductTest.");

        // Ensure the user role is available for API authorization checks
        userRole = getUserRole();
        if (userRole == null || userRole.isEmpty()) {
            userRole = security.SecurityManager.getInstance().getUserRole();
        }
        AuditLogger.logInfo("User role retrieved successfully.");
    }

    // Positive Scenario: Admin should be able to update the product
    @Test(dataProvider = "updateProductData", dataProviderClass = ProductDataProvider.class, retryAnalyzer = RetryAnalyzer.class)
    public void testUpdateProduct_AdminAuthorization_Success(Product product) throws Exception {
        // Ensure the user is an admin by checking the role
        if (!"admin".equals(userRole)) {
            AuditLogger.logError("User is not authorized to update product. Admin role is required.");
            throw new AuthorizationException("User is not authorized to update product. Admin role is required.");
        }

        AuditLogger.logInfo("Admin role confirmed. Proceeding to update the product.");

        // Convert POJO to JSON using Jackson
        String jsonRequestBody = new ObjectMapper().writeValueAsString(product);

        // Ensure we have a valid productId from CreateProductTest (it's shared between tests)
        String productIdToUpdate = CreateProductTest.productId;

        // Build the full endpoint URL by including the productId from CreateProductTest
        String updateEndpoint = ProductEndpoints.UPDATE_PRODUCT + "/" + productIdToUpdate;

        // Execute the HTTP PUT request to update the product and pass the JWT token
        Response response = getHttpRequestExecutor().executeRequest(HttpMethod.PUT, updateEndpoint, jsonRequestBody, jwtToken);

        // Validate the status code (should be 200 for successful update)
        ApiValidator.validateStatusCode(response, 200);
        AuditLogger.logInfo("Status code 200 validated. Product updated successfully.");

        // Validate the content type (should be JSON)
        ApiValidator.validateContentType(response, "application/json");
        AuditLogger.logInfo("Content type validated as 'application/json'.");

        // Validate the response body using matchers (ensure updated details)
        response.then().body("data.productName", equalTo(product.getProductName()));
        response.then().body("data.productDescription", equalTo(product.getProductDescription()));
        response.then().body("data.price", equalTo(product.getPrice()));
        response.then().body("data.quantity", equalTo(product.getQuantity()));
        response.then().body("data.category", equalTo(product.getCategory()));
        response.then().body("data.sku", equalTo(product.getSku()));

        // Ensure the response contains specific fields (e.g., "data.id" should be present)
        response.then().body("data.id", notNullValue());
        AuditLogger.logInfo("Response body validated with updated product details.");

        // Optionally, validate the response against a JSON schema for structure (optional but recommended)
        ApiValidator.validateSchema(response, "update_product_response_schema.json");
        AuditLogger.logInfo("Response schema validated against 'update_product_response_schema.json'.");
    }

    // Negative Scenario: Customer should not be able to update the product
    @Test(dataProvider = "updateProductData", dataProviderClass = ProductDataProvider.class, retryAnalyzer = RetryAnalyzer.class)
    public void testUpdateProduct_UnauthorizedAccess(Product product) throws Exception {
        // Simulate unauthorized access if the user is a customer
        if ("customer".equals(userRole)) {
            AuditLogger.logInfo("User is a customer. Simulating unauthorized access for product update.");

            // Convert POJO to JSON using Jackson
            String jsonRequestBody = new ObjectMapper().writeValueAsString(product);

            // Ensure we have a valid productId from CreateProductTest
            String productIdToUpdate = CreateProductTest.productId;

            // Build the full endpoint URL by including the productId from CreateProductTest
            String updateEndpoint = ProductEndpoints.UPDATE_PRODUCT + "/" + productIdToUpdate;

            // Execute the HTTP PUT request and expect unauthorized response (403 Forbidden)
            Response response = getHttpRequestExecutor().executeRequest(HttpMethod.PUT, updateEndpoint, jsonRequestBody, jwtToken);

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);
            AuditLogger.logInfo("Unauthorized response received. Status code 403 validated.");

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only admin can update products");
            AuditLogger.logInfo("Error message validated: Unauthorized: Only admin can update products.");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");
            AuditLogger.logInfo("Error response schema validated against 'unauthorized_error_response_schema.json'.");
        }
    }
}
