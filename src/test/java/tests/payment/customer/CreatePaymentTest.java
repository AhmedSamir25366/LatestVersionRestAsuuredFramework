package tests.payment.customer;
import auditlogging.AuditLogger;
import endpoints.payment.PaymentEndpoints;
import enums.PaymentMethod;
import enums.PaymentStatus;
import exceptions.AuthorizationException;
import exceptions.DtoConversionFailureException;
import exceptions.JwtTokenException;
import io.restassured.response.Response;
import mapper.JsonConverter;
import models.dtos.PaymentRequestDto;
import org.junit.Before;
import base.TestBase;
import enums.HttpMethod;
import org.testng.annotations.Test;
import retry.RetryAnalyzer;
import validations.ApiValidator;
import java.time.LocalDateTime;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;


public class CreatePaymentTest extends TestBase {

    private PaymentRequestDto paymentRequestDto;
    private String jsonRequestBody;
    public static String paymentId;  // Make it static to be shared between tests
    private String userId;          // Dynamically fetched userId

    @Before
    public void setUp() throws JwtTokenException, DtoConversionFailureException {
        AuditLogger.logInfo("Setting up CreatePaymentTest...");

        // Ensure JWT token is available and not empty
        String jwtToken = getJwtToken();  // Assuming getJwtToken() retrieves the JWT dynamically
        if (jwtToken == null || jwtToken.isEmpty()) {
            AuditLogger.logError("JWT token is not available. Ensure the login test is run first.");
            throw new JwtTokenException("JWT token is not available. Ensure the login test is run first.");
        }

        AuditLogger.logInfo("JWT token successfully fetched.");

        // Dynamically fetch the userId (similar to the GetPaymentByIdTest setup)
        userId = getUserId();  // This should be defined in your test framework or helper methods

        AuditLogger.logInfo("Fetched userId: " + userId);

        // Initialize PaymentRequestDto object with some sample data
        paymentRequestDto = new PaymentRequestDto(
                userId,                     // Dynamically fetched User ID
                "orderId123",               // Associated order ID
                PaymentMethod.PAYPAL,       // Payment method (e.g., PayPal)
                100.50,                     // Amount to be paid
                "USD",                      // Currency
                PaymentStatus.PENDING,      // Payment status (initially PENDING)
                LocalDateTime.now()         // Payment date
        );

        // Convert PaymentRequestDto to JSON using JsonConverter
        try {
            jsonRequestBody = JsonConverter.fromDtoToJson(paymentRequestDto);
            AuditLogger.logInfo("PaymentRequestDto successfully converted to JSON.");
        } catch (JsonConverter.JsonConverterException e) {
            AuditLogger.logError("Error converting PaymentRequestDto to JSON: " + e.getMessage());
            throw new DtoConversionFailureException("Error converting PaymentRequestDto to JSON", e);
        }
    }

    // Positive Scenario: Customer should be able to create the payment
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testCreatePayment_CustomerAuthorization_Success() {
        AuditLogger.logInfo("Executing testCreatePayment_CustomerAuthorization_Success...");

        // Ensure the user is a customer by checking the role from the setup
        String userRole = getUserRole();
        if (!"customer".equals(userRole)) {
            AuditLogger.logError("User is not authorized to create payment. Customer role is required.");
            throw new AuthorizationException("User is not authorized to create payment. Customer role is required.");
        }

        // Log the user role
        AuditLogger.logInfo("User role is: " + userRole);

        // Execute the HTTP POST request to create the payment and pass the JWT token
        Response response = getHttpRequestExecutor().executeRequest(
                HttpMethod.POST,
                PaymentEndpoints.CREATE_PAYMENT,
                jsonRequestBody,
                getJwtToken()  // Use dynamic JWT token
        );

        // Validate the status code (should be 201 for successful creation)
        ApiValidator.validateStatusCode(response, 201);

        // Extract the paymentId from the response and store it for later use
        paymentId = response.jsonPath().getString("data.paymentId");  // Assuming the paymentId is in "data.paymentId"
        AuditLogger.logInfo("Extracted paymentId: " + paymentId);

        // Validate that the paymentId is extracted correctly
        assertNotNull("Payment ID should not be null", paymentId);
        assertFalse("Payment ID should not be empty", paymentId.isEmpty());

        // Validate the content type (should be JSON)
        ApiValidator.validateContentType(response, "application/json");

        // Validate the response body using matchers
        response.then().body("data.paymentMethod", equalTo(PaymentMethod.PAYPAL.toString()));  // Check payment method
        response.then().body("data.amount", equalTo(100.50));  // Check amount
        response.then().body("data.currency", equalTo("USD"));  // Check currency
        response.then().body("data.paymentStatus", equalTo(PaymentStatus.PENDING.toString()));  // Check payment status
        response.then().body("data.userId", equalTo(userId));  // Ensure the user ID matches
        response.then().body("data.orderId", equalTo("orderId123"));  // Ensure order ID matches

        // Ensure the response contains specific fields (e.g., paymentId)
        response.then().body("data.paymentId", notNullValue());  // Ensure payment ID is present

        // Optionally, validate the response against a JSON schema for structure
        ApiValidator.validateSchema(response, "create_payment_response_schema.json");

        AuditLogger.logInfo("Payment successfully created for userId: " + userId + " with paymentId: " + paymentId);
    }

    // Negative Scenario: Admin should not be able to create a payment
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testCreatePayment_Admin_Unauthorized() {
        AuditLogger.logInfo("Executing testCreatePayment_Admin_Unauthorized...");

        // Simulate the case where an admin tries to create a payment (should be unauthorized)
        String userRole = getUserRole();
        if ("admin".equals(userRole)) {
            // Log the role before attempting to create the payment
            AuditLogger.logInfo("User role is: " + userRole);

            // Execute the HTTP POST request to create a payment and expect an unauthorized response (403 Forbidden)
            Response response = getHttpRequestExecutor().executeRequest(
                    HttpMethod.POST,
                    PaymentEndpoints.CREATE_PAYMENT,
                    jsonRequestBody,
                    getJwtToken()  // Use dynamic JWT token
            );

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only customers can make a payment");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");

            AuditLogger.logInfo("Admin user attempted to create a payment and was denied.");
        } else {
            AuditLogger.logInfo("User role is not admin, skipping admin payment creation test.");
        }
    }
}
