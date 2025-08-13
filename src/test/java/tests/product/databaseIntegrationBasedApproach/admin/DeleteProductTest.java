package tests.product.databaseIntegrationBasedApproach.admin;
import auditlogging.AuditLogger;
import dao.ProductDao;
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
import validations.ApiValidator;
import static org.hamcrest.Matchers.equalTo;
import java.util.Optional;
import static org.junit.Assert.assertTrue;




public class DeleteProductTest extends TestBase {

    private String jwtToken;
    private String userRole;
    private static String productId;
    private ProductDao productDao;  // Declare ProductDao instance

    @BeforeClass
    public void setUp() throws Exception {
        AuditLogger.logInfo("Setting up DeleteProductTest...");

        // Fetch JWT token (assuming you have a method in TestBase)
        jwtToken = getJwtToken();
        if (jwtToken == null || jwtToken.isEmpty()) {
            AuditLogger.logError("JWT token is not available. Ensure the login test is run first.");
            throw new JwtTokenException("JWT token is not available. Ensure the login test is run first.");
        }

        // Get the user role (also assuming this is available in your base test class)
        userRole = getUserRole();

        // Get the productId from CreateProductTest (the static variable)
        productId = CreateProductTest.productId;  // Directly referencing the productId created in CreateProductTest

        // Ensure productId is available for deletion test
        if (productId == null || productId.isEmpty()) {
            AuditLogger.logError("Product ID is not available. Ensure CreateProductTest has run first.");
            throw new MissingIdException("Product ID is not available. Ensure CreateProductTest has run first.");
        }

        // Instantiate ProductDao to interact with the database
        productDao = new ProductDao();
        AuditLogger.logInfo("JWT token, user role, and productId setup completed.");
    }

    // Positive Scenario: Admin should be able to delete the product
    @Test
    public void testDeleteProduct_AdminAuthorization_Success() throws Exception {
        AuditLogger.logInfo("Executing testDeleteProduct_AdminAuthorization_Success...");

        // Ensure the user is an admin by checking the role from the setup
        if (!"admin".equals(userRole)) {
            AuditLogger.logError("User is not authorized to delete product. Admin role is required.");
            throw new AuthorizationException("User is not authorized to delete product. Admin role is required.");
        }

        // Log the productId before deletion attempt
        AuditLogger.logInfo("Attempting to delete product with ID: " + productId);

        // Execute HTTP DELETE request to delete the product using productId
        Response response = getHttpRequestExecutor().executeRequest(
                HttpMethod.DELETE,
                ProductEndpoints.DELETE_PRODUCT.replace("{productId}", productId),
                null,
                jwtToken
        );

        // Log response details
        AuditLogger.logInfo("Received response for product deletion.");
        AuditLogger.logInfo("Response Status Code: " + response.getStatusCode());

        // Validate the status code (should be 200 for successful deletion)
        ApiValidator.validateStatusCode(response, 200);

        // Validate the response to ensure the product was deleted
        response.then().body("message", equalTo("Product deleted successfully"));

        // Optionally, try fetching the product again from DB to ensure it is deleted
        Optional<Product> deletedProductOpt = productDao.getProductDataFromDB();
        assertTrue("Product should not be found after deletion.", deletedProductOpt.isEmpty());

        // Optionally, validate the response against a JSON schema for structure
        ApiValidator.validateSchema(response, "delete_product_response_schema.json");

        AuditLogger.logInfo("Product with ID: " + productId + " successfully deleted.");
    }

    // Negative Scenario: Customer should not be able to delete the product
    @Test
    public void testDeleteProduct_UnauthorizedAccess() throws Exception {
        AuditLogger.logInfo("Executing testDeleteProduct_UnauthorizedAccess...");

        // Simulate unauthorized access if the user is a customer
        if ("customer".equals(userRole)) {
            AuditLogger.logInfo("Simulating unauthorized access for customer role to delete product.");

            // Execute HTTP DELETE request and expect unauthorized response (403 Forbidden)
            Response response = getHttpRequestExecutor().executeRequest(
                    HttpMethod.DELETE,
                    ProductEndpoints.DELETE_PRODUCT.replace("{productId}", productId),
                    null,
                    jwtToken
            );

            // Log response details
            AuditLogger.logInfo("Received response for unauthorized deletion attempt.");
            AuditLogger.logInfo("Response Status Code: " + response.getStatusCode());

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only admin can delete products");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");

            AuditLogger.logInfo("Unauthorized access test passed for customer role.");
        }
    }
}
