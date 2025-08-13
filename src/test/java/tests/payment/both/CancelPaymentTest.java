package tests.payment.both;
import auditlogging.AuditLogger;
import enums.PaymentStatus;
import exceptions.DtoConversionFailureException;
import exceptions.JwtTokenException;
import io.restassured.response.Response;
import mapper.JsonConverter;
import models.dtos.CancelPaymentRequestDto;
import org.junit.Before;
import static org.hamcrest.Matchers.*;
import endpoints.payment.PaymentEndpoints;
import exceptions.AuthorizationException;
import base.TestBase;
import enums.HttpMethod;
import org.testng.annotations.Test;
import retry.RetryAnalyzer;
import validations.ApiValidator;



public class CancelPaymentTest extends TestBase {

    private CancelPaymentRequestDto cancelPaymentRequestDto;
    private String jsonRequestBody;
    public static String paymentIdToCancel;  // Make it static to be shared between tests

    @Before
    public void setUp() throws JwtTokenException, DtoConversionFailureException {
        AuditLogger.logInfo("Setting up CancelPaymentTest...");

        // Ensure JWT token is available and not empty
        String jwtToken = getJwtToken();
        if (jwtToken == null || jwtToken.isEmpty()) {
            AuditLogger.logError("JWT token is not available. Ensure the login test is run first.");
            throw new JwtTokenException("JWT token is not available. Ensure the login test is run first.");
        }
        AuditLogger.logInfo("JWT token is available.");

        // Use the userId from TestBase (it is already available via getUserId() method)
        String userId = getUserId();

        // Initialize CancelPaymentRequestDto with a sample paymentId to cancel
        cancelPaymentRequestDto = new CancelPaymentRequestDto(paymentIdToCancel); // Use the paymentIdToCancel shared between tests

        // Convert CancelPaymentRequestDto to JSON using JsonConverter
        try {
            jsonRequestBody = JsonConverter.fromDtoToJson(cancelPaymentRequestDto);
            AuditLogger.logInfo("CancelPaymentRequestDto initialized and converted to JSON.");
        } catch (JsonConverter.JsonConverterException e) {
            AuditLogger.logError("Error converting CancelPaymentRequestDto to JSON: " + e.getMessage());
            throw new DtoConversionFailureException("Error converting CancelPaymentRequestDto to JSON", e);
        }
    }

    // Positive Scenario: Admin should be able to cancel any payment
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testCancelPayment_Admin_Success() {
        AuditLogger.logInfo("Executing testCancelPayment_Admin_Success...");

        // Ensure the user is an admin by checking the role from the setup
        String userRole = getUserRole();
        if (!"admin".equals(userRole)) {
            AuditLogger.logError("User is not authorized to cancel payment. Admin role is required.");
            throw new AuthorizationException("User is not authorized to cancel payment. Admin role is required.");
        }
        AuditLogger.logInfo("User is an admin. Proceeding with cancellation request.");

        // Execute the HTTP POST request to cancel the payment and pass the JWT token
        Response response = getHttpRequestExecutor().executeRequest(
                HttpMethod.POST,
                PaymentEndpoints.CANCEL_PAYMENT,
                jsonRequestBody,
                getJwtToken()); // Use dynamic JWT token

        // Validate the status code (should be 200 for successful cancellation)
        ApiValidator.validateStatusCode(response, 200);

        // Validate the content type (should be JSON)
        ApiValidator.validateContentType(response, "application/json");

        // Validate the response body using matchers
        response.then().body("data.paymentId", equalTo(paymentIdToCancel));  // Ensure paymentId matches
        response.then().body("data.paymentStatus", equalTo(PaymentStatus.CANCELED.toString()));  // Check payment status is canceled

        // Optionally, validate the response against a JSON schema for structure
        ApiValidator.validateSchema(response, "cancel_payment_response_schema.json");

        AuditLogger.logInfo("Payment ID " + paymentIdToCancel + " has been successfully canceled.");
    }

