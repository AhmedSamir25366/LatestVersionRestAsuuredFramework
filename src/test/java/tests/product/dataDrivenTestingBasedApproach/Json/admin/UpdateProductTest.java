package tests.product.dataDrivenTestingBasedApproach.Json.admin;
import auditlogging.AuditLogger;
import com.fasterxml.jackson.databind.ObjectMapper;
import exceptions.*;
import extractors.JsonDataExtractor;
import io.restassured.response.Response;
import models.pojos.Product;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import base.TestBase;
import endpoints.product.ProductEndpoints;
import enums.HttpMethod;
import retry.RetryAnalyzer;
import validations.ApiValidator;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;
import java.io.IOException;



public class UpdateProductTest extends TestBase {

    private String jsonRequestBody; // Json request body which will be sent as part of the API
    public static String productId;  // Declare productId as an instance variable

    // Create an instance of JsonDataExtractor to load updated product data from a JSON file
    private static final String JSON_FILE_PATH = "src/test/resources/data/json/update-product-data.json"; // Path to your JSON file
    private JsonDataExtractor jsonDataExtractor = new JsonDataExtractor();

    @BeforeClass
    public void setUp() throws JwtTokenException, PojoConversionFailureException, IOException, MissingIdException {
        // Ensure JWT Token is available
        String jwtToken = getJwtToken();
        if (jwtToken == null || jwtToken.isEmpty()) {
            AuditLogger.logError("JWT token is not available. Ensure the login test is run first.");
            throw new JwtTokenException("JWT token is not available. Ensure the login test is run first.");
        }

        // Log successful token retrieval
        AuditLogger.logInfo("JWT token retrieved successfully.");

        // Ensure productId is available from CreateProductTest (no need to redeclare it)
        productId = CreateProductTest.productId;  // Get productId from CreateProductTest
        if (productId == null || productId.isEmpty()) {
            AuditLogger.logError("Product ID is not available. Ensure the CreateProductTest has been run first.");
            throw new MissingIdException("Product ID is not available. Ensure the CreateProductTest has been run first.");
        }

        // Log successful productId retrieval
        AuditLogger.logInfo("Product ID retrieved successfully: " + productId);

        // Extract product data from the JSON file using JsonDataExtractor
        Product product = (Product) jsonDataExtractor.extractDataFromJson(JSON_FILE_PATH, Product.class);

        // Convert the Product POJO to JSON using Jackson ObjectMapper
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            jsonRequestBody = objectMapper.writeValueAsString(product); // Convert POJO to JSON
        } catch (Exception e) {
            AuditLogger.logError("Error converting Product POJO to JSON: " + e.getMessage());
            throw new PojoConversionFailureException("Error converting Product POJO to JSON", e);
        }
    }

    // Positive Scenario: Admin should be able to update the product
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testUpdateProduct_AdminAuthorization_Success() {
        // Ensure the user is an admin by checking the role from the setup
        String userRole = getUserRole();
        if (!"admin".equals(userRole)) {
            AuditLogger.logError("User is not authorized to update product. Admin role is required.");
            throw new AuthorizationException("User is not authorized to update product. Admin role is required.");
        }

        // Log admin authorization check
        AuditLogger.logInfo("User role verified as admin.");

        // Execute the HTTP PUT request to update the product and pass the JWT token
        Response response = getHttpRequestExecutor().executeRequest(HttpMethod.PUT,
                ProductEndpoints.UPDATE_PRODUCT.replace("{id}", productId), jsonRequestBody, getJwtToken());

        // Validate the status code (should be 200 for successful update)
        ApiValidator.validateStatusCode(response, 200);

        // Validate the response body using Hamcrest matchers
        response.then().body("data.productName", equalTo("Gaming Laptop Pro"));
        response.then().body("data.productDescription", equalTo("High-end gaming laptop with RTX 4080 GPU and 64GB RAM"));
        response.then().body("data.price", equalTo(2999.99));
        response.then().body("data.quantity", equalTo(30));
        response.then().body("data.category", equalTo("Electronics"));
        response.then().body("data.sku", equalTo("GLAP124"));

        // Ensure the response contains specific fields (e.g., "data.id" should be present)
        response.then().body("data.id", notNullValue());

        // Optionally, validate the response against a JSON schema for structure
        ApiValidator.validateSchema(response, "update_product_schema.json");

        // Log successful product update
        AuditLogger.logInfo("Product updated successfully. Product ID: " + productId);
    }

    // Negative Scenario: Customer should not be able to update the product
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testUpdateProduct_UnauthorizedAccess() {
        // Simulate unauthorized access if the user is a customer
        String userRole = getUserRole();
        if ("customer".equals(userRole)) {
            // Log unauthorized access attempt by customer
            AuditLogger.logError("Unauthorized access attempt by customer to update product.");

            // Execute the HTTP PUT request and expect unauthorized response (403 Forbidden)
            Response response = getHttpRequestExecutor().executeRequest(HttpMethod.PUT,
                    ProductEndpoints.UPDATE_PRODUCT.replace("{id}", productId), jsonRequestBody, getJwtToken());

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only admin can update products");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");

            // Log the unauthorized access was successfully blocked
            AuditLogger.logInfo("Unauthorized access attempt by customer was successfully blocked.");
        }
    }
}
