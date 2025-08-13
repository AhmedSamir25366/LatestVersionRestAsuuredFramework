package tests.order.both;
import auditlogging.AuditLogger;
import base.TestBase;
import endpoints.order.OrderEndpoints;
import enums.HttpMethod;
import exceptions.AuthorizationException;
import exceptions.JwtTokenException;
import exceptions.ResourceNotFoundException;
import io.restassured.response.Response;
import org.junit.Before;
import org.testng.annotations.Test;
import retry.RetryAnalyzer;
import tests.order.customer.CreateOrderTest;
import validations.ApiValidator;



import static org.hamcrest.Matchers.equalTo;

public class GetOrderByIdTest extends TestBase {

    private String orderIdToView;  // The order ID to fetch details for
    private String jwtToken;  // JWT token dynamically fetched
    private String userRole;  // User role dynamically fetched
    private String userId;  // User ID dynamically fetched

    @Before
    public void setUp() throws JwtTokenException {
        AuditLogger.logInfo("Setting up GetOrderByIdTest...");

        // Ensure JWT token is available and not empty
        jwtToken = getJwtToken();  // Dynamically fetch the JWT token
        if (jwtToken == null || jwtToken.isEmpty()) {
            AuditLogger.logError("JWT token is not available. Ensure the login test is run first.");
            throw new JwtTokenException("JWT token is not available. Ensure the login test is run first.");
        }
        AuditLogger.logInfo("JWT token is available.");

        // Dynamically get the created orderId from CreateOrderTest
        orderIdToView = CreateOrderTest.createdOrderId;  // Assuming CreateOrderTest created the order
        if (orderIdToView == null || orderIdToView.isEmpty()) {
            AuditLogger.logError("Order ID not found. Ensure the CreateOrderTest has been executed successfully.");
            throw new ResourceNotFoundException("Order ID not found. Ensure the CreateOrderTest has been executed successfully.");
        }
        AuditLogger.logInfo("Order ID to view: " + orderIdToView);

        // Dynamically fetch the user role and userId
        userRole = getUserRole();  // Dynamically fetch user role
        userId = getUserId();  // Dynamically fetch user ID
        AuditLogger.logInfo("User role: " + userRole + ", User ID: " + userId);

        // Ensure the user is either admin or customer
        if (!"admin".equals(userRole) && !"customer".equals(userRole)) {
            AuditLogger.logError("User is not authorized to view orders. Admin or customer role is required.");
            throw new AuthorizationException("User is not authorized to view orders. Admin or customer role is required.");
        }
        AuditLogger.logInfo("User is authorized to view orders.");
    }

    // Positive Scenario: Admin should be able to view any order
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testGetOrderById_Admin_Success() {
        AuditLogger.logInfo("Executing testGetOrderById_Admin_Success...");

        // Ensure the user is an admin
        if ("admin".equals(userRole)) {
            // Execute the HTTP GET request to fetch the order by ID
            Response response = getHttpRequestExecutor().executeRequest(
                    HttpMethod.GET,
                    OrderEndpoints.GET_ORDER_BY_ID + "/" + orderIdToView,
                    null,  // No request body for GET request
                    jwtToken
            );

            // Validate the status code (should be 200 for successful retrieval)
            ApiValidator.validateStatusCode(response, 200);

            // Validate the content type (should be JSON)
            ApiValidator.validateContentType(response, "application/json");

            // Validate the response contains the correct order details
            response.then().body("data.orderId", equalTo(orderIdToView));  // Ensure correct order ID
            response.then().body("data.userId", equalTo(userId));  // Ensure the order belongs to the correct user

            // Optionally, validate the response schema
            ApiValidator.validateSchema(response, "get_order_by_id_response_schema.json");

            AuditLogger.logInfo("testGetOrderById_Admin_Success completed successfully.");
        }
    }

    // Positive Scenario: Customer should be able to view their own order
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testGetOrderById_Customer_Success() {
        AuditLogger.logInfo("Executing testGetOrderById_Customer_Success...");

        // Ensure the user is a customer
        if ("customer".equals(userRole)) {
            // Execute the HTTP GET request to fetch the order by ID
            Response response = getHttpRequestExecutor().executeRequest(
                    HttpMethod.GET,
                    OrderEndpoints.GET_ORDER_BY_ID + "/" + orderIdToView,
                    null,  // No request body for GET request
                    jwtToken
            );

            // Validate the status code (should be 200 for successful retrieval)
            ApiValidator.validateStatusCode(response, 200);

            // Validate the content type (should be JSON)
            ApiValidator.validateContentType(response, "application/json");

            // Validate the response contains the correct order details
            response.then().body("data.orderId", equalTo(orderIdToView));  // Ensure correct order ID
            response.then().body("data.userId", equalTo(userId));  // Ensure the order belongs to the correct user

            // Optionally, validate the response schema
            ApiValidator.validateSchema(response, "get_order_by_id_response_schema.json");

            AuditLogger.logInfo("testGetOrderById_Customer_Success completed successfully.");
        }
    }

    // Negative Scenario: Customer should not be able to view someone else's order
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testGetOrderById_Customer_Unauthorized() {
        AuditLogger.logInfo("Executing testGetOrderById_Customer_Unauthorized...");

        // If the current user is a customer but tries to view another customer's order
        if ("customer".equals(userRole)) {
            String unauthorizedOrderId = "orderId999";  // Simulate another customer's order ID

            // Execute the HTTP GET request to fetch the order by ID and expect unauthorized response (403 Forbidden)
            Response response = getHttpRequestExecutor().executeRequest(
                    HttpMethod.GET,
                    OrderEndpoints.GET_ORDER_BY_ID + "/" + unauthorizedOrderId,
                    null,  // No request body for GET request
                    jwtToken
            );

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: You can only view your own orders.");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");

            AuditLogger.logInfo("testGetOrderById_Customer_Unauthorized completed successfully.");
        }
    }

    // Negative Scenario: Admin should not be able to view an order if business rules prevent it
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testGetOrderById_Admin_Unauthorized() {
        AuditLogger.logInfo("Executing testGetOrderById_Admin_Unauthorized...");

        // If the admin tries to view an order with business restrictions (e.g., order is canceled or expired)
        if ("admin".equals(userRole)) {
            String restrictedOrderId = "orderIdRestricted";  // Simulate a restricted order ID

            // Execute the HTTP GET request to fetch the order by ID and expect forbidden response (403 Forbidden)
            Response response = getHttpRequestExecutor().executeRequest(
                    HttpMethod.GET,
                    OrderEndpoints.GET_ORDER_BY_ID + "/" + restrictedOrderId,
                    null,  // No request body for GET request
                    jwtToken
            );

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);

            // Validate the error message indicating that the order cannot be viewed
            ApiValidator.validateErrorMessage(response, "Forbidden: Order cannot be accessed due to business rules.");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "forbidden_error_response_schema.json");

            AuditLogger.logInfo("testGetOrderById_Admin_Unauthorized completed successfully.");
        }
    }
}
