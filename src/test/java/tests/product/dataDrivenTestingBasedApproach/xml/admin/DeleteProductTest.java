package tests.product.dataDrivenTestingBasedApproach.xml.admin;
import auditlogging.AuditLogger;
import base.TestBase;
import endpoints.product.ProductEndpoints;
import enums.HttpMethod;
import exceptions.AuthorizationException;
import exceptions.JwtTokenException;
import exceptions.MissingIdException;
import exceptions.ResourceNotFoundException;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import retry.RetryAnalyzer;
import validations.ApiValidator;
import java.io.IOException;
import static org.hamcrest.Matchers.*;



public class DeleteProductTest extends TestBase {

    private static String productId;  // Declare productId as an instance variable


    @BeforeClass
    public void setUp() throws JwtTokenException, IOException, MissingIdException {
        // Ensure JWT Token is available
        String jwtToken = getJwtToken();
        if (jwtToken == null || jwtToken.isEmpty()) {
            AuditLogger.logError("JWT token is not available. Ensure the login test is run first.");
            throw new JwtTokenException("JWT token is not available. Ensure the login test is run first.");
        }

        // Log successful retrieval of JWT token
        AuditLogger.logInfo("JWT token retrieved successfully.");

        // Ensure productId is available from CreateProductTest (no need to redeclare it)
        productId = CreateProductTest.productId;  // Get productId from CreateProductTest
        if (productId == null || productId.isEmpty()) {
            AuditLogger.logError("Product ID is not available. Ensure the CreateProductTest has been run first.");
            throw new MissingIdException("Product ID is not available. Ensure the CreateProductTest has been run first.");
        }

        // Log successful productId retrieval
        AuditLogger.logInfo("Product ID retrieved successfully from CreateProductTest: " + productId);
    }

    // Positive Scenario: Admin should be able to delete the product
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testDeleteProduct_AdminAuthorization_Success() {
        // Ensure the user is an admin by checking the role from the setup
        String userRole = getUserRole();
        if (!"admin".equals(userRole)) {
            AuditLogger.logError("User is not authorized to delete product. Admin role is required.");
            throw new AuthorizationException("User is not authorized to delete product. Admin role is required.");
        }

        // Log successful admin role verification
        AuditLogger.logInfo("User role verified as admin.");

        // Build the delete URL with the productId
        String deleteProductUrl = ProductEndpoints.DELETE_PRODUCT + "/" + productId;

        // Execute the HTTP DELETE request to delete the product and pass the JWT token
        AuditLogger.logInfo("Sending DELETE request to delete product with ID: " + productId);
        Response response = getHttpRequestExecutor().executeRequest(HttpMethod.DELETE, deleteProductUrl, null, getJwtToken());

        // Log the request execution
        AuditLogger.logInfo("DELETE request sent for product deletion.");

        // Validate the status code (should be 200 for successful deletion)
        ApiValidator.validateStatusCode(response, 200);

        // Validate the response body using Hamcrest matchers
        response.then().body("message", equalTo("Product deleted successfully"));

        // Ensure the response contains specific fields (e.g., "data.id" should be null after deletion)
        response.then().body("data.id", is(nullValue()));

        // Optionally, validate the response against a JSON schema for structure
        ApiValidator.validateSchema(response, "delete_product_response_schema.json");

        // Log successful deletion of the product
        AuditLogger.logInfo("Product with ID: " + productId + " deleted successfully.");
    }

    // Negative Scenario: Customer should not be able to delete the product
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testDeleteProduct_UnauthorizedAccess() {
        // Simulate unauthorized access if the user is a customer
        String userRole = getUserRole();
        if ("customer".equals(userRole)) {
            // Log unauthorized access attempt by a customer
            AuditLogger.logError("Customer role attempted to delete product, which is unauthorized.");

            // Build the delete URL with the productId
            String deleteProductUrl = ProductEndpoints.DELETE_PRODUCT + "/" + productId;

            // Execute the HTTP DELETE request and expect unauthorized response (403 Forbidden)
            AuditLogger.logInfo("Sending DELETE request to delete product with ID: " + productId);
            Response response = getHttpRequestExecutor().executeRequest(HttpMethod.DELETE, deleteProductUrl, null, getJwtToken());

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only admin can delete products");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");

            // Log the blocked unauthorized access
            AuditLogger.logInfo("Unauthorized access by customer blocked. Product deletion not allowed.");
        }
    }
}
