package tests.product.databaseIntegrationBasedApproach.customer;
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
import tests.product.databaseIntegrationBasedApproach.admin.CreateProductTest;
import validations.ApiValidator;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertNotNull;


public class GetProductByIdTest extends TestBase {

    private String jwtToken;
    private String userRole;

    @BeforeClass
    public void setUp() throws Exception {
        AuditLogger.logInfo("Setting up GetProductByIdTest...");

        // Fetch JWT token from TestBase (ensure it's valid for API calls)
        jwtToken = getJwtToken();
        if (jwtToken == null || jwtToken.isEmpty()) {
            AuditLogger.logError("JWT token is not available. Ensure the login test is run first.");
            throw new JwtTokenException("JWT token is not available. Ensure the login test is run first.");
        }

        // Fetch the user role (customer, admin, etc.)
        userRole = getUserRole();
        if (userRole == null || userRole.isEmpty()) {
            AuditLogger.logError("User role is not available. Ensure the login test has run first.");
            throw new AuthorizationException("User role is not available. Ensure the login test has run first.");
        }

        // Ensure productId is available from the CreateProductTest (static variable)
        if (CreateProductTest.productId == null || CreateProductTest.productId.isEmpty()) {
            AuditLogger.logError("Product ID is not available. Ensure product creation test is run first.");
            throw new MissingIdException("Product ID is not available. Ensure product creation test is run first.");
        }

        AuditLogger.logInfo("Setup completed. User role: " + userRole);
    }

    // Positive Scenario: Customer should be able to get product details by ID
    @Test
    public void testGetProductById_CustomerAuthorization_Success() throws Exception {
        AuditLogger.logInfo("Executing testGetProductById_CustomerAuthorization_Success...");

        // Ensure the user is a customer by checking the role from the setup
        if (!"customer".equals(userRole)) {
            AuditLogger.logError("User is not authorized to view product details. Customer role is required.");
            throw new AuthorizationException("User is not authorized to view product details. Customer role is required.");
        }

        // Extract the productId from CreateProductTest (static variable)
        String productId = CreateProductTest.productId;
        assertNotNull("Product ID should not be null", productId);

        // Log the execution of the API request
        AuditLogger.logInfo("Executing GET request to fetch product details for productId: " + productId);
        Response response = getHttpRequestExecutor().executeRequest(HttpMethod.GET,
                ProductEndpoints.GET_PRODUCT_BY_ID + "/" + productId, null, jwtToken);  // Access product by productId

        // Log response details
        AuditLogger.logInfo("Received response for product details request.");
        AuditLogger.logInfo("Response Status Code: " + response.getStatusCode());

        // Validate the status code (should be 200 OK)
        ApiValidator.validateStatusCode(response, 200);

        // Validate the content type (should be JSON)
        ApiValidator.validateContentType(response, "application/json");

        // Ensure the response body contains the product data
        response.then().body("data", notNullValue());
        response.then().body("data.id", equalTo(productId));  // Verify the ID matches

        // Validate key fields of the product in the response
        response.then().body("data.productName", notNullValue());
        response.then().body("data.productDescription", notNullValue());
        response.then().body("data.price", notNullValue());
        response.then().body("data.quantity", notNullValue());
        response.then().body("data.category", notNullValue());

        // Optionally, validate the response against a JSON schema for structure
        ApiValidator.validateSchema(response, "get_product_by_id_response_schema.json");

        AuditLogger.logInfo("Test passed. Customer successfully fetched product details by ID.");
    }

    // Negative Scenario: Admin should not be able to get product details by ID
    @Test
    public void testGetProductById_UnauthorizedAccess_Admin() throws Exception {
        AuditLogger.logInfo("Executing testGetProductById_UnauthorizedAccess_Admin...");

        // Ensure the user is an admin by checking the role from the setup
        if ("admin".equals(userRole)) {
            // Extract the productId from CreateProductTest
            String productId = CreateProductTest.productId;
            assertNotNull("Product ID should not be null", productId);

            // Log the execution of the API request for admin access
            AuditLogger.logInfo("Executing GET request to fetch product details for productId: " + productId + " (Admin access attempt)");

            // Execute the HTTP GET request to fetch product details by ID, expecting unauthorized response (403 Forbidden)
            Response response = getHttpRequestExecutor().executeRequest(HttpMethod.GET,
                    ProductEndpoints.GET_PRODUCT_BY_ID + "/" + productId, null, jwtToken);

            // Log response details
            AuditLogger.logInfo("Received response for admin access attempt.");
            AuditLogger.logInfo("Response Status Code: " + response.getStatusCode());

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only customers can view product details");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");

            AuditLogger.logInfo("Test passed. Admin access denied successfully.");
        }
    }

    // Negative Scenario: Non-authorized users should not be able to get product details by ID
    @Test
    public void testGetProductById_UnauthorizedAccess() throws Exception {
        AuditLogger.logInfo("Executing testGetProductById_UnauthorizedAccess...");

        // Simulate unauthorized access if the user is not a customer (e.g., admin or any other role)
        if (!"customer".equals(userRole)) {
            // Extract the productId from CreateProductTest
            String productId = CreateProductTest.productId;
            assertNotNull("Product ID should not be null", productId);

            // Log the execution of the API request for non-customer access
            AuditLogger.logInfo("Executing GET request to fetch product details for productId: " + productId + " (Non-customer access attempt)");

            // Execute the HTTP GET request to fetch product details by ID, expecting unauthorized response (403 Forbidden)
            Response response = getHttpRequestExecutor().executeRequest(HttpMethod.GET,
                    ProductEndpoints.GET_PRODUCT_BY_ID + "/" + productId, null, jwtToken);  // Non-customer trying to access this endpoint

            // Log response details
            AuditLogger.logInfo("Received response for non-customer access attempt.");
            AuditLogger.logInfo("Response Status Code: " + response.getStatusCode());

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only customers can view product details");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");

            AuditLogger.logInfo("Test passed. Non-customer access denied successfully.");
        }
    }
}

