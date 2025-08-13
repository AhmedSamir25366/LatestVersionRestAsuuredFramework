package tests.order.customer;
import auditlogging.AuditLogger;
import base.TestBase;
import endpoints.order.OrderEndpoints;
import enums.HttpMethod;
import enums.OrderStatus;
import enums.PaymentMethod;
import exceptions.AuthorizationException;
import exceptions.DtoConversionFailureException;
import exceptions.JwtTokenException;
import io.restassured.response.Response;
import mapper.JsonConverter;
import models.dtos.OrderDto;
import models.dtos.OrderItemDto;
import org.junit.Before;
import org.testng.annotations.Test;
import retry.RetryAnalyzer;
import validations.ApiValidator;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.testng.AssertJUnit.assertFalse;



public class CreateOrderTest extends TestBase {

    private String jsonRequestBody;  // To hold the request body in JSON format
    private OrderDto orderDto;       // To hold the order details
    public static String createdOrderId; // Store the created orderId globally for later use
    private String userId;  // User ID dynamically fetched

    @Before
    public void setUp() throws JwtTokenException, DtoConversionFailureException {
        AuditLogger.logInfo("Setting up CreateOrderTest...");

        // Ensure JWT token is available and not empty
        String jwtToken = getJwtToken();  // Fetch JWT token dynamically
        if (jwtToken == null || jwtToken.isEmpty()) {
            AuditLogger.logError("JWT token is not available. Ensure the login test is run first.");
            throw new JwtTokenException("JWT token is not available. Ensure the login test is run first.");
        }
        AuditLogger.logInfo("JWT token is available.");

        // Dynamically fetch the user role and userId
        String userRole = getUserRole();  // Dynamically fetch user role
        userId = getUserId();  // Dynamically fetch user ID

        // Ensure the user is a customer before proceeding
        if (!"customer".equals(userRole)) {
            AuditLogger.logError("User is not authorized to create an order. Customer role is required.");
            throw new AuthorizationException("User is not authorized to create an order. Customer role is required.");
        }
        AuditLogger.logInfo("User is a customer with ID: " + userId);

        // Initialize the OrderDto with sample data
        OrderItemDto item1 = new OrderItemDto("productId123", 2, 199.99, "Gaming Laptop", "http://example.com/laptop.jpg");
        OrderItemDto item2 = new OrderItemDto("productId456", 1, 299.99, "Smartphone", "http://example.com/phone.jpg");

        List<OrderItemDto> items = Arrays.asList(item1, item2);

        orderDto = new OrderDto(
                this.userId,                          // User ID (dynamically fetched)
                items,                                // Items in the order
                PaymentMethod.CREDIT_CARD,            // Payment method
                "1234 Elm Street, Springfield, IL",   // Shipping address
                OrderStatus.PENDING,                  // Order status
                699.97,                               // Total amount
                LocalDateTime.now()                   // Order date
        );

        // Convert OrderDto to JSON using JsonConverter
        try {
            jsonRequestBody = JsonConverter.fromDtoToJson(orderDto);
        } catch (JsonConverter.JsonConverterException e) {
            AuditLogger.logError("Error converting OrderDto to JSON: " + e.getMessage());
            throw new DtoConversionFailureException("Error converting OrderDto to JSON", e);
        }
        AuditLogger.logInfo("Order DTO converted to JSON successfully.");
    }

    // Positive Scenario: Customer should be able to create an order
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testCreateOrder_Customer_Success() {
        AuditLogger.logInfo("Executing testCreateOrder_Customer_Success...");

        // Ensure the user is a customer by checking the role from the setup
        String userRole = getUserRole();
        if (!"customer".equals(userRole)) {
            AuditLogger.logError("User is not authorized to create an order. Customer role is required.");
            throw new AuthorizationException("User is not authorized to create an order. Customer role is required.");
        }

        // Execute the HTTP POST request to create the order
        String jwtToken = getJwtToken();  // Fetch JWT token dynamically
        Response response = getHttpRequestExecutor().executeRequest(HttpMethod.POST, OrderEndpoints.CREATE_ORDER, jsonRequestBody, jwtToken);

        // Validate the status code (should be 201 for successful creation)
        ApiValidator.validateStatusCode(response, 201);

        // Extract the orderId from the response and store it for later use
        createdOrderId = response.jsonPath().getString("data.orderId");  // Assuming the orderId is in "data.orderId"

        // Validate that the orderId is extracted correctly
        assertNotNull("Order ID should not be null", createdOrderId);
        assertFalse("Order ID should not be empty", createdOrderId.isEmpty());

        // Validate the content type (should be JSON)
        ApiValidator.validateContentType(response, "application/json");

        // Validate the response body using matchers
        response.then().body("data.userId", equalTo(userId));  // Ensure userId is correct
        response.then().body("data.paymentMethod", equalTo(PaymentMethod.CREDIT_CARD.toString()));  // Ensure payment method is correct
        response.then().body("data.orderStatus", equalTo(OrderStatus.PENDING.toString()));  // Ensure order status is correct
        response.then().body("data.items.size()", equalTo(2));  // Ensure the correct number of items
        response.then().body("data.totalAmount", equalTo(699.97));  // Ensure the total amount is correct

        // Ensure the response contains specific fields (e.g., "data.orderId" should be present)
        response.then().body("data.orderId", notNullValue());

        // Optionally, validate the response against a JSON schema for structure
        ApiValidator.validateSchema(response, "create_order_response_schema.json");

        // Log or store the orderId for future use (e.g., in the UpdateOrderTest or DeleteOrderTest)
        AuditLogger.logInfo("Created Order ID: " + createdOrderId);
    }

    // Negative Scenario: Unauthorized user trying to create an order
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testCreateOrder_UnauthorizedUser() {
        AuditLogger.logInfo("Executing testCreateOrder_UnauthorizedUser...");

        // Simulate an unauthorized user (e.g., non-customer role)
        String userRole = getUserRole();
        if ("admin".equals(userRole)) {
            // Execute the HTTP POST request to create the order and expect unauthorized response (403 Forbidden)
            String jwtToken = getJwtToken();  // Fetch JWT token dynamically
            Response response = getHttpRequestExecutor().executeRequest(HttpMethod.POST, OrderEndpoints.CREATE_ORDER, jsonRequestBody, jwtToken);

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only customers can create orders.");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");

            AuditLogger.logInfo("testCreateOrder_UnauthorizedUser completed successfully.");
        }
    }

    // Negative Scenario: Missing or invalid JWT token
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testCreateOrder_MissingToken() {
        AuditLogger.logInfo("Executing testCreateOrder_MissingToken...");

        // Simulate missing or invalid JWT token
        String invalidToken = "";

        // Execute the HTTP POST request with an invalid token and expect unauthorized response (401 Unauthorized)
        Response response = getHttpRequestExecutor().executeRequest(HttpMethod.POST, OrderEndpoints.CREATE_ORDER, jsonRequestBody, invalidToken);

        // Validate the status code (should be 401 Unauthorized)
        ApiValidator.validateStatusCode(response, 401);

        // Validate the error message indicating unauthorized access
        ApiValidator.validateErrorMessage(response, "Unauthorized: Invalid or missing token.");

        // Optionally, validate the error response against a JSON schema
        ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");

        AuditLogger.logInfo("testCreateOrder_MissingToken completed successfully.");
    }
}
