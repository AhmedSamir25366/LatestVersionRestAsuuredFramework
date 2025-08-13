package tests.payment.both;
import auditlogging.AuditLogger;
import exceptions.JwtTokenException;
import exceptions.ResourceNotFoundException;
import io.restassured.response.Response;
import org.junit.Before;
import static org.hamcrest.Matchers.*;
import endpoints.payment.PaymentEndpoints;
import exceptions.AuthorizationException;
import base.TestBase;
import enums.HttpMethod;
import org.testng.annotations.Test;
import retry.RetryAnalyzer;
import validations.ApiValidator;


public class GetPaymentByIdTest extends TestBase {

    private static String paymentId;  // Payment ID to be used for testing (set in a previous test or manually)
    private static String customerPaymentId;  // A different payment ID for the customer (if needed)

    @Before
    public void setUp() throws JwtTokenException {
        AuditLogger.logInfo("Setting up GetPaymentByIdTest...");

        // Ensure JWT token is available and not empty
        String jwtToken = getJwtToken();
        if (jwtToken == null || jwtToken.isEmpty()) {
            AuditLogger.logError("JWT token is not available. Ensure the login test is run first.");
            throw new JwtTokenException("JWT token is not available. Ensure the login test is run first.");
        }
        AuditLogger.logInfo("JWT token is available.");

        // If paymentId is not set, create a payment first or use an existing payment ID.
        if (paymentId == null) {
            AuditLogger.logError("Payment ID is not available. Please ensure that a payment has been created.");
            throw new ResourceNotFoundException("Payment ID is not available. Please ensure that a payment has been created.");
        }

        // For customer role tests, ensure the customer has a payment to test with
        String userRole = getUserRole();
        if ("customer".equals(userRole) && customerPaymentId == null) {
            AuditLogger.logError("Customer Payment ID is not available. Please ensure the customer has a payment record.");
            throw new ResourceNotFoundException("Customer Payment ID is not available. Please ensure the customer has a payment record.");
        }
        AuditLogger.logInfo("Test setup complete.");
    }

    // Positive Scenario: Admin should be able to get any payment by ID
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testGetPaymentById_AdminAuthorization_Success() {
        AuditLogger.logInfo("Executing testGetPaymentById_AdminAuthorization_Success...");

        // Ensure the user is an admin by checking the role from the setup
        String userRole = getUserRole();
        if (!"admin".equals(userRole)) {
            AuditLogger.logError("User is not authorized to access payment details. Admin role is required.");
            throw new AuthorizationException("User is not authorized to access payment details. Admin role is required.");
        }
        AuditLogger.logInfo("User is an admin. Proceeding with payment retrieval.");

        // Execute the HTTP GET request to retrieve the payment by ID and pass the JWT token
        Response response = getHttpRequestExecutor().executeRequest(
                HttpMethod.GET,
                PaymentEndpoints.GET_PAYMENT_BY_ID.replace("{paymentId}", paymentId),
                null,
                getJwtToken());

        // Validate the status code (should be 200 for successful retrieval)
        ApiValidator.validateStatusCode(response, 200);

        // Validate the content type (should be JSON)
        ApiValidator.validateContentType(response, "application/json");

        // Validate the response body using matchers
        response.then().body("data.paymentId", equalTo(paymentId));  // Check that payment ID matches
        response.then().body("data.userId", notNullValue());  // Ensure user ID is present
        response.then().body("data.amount", greaterThan(0.0));  // Check that amount is greater than zero

        // Ensure the response contains specific fields (e.g., paymentId, paymentStatus, paymentMethod)
        response.then().body("data.paymentId", notNullValue());
        response.then().body("data.paymentMethod", notNullValue());
        response.then().body("data.paymentStatus", notNullValue());

        // Optionally, validate the response against a JSON schema for structure
        ApiValidator.validateSchema(response, "get_payment_by_id_response_schema.json");

        AuditLogger.logInfo("Successfully retrieved payment ID: " + paymentId);
    }

    // Positive Scenario: Customer should be able to get their own payment by ID
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testGetPaymentById_CustomerAuthorization_Success() {
        AuditLogger.logInfo("Executing testGetPaymentById_CustomerAuthorization_Success...");

        // Ensure the user is a customer by checking the role from the setup
        String userRole = getUserRole();
        if (!"customer".equals(userRole)) {
            AuditLogger.logError("User is not authorized to access payment details. Customer role is required.");
            throw new AuthorizationException("User is not authorized to access payment details. Customer role is required.");
        }
        AuditLogger.logInfo("User is a customer. Proceeding with payment retrieval.");

        // Dynamically fetch the userId (just like in DeleteOrderTest)
        String userId = getUserId();

        // Execute the HTTP GET request to retrieve the payment by ID and pass the JWT token
        Response response = getHttpRequestExecutor().executeRequest(
                HttpMethod.GET,
                PaymentEndpoints.GET_PAYMENT_BY_ID.replace("{paymentId}", customerPaymentId),
                null,
                getJwtToken());

        // Validate the status code (should be 200 for successful retrieval)
        ApiValidator.validateStatusCode(response, 200);

        // Validate the content type (should be JSON)
        ApiValidator.validateContentType(response, "application/json");

        // Validate that the payment ID in the response matches the customerPaymentId
        response.then().body("data.paymentId", equalTo(customerPaymentId));  // Check that payment ID matches
        response.then().body("data.userId", equalTo(userId));  // Ensure that the user ID is the same as the logged-in customer

        // Ensure the response contains specific fields (e.g., paymentId, paymentStatus, paymentMethod)
        response.then().body("data.paymentMethod", notNullValue());
        response.then().body("data.paymentStatus", notNullValue());
        response.then().body("data.amount", greaterThan(0.0));

        // Optionally, validate the response against a JSON schema for structure
        ApiValidator.validateSchema(response, "get_payment_by_id_response_schema.json");

        AuditLogger.logInfo("Successfully retrieved customer's payment ID: " + customerPaymentId);
    }

    // Negative Scenario: Customer should not be able to get another user's payment by ID
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testGetPaymentById_CustomerUnauthorized() {
        AuditLogger.logInfo("Executing testGetPaymentById_CustomerUnauthorized...");

        // Ensure the user is a customer by checking the role from the setup
        String userRole = getUserRole();
        if (!"customer".equals(userRole)) {
            AuditLogger.logError("User is not authorized to access payment details. Customer role is required.");
            throw new AuthorizationException("User is not authorized to access payment details. Customer role is required.");
        }

        // Dynamically fetch the userId
        String userId = getUserId();

        // Attempt to get a payment ID that belongs to a different user (an admin's payment ID for example)
        Response response = getHttpRequestExecutor().executeRequest(
                HttpMethod.GET,
                PaymentEndpoints.GET_PAYMENT_BY_ID.replace("{paymentId}", paymentId),
                null,
                getJwtToken());

        // Validate the status code (should be 403 Forbidden for unauthorized access)
        ApiValidator.validateStatusCode(response, 403);

        // Validate the error message indicating unauthorized access
        ApiValidator.validateErrorMessage(response, "Unauthorized: Customer can only access their own payment details");

        // Optionally, validate the error response against a JSON schema
        ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");

        AuditLogger.logInfo("Customer attempted to access another user's payment and was blocked.");
    }
}
