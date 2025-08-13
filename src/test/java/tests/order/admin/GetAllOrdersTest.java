package tests.order.admin;
import auditlogging.AuditLogger;
import base.TestBase;
import endpoints.order.OrderEndpoints;
import enums.ContentType;
import enums.HttpMethod;
import exceptions.AuthorizationException;
import exceptions.JwtTokenException;
import io.restassured.response.Response;
import org.junit.Before;
import org.testng.annotations.Test;
import retry.RetryAnalyzer;
import validations.ApiValidator;
import static org.hamcrest.Matchers.*;


public class GetAllOrdersTest extends TestBase {

    private String jwtToken;
    private String userRole;

    @Before
    public void setUp() throws JwtTokenException {
        // Log the start of the setup process
        AuditLogger.logInfo("Starting setup for GetAllOrdersTest.");

        // Ensure JWT token is available and not empty
        jwtToken = getJwtToken();
        if (jwtToken == null || jwtToken.isEmpty()) {
            AuditLogger.logError("JWT token is not available. Ensure the login test is run first.");
            throw new JwtTokenException("JWT token is not available. Ensure the login test is run first.");
        }

        // Log the JWT token (optional for debugging, avoid in production)
        AuditLogger.logInfo("JWT Token: " + jwtToken);

        // Dynamically get the user role
        userRole = getUserRole();

        // Log the user role
        AuditLogger.logInfo("User Role: " + userRole);

        // Ensure the user is an admin before proceeding
        if (!"admin".equals(userRole)) {
            AuditLogger.logError("User is not authorized to view all orders. Admin role is required.");
            throw new AuthorizationException("User is not authorized to view all orders. Admin role is required.");
        }
    }

    // Positive Scenario: Admin should be able to get all orders
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testGetAllOrders_AdminAuthorization_Success() {
        // Log the start of the test case
        AuditLogger.logInfo("Starting test: Get All Orders - Admin Authorization Success.");

        // Ensure the user is an admin by checking the role dynamically
        if (!"admin".equals(userRole)) {
            AuditLogger.logError("User is not authorized to view all orders. Admin role is required.");
            throw new AuthorizationException("User is not authorized to view all orders. Admin role is required.");
        }

        // Execute the HTTP GET request to get all orders
        AuditLogger.logInfo("Executing GET request for all orders.");
        Response response = getHttpRequestExecutor().executeRequest(HttpMethod.GET, OrderEndpoints.GET_ALL_ORDERS, null, jwtToken);

        // Validate the status code (should be 200 for successful retrieval)
        ApiValidator.validateStatusCode(response, 200);
        AuditLogger.logInfo("Received status code 200 for GET all orders request.");

        // Validate the content type (should be JSON)
        ApiValidator.validateContentType(response, ContentType.JSON.getContentType());

        // Ensure that the response contains orders data
        response.then().body("data", not(empty()));  // Ensure the response body is not empty
        AuditLogger.logInfo("Response contains orders data.");

        // Optionally, validate the structure of the response body, such as orderId and other order details
        response.then().body("data[0].orderId", notNullValue());
        response.then().body("data[0].orderDate", notNullValue());
        response.then().body("data[0].orderStatus", notNullValue());
        AuditLogger.logInfo("Validated the structure of the first order in the response.");

        // Validate the response schema (optional, but recommended)
        ApiValidator.validateSchema(response, "get_all_orders_response_schema.json");
        AuditLogger.logInfo("Response schema validation passed.");
    }


    // Negative Scenario: Customer should NOT be able to get all orders
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testGetAllOrders_CustomerUnauthorized() {
        // Log the start of the test case
        AuditLogger.logInfo("Starting test: Get All Orders - Unauthorized Access for Customer.");

        // Simulate unauthorized access if the user is a customer
        if ("customer".equals(userRole)) {
            // Execute the HTTP GET request and expect unauthorized response (403 Forbidden)
            AuditLogger.logInfo("Executing GET request for all orders by customer.");
            Response response = getHttpRequestExecutor().executeRequest(HttpMethod.GET, OrderEndpoints.GET_ALL_ORDERS, null, jwtToken);

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);
            AuditLogger.logInfo("Received 403 Forbidden response for customer attempting to view all orders.");

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only admin can view all orders");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");
            AuditLogger.logInfo("Unauthorized error response schema validation passed.");
        }
    }


}
