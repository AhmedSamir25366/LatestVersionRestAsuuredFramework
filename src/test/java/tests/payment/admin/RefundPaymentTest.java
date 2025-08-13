package tests.payment.admin;
import auditlogging.AuditLogger;
import enums.PaymentMethod;
import enums.PaymentStatus;
import exceptions.DtoConversionFailureException;
import exceptions.JwtTokenException;
import io.restassured.response.Response;
import mapper.JsonConverter;
import models.dtos.PaymentRequestDto;
import org.junit.Before;
import static org.hamcrest.Matchers.*;
import endpoints.payment.PaymentEndpoints;
import exceptions.AuthorizationException;
import base.TestBase;
import enums.HttpMethod;
import org.testng.annotations.Test;
import retry.RetryAnalyzer;
import validations.ApiValidator;
import java.time.LocalDateTime;



public class RefundPaymentTest extends TestBase {

    private PaymentRequestDto paymentRequestDto;
    private String jsonRequestBody;
    public static String paymentId;  // Make it static to be shared between tests

    @Before
    public void setUp() throws JwtTokenException, DtoConversionFailureException {
        AuditLogger.logInfo("Setting up RefundPaymentTest...");

        // Ensure JWT token is available and not empty
        String jwtToken = getJwtToken();
        if (jwtToken == null || jwtToken.isEmpty()) {
            AuditLogger.logError("JWT token is not available. Ensure the login test is run first.");
            throw new JwtTokenException("JWT token is not available. Ensure the login test is run first.");
        }
        AuditLogger.logInfo("JWT token is available.");

        // Use the userId from TestBase (it is already available via getUserId() method)
        String userId = getUserId();

        // Initialize PaymentRequestDto object with some sample data (this is a mock, paymentId will be set from a previous test)
        paymentRequestDto = new PaymentRequestDto(
                userId,                         // Use dynamically retrieved userId from TestBase
                "orderId123",                   // Associated order ID
                PaymentMethod.PAYPAL,           // Payment method (e.g., PayPal)
                100.50,                         // Amount to be refunded
                "USD",                          // Currency
                PaymentStatus.COMPLETED,        // Payment status (initially completed, we can refund this)
                LocalDateTime.now()             // Payment date
        );

        // Convert PaymentRequestDto to JSON using JsonConverter
        try {
            jsonRequestBody = JsonConverter.fromDtoToJson(paymentRequestDto);
        } catch (JsonConverter.JsonConverterException e) {
            AuditLogger.logError("Error converting PaymentRequestDto to JSON: " + e.getMessage());
            throw new DtoConversionFailureException("Error converting PaymentRequestDto to JSON", e);
        }
        AuditLogger.logInfo("PaymentRequestDto initialized and converted to JSON.");
    }

    // Positive Scenario: Admin should be able to refund any payment
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testRefundPayment_AdminAuthorization_Success() {
        AuditLogger.logInfo("Executing testRefundPayment_AdminAuthorization_Success...");

        // Ensure the user is an admin
        String userRole = getUserRole();
        if (!"admin".equals(userRole)) {
            AuditLogger.logError("User is not authorized to refund payments. Admin role is required.");
            throw new AuthorizationException("User is not authorized to refund payments. Admin role is required.");
        }
        AuditLogger.logInfo("User is an admin. Proceeding with refund request.");

        // Execute the HTTP PUT request to refund the payment and pass the JWT token
        Response response = getHttpRequestExecutor().executeRequest(
                HttpMethod.PUT,
                PaymentEndpoints.REFUND_PAYMENT + "/" + paymentId,
                jsonRequestBody,
                getJwtToken());

        // Validate the status code (should be 200 for successful refund)
        ApiValidator.validateStatusCode(response, 200);

        // Validate the content type (should be JSON)
        ApiValidator.validateContentType(response, "application/json");

        // Validate the response body using matchers
        response.then().body("data.paymentStatus", equalTo(PaymentStatus.REFUNDED.toString()));  // Check payment status is refunded
        response.then().body("data.paymentId", equalTo(paymentId));  // Ensure correct payment ID
        response.then().body("data.amount", equalTo(100.50));  // Check the amount refunded
        response.then().body("data.currency", equalTo("USD"));  // Check the currency
        response.then().body("data.paymentMethod", equalTo(PaymentMethod.PAYPAL.toString()));  // Ensure correct payment method

        // Optionally, validate the response against a JSON schema for structure
        ApiValidator.validateSchema(response, "refund_payment_response_schema.json");

        AuditLogger.logInfo("Refund for payment ID " + paymentId + " completed successfully.");
    }

    // Negative Scenario: Customer should not be able to refund a payment they didn’t make
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testRefundPayment_Customer_Unauthorized() {
        AuditLogger.logInfo("Executing testRefundPayment_Customer_Unauthorized...");

        // Simulate the case where a customer tries to refund a payment they didn't make (should be unauthorized)
        String userRole = getUserRole();
        if ("customer".equals(userRole)) {
            AuditLogger.logInfo("User is a customer. Attempting to refund a payment.");

            // Execute the HTTP PUT request to refund a payment and expect an unauthorized response (403 Forbidden)
            Response response = getHttpRequestExecutor().executeRequest(
                    HttpMethod.PUT,
                    PaymentEndpoints.REFUND_PAYMENT + "/" + paymentId,
                    jsonRequestBody,
                    getJwtToken());

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Customer cannot refund a payment they didn't make");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");

            AuditLogger.logInfo("Refund attempt by customer was blocked successfully.");
        }
    }

    // Negative Scenario: Refund not allowed if payment is not completed
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testRefundPayment_InvalidStatus() {
        AuditLogger.logInfo("Executing testRefundPayment_InvalidStatus...");

        // Simulate an invalid status where payment is not completed (it should be completed to refund)
        paymentRequestDto.setPaymentStatus(PaymentStatus.PENDING);  // Set to pending (invalid for refund)

        // Execute the HTTP PUT request to refund the payment and expect an error response (400 Bad Request)
        Response response = getHttpRequestExecutor().executeRequest(
                HttpMethod.PUT,
                PaymentEndpoints.REFUND_PAYMENT + "/" + paymentId,
                jsonRequestBody,
                getJwtToken());

        // Validate the status code (should be 400 Bad Request)
        ApiValidator.validateStatusCode(response, 400);

        // Validate the error message indicating payment can't be refunded
        ApiValidator.validateErrorMessage(response, "Error: Payment cannot be refunded unless it's completed");

        // Optionally, validate the error response against a JSON schema
        ApiValidator.validateSchema(response, "invalid_status_error_response_schema.json");

        AuditLogger.logInfo("Refund attempt for non-completed payment was blocked successfully.");
    }
}
