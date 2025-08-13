package tests.product.dataDrivenTestingBasedApproach.csv.customer;
import auditlogging.AuditLogger;
import base.TestBase;
import endpoints.product.ProductEndpoints;
import enums.HttpMethod;
import exceptions.AuthorizationException;
import exceptions.JwtTokenException;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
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
            String errorMessage = "JWT token is not available. Ensure the login test is run first.";
            AuditLogger.logError(errorMessage);
            throw new JwtTokenException(errorMessage);
        }
        // Log successful JWT token retrieval
        AuditLogger.logInfo("JWT token successfully retrieved for authorization.");
    }

    // Positive Scenario: Customer should be able to get all products
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testGetAllProducts_CustomerAuthorization_Success() {
        // Ensure the user is a customer by checking the role from the setup
        String userRole = getUserRole();
        if (!"customer".equals(userRole)) {
            String errorMessage = "User is not authorized to get all products. Customer role is required.";
            AuditLogger.logError(errorMessage);
            throw new AuthorizationException(errorMessage);
        }
        // Log customer authorization success
        AuditLogger.logInfo("Customer role confirmed, proceeding with product retrieval.");

        // Execute the HTTP GET request to get all products
        Response response = getHttpRequestExecutor().executeRequest(HttpMethod.GET, ProductEndpoints.GET_ALL_PRODUCTS, null, jwtToken);

        // Validate the status code (should be 200 for successful retrieval)
        ApiValidator.validateStatusCode(response, 200);
        AuditLogger.logInfo("Successfully retrieved all products.");

        // Optionally, validate the response body (checking that the products' data exists)
        response.then().body("data", notNullValue());
        response.then().body("data.size()", greaterThan(0));  // Assuming there are products available

        // Optionally, validate the response against a JSON schema for structure
        ApiValidator.validateSchema(response, "get_all_products_response_schema.json");
        AuditLogger.logInfo("Response validated successfully against JSON schema.");
    }

    // Negative Scenario: Admin should not be able to get all products
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testGetAllProducts_AdminUnauthorizedAccess() {
        // Simulate unauthorized access if the user is an admin
        String userRole = getUserRole();
        if ("admin".equals(userRole)) {
            String errorMessage = "Admin role is not authorized to get all products. Only customers can view all products.";
            AuditLogger.logError(errorMessage);

            // Execute the HTTP GET request and expect unauthorized response (403 Forbidden)
            Response response = getHttpRequestExecutor().executeRequest(HttpMethod.GET, ProductEndpoints.GET_ALL_PRODUCTS, null, jwtToken);

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);
            AuditLogger.logInfo("Admin attempted to access products and was blocked with 403 Forbidden.");

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only customers can view all products");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");
            AuditLogger.logInfo("Unauthorized error response validated.");
        }
    }
}

