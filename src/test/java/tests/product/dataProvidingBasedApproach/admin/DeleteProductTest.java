package tests.product.dataProvidingBasedApproach.admin;
import auditlogging.AuditLogger;
import exceptions.JwtTokenException;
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


public class DeleteProductTest extends TestBase {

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

    // Positive Scenario: Admin should be able to delete the product
    @Test(dataProvider = "createProductData", dataProviderClass = ProductDataProvider.class, retryAnalyzer = RetryAnalyzer.class)
    public void testDeleteProduct_AdminAuthorization_Success(Product product) throws Exception {
        // Ensure the user is an admin by checking the role
        if (!"admin".equals(userRole)) {
            AuditLogger.logError("User is not authorized to delete product. Admin role is required.");
            throw new AuthorizationException("User is not authorized to delete product. Admin role is required.");
        }

        AuditLogger.logInfo("Admin role confirmed. Proceeding to delete the product.");

        // Build the full endpoint URL by including the productId from CreateProductTest
        String deleteEndpoint = ProductEndpoints.DELETE_PRODUCT + "/" + CreateProductTest.productId;

        // Execute the HTTP DELETE request to delete the product and pass the JWT token
        Response response = getHttpRequestExecutor().executeRequest(HttpMethod.DELETE, deleteEndpoint, null, jwtToken);

        // Validate the status code (should be 204 for successful deletion)
        ApiValidator.validateStatusCode(response, 204);
        AuditLogger.logInfo("Status code 204 validated. Product deleted successfully.");

        // Optionally, verify the response body is empty (no content after deletion)
        ApiValidator.validateEmptyResponseBody(response);
        AuditLogger.logInfo("Response body validated as empty (no content after deletion).");

        // Validate the product no longer exists by trying to get it (optional)
        Response getResponse = getHttpRequestExecutor().executeRequest(HttpMethod.GET, ProductEndpoints.GET_PRODUCT_BY_ID + "/" + CreateProductTest.productId, null, jwtToken);

        // The status code should be 404 if the product is deleted
        ApiValidator.validateStatusCode(getResponse, 404);
        AuditLogger.logInfo("Status code 404 validated. Product not found after deletion.");

        // Optionally, validate the error message indicating that the product is not found
        ApiValidator.validateErrorMessage(getResponse, "Product not found");
        AuditLogger.logInfo("Error message validated: Product not found.");

        // Optionally, validate the response against a JSON schema for structure (optional but recommended)
        ApiValidator.validateSchema(response, "delete_product_response_schema.json");
        AuditLogger.logInfo("Response schema validated against 'delete_product_response_schema.json'.");
    }

    // Negative Scenario: Customer should not be able to delete the product
    @Test(dataProvider = "createProductData", dataProviderClass = ProductDataProvider.class, retryAnalyzer = RetryAnalyzer.class)
    public void testDeleteProduct_UnauthorizedAccess(Product product) throws Exception {
        // Simulate unauthorized access if the user is a customer
        if ("customer".equals(userRole)) {
            AuditLogger.logInfo("User is a customer. Simulating unauthorized access for product deletion.");

            // Build the full endpoint URL by including the productId from CreateProductTest
            String deleteEndpoint = ProductEndpoints.DELETE_PRODUCT + "/" + CreateProductTest.productId;

            // Execute the HTTP DELETE request and expect unauthorized response (403 Forbidden)
            Response response = getHttpRequestExecutor().executeRequest(HttpMethod.DELETE, deleteEndpoint, null, jwtToken);

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);
            AuditLogger.logInfo("Unauthorized response received. Status code 403 validated.");

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only admin can delete products");
            AuditLogger.logInfo("Error message validated: Unauthorized: Only admin can delete products.");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");
            AuditLogger.logInfo("Error response schema validated against 'unauthorized_error_response_schema.json'.");
        }
    }
}

