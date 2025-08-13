package tests.product.dataProvidingBasedApproach.admin;
import auditlogging.AuditLogger;
import exceptions.JwtTokenException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.response.Response;
import models.pojos.Product;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import base.TestBase;
import endpoints.product.ProductEndpoints;
import enums.HttpMethod;
import exceptions.AuthorizationException;
import data.dataProviderBasedApproach.ProductDataProvider;
import retry.RetryAnalyzer;
import validations.ApiValidator;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.testng.AssertJUnit.assertFalse;



public class CreateProductTest extends TestBase {

    // Static variable to store productId, shared between tests
    public static String productId;

    @BeforeClass
    public void setUp() throws JwtTokenException {
        // Ensure the JWT token is available for API calls
        String jwtToken = getJwtToken();
        if (jwtToken == null || jwtToken.isEmpty()) {
            AuditLogger.logError("JWT token is not available. Ensure the login test is run first.");
            throw new JwtTokenException("JWT token is not available. Ensure the login test is run first.");
        }

        // Ensure the user role is available for API authorization checks
        String userRole = getUserRole();
        if (userRole == null || userRole.isEmpty()) {
            userRole = security.SecurityManager.getInstance().getUserRole();
        }

        AuditLogger.logInfo("Test setup completed. JWT token and user role initialized.");
    }

    // Positive Scenario: Admin should be able to create the product
    @Test(dataProvider = "createProductData", dataProviderClass = ProductDataProvider.class, retryAnalyzer = RetryAnalyzer.class)
    public void testCreateProduct_AdminAuthorization_Success(Product product) throws Exception {
        // Retrieve the JWT token and user role within the test method
        String jwtToken = getJwtToken();
        String userRole = getUserRole();

        // Ensure the user is an admin by checking the role
        if (!"admin".equals(userRole)) {
            AuditLogger.logError("User is not authorized to create product. Admin role is required.");
            throw new AuthorizationException("User is not authorized to create product. Admin role is required.");
        }

        AuditLogger.logInfo("Admin role confirmed. Proceeding to create product.");

        // Convert POJO to JSON using Jackson
        String jsonRequestBody = new ObjectMapper().writeValueAsString(product);

        // Execute the HTTP POST request to create the product and pass the JWT token
        Response response = getHttpRequestExecutor().executeRequest(HttpMethod.POST, ProductEndpoints.CREATE_PRODUCT, jsonRequestBody, jwtToken);

        // Validate the status code (should be 201 for successful creation)
        ApiValidator.validateStatusCode(response, 201);
        AuditLogger.logInfo("Status code 201 validated. Product created successfully.");

        // Extract the productId from the response and store it in the static variable for later use
        productId = response.jsonPath().getString("data.id");  // Assuming the productId is in "data.id"

        // Validate that the productId is extracted correctly
        assertNotNull("Product ID should not be null", productId);
        assertFalse("Product ID should not be empty", productId.isEmpty());
        AuditLogger.logInfo("Product ID extracted from response and stored.");

        // Validate the content type (should be JSON)
        ApiValidator.validateContentType(response, "application/json");
        AuditLogger.logInfo("Content type validated as JSON.");

        // Validate the response body using matchers
        response.then().body("data.productName", equalTo(product.getProductName()));
        response.then().body("data.productDescription", equalTo(product.getProductDescription()));
        response.then().body("data.price", equalTo(product.getPrice()));
        response.then().body("data.quantity", equalTo(product.getQuantity()));
        response.then().body("data.category", equalTo(product.getCategory()));
        response.then().body("data.sku", equalTo(product.getSku()));
        AuditLogger.logInfo("Response body validated for product details.");

        // Ensure the response contains specific fields (e.g., "data.id" should be present)
        response.then().body("data.id", notNullValue());
        AuditLogger.logInfo("Product ID validated in response body.");

        // Optionally, validate the response against a JSON schema for structure (optional but recommended)
        ApiValidator.validateSchema(response, "create_product_response_schema.json");
        AuditLogger.logInfo("Response schema validated against 'create_product_response_schema.json'.");
    }

    // Negative Scenario: Customer should not be able to create the product
    @Test(dataProvider = "createProductData", dataProviderClass = ProductDataProvider.class, retryAnalyzer = RetryAnalyzer.class)
    public void testCreateProduct_UnauthorizedAccess(Product product) throws Exception {
        // Retrieve the JWT token and user role within the test method
        String jwtToken = getJwtToken();
        String userRole = getUserRole();

        // Simulate unauthorized access if the user is a customer
        if ("customer".equals(userRole)) {
            AuditLogger.logInfo("User is a customer. Simulating unauthorized access for product creation.");

            // Convert POJO to JSON using Jackson
            String jsonRequestBody = new ObjectMapper().writeValueAsString(product);

            // Execute the HTTP POST request and expect unauthorized response (403 Forbidden)
            Response response = getHttpRequestExecutor().executeRequest(HttpMethod.POST, ProductEndpoints.CREATE_PRODUCT, jsonRequestBody, jwtToken);

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);
            AuditLogger.logInfo("Unauthorized response received. Status code 403 validated.");

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only admin can create products");
            AuditLogger.logInfo("Error message validated: Unauthorized: Only admin can create products.");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");
            AuditLogger.logInfo("Error response schema validated against 'unauthorized_error_response_schema.json'.");
        }
    }
}
