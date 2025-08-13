package tests.cart.customer;
import auditlogging.AuditLogger;
import exceptions.DtoConversionFailureException;
import exceptions.JwtTokenException;
import io.restassured.response.Response;
import org.testng.annotations.Test;
import static org.hamcrest.Matchers.*;
import base.TestBase;
import endpoints.cart.CartEndpoints;
import enums.HttpMethod;
import exceptions.AuthorizationException;
import mapper.JsonConverter;
import models.dtos.CartDto;
import models.dtos.CartItemDto;
import org.junit.Before;
import retry.RetryAnalyzer;
import validations.ApiValidator;
import static org.testng.AssertJUnit.assertFalse;
import static org.testng.AssertJUnit.assertNotNull;
import java.util.Collections;  // For creating a list with a single CartItemDto



public class ApplyDiscountTest extends TestBase {

    private CartDto cartDto;  // CartDto to hold the product and quantity
    private String jsonRequestBody;
    public static String cartItemId;  // To store the cart item ID for later tests
    private String discountCode = "DISCOUNT10";  // Example discount code

    @Before
    public void setUp() throws JwtTokenException, DtoConversionFailureException {
        // Log the start of the setup process
        AuditLogger.logInfo("Setting up test data for Apply Discount test.");

        // Ensure JWT token is available and not empty
        String jwtToken = getJwtToken();
        if (jwtToken == null || jwtToken.isEmpty()) {
            AuditLogger.logError("JWT token is not available. Ensure the login test is run first.");
            throw new JwtTokenException("JWT token is not available. Ensure the login test is run first.");
        }

        // Log the token for debugging
        AuditLogger.logInfo("JWT Token: " + jwtToken);

        // Ensure the user is a customer before proceeding
        String userRole = getUserRole();
        if (!"customer".equals(userRole)) {
            AuditLogger.logError("User is not authorized to apply a discount. Customer role is required.");
            throw new AuthorizationException("User is not authorized to apply a discount. Customer role is required.");
        }

        // Log the user role for debugging
        AuditLogger.logInfo("User Role: " + userRole);

        // Initialize the CartItemDto with sample data
        CartItemDto cartItemDto = new CartItemDto(
                "productId123",       // Example productId (ensure this is valid)
                2,                    // Quantity to add
                199.99,               // Price (example price for the product)
                "Gaming Laptop",      // Product Name (example name for display purposes)
                "http://example.com/product123.jpg"  // Product Image URL (example image for UI purposes)
        );

        // Create a list of CartItemDto (CartDto expects a list)
        cartDto = new CartDto(
                this.getUserId(),                          // Use userId from TestBase
                Collections.singletonList(cartItemDto) // Pass the CartItemDto list (single item in this case)
        );

        // Convert CartDto to JSON using JsonConverter
        try {
            jsonRequestBody = JsonConverter.fromDtoToJson(cartDto);
            AuditLogger.logInfo("Successfully converted CartDto to JSON.");
        } catch (JsonConverter.JsonConverterException e) {
            AuditLogger.logError("Error converting CartDto to JSON", e);
            throw new DtoConversionFailureException("Error converting CartDto to JSON", e);
        }
    }

