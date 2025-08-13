package tests.cart.customer;
import auditlogging.AuditLogger;
import base.TestBase;
import endpoints.cart.CartEndpoints;
import enums.HttpMethod;
import exceptions.AuthorizationException;
import exceptions.DtoConversionFailureException;
import exceptions.JwtTokenException;
import io.restassured.response.Response;
import mapper.JsonConverter;
import models.dtos.CartDto;
import models.dtos.CartItemDto;
import org.junit.Before;
import org.testng.annotations.Test;
import retry.RetryAnalyzer;
import validations.ApiValidator;
import static org.hamcrest.Matchers.*;
import static org.testng.AssertJUnit.assertFalse;
import static org.testng.AssertJUnit.assertNotNull;
import java.util.Collections;  // For creating a list with a single CartItemDto



public class AddItemToCartTest extends TestBase {

    private CartDto cartDto;  // CartDto to hold the product and quantity
    private String jsonRequestBody;
    public static String cartItemId;  // To store the cart item ID for later tests

    // Sample product details for the cart
    private String productId = "productId123";
    private int quantity = 2;
    private double price = 199.99;
    private String productName = "Gaming Laptop";
    private String productImage = "http://example.com/product123.jpg";

    @Before
    public void setUp() throws JwtTokenException, DtoConversionFailureException {
        // Log the start of the setup process
        AuditLogger.logInfo("Setting up test data for Add Item to Cart test.");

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
            AuditLogger.logError("User is not authorized to add items to the cart. Customer role is required.");
            throw new AuthorizationException("User is not authorized to add items to the cart. Customer role is required.");
        }

        // Log the user role for debugging
        AuditLogger.logInfo("User Role: " + userRole);

        // Initialize the CartItemDto with sample data
        CartItemDto cartItemDto = new CartItemDto(
                productId,         // Product ID
                quantity,          // Quantity
                price,             // Price
                productName,       // Product Name
                productImage       // Product Image URL
        );

        // Create the CartDto using the CartItemDto
        cartDto = new CartDto(
                this.getUserId(),  // Use userId from TestBase
                Collections.singletonList(cartItemDto)  // Pass the CartItemDto list (one item in this case)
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

    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testAddItemToCart_CustomerAuthorization_Success() {
        // Log the start of the test case
        AuditLogger.logInfo("Starting the test: Add Item to Cart - Customer Authorization Success.");

        // Use the endpoint for adding an item to the cart
        String endpoint = CartEndpoints.ADD_ITEM_TO_CART;  // e.g., "/cart/add"
        AuditLogger.logInfo("Sending POST request to " + endpoint + " with cart item details.");

        // Execute the HTTP POST request to add the item to the cart
        Response addResponse = getHttpRequestExecutor().executeRequest(HttpMethod.POST, endpoint, jsonRequestBody, getJwtToken());

        // Log the response body for debugging
        AuditLogger.logInfo("Response Body: " + addResponse.body().asString());

        // Validate the status code (should be 201 for successful creation)
        ApiValidator.validateStatusCode(addResponse, 201);
        AuditLogger.logInfo("Received 201 Created response for adding item to cart.");

        // Extract the cartItemId from the response and store it for later use
        cartItemId = addResponse.jsonPath().getString("data.cartItemId");  // Assuming the cartItemId is in "data.cartItemId"

        // Validate that the cartItemId is extracted correctly
        assertNotNull("Cart Item ID should not be null", cartItemId);
        assertFalse("Cart Item ID should not be empty", cartItemId.isEmpty());
        AuditLogger.logInfo("Extracted Cart Item ID: " + cartItemId);

        // Validate the content type (should be JSON)
        ApiValidator.validateContentType(addResponse, "application/json");
        AuditLogger.logInfo("Validated response content type as JSON.");

        // Validate the response body using matchers
        addResponse.then().body("data.userId", equalTo(getUserId()));  // Check userId
        addResponse.then().body("data.items[0].productId", equalTo(productId));  // Check productId
        addResponse.then().body("data.items[0].quantity", equalTo(quantity));  // Check quantity
        addResponse.then().body("data.items[0].price", equalTo(price));  // Check price
        addResponse.then().body("data.items[0].productName", equalTo(productName));  // Check product name
        addResponse.then().body("data.items[0].productImage", equalTo(productImage));  // Check product image
        AuditLogger.logInfo("Validated response body with cart item details.");

        // Ensure the response contains specific fields (e.g., "data.cartItemId" should be present)
        addResponse.then().body("data.cartItemId", notNullValue());
        AuditLogger.logInfo("Validated presence of cartItemId in the response.");

        // Optionally, validate the response against a JSON schema for structure
        ApiValidator.validateSchema(addResponse, "add_item_to_cart_response_schema.json");
        AuditLogger.logInfo("Response schema validation passed.");
    }

    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testAddItemToCart_AdminUnauthorized() {
        // Log the start of the test case
        AuditLogger.logInfo("Starting the test: Add Item to Cart - Admin Unauthorized.");

        // Simulate unauthorized access if the user is an admin
        String userRole = getUserRole();
        if ("admin".equals(userRole)) {
            // Execute the HTTP POST request and expect an unauthorized response (403 Forbidden)

            // Separate the endpoint for adding items to the cart into a variable
            String addItemToCartEndpoint = CartEndpoints.ADD_ITEM_TO_CART;
            AuditLogger.logInfo("Sending POST request to " + addItemToCartEndpoint + " as an admin (unauthorized).");

            // First, add some items to the cart before clearing
            Response addResponse = getHttpRequestExecutor().executeRequest(HttpMethod.POST, addItemToCartEndpoint, jsonRequestBody, getJwtToken());

            // Log the response body for debugging
            AuditLogger.logInfo("Response Body (Admin Test): " + addResponse.body().asString());

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(addResponse, 403);
            AuditLogger.logInfo("Received 403 Forbidden response for admin attempting to add item to cart.");

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(addResponse, "Unauthorized: Only customers can add items to the cart");
            AuditLogger.logInfo("Validated error message for unauthorized admin access.");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(addResponse, "unauthorized_error_response_schema.json");
            AuditLogger.logInfo("Error response schema validation passed.");
        }
    }
}
