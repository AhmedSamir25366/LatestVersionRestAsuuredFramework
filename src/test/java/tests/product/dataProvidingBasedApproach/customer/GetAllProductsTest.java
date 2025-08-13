package tests.product.dataProvidingBasedApproach.customer;
import auditlogging.AuditLogger;
import exceptions.JwtTokenException;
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
import static org.hamcrest.Matchers.*;



public class GetAllProductsTest extends TestBase {

    // Common instance variables
    private String jwtToken;
    private String userRole;

    @BeforeClass
    public void setUp() throws JwtTokenException {
        // Ensure the JWT token is available for API calls
        jwtToken = getJwtToken();
        if (jwtToken == null || jwtToken.isEmpty()) {
            AuditLogger.logError("JWT token is not available. Ensure the login test is run first.");
            throw new JwtTokenException("JWT token is not available. Ensure the login test is run first.");
        }
        AuditLogger.logInfo("JWT token retrieved successfully.");

        // Ensure the user role is available for API authorization checks
        userRole = getUserRole();
        if (userRole == null || userRole.isEmpty()) {
            userRole = security.SecurityManager.getInstance().getUserRole();
        }
        AuditLogger.logInfo("User role retrieved successfully.");
    }

    // Positive Scenario: Customer should be able to get all products
    @Test(dataProvider = "createProductData", dataProviderClass = ProductDataProvider.class, retryAnalyzer = RetryAnalyzer.class)
    public void testGetAllProducts_CustomerAuthorization_Success(Product product) throws Exception {
        // Ensure the user is a customer by checking the role
        if (!"customer".equals(userRole)) {
            AuditLogger.logError("User is not authorized to access products. Customer role is required.");
            throw new AuthorizationException("User is not authorized to access products. Customer role is required.");
        }

        AuditLogger.logInfo("Customer role confirmed. Proceeding to retrieve all products.");

        // Execute the HTTP GET request to retrieve all products
        Response response = getHttpRequestExecutor().executeRequest(HttpMethod.GET, ProductEndpoints.GET_ALL_PRODUCTS, null, jwtToken);

        // Validate the status code (should be 200 for successful retrieval)
        ApiValidator.validateStatusCode(response, 200);
        AuditLogger.logInfo("Status code 200 validated. Products retrieved successfully.");

        // Validate the content type (should be JSON)
        ApiValidator.validateContentType(response, "application/json");
        AuditLogger.logInfo("Content type validated as 'application/json'.");

        // Validate the response body - ensure that it's an array of products (or at least contains some products)
        response.then().body("data", not(empty())); // Ensure that 'data' is not empty
        AuditLogger.logInfo("Response body validated. Data is not empty.");

        // Optionally, you can validate that the response contains expected fields for a product
        response.then().body("data[0].productName", notNullValue());
        response.then().body("data[0].productDescription", notNullValue());
        response.then().body("data[0].price", notNullValue());
        response.then().body("data[0].quantity", notNullValue());
        response.then().body("data[0].category", notNullValue());
        response.then().body("data[0].sku", notNullValue());
        AuditLogger.logInfo("Response body validated with expected product fields.");

        // Optionally, validate the response against a JSON schema for structure (optional but recommended)
        ApiValidator.validateSchema(response, "get_all_products_response_schema.json");
        AuditLogger.logInfo("Response schema validated against 'get_all_products_response_schema.json'.");
    }

    // Negative Scenario: Non-Customer should not be able to get all products
    @Test(dataProvider = "createProductData", dataProviderClass = ProductDataProvider.class, retryAnalyzer = RetryAnalyzer.class)
    public void testGetAllProducts_UnauthorizedAccess(Product product) throws Exception {
        // Simulate unauthorized access if the user is not a customer
        if (!"customer".equals(userRole)) {
            AuditLogger.logInfo("User is not a customer. Simulating unauthorized access for getting products.");

            // Execute the HTTP GET request to retrieve all products and expect unauthorized response (403 Forbidden)
            Response response = getHttpRequestExecutor().executeRequest(HttpMethod.GET, ProductEndpoints.GET_ALL_PRODUCTS, null, jwtToken);

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);
            AuditLogger.logInfo("Unauthorized response received. Status code 403 validated.");

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only customers can access the products");
            AuditLogger.logInfo("Error message validated: Unauthorized: Only customers can access the products.");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");
            AuditLogger.logInfo("Error response schema validated against 'unauthorized_error_response_schema.json'.");
        }
    }
}
