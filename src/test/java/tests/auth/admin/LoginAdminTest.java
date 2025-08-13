package tests.auth.admin;
import auditlogging.AuditLogger;
import base.TestBase;
import enums.ContentType;
import exceptions.DtoConversionFailureException;
import exceptions.TimeoutException;
import endpoints.auth.AuthEndpoints;
import enums.HttpMethod;
import io.restassured.response.Response;
import mapper.JsonConverter;
import models.dtos.LoginDto;
import retry.RetryAnalyzer;
import security.SecurityManager;
import org.junit.Before;
import org.testng.annotations.Test;
import validations.ApiValidator;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.fail;
import org.testng.ITestResult;




public class LoginAdminTest extends TestBase {

    private String username = "admin.user@example.com";  // Admin test username
    private String password = "adminPassword123";        // Admin test password
    private LoginDto loginDto;
    private String jsonRequestBody;

    // we have to capture userId, userRole, jwtToken after successful login
    private String jwtToken;
    private String userId;
    private String userRole;

    // No need for the constructor since it's handled by TestBase

    @Before
    public void setUp() throws DtoConversionFailureException {
        // Log the start of the setup
        AuditLogger.logInfo("Setting up test data for Login Admin Test");

        // Assign values to the LoginDto based on the provided admin credentials
        loginDto = new LoginDto(username, password);

        // Convert LoginDto to JSON using JsonConverter
        try {
            jsonRequestBody = JsonConverter.fromDtoToJson(loginDto);
            AuditLogger.logInfo("Converted LoginDto to JSON successfully.");
        } catch (JsonConverter.JsonConverterException e) {
            AuditLogger.logError("Error converting DTO to JSON", e);
            throw new DtoConversionFailureException("Error converting DTO to JSON", e);
        }
    }

    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testLogin_SuccessfulLogin(ITestResult result) {
        // Log the start of the test
        AuditLogger.logInfo("Starting the test: Successful login for admin user.");

        // Use the endpoint, not the full URL
        String endpoint = AuthEndpoints.LOGIN;  // e.g., "/login"

        // Log the login request being made
        AuditLogger.logInfo("Sending POST request to " + endpoint + " with username: " + username);

        // Execute the HTTP POST request to the /login endpoint
        Response response = getHttpRequestExecutor().executeRequest(HttpMethod.POST, endpoint, jsonRequestBody, null);

        // Validate the status code (should be 200 for successful login)
        ApiValidator.validateStatusCode(response, 200);
        AuditLogger.logInfo("Received 200 OK response.");

        // Validate response time (should be below 2000ms)
        try {
            ApiValidator.validateResponseTime(response, 2000);
            AuditLogger.logInfo("Response time is within acceptable range.");
        } catch (TimeoutException | java.util.concurrent.TimeoutException e) {
            AuditLogger.logError("Response time exceeded the threshold: " + e.getMessage());
            fail("Response time exceeded the threshold: " + e.getMessage());
        }

        // Validate the content type (should be JSON)
        ApiValidator.validateContentType(response,  ContentType.JSON.toString());
        AuditLogger.logInfo("Response content type is JSON.");

        // Validate the response body using matchers
        response.then().body("data.username", equalTo(username));
        response.then().body("data.token", notNullValue());
        AuditLogger.logInfo("Validated response body for username and token.");

        // Optionally, validate the response schema for structure (optional but recommended)
        ApiValidator.validateSchema(response, "login_response_schema.json");
        AuditLogger.logInfo("Response schema validation passed.");

        // Extract JWT token, userId, and userRole from the response
        jwtToken = response.jsonPath().getString("data.token");
        userId = response.jsonPath().getString("data.userId");
        userRole = response.jsonPath().getString("data.role");

        if (jwtToken != null && userId != null && userRole != null) {
            // Store the JWT token, userId, and userRole in the inherited SecurityManager (from TestBase)
            SecurityManager securityManager = SecurityManager.getInstance();
            securityManager.setJwtToken(jwtToken);  // Store the JWT token
            securityManager.setUserRole(userRole);  // Store the user role
            securityManager.setUserId(userId);      // Store the user ID

            // Log the successful extraction and storage of user data
            AuditLogger.logInfo("JWT Token, User ID, and User Role extracted and stored successfully.");
        } else {
            AuditLogger.logError("JWT token, userId, or userRole is missing in the response.");
            fail("JWT token, userId, or userRole is missing in the response.");
        }

        // Log the JWT token, userId, and userRole (be mindful of logging sensitive data in production)
        AuditLogger.logInfo("JWT Token: " + jwtToken);
        AuditLogger.logInfo("User ID: " + userId);
        AuditLogger.logInfo("User Role: " + userRole);
    }
}
