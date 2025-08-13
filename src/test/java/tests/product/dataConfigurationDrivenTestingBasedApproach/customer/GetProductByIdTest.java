package tests.product.dataConfigurationDrivenTestingBasedApproach.customer;
import auditlogging.AuditLogger;
import exceptions.JwtTokenException;
import exceptions.MissingIdException;
import io.restassured.response.Response;
import enums.HttpMethod;
import base.TestBase;
import endpoints.product.ProductEndpoints;
import exceptions.AuthorizationException;
import org.testng.annotations.Test;
import retry.RetryAnalyzer;
import validations.ApiValidator;
import org.testng.annotations.BeforeClass;
import static org.hamcrest.Matchers.*;



public class GetProductByIdTest extends TestBase {

    private String productId;  // Class-level variable to hold productId

    @BeforeClass
    public void setUp() throws JwtTokenException, MissingIdException {
        AuditLogger.logInfo("Setting up GetProductByIdTest...");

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

        AuditLogger.logInfo("Successfully fetched productId: " + productId);
    }

    // Positive Scenario: Customer should be able to get product details by product ID
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testGetProductById_CustomerAuthorization_Success() {
        AuditLogger.logInfo("Executing testGetProductById_CustomerAuthorization_Success...");

        // Ensure the user is a customer by checking the role from the setup
        String userRole = getUserRole();
        if (!"customer".equals(userRole)) {
            AuditLogger.logError("User is not authorized to get product details. Customer role is required.");
            throw new AuthorizationException("User is not authorized to get product details. Customer role is required.");
        }

        // Build the full endpoint URL by including the productId in the URL
        String getEndpoint = ProductEndpoints.GET_PRODUCT_BY_ID + "/" + productId;

        // Execute the HTTP GET request to fetch the product details by ID
        AuditLogger.logInfo("Executing GET request to fetch product details for productId: " + productId);
        Response response = getHttpRequestExecutor().executeRequest(HttpMethod.GET, getEndpoint, null, getJwtToken());

        // Log the response details
        AuditLogger.logInfo("Received response for GET request.");
        AuditLogger.logInfo("Response Status Code: " + response.getStatusCode());

        // Validate the status code (should be 200 for successful retrieval)
        ApiValidator.validateStatusCode(response, 200);

        // Validate the content type (should be JSON)
        ApiValidator.validateContentType(response, "application/json");

        // Ensure the product details are returned correctly in the response
        response.then().body("data.id", equalTo(productId));
        response.then().body("data.productName", notNullValue());
        response.then().body("data.productDescription", notNullValue());
        response.then().body("data.price", notNullValue());
        response.then().body("data.quantity", notNullValue());
        response.then().body("data.category", notNullValue());
        response.then().body("data.sku", notNullValue());

        // Optionally, validate the response against a JSON schema for structure
        ApiValidator.validateSchema(response, "get_product_by_id_response_schema.json");

        AuditLogger.logInfo("Test passed. Customer successfully fetched product details.");
    }

    // Negative Scenario: Admin should not be able to get product details by product ID
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testGetProductById_AdminUnauthorizedAccess() {
        AuditLogger.logInfo("Executing testGetProductById_AdminUnauthorizedAccess...");

        // Simulate unauthorized access if the user is an admin
        String userRole = getUserRole();
        if ("admin".equals(userRole)) {
            // Build the full endpoint URL by including the productId in the URL
            String getEndpoint = ProductEndpoints.GET_PRODUCT_BY_ID + "/" + productId;

            // Execute the HTTP GET request to fetch the product details and expect an unauthorized response (403 Forbidden)
            AuditLogger.logInfo("Simulating unauthorized access for admin to get product details for productId: " + productId);
            Response response = getHttpRequestExecutor().executeRequest(HttpMethod.GET, getEndpoint, null, getJwtToken());

            // Log the response details
            AuditLogger.logInfo("Received response for GET request.");
            AuditLogger.logInfo("Response Status Code: " + response.getStatusCode());

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only customers can access product details");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");

            AuditLogger.logInfo("Test passed. Admin was denied access as expected.");
        }
    }

    // Negative Scenario: Product with invalid ID should return 404 (Not Found)
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testGetProductById_InvalidProductId_NotFound() {
        AuditLogger.logInfo("Executing testGetProductById_InvalidProductId_NotFound...");

        // Ensure the user is a customer by checking the role from the setup
        String userRole = getUserRole();
        if (!"customer".equals(userRole)) {
            AuditLogger.logError("User is not authorized to get product details. Customer role is required.");
            throw new AuthorizationException("User is not authorized to get product details. Customer role is required.");
        }

        // Use a non-existing product ID
        String invalidProductId = "nonExistingProductId";
        AuditLogger.logInfo("Using invalid productId: " + invalidProductId);

        // Build the full endpoint URL by including the invalid productId in the URL
        String getEndpoint = ProductEndpoints.GET_PRODUCT_BY_ID + "/" + invalidProductId;

        // Execute the HTTP GET request to fetch the product details by ID
        AuditLogger.logInfo("Executing GET request to fetch product details for invalid productId: " + invalidProductId);
        Response response = getHttpRequestExecutor().executeRequest(HttpMethod.GET, getEndpoint, null, getJwtToken());

        // Log the response details
        AuditLogger.logInfo("Received response for GET request.");
        AuditLogger.logInfo("Response Status Code: " + response.getStatusCode());

        // Validate the status code (should be 404 for product not found)
        ApiValidator.validateStatusCode(response, 404);

        // Validate the error message indicating that the product is not found
        ApiValidator.validateErrorMessage(response, "Product not found");

        // Optionally, validate the error response against a JSON schema
        ApiValidator.validateSchema(response, "product_not_found_error_response_schema.json");

        AuditLogger.logInfo("Test passed. Invalid productId returned a 404 as expected.");
    }
}

