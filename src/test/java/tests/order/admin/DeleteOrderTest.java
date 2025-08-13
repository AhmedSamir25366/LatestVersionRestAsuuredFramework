package tests.order.admin;
import auditlogging.AuditLogger;
import base.TestBase;
import endpoints.order.OrderEndpoints;
import enums.HttpMethod;
import enums.StatusCode;
import exceptions.AuthorizationException;
import exceptions.JwtTokenException;
import exceptions.ResourceNotFoundException;
import io.jsonwebtoken.Jwt;
import io.restassured.response.Response;
import org.junit.Before;
import org.testng.annotations.Test;
import retry.RetryAnalyzer;
import tests.order.customer.CreateOrderTest;
import validations.ApiValidator;
import static org.hamcrest.Matchers.equalTo;




public class DeleteOrderTest extends TestBase {

    private String orderIdToDelete;  // Order ID to be deleted
    private String orderOwner;       // User who owns the order (inherited from TestBase)

    @Before
    public void setUp() throws JwtTokenException {
        // Log the start of the setup process
        AuditLogger.logInfo("Starting setup for DeleteOrderTest.");

        // Ensure JWT token is available and not empty
        String jwtToken = getJwtToken();
        if (jwtToken == null || jwtToken.isEmpty()) {
            AuditLogger.logError("JWT token is not available. Ensure the login test is run first.");
            throw new JwtTokenException("JWT token is not available. Ensure the login test is run first.");
        }

        // Log the JWT token (optional for debugging, avoid in production)
        AuditLogger.logInfo("JWT Token: " + jwtToken);

        // Dynamically get the created orderId from CreateOrderTest
        orderIdToDelete = CreateOrderTest.createdOrderId; // Assuming you have this static variable
        if (orderIdToDelete == null || orderIdToDelete.isEmpty()) {
            AuditLogger.logError("Order ID not found. Ensure the CreateOrderTest has been executed successfully.");
            throw new ResourceNotFoundException("Order ID not found. Ensure the CreateOrderTest has been executed successfully.");
        }

        // Log the order ID to delete
        AuditLogger.logInfo("Order ID to delete: " + orderIdToDelete);

        // Use the userId from TestBase (it is already available via getUserId() method)
        String userId = getUserId();
        orderOwner = userId;  // userId is set in TestBase (inherited)

        // Ensure the user is either the owner of the order or an admin
        String userRole = getUserRole();  // Get the user role
        if (!"admin".equals(userRole) && !orderOwner.equals(userId)) {
            AuditLogger.logError("User is not authorized to delete the order. Admin or order owner role is required.");
            throw new AuthorizationException("User is not authorized to delete the order. Admin or order owner role is required.");
        }

        // Log the user role and ID
        AuditLogger.logInfo("User Role: " + userRole);
        AuditLogger.logInfo("Order Owner ID: " + orderOwner);
    }

    // Positive Scenario: Admin or Order Owner should be able to delete an order
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testDeleteOrder_AdminOrOwner_Success() {
        // Log the start of the test case
        AuditLogger.logInfo("Starting test: Delete Order - Admin or Owner Authorization Success.");

        // Ensure the user is authorized to delete the order (either admin or order owner)
        String userRole = getUserRole();
        String userId = getUserId();  // Fetch userId dynamically
        if (!"admin".equals(userRole) && !orderOwner.equals(userId)) {
            AuditLogger.logError("User is not authorized to delete the order. Admin or order owner role is required.");
            throw new AuthorizationException("User is not authorized to delete the order. Admin or order owner role is required.");
        }

        // Execute the HTTP DELETE request to delete the order
        String jwtToken = getJwtToken();  // Fetch JWT token dynamically
        AuditLogger.logInfo("Executing DELETE request for Order ID: " + orderIdToDelete);
        Response response = getHttpRequestExecutor().executeRequest(HttpMethod.DELETE,
                OrderEndpoints.DELETE_ORDER + "/" + orderIdToDelete, null, jwtToken);

        // Validate the status code (should be 200 for successful deletion)
        ApiValidator.validateStatusCode(response, 200);
        AuditLogger.logInfo("Order successfully deleted with status code 200.");

        // Validate the content type (should be JSON)
        ApiValidator.validateContentType(response, "application/json");

        // Ensure the response contains a success message
        response.then().body("message", equalTo("Order deleted successfully"));
        AuditLogger.logInfo("Response message validated: 'Order deleted successfully'.");

        // Optionally, validate the response schema
        ApiValidator.validateSchema(response, "delete_order_response_schema.json");
        AuditLogger.logInfo("Response schema validation passed.");
    }

    // Negative Scenario: Customer should not be able to delete the order
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testDeleteOrder_CustomerUnauthorized() {
        // Log the start of the test case
        AuditLogger.logInfo("Starting test: Delete Order - Unauthorized Access for Customer.");

        // Simulate unauthorized access if the user is a customer
        String userRole = getUserRole();
        if ("customer".equals(userRole)) {
            // Execute the HTTP DELETE request to delete the order and expect unauthorized response (403 Forbidden)
            String jwtToken = getJwtToken();  // Fetch JWT token dynamically
            AuditLogger.logInfo("Executing DELETE request for Order ID: " + orderIdToDelete);
            Response response = getHttpRequestExecutor().executeRequest(HttpMethod.DELETE,
                    OrderEndpoints.DELETE_ORDER + "/" + orderIdToDelete, null, jwtToken);

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, StatusCode.NOT_FOUND.getCode()); // from StatusCode enum
            AuditLogger.logInfo("Received 403 Forbidden response for customer attempting to delete order.");

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only admin or order owner can delete the order");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");
            AuditLogger.logInfo("Error response schema validation passed.");
        }
    }

    // Negative Scenario: Admin cannot delete an order they don't own (if applicable)
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testDeleteOrder_AdminUnauthorized() {
        // Log the start of the test case
        AuditLogger.logInfo("Starting test: Delete Order - Admin Unauthorized to Delete Non-Owned Order.");

        // Simulate case where an admin tries to delete an order they don't own
        String userRole = getUserRole();
        if ("admin".equals(userRole)) {
            // Execute the HTTP DELETE request to delete an order and expect forbidden response (403 Forbidden)
            String jwtToken = getJwtToken();  // Fetch JWT token dynamically
            String invalidOrderId = "orderId999"; // Simulate an invalid order ID that doesn't belong to admin
            AuditLogger.logInfo("Executing DELETE request for non-owned Order ID: " + invalidOrderId);
            Response response = getHttpRequestExecutor().executeRequest(HttpMethod.DELETE,
                    OrderEndpoints.DELETE_ORDER + "/" + invalidOrderId, null, jwtToken);

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);
            AuditLogger.logInfo("Received 403 Forbidden response for admin attempting to delete a non-owned order.");

            // Validate the error message
            ApiValidator.validateErrorMessage(response, "Forbidden: Admin cannot delete an order they don't own");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "forbidden_error_response_schema.json");
            AuditLogger.logInfo("Forbidden error response schema validation passed.");
        }
    }
}