    // Positive Scenario: Customer should be able to cancel only their own payment
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testCancelPayment_Customer_Success() throws JsonConverter.JsonConverterException {
        AuditLogger.logInfo("Executing testCancelPayment_Customer_Success...");

        // Ensure the user is a customer by checking the role from the setup
        String userRole = getUserRole();
        if (!"customer".equals(userRole)) {
            AuditLogger.logError("User is not authorized to cancel payment. Customer role is required.");
            throw new AuthorizationException("User is not authorized to cancel payment. Customer role is required.");
        }
        AuditLogger.logInfo("User is a customer. Proceeding with cancellation request.");

        // Ensure the payment ID belongs to the customer
        String customerPaymentId = paymentIdToCancel;  // This should be a payment ID associated with the customer

        // Execute the HTTP POST request to cancel the customer's payment
        CancelPaymentRequestDto customerCancelRequest = new CancelPaymentRequestDto(customerPaymentId);
        String customerJsonRequestBody = JsonConverter.fromDtoToJson(customerCancelRequest);

        Response response = getHttpRequestExecutor().executeRequest(
                HttpMethod.POST,
                PaymentEndpoints.CANCEL_PAYMENT,
                customerJsonRequestBody,
                getJwtToken());

        // Validate the status code (should be 200 for successful cancellation)
        ApiValidator.validateStatusCode(response, 200);

        // Validate the content type (should be JSON)
        ApiValidator.validateContentType(response, "application/json");

        // Validate the response body using matchers
        response.then().body("data.paymentId", equalTo(customerPaymentId));  // Ensure paymentId matches
        response.then().body("data.paymentStatus", equalTo(PaymentStatus.CANCELED.toString()));  // Check payment status is canceled

        AuditLogger.logInfo("Customer's payment ID " + customerPaymentId + " has been successfully canceled.");
    }

    // Negative Scenario: Customer should not be able to cancel someone else's payment
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testCancelPayment_Customer_Fail() throws JsonConverter.JsonConverterException {
        AuditLogger.logInfo("Executing testCancelPayment_Customer_Fail...");

        // Simulate the case where a customer tries to cancel someone else's payment
        String userRole = getUserRole();
        if ("customer".equals(userRole)) {
            String otherUserPaymentId = "paymentId999";  // Simulating another user's payment

            CancelPaymentRequestDto invalidCancelRequest = new CancelPaymentRequestDto(otherUserPaymentId);
            String invalidJsonRequestBody = JsonConverter.fromDtoToJson(invalidCancelRequest);

            Response response = getHttpRequestExecutor().executeRequest(
                    HttpMethod.POST,
                    PaymentEndpoints.CANCEL_PAYMENT,
                    invalidJsonRequestBody,
                    getJwtToken());

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Customers can only cancel their own payments");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");

            AuditLogger.logInfo("Customer attempted to cancel a payment they don't own and was blocked.");
        }
    }

    // Negative Scenario: Admin should not be able to cancel a payment in "COMPLETED" or "FAILED" state
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testCancelPayment_Admin_Fail() throws JsonConverter.JsonConverterException {
        AuditLogger.logInfo("Executing testCancelPayment_Admin_Fail...");

        // Simulate the case where an admin tries to cancel a payment in "COMPLETED" or "FAILED" state
        String userRole = getUserRole();
        if ("admin".equals(userRole)) {
            String completedPaymentId = "completedPaymentId";  // Simulating a completed payment

            CancelPaymentRequestDto invalidCancelRequest = new CancelPaymentRequestDto(completedPaymentId);
            String invalidJsonRequestBody = JsonConverter.fromDtoToJson(invalidCancelRequest);

            Response response = getHttpRequestExecutor().executeRequest(
                    HttpMethod.POST,
                    PaymentEndpoints.CANCEL_PAYMENT,
                    invalidJsonRequestBody,
                    getJwtToken());

            // Validate the status code (should be 400 Bad Request)
            ApiValidator.validateStatusCode(response, 400);

            // Validate the error message indicating that the payment cannot be canceled
            ApiValidator.validateErrorMessage(response, "Payment cannot be canceled. It is already completed or failed.");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "bad_request_error_response_schema.json");

            AuditLogger.logInfo("Admin attempted to cancel a payment in completed or failed state and was blocked.");
        }
    }
}
