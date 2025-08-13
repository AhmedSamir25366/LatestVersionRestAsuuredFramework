package tests.product.databaseIntegrationBasedApproach.admin;
import auditlogging.AuditLogger;
import base.TestBase;
import com.fasterxml.jackson.databind.ObjectMapper;
import dao.ProductDao;
import endpoints.product.ProductEndpoints;
import enums.HttpMethod;
import exceptions.AuthorizationException;
import exceptions.JwtTokenException;
import io.restassured.response.Response;
import models.pojos.Product;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import validations.ApiValidator;;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;
import static org.testng.AssertJUnit.*;



public class CreateProductTest extends TestBase {

    // Static variable to store productId, shared between tests
    public static String productId;

    private static String jwtToken;
    private static String userRole;
    private static ProductDao productDao = new ProductDao();  // DAO instance to fetch data from DB

    @BeforeClass
    public void setUp() throws JwtTokenException {
        AuditLogger.logInfo("Setting up CreateProductTest...");

        // Fetch JWT token and user role before each test
        jwtToken = getJwtToken();
        userRole = getUserRole();

        if (jwtToken == null || jwtToken.isEmpty()) {
            AuditLogger.logError("JWT token is not available. Ensure the login test is run first.");
            throw new JwtTokenException("JWT token is not available. Ensure the login test is run first.");
        }

        if (userRole == null || userRole.isEmpty()) {
            AuditLogger.logError("User role is not available. Ensure the login test is run first.");
            throw new AuthorizationException("User role is not available. Ensure the login test is run first.");
        }

        AuditLogger.logInfo("JWT token and user role fetched successfully.");
    }

    // Positive Scenario: Admin should be able to create the product
    @Test
    public void testCreateProduct_AdminAuthorization_Success() throws Exception {
        AuditLogger.logInfo("Executing testCreateProduct_AdminAuthorization_Success...");

        // Ensure the user is an admin by checking the role
        if (!"admin".equals(userRole)) {
            AuditLogger.logError("User is not authorized to create product. Admin role is required.");
            throw new AuthorizationException("User is not authorized to create product. Admin role is required.");
        }

        // Create a product object manually
        Product product = new Product("ProductName", "ProductDescription", 10.0, 100, "Category", "SKU123");
        AuditLogger.logInfo("Creating product: " + product.toString());

        // Convert POJO to JSON using Jackson
        String jsonRequestBody = new ObjectMapper().writeValueAsString(product);

        // Execute the HTTP POST request to create the product
        Response response = getHttpRequestExecutor().executeRequest(HttpMethod.POST, ProductEndpoints.CREATE_PRODUCT, jsonRequestBody, jwtToken);

        // Log response details
        AuditLogger.logInfo("Received response for product creation.");
        AuditLogger.logInfo("Response Status Code: " + response.getStatusCode());

        // Validate the status code (should be 201 for successful creation)
        ApiValidator.validateStatusCode(response, 201);

        // Extract the productId from the response and store it in the static variable for later use
        productId = response.jsonPath().getString("data.id");  // Assuming the productId is in "data.id"
        assertNotNull("Product ID should not be null", productId);
        assertFalse("Product ID should not be empty", productId.isEmpty());

        // Validate the response body
        response.then().body("data.productName", equalTo(product.getProductName()));
        response.then().body("data.productDescription", equalTo(product.getProductDescription()));
        response.then().body("data.price", equalTo(product.getPrice()));
        response.then().body("data.quantity", equalTo(product.getQuantity()));
        response.then().body("data.category", equalTo(product.getCategory()));
        response.then().body("data.sku", equalTo(product.getSku()));

        // Ensure the response contains specific fields (e.g., "data.id" should be present)
        response.then().body("data.id", notNullValue());

        // Optionally, validate the response against a JSON schema for structure
        ApiValidator.validateSchema(response, "create_product_response_schema.json");

        AuditLogger.logInfo("Product created successfully with ID: " + productId);
    }

    // Negative Scenario: Customer should not be able to create the product
    @Test
    public void testCreateProduct_UnauthorizedAccess() throws Exception {
        AuditLogger.logInfo("Executing testCreateProduct_UnauthorizedAccess...");

        // Simulate unauthorized access if the user is a customer
        if ("customer".equals(userRole)) {
            AuditLogger.logInfo("Simulating unauthorized access for customer role.");

            // Create a product object manually
            Product product = new Product("ProductName", "ProductDescription", 10.0, 100, "Category", "SKU123");

            // Convert POJO to JSON using Jackson
            String jsonRequestBody = new ObjectMapper().writeValueAsString(product);

            // Execute the HTTP POST request and expect unauthorized response (403 Forbidden)
            Response response = getHttpRequestExecutor().executeRequest(HttpMethod.POST, ProductEndpoints.CREATE_PRODUCT, jsonRequestBody, jwtToken);

            // Log response details
            AuditLogger.logInfo("Received response for unauthorized access attempt.");
            AuditLogger.logInfo("Response Status Code: " + response.getStatusCode());

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only admin can create products");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");

            AuditLogger.logInfo("Unauthorized access test passed for customer role.");
        }
    }

    // Additional Test Case: Invalid Product Data (400 Bad Request)
    @Test
    public void testCreateProduct_InvalidData() throws Exception {
        AuditLogger.logInfo("Executing testCreateProduct_InvalidData...");

        // Create a product with invalid data: empty strings and zero values
        Product invalidProduct = new Product("", "", 0.0, 0, "", "");
        AuditLogger.logInfo("Creating product with invalid data: " + invalidProduct.toString());

        // Convert POJO to JSON using Jackson
        String jsonRequestBody = new ObjectMapper().writeValueAsString(invalidProduct);

        // Execute the HTTP POST request with invalid data and expect a 400 Bad Request
        Response response = getHttpRequestExecutor().executeRequest(HttpMethod.POST, ProductEndpoints.CREATE_PRODUCT, jsonRequestBody, jwtToken);

        // Log response details
        AuditLogger.logInfo("Received response for invalid product data submission.");
        AuditLogger.logInfo("Response Status Code: " + response.getStatusCode());

        // Validate the status code (should be 400 Bad Request)
        ApiValidator.validateStatusCode(response, 400);

        // Validate the error message (Ensure this matches what the API actually returns)
        ApiValidator.validateErrorMessage(response, "Invalid product data");

        // Optionally, validate the response against a JSON schema (if you have one)
        ApiValidator.validateSchema(response, "invalid_product_error_response_schema.json");

        AuditLogger.logInfo("Invalid data test passed, response validated.");
    }
}
