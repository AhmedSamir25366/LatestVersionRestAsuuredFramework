package tests.product.dataDrivenTestingBasedApproach.Json.admin;
import auditlogging.AuditLogger;
import exceptions.JwtTokenException;
import exceptions.MissingIdException;
import exceptions.ResourceNotFoundException;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import base.TestBase;
import endpoints.product.ProductEndpoints;
import enums.HttpMethod;
import exceptions.AuthorizationException;
import retry.RetryAnalyzer;
import validations.ApiValidator;
import static org.hamcrest.Matchers.equalTo;



public class DeleteProductTest extends TestBase {

    private String productId;  // Declare productId as an instance variable
    private String jwtToken;   // Declare jwtToken to be used across the tests


    @BeforeClass
    public void setUp() throws JwtTokenException, ResourceNotFoundException, MissingIdException {
        // Ensure JWT Token is available
        jwtToken = getJwtToken();
        if (jwtToken == null || jwtToken.isEmpty()) {
            AuditLogger.logError("JWT token is not available. Ensure the login test is run first.");
            throw new JwtTokenException("JWT token is not available. Ensure the login test is run first.");
        }

        // Log successful token retrieval
        AuditLogger.logInfo("JWT token retrieved successfully.");

        // Ensure productId is available from CreateProductTest (no need to redeclare it)
        productId = CreateProductTest.productId;  // Get productId from CreateProductTest
        if (productId == null || productId.isEmpty()) {
            AuditLogger.logError("Product ID is not available. Ensure the CreateProductTest has been run first.");
            throw new MissingIdException("Product ID is not available. Ensure the CreateProductTest has been run first.");
        }

        // Log successful productId retrieval
        AuditLogger.logInfo("Product ID retrieved successfully: " + productId);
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

        // Log admin authorization check
        AuditLogger.logInfo("User role verified as admin.");

        // Execute the HTTP DELETE request to delete the product using productId
        Response response = getHttpRequestExecutor().executeRequest(HttpMethod.DELETE,
                ProductEndpoints.DELETE_PRODUCT.replace("{id}", productId), null, jwtToken);

        // Validate the status code (should be 200 for successful deletion)
        ApiValidator.validateStatusCode(response, 200);

        // Validate the response body for confirmation of deletion
        response.then().body("message", equalTo("Product deleted successfully"));

        // Optionally, validate the response against a JSON schema for structure
        ApiValidator.validateSchema(response, "delete_product_response_schema.json");

        // Log successful product deletion
        AuditLogger.logInfo("Product deleted successfully. Product ID: " + productId);

        // Verify the product has been deleted (you can do a GET request to confirm if needed)
        Response getResponse = getHttpRequestExecutor().executeRequest(HttpMethod.GET,
                ProductEndpoints.GET_PRODUCT_BY_ID.replace("{id}", productId), null, jwtToken);

        // Validate that the product is no longer found
        ApiValidator.validateStatusCode(getResponse, 404);  // Product should not exist anymore (404 Not Found)

        // Log that the product is no longer found
        AuditLogger.logInfo("Product not found after deletion, confirming deletion: Product ID: " + productId);
    }


    // Negative Scenario: Customer should not be able to delete the product
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testDeleteProduct_UnauthorizedAccess() {
        // Simulate unauthorized access if the user is a customer
        String userRole = getUserRole();
        if ("customer".equals(userRole)) {
            // Log unauthorized access attempt by customer
            AuditLogger.logError("Unauthorized access attempt by customer to delete product.");

            // Execute the HTTP DELETE request and expect unauthorized response (403 Forbidden)
            Response response = getHttpRequestExecutor().executeRequest(HttpMethod.DELETE,
                    ProductEndpoints.DELETE_PRODUCT.replace("{id}", productId), null, jwtToken);

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only admin can delete products");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");

            // Log unauthorized access attempt
            AuditLogger.logInfo("Unauthorized access attempt by customer was successfully blocked.");
        }
    }

}
