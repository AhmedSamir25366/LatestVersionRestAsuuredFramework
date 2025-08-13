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



public class ClearCartTest extends TestBase {

    private CartDto cartDto;  // CartDto to hold the product and quantity
    private String jsonRequestBody;
    public static String cartItemId;  // To store the cart item ID for later tests

    @Before
    public void setUp() throws JwtTokenException, DtoConversionFailureException {
        // Log the start of the setup process
        AuditLogger.logInfo("Setting up test data for Clear Cart test.");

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
            AuditLogger.logError("User is not authorized to clear the cart. Customer role is required.");
            throw new AuthorizationException("User is not authorized to clear the cart. Customer role is required.");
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
                Collections.singletonList(cartItemDto)     // Pass the CartItemDto list (single item in this case)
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

    // Positive Scenario: Customer should be able to clear the cart (remove all items)
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testClearCart_CustomerAuthorization_Success() {
        // Log the start of the test case
        AuditLogger.logInfo("Starting the test: Clear Cart - Customer Authorization Success.");

        // Ensure the user is a customer by checking the role from the setup
        String userRole = getUserRole();
        if (!"customer".equals(userRole)) {
            AuditLogger.logError("User is not authorized to clear the cart. Customer role is required.");
            throw new AuthorizationException("User is not authorized to clear the cart. Customer role is required.");
        }

        // First, add some items to the cart before clearing
        Response addResponse = getHttpRequestExecutor().executeRequest(HttpMethod.POST, CartEndpoints.ADD_ITEM_TO_CART, jsonRequestBody, getJwtToken());
        ApiValidator.validateStatusCode(addResponse, 201);
        AuditLogger.logInfo("Successfully added item to the cart.");

        // Extract the cartItemId from the response and store it for later use
        cartItemId = addResponse.jsonPath().getString("data.cartItemId");  // Assuming the cartItemId is in "data.cartItemId"
        assertNotNull("Cart Item ID should not be null", cartItemId);
        assertFalse("Cart Item ID should not be empty", cartItemId.isEmpty());
        AuditLogger.logInfo("Extracted Cart Item ID: " + cartItemId);

        // Separate the Clear Cart endpoint into a variable
        String clearCartEndpoint = CartEndpoints.CLEAR_CART;

        // Now, clear the cart (remove all items)
        Response clearCartResponse = getHttpRequestExecutor().executeRequest(HttpMethod.DELETE, clearCartEndpoint, null, getJwtToken());

        // Validate the status code (should be 200 for successful removal)
        ApiValidator.validateStatusCode(clearCartResponse, 200);
        AuditLogger.logInfo("Successfully cleared the cart.");

        // Validate the content type (should be JSON)
        ApiValidator.validateContentType(clearCartResponse, "application/json");

        // Validate the response body to check that the cart has been cleared
        clearCartResponse.then().body("data.message", equalTo("Cart cleared successfully")); // Check success message
        AuditLogger.logInfo("Validated success message: Cart cleared successfully.");

        // Ensure the response contains specific fields (e.g., "data.message" should be present)
        clearCartResponse.then().body("data.message", notNullValue());

        // Optionally, validate the response against a JSON schema for structure
        ApiValidator.validateSchema(clearCartResponse, "clear_cart_response_schema.json");
        AuditLogger.logInfo("Response schema validation passed.");
    }

    // Negative Scenario: Admin should NOT be able to clear the cart
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testClearCart_AdminUnauthorized() {
        // Log the start of the test case
        AuditLogger.logInfo("Starting the test: Clear Cart - Admin Unauthorized.");

        // Simulate unauthorized access if the user is an admin
        String userRole = getUserRole();
        if ("admin".equals(userRole)) {
            // Separate the Clear Cart endpoint into a variable
            String clearCartEndpoint = CartEndpoints.CLEAR_CART;

            // Execute the HTTP DELETE request and expect unauthorized response (403 Forbidden)
            Response clearCartResponse = getHttpRequestExecutor().executeRequest(HttpMethod.DELETE, clearCartEndpoint, null, getJwtToken());

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(clearCartResponse, 403);
            AuditLogger.logInfo("Received 403 Forbidden response for admin attempting to clear the cart.");

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(clearCartResponse, "Unauthorized: Only customers can clear the cart");
            AuditLogger.logInfo("Validated error message: Unauthorized access for admin.");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(clearCartResponse, "unauthorized_error_response_schema.json");
            AuditLogger.logInfo("Error response schema validation passed.");
        }
    }

    // Negative Scenario: Attempt to clear the cart when the cart is already empty
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testClearCart_EmptyCart() {
        // Log the start of the test case
        AuditLogger.logInfo("Starting the test: Clear Cart - Empty Cart.");

        // Attempt to clear an already empty cart
        String clearCartEndpoint = CartEndpoints.CLEAR_CART;

        Response clearCartResponse = getHttpRequestExecutor().executeRequest(HttpMethod.DELETE, clearCartEndpoint, null, getJwtToken());

        // Validate the status code (should be 404 Not Found or 400 Bad Request depending on the API design)
        ApiValidator.validateStatusCode(clearCartResponse, 400);
        AuditLogger.logInfo("Received 400 Bad Request response for empty cart.");

        // Validate the error message indicating that the cart is already empty
        ApiValidator.validateErrorMessage(clearCartResponse, "Cart is already empty");
        AuditLogger.logInfo("Validated error message: Cart is already empty.");

        // Optionally, validate the error response against a JSON schema
        ApiValidator.validateSchema(clearCartResponse, "empty_cart_error_response_schema.json");
        AuditLogger.logInfo("Error response schema validation passed.");
    }
}


