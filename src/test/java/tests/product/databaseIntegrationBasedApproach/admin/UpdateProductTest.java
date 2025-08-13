package tests.product.databaseIntegrationBasedApproach.admin;
import auditlogging.AuditLogger;
import dao.ProductDao;
import exceptions.JwtTokenException;
import exceptions.MissingIdException;
import exceptions.ResourceNotFoundException;
import io.restassured.response.Response;
import mapper.JsonConverter;
import models.pojos.Product;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import base.TestBase;
import endpoints.product.ProductEndpoints;
import enums.HttpMethod;
import exceptions.AuthorizationException;
import validations.ApiValidator;
import static org.hamcrest.Matchers.equalTo;


public class UpdateProductTest extends TestBase {

    private String jwtToken;
    private String userRole;
    private String jsonRequestBody;
    private ProductDao productDao;
    private Product randomProduct;
    private String productId;

    @BeforeClass
    public void setUp() throws Exception {
        AuditLogger.logInfo("Setting up UpdateProductTest...");

        // Fetch JWT token (assuming you have a method in TestBase)
        jwtToken = getJwtToken();
        if (jwtToken == null || jwtToken.isEmpty()) {
            AuditLogger.logError("JWT token is not available. Ensure the login test is run first.");
            throw new JwtTokenException("JWT token is not available. Ensure the login test is run first.");
        }

        // Get the user role (also assuming this is available in your base test class)
        userRole = getUserRole();

        // Instantiate ProductDao to interact with the database and fetch product data
        productDao = new ProductDao();
        randomProduct = productDao.getProductDataFromDB()
                .orElseThrow(() -> new ResourceNotFoundException("Product not found in the database."));

        // Convert the product data to JSON for the update request
        jsonRequestBody = JsonConverter.fromDtoToJson(randomProduct);

        // Extract productId (use SKU as the product identifier)
        this.productId = randomProduct.getSku();
        if (this.productId == null || this.productId.isEmpty()) {
            AuditLogger.logError("Product ID is not available.");
            throw new MissingIdException("Product ID is not available.");
        }

        AuditLogger.logInfo("Setup completed. Product with SKU: " + productId + " ready for testing.");
    }

    // Positive Scenario: Admin should be able to update the product
    @Test
    public void testUpdateProduct_AdminAuthorization_Success() {
        AuditLogger.logInfo("Executing testUpdateProduct_AdminAuthorization_Success...");

        if (!"admin".equals(userRole)) {
            AuditLogger.logError("User is not authorized to update product. Admin role is required.");
            throw new AuthorizationException("User is not authorized to update product. Admin role is required.");
        }

        // Log the product ID and the request body
        AuditLogger.logInfo("Attempting to update product with ID: " + productId);
        AuditLogger.logInfo("Request Body: " + jsonRequestBody);

        // Execute the PUT request to update the product
        Response response = getHttpRequestExecutor().executeRequest(
                HttpMethod.PUT,
                ProductEndpoints.UPDATE_PRODUCT.replace("{productId}", productId),
                jsonRequestBody,
                jwtToken
        );

        // Log response details
        AuditLogger.logInfo("Received response for product update.");
        AuditLogger.logInfo("Response Status Code: " + response.getStatusCode());

        // Validate the response for successful update
        ApiValidator.validateStatusCode(response, 200);
        ApiValidator.validateContentType(response, "application/json");

        // Validate the updated product fields in the response
        response.then().body("data.productName", equalTo(randomProduct.getProductName()));
        response.then().body("data.productDescription", equalTo(randomProduct.getProductDescription()));
        response.then().body("data.price", equalTo(randomProduct.getPrice()));
        response.then().body("data.quantity", equalTo(randomProduct.getQuantity()));
        response.then().body("data.category", equalTo(randomProduct.getCategory()));
        response.then().body("data.sku", equalTo(randomProduct.getSku()));
        response.then().body("data.id", equalTo(productId));

        // Optionally, validate the response against a JSON schema
        ApiValidator.validateSchema(response, "update_product_response_schema.json");

        AuditLogger.logInfo("Product with SKU: " + productId + " successfully updated.");
    }

    // Negative Scenario: Customer should not be able to update the product
    @Test
    public void testUpdateProduct_UnauthorizedAccess() {
        AuditLogger.logInfo("Executing testUpdateProduct_UnauthorizedAccess...");

        if ("customer".equals(userRole)) {
            AuditLogger.logInfo("Simulating unauthorized access for customer role to update product.");

            // Execute PUT request to update the product and expect a 403 Forbidden response
            Response response = getHttpRequestExecutor().executeRequest(
                    HttpMethod.PUT,
                    ProductEndpoints.UPDATE_PRODUCT.replace("{productId}", productId),
                    jsonRequestBody,
                    jwtToken
            );

            // Log response details
            AuditLogger.logInfo("Received response for unauthorized update attempt.");
            AuditLogger.logInfo("Response Status Code: " + response.getStatusCode());

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);

            // Validate the error message for unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only admin can update products");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");

            AuditLogger.logInfo("Unauthorized access test passed for customer role.");
        }
    }
}
