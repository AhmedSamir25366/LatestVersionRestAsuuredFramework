package tests.product.dataDrivenTestingBasedApproach.csv.admin;
import auditlogging.AuditLogger;
import base.TestBase;
import endpoints.product.ProductEndpoints;
import enums.HttpMethod;
import exceptions.*;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import retry.RetryAnalyzer;
import validations.ApiValidator;
import java.io.IOException;
import static org.hamcrest.Matchers.equalTo;



public class DeleteProductTest extends TestBase {

    private static String productId;  // Declare productId as an instance variable

    @BeforeClass
    public void setUp() throws JwtTokenException, IOException, PojoConversionFailureException, ReflectiveOperationException, MissingIdException {
        // Ensure JWT Token is available
        String jwtToken = getJwtToken();
        if (jwtToken == null || jwtToken.isEmpty()) {
            AuditLogger.logError("JWT token is not available. Ensure the login test is run first.");
            throw new JwtTokenException("JWT token is not available. Ensure the login test is run first.");
        }
        AuditLogger.logInfo("JWT token retrieved successfully.");

        // Ensure productId is available from CreateProductTest (no need to redeclare it)
        productId = CreateProductTest.productId;  // Get productId from CreateProductTest
        if (productId == null || productId.isEmpty()) {
            AuditLogger.logError("Product ID is not available. Ensure the CreateProductTest has been run first.");
            throw new MissingIdException("Product ID is not available. Ensure the CreateProductTest has been run first.");
        }
        AuditLogger.logInfo("Product ID retrieved from CreateProductTest: " + productId);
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
        AuditLogger.logInfo("User is an admin. Proceeding with deletion.");

        // Build the delete URL with the productId
        String deleteProductUrl = ProductEndpoints.DELETE_PRODUCT + "/" + productId;

        // Execute the HTTP DELETE request to delete the product and pass the JWT token
        Response response = getHttpRequestExecutor().executeRequest(HttpMethod.DELETE, deleteProductUrl, null, getJwtToken());

        // Validate the status code (should be 200 or 204 for successful deletion)
        ApiValidator.validateStatusCode(response, 200);  // or ApiValidator.validateStatusCode(response, 204);
        AuditLogger.logInfo("Product deletion successful. Status code: " + response.getStatusCode());

        // Optionally, validate the response body if necessary (e.g., confirm the deleted product)
        response.then().body("message", equalTo("Product deleted successfully"));
        AuditLogger.logInfo("Deletion message validated: 'Product deleted successfully'");

        // Optionally, confirm that the product was actually deleted by trying to retrieve it
        Response getProductResponse = getHttpRequestExecutor().executeRequest(HttpMethod.GET, ProductEndpoints.GET_PRODUCT_BY_ID + "/" + productId, null, getJwtToken());
        ApiValidator.validateStatusCode(getProductResponse, 404);  // 404 means the product is no longer available
        AuditLogger.logInfo("Product retrieval after deletion returned 404. Product no longer exists.");
    }

    // Negative Scenario: Customer should not be able to delete the product
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testDeleteProduct_UnauthorizedAccess() {
        // Simulate unauthorized access if the user is a customer
        String userRole = getUserRole();
        if ("customer".equals(userRole)) {
            // Build the delete URL with the productId
            String deleteProductUrl = ProductEndpoints.DELETE_PRODUCT + "/" + productId;

            // Execute the HTTP DELETE request and expect unauthorized response (403 Forbidden)
            Response response = getHttpRequestExecutor().executeRequest(HttpMethod.DELETE, deleteProductUrl, null, getJwtToken());

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);
            AuditLogger.logInfo("Unauthorized access: Customer attempted to delete product. Status code: " + response.getStatusCode());

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only admin can delete products");
            AuditLogger.logInfo("Error message validated: 'Unauthorized: Only admin can delete products'");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");
            AuditLogger.logInfo("Unauthorized error response validated against schema.");
        }
    }
}
