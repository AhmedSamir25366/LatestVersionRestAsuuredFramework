package tests.product.dataConfigurationDrivenTestingBasedApproach.customer;
import auditlogging.AuditLogger;
import exceptions.JwtTokenException;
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



public class GetAllProductsTest extends TestBase {

    private String jwtToken;
    private String userRole;

    @BeforeClass
    public void setUp() throws JwtTokenException {
        AuditLogger.logInfo("Setting up GetAllProductsTest...");

        // Ensure JWT Token is available
        jwtToken = getJwtToken();  // Fetch JWT token (implement getJwtToken() in TestBase)
        if (jwtToken == null || jwtToken.isEmpty()) {
            AuditLogger.logError("JWT token is not available. Ensure the login test is run first.");
            throw new JwtTokenException("JWT token is not available. Ensure the login test is run first.");
        }
        AuditLogger.logInfo("Successfully fetched JWT token.");

        // Fetch the user role (ensure the method getUserRole() is implemented in TestBase)
        userRole = getUserRole();
        AuditLogger.logInfo("User role: " + userRole);
    }

    // Positive Scenario: Customer should be able to get all products
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testGetAllProducts_CustomerAuthorization_Success() {
        AuditLogger.logInfo("Executing testGetAllProducts_CustomerAuthorization_Success...");

        // Ensure the user is a customer by checking the role from the setup
        if (!"customer".equals(userRole)) {
            AuditLogger.logError("User is not authorized to get all products. Customer role is required.");
            throw new AuthorizationException("User is not authorized to get all products. Customer role is required.");
        }

        // Execute the HTTP GET request to fetch all products
        AuditLogger.logInfo("Executing GET request to fetch all products...");
        Response response = getHttpRequestExecutor().executeRequest(HttpMethod.GET, ProductEndpoints.GET_ALL_PRODUCTS, null, jwtToken);

        // Log the response details
        AuditLogger.logInfo("Received response for GET request.");
        AuditLogger.logInfo("Response Status Code: " + response.getStatusCode());

        // Validate the status code (should be 200 for successful retrieval)
        ApiValidator.validateStatusCode(response, 200);

        // Validate the content type (should be JSON)
        ApiValidator.validateContentType(response, "application/json");

        // Ensure the response contains a list of products (data field should not be empty)
        response.then().body("data", not(empty()));

        // Optionally, validate the structure of the response body
        response.then().body("data[0].productName", notNullValue());
        response.then().body("data[0].productDescription", notNullValue());
        response.then().body("data[0].price", notNullValue());
        response.then().body("data[0].quantity", notNullValue());
        response.then().body("data[0].category", notNullValue());
        response.then().body("data[0].sku", notNullValue());

        // Optionally, validate the response against a JSON schema for structure
        ApiValidator.validateSchema(response, "get_all_products_response_schema.json");

        AuditLogger.logInfo("Test passed. Customer successfully fetched all products.");
    }

    // Negative Scenario: Admin should not be able to get all products
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testGetAllProducts_AdminUnauthorizedAccess() {
        AuditLogger.logInfo("Executing testGetAllProducts_AdminUnauthorizedAccess...");

        // Simulate unauthorized access if the user is an admin
        if ("admin".equals(userRole)) {
            // Execute the HTTP GET request to fetch all products and expect unauthorized response (403 Forbidden)
            AuditLogger.logInfo("Simulating unauthorized access for admin to get all products...");
            Response response = getHttpRequestExecutor().executeRequest(HttpMethod.GET, ProductEndpoints.GET_ALL_PRODUCTS, null, jwtToken);

            // Log the response details
            AuditLogger.logInfo("Received response for GET request.");
            AuditLogger.logInfo("Response Status Code: " + response.getStatusCode());

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only customers can access all products");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");

            AuditLogger.logInfo("Test passed. Admin was denied access as expected.");
        }
    }
}
