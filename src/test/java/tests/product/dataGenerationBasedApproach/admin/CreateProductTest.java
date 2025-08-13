package tests.product.dataGenerationBasedApproach.admin;
import auditlogging.AuditLogger;
import data.dataGeneratorBasedApproach.ProductFakerProvider;
import exceptions.JwtTokenException;
import io.restassured.response.Response;
import mapper.JsonConverter;
import models.dtos.ProductDto;
import org.junit.Before;
import org.junit.Test;
import base.TestBase;
import endpoints.product.ProductEndpoints;
import enums.HttpMethod;
import exceptions.AuthorizationException;
import validations.ApiValidator;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;
import org.junit.Assert;



public class CreateProductTest extends TestBase {

    // Static fields
    public static ProductDto randomProduct;  // Make it static
    public static String productId;          // Already static

    private String jwtToken;
    private String userRole;
    private String jsonRequestBody;
    private ProductFakerProvider productFakerProvider;

    @Before
    public void setUp() throws JsonConverter.JsonConverterException, JwtTokenException {
        AuditLogger.logInfo("Setting up CreateProductTest...");

        // Ensure the JWT token is available for API calls
        jwtToken = getJwtToken();
        if (jwtToken == null || jwtToken.isEmpty()) {
            AuditLogger.logError("JWT token is not available. Ensure the login test is run first.");
            throw new JwtTokenException("JWT token is not available. Ensure the login test is run first.");
        }

        // Initialize the ProductFakerProvider to generate random product data
        productFakerProvider = new ProductFakerProvider();

        // Generate a random ProductDto object using the Faker provider
        randomProduct = productFakerProvider.generateRandomProduct();

        // Convert the ProductDto object to JSON (using a utility method like Jackson or Gson)
        jsonRequestBody = JsonConverter.fromDtoToJson(randomProduct);

        // Ensure the user role is available for authorization checks
        userRole = getUserRole();

        AuditLogger.logInfo("Successfully generated random product and obtained user role.");
    }

    // Positive Scenario: Admin should be able to create the product
    @Test
    public void testCreateProduct_AdminAuthorization_Success() {
        AuditLogger.logInfo("Executing testCreateProduct_AdminAuthorization_Success...");

        // Ensure the user is an admin by checking the role from the setup
        if (!"admin".equals(userRole)) {
            AuditLogger.logError("User is not authorized to create product. Admin role is required.");
            throw new AuthorizationException("User is not authorized to create product. Admin role is required.");
        }

        // Execute the HTTP POST request to create the product and pass the JWT token
        AuditLogger.logInfo("Executing POST request to create product...");
        Response response = getHttpRequestExecutor().executeRequest(
                HttpMethod.POST,
                ProductEndpoints.CREATE_PRODUCT,
                jsonRequestBody,
                jwtToken
        );

        // Log the response details
        AuditLogger.logInfo("Received response for POST request.");
        AuditLogger.logInfo("Response Status Code: " + response.getStatusCode());

        // Validate the status code (should be 201 for successful creation)
        ApiValidator.validateStatusCode(response, 201);

        // Extract the productId from the response and store it for later use
        this.productId = response.jsonPath().getString("data.id");

        // Log the extracted productId
        AuditLogger.logInfo("Extracted productId: " + this.productId);

        // Validate that the productId is extracted correctly
        Assert.assertNotNull("Product ID should not be null", this.productId);
        Assert.assertFalse("Product ID should not be empty", this.productId.isEmpty());

        // Validate the content type (should be JSON)
        ApiValidator.validateContentType(response, "application/json");

        // Validate the response body using matchers
        response.then().body("data.productName", equalTo(randomProduct.getProductName()));
        response.then().body("data.productDescription", equalTo(randomProduct.getProductDescription()));
        response.then().body("data.price", equalTo(randomProduct.getPrice()));
        response.then().body("data.quantity", equalTo(randomProduct.getQuantity()));
        response.then().body("data.category", equalTo(randomProduct.getCategory()));
        response.then().body("data.sku", equalTo(randomProduct.getSku()));

        // Ensure the response contains specific fields (e.g., "data.id" should be present)
        response.then().body("data.id", notNullValue());

        // Optionally, validate the response against a JSON schema for structure
        ApiValidator.validateSchema(response, "create_product_response_schema.json");

        AuditLogger.logInfo("Test passed. Product created successfully.");
    }

    // Negative Scenario: Customer should not be able to create the product
    @Test
    public void testCreateProduct_UnauthorizedAccess() {
        AuditLogger.logInfo("Executing testCreateProduct_UnauthorizedAccess...");

        // Simulate unauthorized access if the user is a customer
        if ("customer".equals(userRole)) {
            AuditLogger.logInfo("Customer role detected. Simulating unauthorized access...");

            // Execute the HTTP POST request and expect unauthorized response (403 Forbidden)
            Response response = getHttpRequestExecutor().executeRequest(
                    HttpMethod.POST,
                    ProductEndpoints.CREATE_PRODUCT,
                    jsonRequestBody,
                    jwtToken
            );

            // Log the response details
            AuditLogger.logInfo("Received response for POST request.");
            AuditLogger.logInfo("Response Status Code: " + response.getStatusCode());
            AuditLogger.logInfo("Response Status Code: " + response.getStatusCode());

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only admin can create products");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");

            AuditLogger.logInfo("Test passed. Customer was denied access to create product as expected.");
        }
    }
}
