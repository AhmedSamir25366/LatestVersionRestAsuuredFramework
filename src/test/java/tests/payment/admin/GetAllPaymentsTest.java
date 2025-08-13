package tests.payment.admin;
import auditlogging.AuditLogger;
import exceptions.JwtTokenException;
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



public class GetAllPaymentsTest extends TestBase {

    // Define the endpoint for retrieving all payments
    private static final String GET_ALL_PAYMENTS_ENDPOINT = PaymentEndpoints.GET_ALL_PAYMENTS;

    // Assuming the JWT token and user role are handled in the TestBase or set up properly in the setUp method
    private String jwtToken;
    private String userRole;

    @Before
    public void setUp() throws JwtTokenException {
        AuditLogger.logInfo("Setting up GetAllPaymentsTest...");

        // Ensure JWT token is available and not empty
        jwtToken = getJwtToken();
        if (jwtToken == null || jwtToken.isEmpty()) {
            AuditLogger.logError("JWT token is not available. Ensure the login test is run first.");
            throw new JwtTokenException("JWT token is not available. Ensure the login test is run first.");
        }
        AuditLogger.logInfo("JWT token is available.");

        // Extract the user role from the JWT token if not already set
        userRole = getUserRole();
        if (userRole == null || userRole.isEmpty()) {
            userRole = security.SecurityManager.getInstance().getUserRole();
        }
        AuditLogger.logInfo("User role is: " + userRole);
    }

    // Positive Scenario: Admin should be able to get all payments
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testGetAllPayments_AdminAuthorization_Success() {
        AuditLogger.logInfo("Executing testGetAllPayments_AdminAuthorization_Success...");

        // Ensure the user is an admin by checking the role from the setup
        if (!"admin".equals(userRole)) {
            AuditLogger.logError("User is not authorized to access all payments. Admin role is required.");
            throw new AuthorizationException("User is not authorized to access all payments. Admin role is required.");
        }
        AuditLogger.logInfo("User is an admin. Proceeding with request to get all payments.");

        // Execute the HTTP GET request to retrieve all payments and pass the JWT token
        Response response = getHttpRequestExecutor().executeRequest(
                HttpMethod.GET,
                GET_ALL_PAYMENTS_ENDPOINT,
                null,
                jwtToken);

        // Validate the status code (should be 200 for successful retrieval)
        ApiValidator.validateStatusCode(response, 200);

        // Validate the content type (should be JSON)
        ApiValidator.validateContentType(response, "application/json");

        // Validate that the response contains payment data (e.g., a list of payments)
        response.then().body("data", notNullValue());  // Ensure that 'data' is not null
        response.then().body("data.size()", greaterThan(0));  // Ensure that there is at least one payment record

        // Optionally, validate the response against a JSON schema for structure
        ApiValidator.validateSchema(response, "get_all_payments_response_schema.json");

        AuditLogger.logInfo("testGetAllPayments_AdminAuthorization_Success completed successfully.");
    }

    // Negative Scenario: Customer should not be able to get all payments
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testGetAllPayments_Customer_Unauthorized() {
        AuditLogger.logInfo("Executing testGetAllPayments_Customer_Unauthorized...");

        // Simulate the case where a customer tries to get all payments (should be unauthorized)
        if ("customer".equals(userRole)) {
            // Execute the HTTP GET request to retrieve all payments and expect an unauthorized response (403 Forbidden)
            Response response = getHttpRequestExecutor().executeRequest(
                    HttpMethod.GET,
                    GET_ALL_PAYMENTS_ENDPOINT,
                    null,
                    jwtToken);

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only admin can view all payments");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");

            AuditLogger.logInfo("testGetAllPayments_Customer_Unauthorized completed successfully.");
        }
    }
}