    // Positive Scenario: Customer should be able to apply a discount to the cart
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testApplyDiscount_CustomerAuthorization_Success() {
        // Log the start of the test case
        AuditLogger.logInfo("Starting the test: Apply Discount - Customer Authorization Success.");

        // Ensure the user is a customer by checking the role from the setup
        String userRole = getUserRole();
        if (!"customer".equals(userRole)) {
            AuditLogger.logError("User is not authorized to apply a discount. Customer role is required.");
            throw new AuthorizationException("User is not authorized to apply a discount. Customer role is required.");
        }

        // First, add some items to the cart before applying the discount
        Response addResponse = getHttpRequestExecutor().executeRequest(HttpMethod.POST, CartEndpoints.ADD_ITEM_TO_CART, jsonRequestBody, getJwtToken());
        ApiValidator.validateStatusCode(addResponse, 201);
        AuditLogger.logInfo("Successfully added item to the cart.");

        // Extract the cartItemId from the response and store it for later use
        cartItemId = addResponse.jsonPath().getString("data.cartItemId");  // Assuming the cartItemId is in "data.cartItemId"
        assertNotNull("Cart Item ID should not be null", cartItemId);
        assertFalse("Cart Item ID should not be empty", cartItemId.isEmpty());
        AuditLogger.logInfo("Extracted Cart Item ID: " + cartItemId);

        // Now, apply a discount to the cart
        String applyDiscountEndpoint = CartEndpoints.APPLY_DISCOUNT.replace("{discountCode}", discountCode);
        AuditLogger.logInfo("Applying discount with code: " + discountCode);
        Response applyDiscountResponse = getHttpRequestExecutor().executeRequest(HttpMethod.POST, applyDiscountEndpoint, null, getJwtToken());

        // Validate the status code (should be 200 for successful discount application)
        ApiValidator.validateStatusCode(applyDiscountResponse, 200);
        AuditLogger.logInfo("Successfully applied discount to the cart.");

        // Validate the content type (should be JSON)
        ApiValidator.validateContentType(applyDiscountResponse, "application/json");

        // Validate the response body to check the discount has been applied
        applyDiscountResponse.then().body("data.discountCode", equalTo(discountCode)); // Check the discount code
        applyDiscountResponse.then().body("data.discountAmount", greaterThan(0)); // Ensure that a discount amount is applied
        AuditLogger.logInfo("Validated discount code and amount in the response.");

        // Ensure the response contains specific fields (e.g., "data.discountCode" should be present)
        applyDiscountResponse.then().body("data.discountCode", notNullValue());
        applyDiscountResponse.then().body("data.discountAmount", notNullValue());

        // Optionally, validate the response against a JSON schema for structure
        ApiValidator.validateSchema(applyDiscountResponse, "apply_discount_response_schema.json");
        AuditLogger.logInfo("Response schema validation passed.");
    }

    // Negative Scenario: Customer applies an invalid discount code
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testApplyDiscount_InvalidCode() {
        // Log the start of the test case
        AuditLogger.logInfo("Starting the test: Apply Discount - Invalid Code.");

        // Invalid discount code
        String invalidDiscountCode = "INVALIDCODE";

        // Separate the Apply Discount endpoint into a variable
        String applyInvalidDiscountEndpoint = CartEndpoints.APPLY_DISCOUNT.replace("{discountCode}", invalidDiscountCode);

        // Execute the HTTP POST request to apply the invalid discount
        Response applyDiscountResponse = getHttpRequestExecutor().executeRequest(HttpMethod.POST, applyInvalidDiscountEndpoint, null, getJwtToken());

        // Validate the status code (should be 400 Bad Request)
        ApiValidator.validateStatusCode(applyDiscountResponse, 400);
        AuditLogger.logInfo("Received 400 Bad Request response for invalid discount code.");

        // Validate the error message indicating invalid discount code
        ApiValidator.validateErrorMessage(applyDiscountResponse, "Invalid discount code");
        AuditLogger.logInfo("Validated error message: Invalid discount code.");

        // Optionally, validate the error response against a JSON schema
        ApiValidator.validateSchema(applyDiscountResponse, "invalid_discount_error_response_schema.json");
        AuditLogger.logInfo("Error response schema validation passed.");
    }

    // Negative Scenario: Admin should NOT be able to apply a discount to the cart
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testApplyDiscount_AdminUnauthorized() {
        // Log the start of the test case
        AuditLogger.logInfo("Starting the test: Apply Discount - Admin Unauthorized.");

        // Simulate unauthorized access if the user is an admin
        String userRole = getUserRole();
        if ("admin".equals(userRole)) {
            // Execute the HTTP POST request and expect unauthorized response (403 Forbidden)
            String applyDiscountEndpoint = CartEndpoints.APPLY_DISCOUNT.replace("{discountCode}", discountCode);
            Response applyDiscountResponse = getHttpRequestExecutor().executeRequest(HttpMethod.POST, applyDiscountEndpoint, null, getJwtToken());

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(applyDiscountResponse, 403);
            AuditLogger.logInfo("Received 403 Forbidden response for admin attempting to apply discount.");

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(applyDiscountResponse, "Unauthorized: Only customers can apply a discount");
            AuditLogger.logInfo("Validated error message: Unauthorized access for admin.");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(applyDiscountResponse, "unauthorized_error_response_schema.json");
            AuditLogger.logInfo("Error response schema validation passed.");
        }
    }
}
