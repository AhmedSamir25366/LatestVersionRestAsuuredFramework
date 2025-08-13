package tests.product.dataDrivenTestingBasedApproach.Json.customer;
import auditlogging.AuditLogger;
import exceptions.JwtTokenException;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import base.TestBase;
import endpoints.product.ProductEndpoints;
import enums.HttpMethod;
import exceptions.AuthorizationException;
import retry.RetryAnalyzer;
import validations.ApiValidator;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.notNullValue;



public class GetAllProductsTest extends TestBase {

    private String jwtToken;  // Declare jwtToken for authorization

    @BeforeClass
    public void setUp() throws JwtTokenException {
        // Ensure JWT Token is available
        jwtToken = getJwtToken();
        if (jwtToken == null || jwtToken.isEmpty()) {
            AuditLogger.logError("JWT token is not available. Ensure the login test is run first.");
            throw new JwtTokenException("JWT token is not available. Ensure the login test is run first.");
        }

        // Log successful token retrieval
        AuditLogger.logInfo("JWT token retrieved successfully.");
    }

    // Positive Scenario: Customer should be able to get all products
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testGetAllProducts_CustomerAuthorization_Success() {
        // Ensure the user is a customer by checking the role from the setup
        String userRole = getUserRole();
        if (!"customer".equals(userRole)) {
            AuditLogger.logError("User is not authorized to get all products. Customer role is required.");
            throw new AuthorizationException("User is not authorized to get all products. Customer role is required.");
        }

        // Log customer authorization check
        AuditLogger.logInfo("User role verified as customer.");

        // Execute the HTTP GET request to get all products
        Response response = getHttpRequestExecutor().executeRequest(HttpMethod.GET, ProductEndpoints.GET_ALL_PRODUCTS, null, jwtToken);

        // Validate the status code (should be 200 for successful retrieval)
        ApiValidator.validateStatusCode(response, 200);

        // Optionally, validate the response body (checking that the products' data exists)
        response.then().body("data", notNullValue());
        response.then().body("data.size()", greaterThan(0));  // Assuming there are products available

        // Optionally, validate the response against a JSON schema for structure
        ApiValidator.validateSchema(response, "get_all_products_response_schema.json");

        // Log successful retrieval of all products
        AuditLogger.logInfo("Successfully retrieved all products. Number of products: " + response.jsonPath().getList("data").size());
    }

    // Negative Scenario: Admin should not be able to get all products
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testGetAllProducts_AdminUnauthorizedAccess() {
        // Simulate unauthorized access if the user is an admin
        String userRole = getUserRole();
        if ("admin".equals(userRole)) {
            // Log unauthorized access attempt by admin
            AuditLogger.logError("Unauthorized access attempt by admin to get all products.");

            // Execute the HTTP GET request and expect unauthorized response (403 Forbidden)
            Response response = getHttpRequestExecutor().executeRequest(HttpMethod.GET, ProductEndpoints.GET_ALL_PRODUCTS, null, jwtToken);

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only customers can view all products");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");

            // Log the unauthorized access was successfully blocked
            AuditLogger.logInfo("Unauthorized access attempt by admin was successfully blocked.");
        }
    }
}
