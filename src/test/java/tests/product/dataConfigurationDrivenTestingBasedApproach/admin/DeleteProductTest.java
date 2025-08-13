package tests.product.dataConfigurationDrivenTestingBasedApproach.admin;
import auditlogging.AuditLogger;
import enums.HttpMethod;
import exceptions.JwtTokenException;
import exceptions.MissingIdException;
import io.restassured.response.Response;
import base.TestBase;
import endpoints.product.ProductEndpoints;
import exceptions.AuthorizationException;
import org.testng.annotations.Test;
import retry.RetryAnalyzer;
import validations.ApiValidator;
import org.testng.annotations.BeforeClass;


public class DeleteProductTest extends TestBase {

    private String productId;  // Class-level variable to hold productId

    @BeforeClass
    public void setUp() throws JwtTokenException, MissingIdException {
        AuditLogger.logInfo("Setting up DeleteProductTest...");

        // Ensure JWT Token is available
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

        AuditLogger.logInfo("Setup completed successfully. Product ID: " + productId);
    }

    // Positive Scenario: Admin should be able to delete the product
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testDeleteProduct_AdminAuthorization_Success() {
        AuditLogger.logInfo("Executing testDeleteProduct_AdminAuthorization_Success...");

        // Ensure the user is an admin by checking the role from the setup
        String userRole = getUserRole();
        if (!"admin".equals(userRole)) {
            AuditLogger.logError("User is not authorized to delete product. Admin role is required.");
            throw new AuthorizationException("User is not authorized to delete product. Admin role is required.");
        }

        // Build the full endpoint URL by including the productId in the URL
        String deleteEndpoint = ProductEndpoints.DELETE_PRODUCT + "/" + productId;

        // Execute the HTTP DELETE request to delete the product and pass the JWT token
        AuditLogger.logInfo("Executing DELETE request to delete product with ID: " + productId);
        Response response = getHttpRequestExecutor().executeRequest(HttpMethod.DELETE, deleteEndpoint, null, getJwtToken());

        // Log the response details
        AuditLogger.logInfo("Received response for DELETE request.");
        AuditLogger.logInfo("Response Status Code: " + response.getStatusCode());

        // Validate the status code (should be 204 for successful deletion)
        ApiValidator.validateStatusCode(response, 204);

        // Optionally, verify the response body is empty (no content after deletion)
        ApiValidator.validateEmptyResponseBody(response);

        // Validate the product no longer exists by trying to get it (optional)
        AuditLogger.logInfo("Trying to retrieve the deleted product...");
        Response getResponse = getHttpRequestExecutor().executeRequest(HttpMethod.GET, ProductEndpoints.GET_PRODUCT_BY_ID + "/" + productId, null, getJwtToken());

        // The status code should be 404 if the product is deleted
        ApiValidator.validateStatusCode(getResponse, 404);

        // Optionally, validate the error message indicating that the product is not found
        ApiValidator.validateErrorMessage(getResponse, "Product not found");

        // Optionally, validate the response against a JSON schema for structure
        ApiValidator.validateSchema(response, "delete_product_response_schema.json");

        AuditLogger.logInfo("Test passed. Admin successfully deleted the product.");
    }

    // Negative Scenario: Customer should not be able to delete the product
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testDeleteProduct_UnauthorizedAccess() {
        AuditLogger.logInfo("Executing testDeleteProduct_UnauthorizedAccess...");

        // Simulate unauthorized access if the user is a customer
        String userRole = getUserRole();
        if ("customer".equals(userRole)) {
            // Build the full endpoint URL by including the productId in the URL
            String deleteEndpoint = ProductEndpoints.DELETE_PRODUCT + "/" + productId;

            // Execute the HTTP DELETE request and expect unauthorized response (403 Forbidden)
            AuditLogger.logInfo("Simulating unauthorized access for customer to delete product...");
            Response response = getHttpRequestExecutor().executeRequest(HttpMethod.DELETE, deleteEndpoint, null, getJwtToken());

            // Log the response details
            AuditLogger.logInfo("Received response for DELETE request.");
            AuditLogger.logInfo("Response Status Code: " + response.getStatusCode());

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only admin can delete products");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");

            AuditLogger.logInfo("Test passed. Unauthorized customer was denied access.");
        }
    }
}
