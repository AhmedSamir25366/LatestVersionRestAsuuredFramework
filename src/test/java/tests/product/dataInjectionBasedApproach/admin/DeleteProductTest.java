package tests.product.dataInjectionBasedApproach.admin;
import auditlogging.AuditLogger;
import exceptions.JwtTokenException;
import exceptions.MissingIdException;
import io.restassured.response.Response;
import org.junit.Before;
import org.testng.annotations.Test;
import base.TestBase;
import endpoints.product.ProductEndpoints;
import enums.HttpMethod;
import exceptions.AuthorizationException;
import retry.RetryAnalyzer;
import validations.ApiValidator;
import static org.hamcrest.Matchers.equalTo;




public class DeleteProductTest extends TestBase {

    private String jwtToken;
    private String userRole;
    private String productId;  // Class-level variable for productId

    @Before
    public void setUp() throws JwtTokenException, MissingIdException {
        // Ensure JWT token is available
        jwtToken = getJwtToken();
        if (jwtToken == null || jwtToken.isEmpty()) {
            AuditLogger.logError("JWT token is not available. Ensure the login test is run first.");
            throw new JwtTokenException("JWT token is not available. Ensure the login test is run first.");
        }

        // Ensure productId is set (i.e., product has been created in CreateProductTest)
        productId = CreateProductTest.productId;  // Fetch productId from CreateProductTest class
        if (productId == null || productId.isEmpty()) {
            AuditLogger.logError("Product ID is not available. Ensure the product creation test has been executed.");
            throw new MissingIdException("Product ID is not available. Ensure the product creation test has been executed.");
        }

        // Extract the user role from the JWT token if not already set
        userRole = getUserRole();
        if (userRole == null || userRole.isEmpty()) {
            userRole = security.SecurityManager.getInstance().getUserRole();
        }

        AuditLogger.logInfo("User role has been set to: " + userRole);
    }

    // Positive Scenario: Admin should be able to delete the product
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testDeleteProduct_AdminAuthorization_Success() {
        // Ensure the user is an admin
        if (!"admin".equals(userRole)) {
            AuditLogger.logError("User is not authorized to delete product. Admin role is required.");
            throw new AuthorizationException("User is not authorized to delete product. Admin role is required.");
        }

        AuditLogger.logInfo("Admin role confirmed. Executing DELETE request to delete product...");

        // Execute the HTTP DELETE request to delete the product and pass the JWT token
        Response response = getHttpRequestExecutor().executeRequest(HttpMethod.DELETE, ProductEndpoints.DELETE_PRODUCT + "/" + productId, null, jwtToken);

        // Validate the status code (should be 200 for successful deletion)
        ApiValidator.validateStatusCode(response, 200);
        AuditLogger.logInfo("Product deletion successful. Status code validated.");

        // Validate the content type (should be JSON)
        ApiValidator.validateContentType(response, "application/json");
        AuditLogger.logInfo("Content type validated as JSON.");

        // Validate the response body (Ensure product was deleted)
        response.then().body("message", equalTo("Product deleted successfully"));
        AuditLogger.logInfo("Product deletion confirmed by response message.");

        // Optionally, validate the response against a JSON schema for structure (optional but recommended)
        ApiValidator.validateSchema(response, "delete_product_response_schema.json");
        AuditLogger.logInfo("Response schema validated against 'delete_product_response_schema.json'.");

        // Additional validation: Make sure the product no longer exists by sending a GET request
        Response getResponse = getHttpRequestExecutor().executeRequest(HttpMethod.GET, ProductEndpoints.GET_PRODUCT_BY_ID + "/" + productId, null, jwtToken);

        // Validate the product has been deleted (status should be 404 if the product does not exist)
        ApiValidator.validateStatusCode(getResponse, 404);
        AuditLogger.logInfo("Product successfully deleted. GET request confirmed 404 status.");
    }

    // Negative Scenario: Customer should not be able to delete the product
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testDeleteProduct_UnauthorizedAccess() {
        // Simulate unauthorized access if the user is a customer
        if ("customer".equals(userRole)) {
            AuditLogger.logInfo("User is a customer. Unauthorized to delete product.");

            // Execute the HTTP DELETE request and expect unauthorized response (403 Forbidden)
            Response response = getHttpRequestExecutor().executeRequest(HttpMethod.DELETE, ProductEndpoints.DELETE_PRODUCT + "/" + productId, null, jwtToken);

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);
            AuditLogger.logInfo("Unauthorized response received. Status code validated.");

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only admin can delete products");
            AuditLogger.logInfo("Error message validated: Unauthorized: Only admin can delete products.");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");
            AuditLogger.logInfo("Error response schema validated against 'unauthorized_error_response_schema.json'.");
        } else {
            AuditLogger.logInfo("Test skipped: The user is not a customer.");
        }
    }
}
