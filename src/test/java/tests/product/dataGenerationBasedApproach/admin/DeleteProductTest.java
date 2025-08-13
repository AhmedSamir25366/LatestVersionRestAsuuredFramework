package tests.product.dataGenerationBasedApproach.admin;
import auditlogging.AuditLogger;
import exceptions.JwtTokenException;
import exceptions.MissingIdException;
import io.restassured.response.Response;
import org.junit.Before;
import org.junit.Test;
import base.TestBase;
import endpoints.product.ProductEndpoints;
import enums.HttpMethod;
import exceptions.AuthorizationException;
import validations.ApiValidator;
import static org.hamcrest.Matchers.equalTo;


public class DeleteProductTest extends TestBase {

    private String jwtToken;
    private String userRole;
    private String productId;  // Declare a class-level variable to store the productId

    @Before
    public void setUp() throws JwtTokenException, MissingIdException {
        AuditLogger.logInfo("Setting up DeleteProductTest...");

        // Ensure the JWT token is available
        jwtToken = getJwtToken();  // Get the JWT token for the user
        if (jwtToken == null || jwtToken.isEmpty()) {
            AuditLogger.logError("JWT token is not available. Ensure the login test is run first.");
            throw new JwtTokenException("JWT token is not available. Ensure the login test is run first.");
        }

        // Ensure productId is available (it is set in CreateProductTest)
        if (CreateProductTest.productId == null || CreateProductTest.productId.isEmpty()) {
            AuditLogger.logError("Product ID is not available. Ensure the product creation test has run first.");
            throw new MissingIdException("Product ID is not available. Ensure the product creation test has run first.");
        }

        // Store the productId in a class-level variable
        this.productId = CreateProductTest.productId;

        // Get the user role (ensure it's an admin for testing purposes)
        userRole = getUserRole();  // Assuming getUserRole() returns the current user's role
        AuditLogger.logInfo("Product ID: " + this.productId + " and User Role: " + userRole + " fetched successfully.");
    }

    // Positive Scenario: Admin should be able to delete the product
    @Test
    public void testDeleteProduct_AdminAuthorization_Success() {
        AuditLogger.logInfo("Executing testDeleteProduct_AdminAuthorization_Success...");

        // Ensure the user is an admin by checking the role from the setup
        if (!"admin".equals(userRole)) {
            AuditLogger.logError("User is not authorized to delete product. Admin role is required.");
            throw new AuthorizationException("User is not authorized to delete product. Admin role is required.");
        }

        // Execute the HTTP DELETE request to delete the product and pass the JWT token
        AuditLogger.logInfo("Executing DELETE request to delete product with ID: " + productId);
        Response response = getHttpRequestExecutor().executeRequest(
                HttpMethod.DELETE,
                ProductEndpoints.DELETE_PRODUCT.replace("{productId}", productId), // Use the dynamically stored productId
                null, // No body for DELETE request
                jwtToken
        );

        // Log the response details
        AuditLogger.logInfo("Received response for DELETE request.");
        AuditLogger.logInfo("Response Status Code: " + response.getStatusCode());

        // Validate the status code (should be 200 or 204 for successful deletion)
        ApiValidator.validateStatusCode(response, 200); // or use 204 based on your API's design

        // Validate the content type (should be JSON)
        ApiValidator.validateContentType(response, "application/json");

        // Validate that the response body contains a success message (if applicable)
        response.then().body("message", equalTo("Product successfully deleted"));

        // Optionally, validate the response against a JSON schema for structure
        ApiValidator.validateSchema(response, "delete_product_response_schema.json");

        AuditLogger.logInfo("Test passed. Product deleted successfully.");
    }

    // Negative Scenario: Customer should not be able to delete the product
    @Test
    public void testDeleteProduct_UnauthorizedAccess() {
        AuditLogger.logInfo("Executing testDeleteProduct_UnauthorizedAccess...");

        // Simulate unauthorized access if the user is a customer
        if ("customer".equals(userRole)) {
            AuditLogger.logInfo("Customer role detected. Simulating unauthorized access...");

            // Execute the HTTP DELETE request and expect unauthorized response (403 Forbidden)
            Response response = getHttpRequestExecutor().executeRequest(
                    HttpMethod.DELETE,
                    ProductEndpoints.DELETE_PRODUCT.replace("{productId}", productId), // Use the dynamically stored productId
                    null, // No body for DELETE request
                    jwtToken
            );

            // Log the response details
            AuditLogger.logInfo("Received response for DELETE request.");
            AuditLogger.logInfo("Response Status Code: " + response.getStatusCode());

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only admin can delete products");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");

            AuditLogger.logInfo("Test passed. Customer was denied access to delete product as expected.");
        }
    }
}
