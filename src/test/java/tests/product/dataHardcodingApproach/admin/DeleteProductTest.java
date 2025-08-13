package tests.product.dataHardcodingApproach.admin;
import auditlogging.AuditLogger;
import base.TestBase;
import endpoints.product.ProductEndpoints;
import enums.HttpMethod;
import exceptions.AuthorizationException;
import exceptions.JwtTokenException;
import exceptions.MissingIdException;
import io.restassured.response.Response;
import org.junit.Before;
import org.testng.annotations.Test;
import retry.RetryAnalyzer;
import security.SecurityManager;
import validations.ApiValidator;
import static org.hamcrest.Matchers.equalTo;
import org.slf4j.Logger;





public class DeleteProductTest extends TestBase {

    private String productId;  // We will use the product ID created from CreateProductTest

    @Before
    public void setUp() throws JwtTokenException, MissingIdException {
        AuditLogger.logInfo("Setting up test environment for DeleteProductTest...");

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

        // The productId would be fetched dynamically from the CreateProductTest
        // Normally, you would fetch the productId after the product creation process
        productId = CreateProductTest.productId;  // Assuming productId is created in CreateProductTest

        if (productId == null || productId.isEmpty()) {
            AuditLogger.logError("Product ID not available. Ensure that the product was created first.");
            throw new MissingIdException("Product ID not available. Ensure that the product was created first.");
        }

        AuditLogger.logInfo("Fetched productId from CreateProductTest: " + productId);
    }

    // Positive Scenario: Admin should be able to delete the product
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testDeleteProduct_AdminAuthorization_Success() {
        AuditLogger.logInfo("Starting testDeleteProduct_AdminAuthorization_Success...");

        // Ensure the user is an admin by checking the role from the setup
        String userRole = getUserRole();
        if (!"admin".equals(userRole)) {
            AuditLogger.logError("Authorization failed: User is not an admin.");
            throw new AuthorizationException("User is not authorized to delete product. Admin role is required.");
        }

        // Execute the HTTP DELETE request to delete the product (using the existing product ID)
        AuditLogger.logInfo("Executing API request to delete product with ID: " + productId);
        Response response = getHttpRequestExecutor().executeRequest(
                HttpMethod.DELETE,
                ProductEndpoints.DELETE_PRODUCT.replace("{id}", productId),
                "{}",
                getJwtToken()  // Pass the JWT token for authorization
        );

        // Validate the status code (should be 200 for successful deletion)
        ApiValidator.validateStatusCode(response, 200);

        // Validate the content type (should be JSON)
        ApiValidator.validateContentType(response, "application/json");

        // Validate the response body to ensure the product is deleted (or confirm the success message)
        AuditLogger.logInfo("Validating response body...");
        response.then().body("message", equalTo("Product deleted successfully"));

        // Optionally, validate the response against a JSON schema for structure (optional but recommended)
        ApiValidator.validateSchema(response, "delete_product_response_schema.json");

        AuditLogger.logInfo("Test testDeleteProduct_AdminAuthorization_Success passed.");
    }

    // Negative Scenario: Customer should not be able to delete the product
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testDeleteProduct_UnauthorizedAccess() {
        AuditLogger.logInfo("Starting testDeleteProduct_UnauthorizedAccess...");

        // Simulate unauthorized access if the user is a customer
        String userRole = getUserRole();
        if ("customer".equals(userRole)) {
            AuditLogger.logWarn("Unauthorized user: Customer is not allowed to delete products.");

            // Execute the HTTP DELETE request to delete the product (using the existing product ID)
            Response response = getHttpRequestExecutor().executeRequest(
                    HttpMethod.DELETE,
                    ProductEndpoints.DELETE_PRODUCT.replace("{id}", productId),
                    "{}",
                    getJwtToken()  // Pass the JWT token for authorization
            );

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only admin can delete products");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");

            AuditLogger.logInfo("Test testDeleteProduct_UnauthorizedAccess passed.");
        } else {
            AuditLogger.logWarn("Test skipped: The user is not a customer.");
        }
    }
}
