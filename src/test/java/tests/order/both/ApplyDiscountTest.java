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




public class ApplyDiscountTest extends TestBase {

    private String orderIdToApplyDiscount;  // The order ID to which discount will be applied
    private double discountAmount;  // Discount amount to be applied
    private String jwtToken;  // JWT token dynamically fetched
    private String userRole;  // User role dynamically fetched

    @Before
    public void setUp() throws JwtTokenException {
        AuditLogger.logInfo("Setting up ApplyDiscountTest...");

        // Ensure JWT token is available and not empty
        jwtToken = getJwtToken();  // Dynamically fetch the JWT token
        if (jwtToken == null || jwtToken.isEmpty()) {
            AuditLogger.logError("JWT token is not available. Ensure the login test is run first.");
            throw new JwtTokenException("JWT token is not available. Ensure the login test is run first.");
        }
        AuditLogger.logInfo("JWT token is available.");

        // Dynamically get the created orderId from CreateOrderTest
        orderIdToApplyDiscount = CreateOrderTest.createdOrderId;  // Assuming CreateOrderTest created the order
        if (orderIdToApplyDiscount == null || orderIdToApplyDiscount.isEmpty()) {
            AuditLogger.logError("Order ID not found. Ensure the CreateOrderTest has been executed successfully.");
            throw new ResourceNotFoundException("Order ID not found. Ensure the CreateOrderTest has been executed successfully.");
        }
        AuditLogger.logInfo("Order ID to apply discount: " + orderIdToApplyDiscount);

        // Set the discount amount (e.g., 10% or a fixed amount like 50.00)
        discountAmount = 50.00;  // Example discount amount
        AuditLogger.logInfo("Discount amount set to: " + discountAmount);

        // Dynamically fetch the user role
        userRole = getUserRole();  // Dynamically fetch user role
        AuditLogger.logInfo("User role fetched: " + userRole);

        // Ensure the user is a customer or admin
        if (!"admin".equals(userRole) && !"customer".equals(userRole)) {
            AuditLogger.logError("User is not authorized to apply a discount. Admin or customer role is required.");
            throw new AuthorizationException("User is not authorized to apply a discount. Admin or customer role is required.");
        }
        AuditLogger.logInfo("User authorized to apply a discount.");
    }

    // Positive Scenario: Customer should be able to apply a discount to their own order
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testApplyDiscount_Customer_Success() {
        AuditLogger.logInfo("Executing testApplyDiscount_Customer_Success...");

        // Ensure that a customer is applying discount only on their own order
        if ("customer".equals(userRole)) {
            // Execute the HTTP POST request to apply discount
            Response response = getHttpRequestExecutor().executeRequest(
                    HttpMethod.POST,
                    OrderEndpoints.APPLY_DISCOUNT + "/" + orderIdToApplyDiscount,
                    createDiscountRequestBody(discountAmount),
                    jwtToken
            );

            // Validate the status code (should be 200 for successful discount application)
            ApiValidator.validateStatusCode(response, 200);

            // Validate the content type (should be JSON)
            ApiValidator.validateContentType(response, "application/json");

            // Ensure the discount is applied and total amount is updated accordingly
            double expectedTotal = 699.97 - discountAmount;  // Assuming original total was 699.97
            response.then().body("data.totalAmount", equalTo(expectedTotal));

            // Optionally, validate the response schema
            ApiValidator.validateSchema(response, "apply_discount_response_schema.json");

            AuditLogger.logInfo("testApplyDiscount_Customer_Success completed successfully.");
        }
    }

    // Positive Scenario: Admin should be able to apply a discount to any order
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testApplyDiscount_Admin_Success() {
        AuditLogger.logInfo("Executing testApplyDiscount_Admin_Success...");

        // Ensure that an admin can apply a discount to any order
        if ("admin".equals(userRole)) {
            // Execute the HTTP POST request to apply discount
            Response response = getHttpRequestExecutor().executeRequest(
                    HttpMethod.POST,
                    OrderEndpoints.APPLY_DISCOUNT + "/" + orderIdToApplyDiscount,
                    createDiscountRequestBody(discountAmount),
                    jwtToken
            );

            // Validate the status code (should be 200 for successful discount application)
            ApiValidator.validateStatusCode(response, 200);

            // Validate the content type (should be JSON)
            ApiValidator.validateContentType(response, "application/json");

            // Ensure the discount is applied and total amount is updated accordingly
            double expectedTotal = 699.97 - discountAmount;  // Assuming original total was 699.97
            response.then().body("data.totalAmount", equalTo(expectedTotal));

            // Optionally, validate the response schema
            ApiValidator.validateSchema(response, "apply_discount_response_schema.json");

            AuditLogger.logInfo("testApplyDiscount_Admin_Success completed successfully.");
        }
    }

    // Negative Scenario: Customer should not be able to apply a discount to someone else's order
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testApplyDiscount_Customer_Unauthorized() {
        AuditLogger.logInfo("Executing testApplyDiscount_Customer_Unauthorized...");

        // If the current user is a customer and tries to apply discount on someone else's order
        if ("customer".equals(userRole)) {
            // Set an orderId that is NOT owned by the customer
            String unauthorizedOrderId = "orderId999";  // Order ID not belonging to this customer

            // Execute the HTTP POST request to apply discount and expect unauthorized response (403 Forbidden)
            Response response = getHttpRequestExecutor().executeRequest(
                    HttpMethod.POST,
                    OrderEndpoints.APPLY_DISCOUNT + "/" + unauthorizedOrderId,
                    createDiscountRequestBody(discountAmount),
                    jwtToken
            );

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: You can only apply a discount to your own orders.");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");

            AuditLogger.logInfo("testApplyDiscount_Customer_Unauthorized completed successfully.");
        }
    }

    // Negative Scenario: Admin should not apply a discount to an order if business rules prevent it
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testApplyDiscount_Admin_Unauthorized() {
        AuditLogger.logInfo("Executing testApplyDiscount_Admin_Unauthorized...");

        // If the admin tries to apply a discount to an order where discounting is not allowed
        if ("admin".equals(userRole)) {
            // Simulate the case where discounts cannot be applied to specific orders (e.g., orders marked as "Non-Discountable")
            Response response = getHttpRequestExecutor().executeRequest(
                    HttpMethod.POST,
                    OrderEndpoints.APPLY_DISCOUNT + "/orderId123",  // Example orderId
                    createDiscountRequestBody(discountAmount),
                    jwtToken
            );

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);

            // Validate the error message indicating restriction
            ApiValidator.validateErrorMessage(response, "Forbidden: Discounts cannot be applied to this order.");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "forbidden_error_response_schema.json");

            AuditLogger.logInfo("testApplyDiscount_Admin_Unauthorized completed successfully.");
        }
    }

    // Helper method to create the discount request body
    private String createDiscountRequestBody(double discountAmount) {
        return "{ \"discountAmount\": " + discountAmount + " }";
    }
}
