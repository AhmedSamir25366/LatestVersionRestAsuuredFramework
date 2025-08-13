package tests.cart.customer;
import auditlogging.AuditLogger;
import exceptions.DtoConversionFailureException;
import exceptions.JwtTokenException;
import io.restassured.response.Response;
import org.junit.Before;
import org.testng.annotations.Test;
import static org.hamcrest.Matchers.*;
import base.TestBase;
import endpoints.cart.CartEndpoints;
import enums.HttpMethod;
import exceptions.AuthorizationException;
import mapper.JsonConverter;
import models.dtos.CartDto;
import models.dtos.CartItemDto;
import retry.RetryAnalyzer;
import validations.ApiValidator;
import static org.testng.AssertJUnit.assertFalse;
import static org.testng.AssertJUnit.assertNotNull;
import java.util.Collections;  // For creating a list with a single CartItemDto




public class UpdateItemQuantityTest extends TestBase {

    private CartDto cartDto;  // CartDto to hold the product and quantity
    private String jsonRequestBody;
    public static String cartItemId;  // To store the cart item ID for later tests

    @Before
    public void setUp() throws JwtTokenException, DtoConversionFailureException {
        // Log the start of the setup process
        AuditLogger.logInfo("Setting up test data for Update Item Quantity test.");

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
            AuditLogger.logError("User is not authorized to update items in the cart. Customer role is required.");
            throw new AuthorizationException("User is not authorized to update items in the cart. Customer role is required.");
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

    // Positive Scenario: Customer should be able to update item quantity in the cart
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testUpdateItemQuantity_CustomerAuthorization_Success() throws DtoConversionFailureException {
        // Log the start of the test case
        AuditLogger.logInfo("Starting the test: Update Item Quantity - Customer Authorization Success.");

        // Ensure the user is a customer by checking the role from the setup
        String userRole = getUserRole();
        if (!"customer".equals(userRole)) {
            AuditLogger.logError("User is not authorized to update items in the cart. Customer role is required.");
            throw new AuthorizationException("User is not authorized to update items in the cart. Customer role is required.");
        }

        // First, add the item to the cart before updating the quantity
        Response addResponse = getHttpRequestExecutor().executeRequest(HttpMethod.POST, CartEndpoints.ADD_ITEM_TO_CART, jsonRequestBody, getJwtToken());
        ApiValidator.validateStatusCode(addResponse, 201);
        AuditLogger.logInfo("Successfully added item to the cart.");

        // Extract the cartItemId from the response and store it for later use
        cartItemId = addResponse.jsonPath().getString("data.cartItemId");  // Assuming the cartItemId is in "data.cartItemId"
        assertNotNull("Cart Item ID should not be null", cartItemId);
        assertFalse("Cart Item ID should not be empty", cartItemId.isEmpty());
        AuditLogger.logInfo("Extracted Cart Item ID: " + cartItemId);

        // Update the quantity of the cart item (increase quantity to 5)
        CartItemDto updatedCartItemDto = new CartItemDto(
                "productId123",       // Example productId (ensure this is valid)
                5,                    // Updated quantity to 5
                199.99,               // Price (price remains the same)
                "Gaming Laptop",      // Product Name (unchanged)
                "http://example.com/product123.jpg"  // Product Image URL (unchanged)
        );

        // Create a new CartDto with updated CartItemDto
        cartDto = new CartDto(this.getUserId(), Collections.singletonList(updatedCartItemDto)); // Rebuild CartDto with updated CartItem

        // Convert updated CartDto to JSON
        try {
            jsonRequestBody = JsonConverter.fromDtoToJson(cartDto);
            AuditLogger.logInfo("Successfully converted updated CartDto to JSON.");
        } catch (JsonConverter.JsonConverterException e) {
            AuditLogger.logError("Error converting updated CartDto to JSON", e);
            throw new DtoConversionFailureException("Error converting updated CartDto to JSON", e);
        }

        // Execute the HTTP PUT request to update the item quantity in the cart
        Response updateResponse = getHttpRequestExecutor().executeRequest(HttpMethod.PUT, CartEndpoints.UPDATE_ITEM_QUANTITY.replace("{cartItemId}", cartItemId), jsonRequestBody, getJwtToken());

        // Validate the status code (should be 200 for successful update)
        ApiValidator.validateStatusCode(updateResponse, 200);
        AuditLogger.logInfo("Successfully updated item quantity in the cart.");

        // Validate the content type (should be JSON)
        ApiValidator.validateContentType(updateResponse, "application/json");

        // Validate the response body using matchers
        updateResponse.then().body("data.userId", equalTo(getUserId()));  // Check the userId is correct
        updateResponse.then().body("data.items[0].productId", equalTo("productId123"));  // Check productId
        updateResponse.then().body("data.items[0].quantity", equalTo(5));  // Check updated quantity
        updateResponse.then().body("data.items[0].price", equalTo(199.99));  // Check price
        updateResponse.then().body("data.items[0].productName", equalTo("Gaming Laptop"));  // Check product name
        updateResponse.then().body("data.items[0].productImage", equalTo("http://example.com/product123.jpg"));  // Check product image
        AuditLogger.logInfo("Validated the updated response body.");

        // Ensure the response contains specific fields (e.g., "data.cartItemId" should be present)
        updateResponse.then().body("data.cartItemId", notNullValue());

        // Optionally, validate the response against a JSON schema for structure
        ApiValidator.validateSchema(updateResponse, "update_item_quantity_response_schema.json");
        AuditLogger.logInfo("Response schema validation passed.");
    }

    // Negative Scenario: Admin should NOT be able to update item quantity in the cart
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testUpdateItemQuantity_AdminUnauthorized() {
        // Log the start of the test case
        AuditLogger.logInfo("Starting the test: Update Item Quantity - Admin Unauthorized.");

        // Simulate unauthorized access if the user is an admin
        String userRole = getUserRole();
        if ("admin".equals(userRole)) {
            // Execute the HTTP PUT request and expect unauthorized response (403 Forbidden)
            Response updateResponse = getHttpRequestExecutor().executeRequest(HttpMethod.PUT, CartEndpoints.UPDATE_ITEM_QUANTITY.replace("{cartItemId}", cartItemId), jsonRequestBody, getJwtToken());

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(updateResponse, 403);
            AuditLogger.logInfo("Received 403 Forbidden response for admin attempting to update item quantity.");

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(updateResponse, "Unauthorized: Only customers can update items in the cart");
            AuditLogger.logInfo("Validated error message: Unauthorized access for admin.");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(updateResponse, "unauthorized_error_response_schema.json");
            AuditLogger.logInfo("Error response schema validation passed.");
        }
    }
}
