package tests.payment.customer;
import auditlogging.AuditLogger;
import endpoints.payment.PaymentEndpoints;
import exceptions.AuthorizationException;
import exceptions.DtoConversionFailureException;
import exceptions.JwtTokenException;
import io.restassured.response.Response;
import mapper.JsonConverter;
import models.dtos.DiscountRequestDto;
import org.junit.Before;
import base.TestBase;
import enums.HttpMethod;
import org.testng.annotations.Test;
import retry.RetryAnalyzer;
import validations.ApiValidator;
import static org.hamcrest.Matchers.*;




public class ApplyDiscountTest extends TestBase {

    private DiscountRequestDto discountRequestDto;
    private String jsonRequestBody;
    public static String orderId = "orderId123";  // Example order ID
    private String userId;  // Dynamically fetched userId
    private String jwtToken;  // Dynamically fetched JWT token
    private String userRole;  // Dynamically fetched userRole

    @Before
    public void setUp() throws JwtTokenException, DtoConversionFailureException {
        AuditLogger.logInfo("Setting up ApplyDiscountTest...");

        // Ensure JWT token is available and not empty
        jwtToken = getJwtToken();  // Assuming getJwtToken() retrieves the JWT dynamically
        if (jwtToken == null || jwtToken.isEmpty()) {
            AuditLogger.logError("JWT token is not available. Ensure the login test is run first.");
            throw new JwtTokenException("JWT token is not available. Ensure the login test is run first.");
        }
        AuditLogger.logInfo("JWT token successfully fetched.");

        // Dynamically fetch the userId and userRole (similar to the GetPaymentByIdTest setup)
        userId = getUserId();  // This should be defined in your test framework or helper methods
        userRole = getUserRole();  // This fetches the user role (should return "customer" or "admin")

        // Initialize DiscountRequestDto object with some sample data
        discountRequestDto = new DiscountRequestDto(
                orderId,             // Order ID to apply discount on
                20.00,               // Discount amount (e.g., $20)
                "SUMMER2025",        // Discount code
                userId               // Dynamically fetched User ID applying the discount
        );

        // Convert DiscountRequestDto to JSON using JsonConverter
        try {
            jsonRequestBody = JsonConverter.fromDtoToJson(discountRequestDto);
            AuditLogger.logInfo("DiscountRequestDto successfully converted to JSON.");
        } catch (JsonConverter.JsonConverterException e) {
            AuditLogger.logError("Error converting DiscountRequestDto to JSON: " + e.getMessage());
            throw new DtoConversionFailureException("Error converting DiscountRequestDto to JSON", e);
        }
    }

    // Positive Scenario: Customer should be able to apply a discount
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testApplyDiscount_CustomerAuthorization_Success() {
        AuditLogger.logInfo("Executing testApplyDiscount_CustomerAuthorization_Success...");

        // Ensure the user is a customer
        if (!"customer".equals(userRole)) {
            AuditLogger.logError("User is not authorized to apply discount. Customer role is required.");
            throw new AuthorizationException("User is not authorized to apply discount. Customer role is required.");
        }

        // Log the user role
        AuditLogger.logInfo("User role is: " + userRole);

        // Execute the HTTP POST request to apply the discount to the order
        Response response = getHttpRequestExecutor().executeRequest(
                HttpMethod.POST,
                PaymentEndpoints.APPLY_DISCOUNT.replace("{orderId}", orderId),
                jsonRequestBody,
                jwtToken  // Use dynamic JWT token
        );

        // Validate the status code (should be 200 for success)
        ApiValidator.validateStatusCode(response, 200);

        // Validate the response body using matchers
        response.then().body("data.orderId", equalTo(orderId));
        response.then().body("data.discountAmount", equalTo(20.00));  // Discount applied
        response.then().body("data.finalAmount", equalTo(80.00));    // Final amount after applying the discount

        // Validate the success message
        response.then().body("data.message", equalTo("Discount applied successfully"));

        // Optionally, validate the response against a JSON schema
        ApiValidator.validateSchema(response, "apply_discount_response_schema.json");

        AuditLogger.logInfo("Discount successfully applied for customer with orderId: " + orderId);
    }

    // Negative Scenario: Admin should not be able to apply a discount
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testApplyDiscount_Admin_Unauthorized() {
        AuditLogger.logInfo("Executing testApplyDiscount_Admin_Unauthorized...");

        // Simulate the case where an admin tries to apply a discount
        if ("admin".equals(userRole)) {
            // Log the role before attempting to apply the discount
            AuditLogger.logInfo("User role is: " + userRole);

            // Execute the HTTP POST request to apply the discount and expect an unauthorized response (403 Forbidden)
            Response response = getHttpRequestExecutor().executeRequest(
                    HttpMethod.POST,
                    PaymentEndpoints.APPLY_DISCOUNT.replace("{orderId}", orderId),
                    jsonRequestBody,
                    jwtToken  // Use dynamic JWT token
            );

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only customers can apply discounts");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");

            AuditLogger.logInfo("Admin user attempted to apply a discount and was denied.");
        } else {
            AuditLogger.logInfo("User role is not admin, skipping admin discount application test.");
        }
    }
}

