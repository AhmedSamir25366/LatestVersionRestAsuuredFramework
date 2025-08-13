package tests.product.databaseIntegrationBasedApproach.customer;
import auditlogging.AuditLogger;
import dao.ProductDao;
import exceptions.JwtTokenException;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import base.TestBase;
import endpoints.product.ProductEndpoints;
import enums.HttpMethod;
import exceptions.AuthorizationException;
import validations.ApiValidator;
import static org.hamcrest.Matchers.*;



public class GetAllProductsTest extends TestBase {

    private String jwtToken;
    private String userRole;
    private static ProductDao productDao = new ProductDao();  // Declare ProductDao for DB interactions

    @BeforeClass
    public void setUp() throws Exception {
        AuditLogger.logInfo("Setting up GetAllProductsTest...");

        // Fetch JWT token from TestBase (ensure it's valid for API calls)
        jwtToken = getJwtToken();
        if (jwtToken == null || jwtToken.isEmpty()) {
            AuditLogger.logError("JWT token is not available. Ensure the login test is run first.");
            throw new JwtTokenException("JWT token is not available. Ensure the login test is run first.");
        }

        // Fetch the user role (customer, admin, etc.)
        userRole = getUserRole();

        // Optionally, you can check that the role is valid and expected
        if (userRole == null || userRole.isEmpty()) {
            AuditLogger.logError("User role is not available. Ensure the login test has run first.");
            throw new AuthorizationException("User role is not available. Ensure the login test has run first.");
        }

        AuditLogger.logInfo("Setup completed. User role: " + userRole);
    }

    // Positive Scenario: Customer should be able to get all products
    @Test
    public void testGetAllProducts_CustomerAuthorization_Success() throws Exception {
        AuditLogger.logInfo("Executing testGetAllProducts_CustomerAuthorization_Success...");

        // Ensure the user is a customer by checking the role from the setup
        if (!"customer".equals(userRole)) {
            AuditLogger.logError("User is not authorized to view products. Customer role is required.");
            throw new AuthorizationException("User is not authorized to view products. Customer role is required.");
        }

        // Log the API request execution
        AuditLogger.logInfo("Executing GET request to fetch all products.");
        Response response = getHttpRequestExecutor().executeRequest(
                HttpMethod.GET,
                ProductEndpoints.GET_ALL_PRODUCTS,
                null,
                jwtToken  // JWT token to authenticate the user
        );

        // Log response details
        AuditLogger.logInfo("Received response for GET all products request.");
        AuditLogger.logInfo("Response Status Code: " + response.getStatusCode());

        // Validate the status code (should be 200 OK)
        ApiValidator.validateStatusCode(response, 200);

        // Validate the content type (should be JSON)
        ApiValidator.validateContentType(response, "application/json");

        // Ensure that the response body contains an array of products
        response.then().body("data", notNullValue());
        response.then().body("data", hasSize(greaterThan(0)));  // Expect at least one product

        // Optionally, validate that the first product has the required fields
        response.then().body("data[0].productName", notNullValue());
        response.then().body("data[0].price", notNullValue());
        response.then().body("data[0].quantity", notNullValue());
        response.then().body("data[0].category", notNullValue());

        // Optionally, validate the response against a JSON schema for structure
        ApiValidator.validateSchema(response, "get_all_products_response_schema.json");

        AuditLogger.logInfo("Test passed. Customer successfully fetched all products.");
    }

    // Negative Scenario: Admin should not be able to get all products
    @Test
    public void testGetAllProducts_UnauthorizedAccess_Admin() throws Exception {
        AuditLogger.logInfo("Executing testGetAllProducts_UnauthorizedAccess_Admin...");

        // Ensure the user is an admin by checking the role from the setup
        if ("admin".equals(userRole)) {
            AuditLogger.logInfo("Simulating unauthorized access for admin role to fetch products.");

            // Execute the HTTP GET request to fetch all products, and expect unauthorized access (403 Forbidden)
            Response response = getHttpRequestExecutor().executeRequest(
                    HttpMethod.GET,
                    ProductEndpoints.GET_ALL_PRODUCTS,
                    null,
                    jwtToken  // Admin trying to access this endpoint
            );

            // Log response details
            AuditLogger.logInfo("Received response for admin access attempt.");
            AuditLogger.logInfo("Response Status Code: " + response.getStatusCode());

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only customers can view products");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");

            AuditLogger.logInfo("Test passed. Admin access denied successfully.");
        }
    }

    // Negative Scenario: Non-authorized users should not be able to get all products
    @Test
    public void testGetAllProducts_UnauthorizedAccess() throws Exception {
        AuditLogger.logInfo("Executing testGetAllProducts_UnauthorizedAccess...");

        // Simulate unauthorized access if the user is not a customer (e.g., admin or any other role)
        if (!"customer".equals(userRole)) {
            AuditLogger.logInfo("Simulating unauthorized access for non-customer role to fetch products.");

            // Execute the HTTP GET request to fetch all products, and expect unauthorized access (403 Forbidden)
            Response response = getHttpRequestExecutor().executeRequest(
                    HttpMethod.GET,
                    ProductEndpoints.GET_ALL_PRODUCTS,
                    null,
                    jwtToken  // Non-customer trying to access this endpoint
            );

            // Log response details
            AuditLogger.logInfo("Received response for non-customer access attempt.");
            AuditLogger.logInfo("Response Status Code: " + response.getStatusCode());

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only customers can view products");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");

            AuditLogger.logInfo("Test passed. Non-customer access denied successfully.");
        }
    }
}
