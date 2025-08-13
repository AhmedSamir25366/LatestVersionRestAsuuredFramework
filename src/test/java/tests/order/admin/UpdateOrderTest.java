package tests.order.admin;
import auditlogging.AuditLogger;
import base.TestBase;
import endpoints.order.OrderEndpoints;
import enums.HttpMethod;
import enums.OrderStatus;
import enums.PaymentMethod;
import exceptions.AuthorizationException;
import exceptions.DtoConversionFailureException;
import exceptions.JwtTokenException;
import exceptions.ResourceNotFoundException;
import io.restassured.response.Response;
import mapper.JsonConverter;
import models.dtos.OrderDto;
import models.dtos.OrderItemDto;
import org.junit.Before;
import org.testng.annotations.Test;
import retry.RetryAnalyzer;
import tests.order.customer.CreateOrderTest;
import validations.ApiValidator;
import java.time.LocalDateTime;
import java.util.Arrays;
import static org.hamcrest.Matchers.equalTo;




public class UpdateOrderTest extends TestBase {

    private String jsonRequestBody;  // To hold the request body in JSON format
    private OrderDto updatedOrderDto; // To hold the updated order details

    private String orderIdToUpdate;  // Use the dynamically captured orderId
    private String orderOwner;       // User owner fetched from TestBase

    @Before
    public void setUp() throws JwtTokenException, DtoConversionFailureException {
        AuditLogger.logInfo("Setting up UpdateOrderTest...");

        // Ensure JWT token is available and not empty
        String jwtToken = getJwtToken();
        if (jwtToken == null || jwtToken.isEmpty()) {
            AuditLogger.logError("JWT token is not available. Ensure the login test is run first.");
            throw new JwtTokenException("JWT token is not available. Ensure the login test is run first.");
        }
        AuditLogger.logInfo("JWT token is available.");

        // Dynamically get the created orderId from CreateOrderTest
        orderIdToUpdate = CreateOrderTest.createdOrderId;  // Assuming the orderId is set by CreateOrderTest
        if (orderIdToUpdate == null || orderIdToUpdate.isEmpty()) {
            AuditLogger.logError("Order ID not found. Ensure the CreateOrderTest has been executed successfully.");
            throw new ResourceNotFoundException("Order ID not found. Ensure the CreateOrderTest has been executed successfully.");
        }
        AuditLogger.logInfo("Order ID to update: " + orderIdToUpdate);

        // Use the userId from TestBase (it is already available)
        String userId = getUserId();
        orderOwner = userId;  // userId is set in TestBase (inherited)

        // Ensure the user is either the owner of the order or an admin
        String userRole = getUserRole();  // Get the user role
        if (!"admin".equals(userRole) && !orderOwner.equals(userId)) {
            AuditLogger.logError("User is not authorized to update the order. Admin or order owner role is required.");
            throw new AuthorizationException("User is not authorized to update the order. Admin or order owner role is required.");
        }
        AuditLogger.logInfo("User authorized to update the order. Proceeding with order update.");

        // Initialize the updated OrderDto with new details
        updatedOrderDto = new OrderDto(
                userId,  // User ID (the owner or admin)
                Arrays.asList(
                        new OrderItemDto("productId789", 3, 149.99, "Wireless Mouse", "http://example.com/mouse.jpg"),
                        new OrderItemDto("productId101", 1, 399.99, "Monitor", "http://example.com/monitor.jpg")
                ),
                PaymentMethod.PAYPAL,                 // New Payment method
                "4567 Oak Street, Springfield, IL",   // New Shipping address
                OrderStatus.SHIPPED,                  // New Order status
                899.96,                               // New Total amount
                LocalDateTime.now()                   // Order date
        );

        // Convert the updated OrderDto to JSON
        try {
            jsonRequestBody = JsonConverter.fromDtoToJson(updatedOrderDto);
            AuditLogger.logInfo("Converted OrderDto to JSON.");
        } catch (JsonConverter.JsonConverterException e) {
            AuditLogger.logError("Error converting updated OrderDto to JSON", e);
            throw new DtoConversionFailureException("Error converting updated OrderDto to JSON", e);
        }
    }

