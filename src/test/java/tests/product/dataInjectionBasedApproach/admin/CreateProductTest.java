package tests.product.dataInjectionBasedApproach.admin;
import auditlogging.AuditLogger;
import data.dataInjectorBasedApproach.ProductMapProvider;
import exceptions.JwtTokenException;
import exceptions.PojoConversionFailureException;
import io.restassured.response.Response;
import mapper.JsonConverter;
import models.pojos.Product;
import org.junit.Before;
import org.testng.annotations.Test;
import base.TestBase;
import endpoints.product.ProductEndpoints;
import enums.HttpMethod;
import exceptions.AuthorizationException;
import retry.RetryAnalyzer;
import validations.ApiValidator;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.testng.AssertJUnit.assertFalse;


public class CreateProductTest extends TestBase {

    private String jsonRequestBody;
    public static String productId;  // Make it static to be shared between tests

    @Before
    public void setUp() throws JwtTokenException, PojoConversionFailureException {
        // Ensure JWT token is available and not empty
        String jwtToken = getJwtToken();
        if (jwtToken == null || jwtToken.isEmpty()) {
            AuditLogger.logError("JWT token is not available. Ensure the login test is run first.");
            throw new JwtTokenException("JWT token is not available. Ensure the login test is run first.");
        }

        // Extract the user role from the JWT token if not already set
        String userRole = getUserRole();
        if (userRole == null || userRole.isEmpty()) {
            userRole = security.SecurityManager.getInstance().getUserRole();
        }

        AuditLogger.logInfo("User role has been set to: " + userRole);

        // Create the product using the ProductMapProvider
        Product product = ProductMapProvider.createProduct(); // Generate product data

        // Convert the Product POJO to JSON using JsonConverter
        try {
            jsonRequestBody = JsonConverter.fromDtoToJson(product); // Serialize the Product object to JSON
            AuditLogger.logInfo("Product JSON request body created successfully.");
        } catch (JsonConverter.JsonConverterException e) {
            AuditLogger.logError("Error converting Product to JSON", e);
            throw new PojoConversionFailureException("Error converting Product to JSON", e);
        }
    }

    // Positive Scenario: Admin should be able to create the product
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testCreateProduct_AdminAuthorization_Success() {
        // Ensure the user is an admin by checking the role from the setup
        String userRole = getUserRole();
        if (!"admin".equals(userRole)) {
            AuditLogger.logError("User is not authorized to create product. Admin role is required.");
            throw new AuthorizationException("User is not authorized to create product. Admin role is required.");
        }

        AuditLogger.logInfo("Admin role confirmed. Executing POST request to create product...");

        // Execute the HTTP POST request to create the product and pass the JWT token
        Response response = getHttpRequestExecutor().executeRequest(HttpMethod.POST, ProductEndpoints.CREATE_PRODUCT, jsonRequestBody, getJwtToken());

        // Validate the status code (should be 201 for successful creation)
        ApiValidator.validateStatusCode(response, 201);
        AuditLogger.logInfo("Product creation successful. Status code validated.");

        // Extract the productId from the response and store it for later use
        productId = response.jsonPath().getString("data.id");  // Assuming the productId is in "data.id"
        AuditLogger.logInfo("Product ID extracted: " + productId);

        // Validate that the productId is extracted correctly
        assertNotNull("Product ID should not be null", productId);
        assertFalse("Product ID should not be empty", productId.isEmpty());

        // Validate the content type (should be JSON)
        ApiValidator.validateContentType(response, "application/json");
        AuditLogger.logInfo("Content type validated as JSON.");

        // Validate the response body using matchers
        response.then().body("data.productName", equalTo("Test Product"));
        response.then().body("data.productDescription", equalTo("This is a test product"));
        response.then().body("data.price", equalTo(29.99));
        response.then().body("data.quantity", equalTo(10));
        response.then().body("data.category", equalTo("Electronics"));
        response.then().body("data.sku", equalTo("TEST123"));

        // Ensure the response contains specific fields (e.g., "data.id" should be present)
        response.then().body("data.id", notNullValue());
        AuditLogger.logInfo("Response body validated for product details.");

        // Optionally, validate the response against a JSON schema for structure (optional but recommended)
        ApiValidator.validateSchema(response, "create_product_response_schema.json");
        AuditLogger.logInfo("Response schema validated against 'create_product_response_schema.json'.");

    }

    // Negative Scenario: Customer should not be able to create the product
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testCreateProduct_UnauthorizedAccess() {
        // Simulate unauthorized access if the user is a customer
        String userRole = getUserRole();
        if ("customer".equals(userRole)) {
            AuditLogger.logInfo("User is a customer. Unauthorized to create product.");

            // Execute the HTTP POST request and expect unauthorized response (403 Forbidden)
            Response response = getHttpRequestExecutor().executeRequest(HttpMethod.POST, ProductEndpoints.CREATE_PRODUCT, jsonRequestBody, getJwtToken());

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);
            AuditLogger.logInfo("Unauthorized response received. Status code validated.");

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only admin can create products");
            AuditLogger.logInfo("Error message validated: Unauthorized: Only admin can create products.");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");
            AuditLogger.logInfo("Error response schema validated against 'unauthorized_error_response_schema.json'.");
        } else {
            AuditLogger.logInfo("Test skipped: The user is not a customer.");
        }
    }
}
