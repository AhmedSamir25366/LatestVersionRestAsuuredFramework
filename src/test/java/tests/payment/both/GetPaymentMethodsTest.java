package tests.payment.both;
import auditlogging.AuditLogger;
import exceptions.AuthorizationException;
import exceptions.JwtTokenException;
import io.restassured.response.Response;
import org.junit.Before;
import static org.hamcrest.Matchers.*;
import endpoints.payment.PaymentEndpoints;
import base.TestBase;
import enums.HttpMethod;
import org.testng.annotations.Test;
import retry.RetryAnalyzer;
import validations.ApiValidator;


public class GetPaymentMethodsTest extends TestBase {

    private String jwtToken;  // Store JWT token for reuse

    @Before
    public void setUp() throws JwtTokenException {
        AuditLogger.logInfo("Setting up GetPaymentMethodsTest...");

        // Ensure JWT token is available and not empty
        jwtToken = getJwtToken();  // Fetch the JWT token dynamically from TestBase
        if (jwtToken == null || jwtToken.isEmpty()) {
            AuditLogger.logError("JWT token is not available. Ensure the login test is run first.");
            throw new JwtTokenException("JWT token is not available. Ensure the login test is run first.");
        }
        AuditLogger.logInfo("JWT token is available for test execution.");
    }

    // Positive Scenario: Both Admin and Customer should be able to view available payment methods
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testGetPaymentMethods_AccessibleByBoth_AdminAndCustomer() {
        AuditLogger.logInfo("Executing testGetPaymentMethods_AccessibleByBoth_AdminAndCustomer...");

        // Dynamically fetch the user role to check if it's an admin or customer
        String userRole = getUserRole();
        if (userRole == null || userRole.isEmpty()) {
            AuditLogger.logError("User role is not available.");
            throw new AuthorizationException("User role is not available.");
        }

        // Log the user role for debugging purposes
        AuditLogger.logInfo("Testing for user role: " + userRole);

        // Execute the HTTP GET request to retrieve payment methods and pass the JWT token
        Response response = getHttpRequestExecutor().executeRequest(
                HttpMethod.GET,
                PaymentEndpoints.GET_PAYMENT_METHODS,
                null,
                jwtToken);

        // Validate the status code (should be 200 OK for successful retrieval)
        ApiValidator.validateStatusCode(response, 200);

        // Validate the content type (should be JSON)
        ApiValidator.validateContentType(response, "application/json");

        // Ensure the response contains an array of payment methods
        response.then().body("data", is(not(empty())));  // Ensure the data is not empty

        // Optionally, validate the response against a JSON schema for structure
        ApiValidator.validateSchema(response, "get_payment_methods_response_schema.json");

        AuditLogger.logInfo("Successfully retrieved available payment methods for user role: " + userRole);
    }

    // Optional Negative Scenario: Unauthorized user should not be able to access payment methods (if applicable)
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testGetPaymentMethods_Unauthorized() {
        AuditLogger.logInfo("Executing testGetPaymentMethods_Unauthorized...");

        // Simulate a scenario where unauthorized users cannot access the payment methods
        // Here we assume 'guest' is a role that shouldn't be allowed (you can replace this based on your actual app's role management)
        String userRole = getUserRole();

        if ("guest".equals(userRole)) {
            // Execute the HTTP GET request and expect an unauthorized response (e.g., 403 Forbidden)
            Response response = getHttpRequestExecutor().executeRequest(
                    HttpMethod.GET,
                    PaymentEndpoints.GET_PAYMENT_METHODS,
                    null,
                    jwtToken);

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only authenticated users can access payment methods");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");

            AuditLogger.logInfo("Guest user attempted to access payment methods and was denied.");
        } else {
            AuditLogger.logInfo("User is authorized. Skipping unauthorized access test.");
        }
    }
}
