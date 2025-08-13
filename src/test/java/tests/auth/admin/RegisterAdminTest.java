package tests.auth.admin;
import auditlogging.AuditLogger;
import base.TestBase;
import endpoints.auth.AuthEndpoints;
import enums.ContentType;
import enums.HttpMethod;
import exceptions.DtoConversionFailureException;
import exceptions.TimeoutException;
import io.restassured.response.Response;
import mapper.JsonConverter;
import models.dtos.RegisterDto;
import org.junit.Before;
import org.testng.annotations.Test;
import retry.RetryAnalyzer;
import validations.ApiValidator;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;
import static org.testng.AssertJUnit.fail;
import org.testng.ITestResult;



public class RegisterAdminTest extends TestBase {

    private String firstName = "Admin";
    private String lastName = "User";
    private String email = "admin@example.com";
    private String password = "admin123";
    private String confirmPassword = "admin123";
    private String gender = "Male";
    private boolean subscribeToNewsletter = false;

    private RegisterDto registerDto;
    private String jsonRequestBody;

    // No need for a constructor since TestBase handles setup through TestBase constructor

    @Before
    public void setUp() throws DtoConversionFailureException {
        // Log the start of the setup
        AuditLogger.logInfo("Setting up test data for Register Admin Test");

        // Create the RegisterDto for Admin with the initialized fields
        registerDto = new RegisterDto(
                firstName,            // First Name
                lastName,             // Last Name
                email,                // Email
                password,             // Password
                confirmPassword,      // Confirm Password
                gender,               // Gender
                subscribeToNewsletter // Subscribe to newsletter
        );

        // Convert RegisterDto to JSON using JsonConverter
        try {
            jsonRequestBody = JsonConverter.fromDtoToJson(registerDto);
            AuditLogger.logInfo("Converted RegisterDto to JSON successfully.");
        } catch (JsonConverter.JsonConverterException e) {
            AuditLogger.logError("Error converting RegisterDto to JSON", e);
            throw new DtoConversionFailureException("Error converting RegisterDto to JSON", e);
        }
    }

    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testRegisterAdmin_SuccessfulRegistration(ITestResult result) {
        // Log the start of the test
        AuditLogger.logInfo("Starting the test: Successful registration for admin user.");

        // Use the endpoint, not the full URL
        String endpoint = AuthEndpoints.REGISTER;  // e.g., "/register"

        // Log the registration request being made
        AuditLogger.logInfo("Sending POST request to " + endpoint + " with email: " + email);

        // Execute the HTTP POST request to the /register endpoint
        Response response = getHttpRequestExecutor().executeRequest(HttpMethod.POST, endpoint, jsonRequestBody, null);

        // Validate the status code (should be 201 for successful registration)
        ApiValidator.validateStatusCode(response, 201);
        AuditLogger.logInfo("Received 201 Created response for registration.");

        // Validate response time (should be below 2000ms)
        try {
            ApiValidator.validateResponseTime(response, 2000);
            AuditLogger.logInfo("Response time is within acceptable range.");
        } catch (TimeoutException | java.util.concurrent.TimeoutException e) {
            AuditLogger.logError("Response time exceeded the threshold: " + e.getMessage());
            fail("Response time exceeded the threshold: " + e.getMessage());
        }

        // Validate the content type (should be JSON)
        ApiValidator.validateContentType(response, ContentType.JSON.toString());
        AuditLogger.logInfo("Response content type is JSON.");

        // Validate the response body using matchers
        response.then().body("data.firstName", equalTo(firstName));
        response.then().body("data.lastName", equalTo(lastName));
        response.then().body("data.email", equalTo(email));
        response.then().body("data.gender", equalTo(gender));
        response.then().body("data.subscribeToNewsletter", equalTo(subscribeToNewsletter));
        AuditLogger.logInfo("Validated response body for user data.");

        // Validate that the response contains specific fields (e.g., "data.id" should be present)
        response.then().body("data.id", notNullValue());
        AuditLogger.logInfo("Validated presence of 'data.id' field in response.");

        // Ensure the response does not contain any unexpected error messages
        ApiValidator.validateErrorMessage(response, "");
        AuditLogger.logInfo("Validated that no error messages are present in the response.");

        // Optionally, validate the response against a JSON schema for structure (optional but recommended)
        ApiValidator.validateSchema(response, "register_response_schema.json");
        AuditLogger.logInfo("Response schema validation passed.");
    }
}
