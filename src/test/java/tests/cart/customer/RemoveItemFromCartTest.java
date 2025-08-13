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





public class RemoveItemFromCartTest extends TestBase {

    private CartDto cartDto;  // CartDto to hold the product and quantity
    private String jsonRequestBody;
    public static String cartItemId;  // To store the cart item ID for later tests

    @Before
    public void setUp() throws JwtTokenException, DtoConversionFailureException {
        // Log the start of the setup process
        AuditLogger.logInfo("Setting up test data for Remove Item from Cart test.");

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
            AuditLogger.logError("User is not authorized to remove items from the cart. Customer role is required.");
            throw new AuthorizationException("User is not authorized to remove items from the cart. Customer role is required.");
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

    // Positive Scenario: Customer should be able to remove an item from the cart
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testRemoveItemFromCart_CustomerAuthorization_Success() {
        // Log the start of the test case
        AuditLogger.logInfo("Starting the test: Remove Item from Cart - Customer Authorization Success.");

        // Ensure the user is a customer by checking the role from the setup
        String userRole = getUserRole();
        if (!"customer".equals(userRole)) {
            AuditLogger.logError("User is not authorized to remove items from the cart. Customer role is required.");
            throw new AuthorizationException("User is not authorized to remove items from the cart. Customer role is required.");
        }

        // Endpoint for adding an item to the cart
        String addItemEndpoint = CartEndpoints.ADD_ITEM_TO_CART;

        // First, add the item to the cart before removing it
        Response addResponse = getHttpRequestExecutor().executeRequest(HttpMethod.POST, addItemEndpoint, jsonRequestBody, getJwtToken());
        ApiValidator.validateStatusCode(addResponse, 201);
        AuditLogger.logInfo("Successfully added item to the cart.");

        // Extract the cartItemId from the response and store it for later use
        cartItemId = addResponse.jsonPath().getString("data.cartItemId");  // Assuming the cartItemId is in "data.cartItemId"
        assertNotNull("Cart Item ID should not be null", cartItemId);
        assertFalse("Cart Item ID should not be empty", cartItemId.isEmpty());
        AuditLogger.logInfo("Extracted Cart Item ID: " + cartItemId);

        // Separate the remove endpoint URL into a variable
        String removeItemEndpoint = CartEndpoints.REMOVE_ITEM_FROM_CART.replace("{cartItemId}", cartItemId);

        // Now, remove the item from the cart using the endpoint variable
        Response removeResponse = getHttpRequestExecutor().executeRequest(HttpMethod.DELETE, removeItemEndpoint, null, getJwtToken());

        // Validate the status code (should be 200 for successful removal)
        ApiValidator.validateStatusCode(removeResponse, 200);
        AuditLogger.logInfo("Successfully removed item from the cart.");

        // Validate the content type (should be JSON)
        ApiValidator.validateContentType(removeResponse, "application/json");

        // Validate the response body to check that the item has been removed
        removeResponse.then().body("data.cartItemId", equalTo(cartItemId));  // Ensure that cartItemId is returned
        removeResponse.then().body("data.message", equalTo("Item removed successfully")); // Check success message
        AuditLogger.logInfo("Validated success message: Item removed successfully.");

        // Optionally, validate the response against a JSON schema for structure
        ApiValidator.validateSchema(removeResponse, "remove_item_from_cart_response_schema.json");
        AuditLogger.logInfo("Response schema validation passed.");
    }

    // Negative Scenario: Admin should NOT be able to remove items from the cart
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testRemoveItemFromCart_AdminUnauthorized() {
        // Log the start of the test case
        AuditLogger.logInfo("Starting the test: Remove Item from Cart - Admin Unauthorized.");

        // Simulate unauthorized access if the user is an admin
        String userRole = getUserRole();
        if ("admin".equals(userRole)) {
            // Separate the remove endpoint URL into a variable
            String removeItemEndpoint = CartEndpoints.REMOVE_ITEM_FROM_CART.replace("{cartItemId}", cartItemId);

            // Execute the HTTP DELETE request and expect unauthorized response (403 Forbidden)
            Response removeResponse = getHttpRequestExecutor().executeRequest(HttpMethod.DELETE, removeItemEndpoint, null, getJwtToken());

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(removeResponse, 403);
            AuditLogger.logInfo("Received 403 Forbidden response for admin attempting to remove item from cart.");

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(removeResponse, "Unauthorized: Only customers can remove items from the cart");
            AuditLogger.logInfo("Validated error message: Unauthorized access for admin.");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(removeResponse, "unauthorized_error_response_schema.json");
            AuditLogger.logInfo("Error response schema validation passed.");
        }
    }

    // Negative Scenario: Attempt to remove a non-existent item (404 Not Found)
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testRemoveItemFromCart_ItemNotFound() {
        // Log the start of the test case
        AuditLogger.logInfo("Starting the test: Remove Item from Cart - Item Not Found.");

        // Attempt to remove a non-existent cart item (use a fake cartItemId)
        String fakeCartItemId = "nonExistentCartItemId";

        // Separate the remove endpoint URL into a variable
        String removeItemEndpoint = CartEndpoints.REMOVE_ITEM_FROM_CART.replace("{cartItemId}", fakeCartItemId);

        // Execute the HTTP DELETE request and expect not found response (404 Not Found)
        Response removeResponse = getHttpRequestExecutor().executeRequest(HttpMethod.DELETE, removeItemEndpoint, null, getJwtToken());

        // Validate the status code (should be 404 Not Found)
        ApiValidator.validateStatusCode(removeResponse, 404);
        AuditLogger.logInfo("Received 404 Not Found response for non-existent cart item.");

        // Validate the error message indicating item not found
        ApiValidator.validateErrorMessage(removeResponse, "Item not found in the cart");
        AuditLogger.logInfo("Validated error message: Item not found.");

        // Optionally, validate the error response against a JSON schema
        ApiValidator.validateSchema(removeResponse, "item_not_found_error_response_schema.json");
        AuditLogger.logInfo("Error response schema validation passed.");
    }
}
