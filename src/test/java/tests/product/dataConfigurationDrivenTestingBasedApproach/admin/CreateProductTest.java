package tests.product.dataConfigurationDrivenTestingBasedApproach.admin;
import auditlogging.AuditLogger;
import com.fasterxml.jackson.databind.ObjectMapper;
import enums.HttpMethod;
import exceptions.JwtTokenException;
import exceptions.PojoConversionFailureException;
import io.restassured.response.Response;
import models.pojos.Product;
import base.TestBase;
import endpoints.product.ProductEndpoints;
import exceptions.AuthorizationException;
import org.testng.annotations.Test;
import retry.RetryAnalyzer;
import utils.ProductUtil;
import validations.ApiValidator;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;


public class CreateProductTest extends TestBase {

    private String jsonRequestBody;
    public static String productId;  // Declare productId as an instance variable

    // Create an instance of ProductUtil to load product properties
    private ProductUtil productUtil = ProductUtil.getInstance();

    @BeforeClass
    public void setUp() throws JwtTokenException, PojoConversionFailureException {
        AuditLogger.logInfo("Setting up CreateProductTest...");

        // Ensure JWT Token is available
        String jwtToken = getJwtToken();
        if (jwtToken == null || jwtToken.isEmpty()) {
            AuditLogger.logError("JWT token is not available. Ensure the login test is run first.");
            throw new JwtTokenException("JWT token is not available. Ensure the login test is run first.");
        }

        // Create a Product POJO using properties from the loaded properties file
        Product product = new Product();
        product.setProductName(productUtil.getCreateProductProperty("productName"));
        product.setProductDescription(productUtil.getCreateProductProperty("productDescription"));
        product.setPrice(Double.parseDouble(productUtil.getCreateProductProperty("price")));
        product.setQuantity(Integer.parseInt(productUtil.getCreateProductProperty("quantity")));
        product.setCategory(productUtil.getCreateProductProperty("category"));
        product.setImageUrl(productUtil.getCreateProductProperty("imageUrl"));
        product.setSku(productUtil.getCreateProductProperty("sku"));

        // Convert the Product POJO to JSON using Jackson ObjectMapper
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            jsonRequestBody = objectMapper.writeValueAsString(product); // Convert POJO to JSON
        } catch (Exception e) {
            AuditLogger.logError("Error converting Product POJO to JSON", e);
            throw new PojoConversionFailureException("Error converting Product POJO to JSON", e);
        }

        // Create the product and capture the productId for future use
        AuditLogger.logInfo("Executing POST request to create product...");
        Response response = getHttpRequestExecutor().executeRequest(HttpMethod.POST, ProductEndpoints.CREATE_PRODUCT, jsonRequestBody, jwtToken);

        // Log response details
        AuditLogger.logInfo("Received response for product creation.");
        AuditLogger.logInfo("Response Status Code: " + response.getStatusCode());

        // Validate the status code (should be 201 for successful creation)
        ApiValidator.validateStatusCode(response, 201);

        // Extract the productId from the response and store it for later use
        productId = response.jsonPath().getString("data.id");

        // Validate that the productId is extracted correctly
        Assert.assertNotNull(productId, "Product ID should not be null");
        Assert.assertFalse(productId.isEmpty(), "Product ID should not be empty");

        AuditLogger.logInfo("Product created successfully. Product ID: " + productId);
    }

    // Positive Scenario: Admin should be able to create the product
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testCreateProduct_AdminAuthorization_Success() {
        AuditLogger.logInfo("Executing testCreateProduct_AdminAuthorization_Success...");

        // Ensure the user is an admin by checking the role from the setup
        String userRole = getUserRole();
        if (!"admin".equals(userRole)) {
            AuditLogger.logError("User is not authorized to create product. Admin role is required.");
            throw new AuthorizationException("User is not authorized to create product. Admin role is required.");
        }

        // Log the execution of the API request for product creation
        AuditLogger.logInfo("Executing POST request to create the product...");

        // Execute the HTTP POST request to create the product and pass the JWT token
        Response response = getHttpRequestExecutor().executeRequest(HttpMethod.POST, ProductEndpoints.CREATE_PRODUCT, jsonRequestBody, getJwtToken());

        // Log response details
        AuditLogger.logInfo("Received response for product creation.");
        AuditLogger.logInfo("Response Status Code: " + response.getStatusCode());

        // Validate the status code (should be 201 for successful creation)
        ApiValidator.validateStatusCode(response, 201);

        // Validate the response body using Hamcrest matchers
        response.then().body("data.productName", equalTo(productUtil.getCreateProductProperty("productName")));
        response.then().body("data.productDescription", equalTo(productUtil.getCreateProductProperty("productDescription")));
        response.then().body("data.price", equalTo(Double.parseDouble(productUtil.getCreateProductProperty("price"))));
        response.then().body("data.quantity", equalTo(Integer.parseInt(productUtil.getCreateProductProperty("quantity"))));
        response.then().body("data.category", equalTo(productUtil.getCreateProductProperty("category")));
        response.then().body("data.sku", equalTo(productUtil.getCreateProductProperty("sku")));

        // Ensure the response contains specific fields (e.g., "data.id" should be present)
        response.then().body("data.id", notNullValue());

        // Optionally, validate the response against a JSON schema for structure
        ApiValidator.validateSchema(response, "create_product_response_schema.json");

        AuditLogger.logInfo("Test passed. Admin successfully created the product.");
    }

    // Negative Scenario: Customer should not be able to create the product
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testCreateProduct_UnauthorizedAccess() {
        AuditLogger.logInfo("Executing testCreateProduct_UnauthorizedAccess...");

        // Simulate unauthorized access if the user is a customer
        String userRole = getUserRole();
        if ("customer".equals(userRole)) {
            // Log the unauthorized access attempt by the customer
            AuditLogger.logInfo("Simulating unauthorized access for customer...");

            // Execute the HTTP POST request and expect unauthorized response (403 Forbidden)
            Response response = getHttpRequestExecutor().executeRequest(HttpMethod.POST, ProductEndpoints.CREATE_PRODUCT, jsonRequestBody, getJwtToken());

            // Log response details
            AuditLogger.logInfo("Received response for customer access attempt.");
            AuditLogger.logInfo("Response Status Code: " + response.getStatusCode());

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only admin can create products");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");

            AuditLogger.logInfo("Test passed. Unauthorized customer was denied access.");
        }
    }
}