    // Positive Scenario: Admin or Order Owner should be able to update an order
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testUpdateOrder_AdminOrOwner_Success() {
        AuditLogger.logInfo("Executing testUpdateOrder_AdminOrOwner_Success...");

        // Ensure the user is authorized to update the order (either admin or order owner)
        String userRole = getUserRole();
        String userId = getUserId();  // Fetch userId dynamically
        if (!"admin".equals(userRole) && !orderOwner.equals(userId)) {
            AuditLogger.logError("User is not authorized to update the order. Admin or order owner role is required.");
            throw new AuthorizationException("User is not authorized to update the order. Admin or order owner role is required.");
        }
        AuditLogger.logInfo("User is authorized to update the order.");

        // Execute the HTTP PUT request to update the order
        String jwtToken = getJwtToken();  // Fetch JWT token dynamically
        Response response = getHttpRequestExecutor().executeRequest(HttpMethod.PUT, OrderEndpoints.UPDATE_ORDER + "/" + orderIdToUpdate, jsonRequestBody, jwtToken);

        // Validate the status code (should be 200 for successful update)
        ApiValidator.validateStatusCode(response, 200);

        // Validate the content type (should be JSON)
        ApiValidator.validateContentType(response, "application/json");

        // Ensure the response contains the updated order details
        response.then().body("data.orderId", equalTo(orderIdToUpdate));  // Ensure correct orderId
        response.then().body("data.paymentMethod", equalTo(PaymentMethod.PAYPAL.toString()));  // Ensure payment method is updated
        response.then().body("data.orderStatus", equalTo(OrderStatus.SHIPPED.toString()));  // Ensure order status is updated
        response.then().body("data.shippingAddress", equalTo("4567 Oak Street, Springfield, IL"));  // Ensure shipping address is updated
        response.then().body("data.totalAmount", equalTo(899.96));  // Ensure total amount is updated

        // Validate the response body contains the updated order items
        response.then().body("data.items[0].productId", equalTo("productId789"));  // Ensure product ID is correct
        response.then().body("data.items[0].quantity", equalTo(3));  // Ensure quantity is correct
        response.then().body("data.items[1].productId", equalTo("productId101"));  // Ensure second product ID is correct

        // Optionally, validate the response schema
        ApiValidator.validateSchema(response, "update_order_response_schema.json");

        AuditLogger.logInfo("testUpdateOrder_AdminOrOwner_Success completed successfully.");
    }

    // Negative Scenario: Customer or Unauthorized user should NOT be able to update the order
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testUpdateOrder_CustomerUnauthorized() {
        AuditLogger.logInfo("Executing testUpdateOrder_CustomerUnauthorized...");

        // Simulate unauthorized access if the user is a customer
        String userRole = getUserRole();
        if ("customer".equals(userRole)) {
            // Execute the HTTP PUT request to update the order and expect unauthorized response (403 Forbidden)
            String jwtToken = getJwtToken();  // Fetch JWT token dynamically
            Response response = getHttpRequestExecutor().executeRequest(HttpMethod.PUT, OrderEndpoints.UPDATE_ORDER + "/" + orderIdToUpdate, jsonRequestBody, jwtToken);

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only admin or order owner can update the order");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");

            AuditLogger.logInfo("testUpdateOrder_CustomerUnauthorized completed successfully.");
        }
    }

    // Negative Scenario: Admin cannot update an order they don't own (if applicable)
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testUpdateOrder_AdminUnauthorized() {
        AuditLogger.logInfo("Executing testUpdateOrder_AdminUnauthorized...");

        // Simulate case where an admin tries to update an order they don't own
        String userRole = getUserRole();
        if ("admin".equals(userRole)) {
            // Execute the HTTP PUT request to update an order and expect forbidden response (403 Forbidden)
            String jwtToken = getJwtToken();  // Fetch JWT token dynamically
            Response response = getHttpRequestExecutor().executeRequest(HttpMethod.PUT, OrderEndpoints.UPDATE_ORDER + "/orderId999", jsonRequestBody, jwtToken);

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);

            // Validate the error message
            ApiValidator.validateErrorMessage(response, "Forbidden: Admin cannot update an order they don't own");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "forbidden_error_response_schema.json");

            AuditLogger.logInfo("testUpdateOrder_AdminUnauthorized completed successfully.");
        }
    }
}
