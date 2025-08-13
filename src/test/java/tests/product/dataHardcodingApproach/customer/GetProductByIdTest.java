package tests.product.dataHardcodingApproach.customer;
import auditlogging.AuditLogger;
import base.TestBase;
import endpoints.product.ProductEndpoints;
import enums.HttpMethod;
import exceptions.MissingIdException;
import io.restassured.response.Response;
import org.junit.Before;
import org.testng.annotations.Test;
import retry.RetryAnalyzer;
import validations.ApiValidator;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;



public class GetProductByIdTest extends TestBase {

    private String productId;  // The product ID to retrieve (can be fetched dynamically from previous tests)

    @Before
    public void setUp() throws MissingIdException {
        AuditLogger.logInfo("Setting up test environment for GetProductByIdTest...");

        // Ensure the JWT token is available
        String jwtToken = getJwtToken();
        if (jwtToken == null || jwtToken.isEmpty()) {
            AuditLogger.logError("JWT token is not available. Ensure the login test is run first.");
            throw new RuntimeException("JWT token is not available. Ensure the login test is run first.");
        }

        // Fetch the productId from the CreateProductTest or hardcoded approach
        productId = tests.product.dataHardcodingApproach.admin.CreateProductTest.productId;  // Assuming productId from CreateProductTest

        if (productId == null || productId.isEmpty()) {
            AuditLogger.logError("Product ID not available. Ensure the product was created first.");
            throw new MissingIdException("Product ID not available. Ensure the product was created first.");
        }

        AuditLogger.logInfo("Successfully fetched Product ID: " + productId);
    }

    // Positive Scenario: Both Admin and Customer should be able to get a product by its ID
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testGetProductById_AccessByAdminAndCustomer_Success() {
        AuditLogger.logInfo("Starting testGetProductById_AccessByAdminAndCustomer_Success...");

        // Execute the HTTP GET request to fetch a product by its ID for the current role (Admin or Customer)
        AuditLogger.logInfo("Executing GET request to fetch product by ID: " + productId);
        Response response = getHttpRequestExecutor().executeRequest(
                HttpMethod.GET,
                ProductEndpoints.GET_PRODUCT_BY_ID.replace("{id}", productId),
                null,  // No body needed for GET requests
                getJwtToken()  // Pass the JWT token for authorization
        );

        // Validate the status code (should be 200 for successful retrieval)
        ApiValidator.validateStatusCode(response, 200);

        // Validate the content type (should be JSON)
        ApiValidator.validateContentType(response, "application/json");

        // Validate that the response body contains product details (check for key "data" in the response)
        AuditLogger.logInfo("Validating the response body contains 'data'...");
        response.then().body("data", notNullValue());

        // Ensure the correct product details are returned (verify productId, name, description)
        AuditLogger.logInfo("Validating product details in the response...");
        response.then().body("data.id", equalTo(productId));  // Validate product ID
        response.then().body("data.productName", notNullValue());  // Ensure product name is present
        response.then().body("data.productDescription", notNullValue());  // Ensure product description is present

        // Optionally, validate the response against a JSON schema for structure (optional but recommended)
        AuditLogger.logInfo("Validating response schema against 'get_product_by_id_response_schema.json'...");
        ApiValidator.validateSchema(response, "get_product_by_id_response_schema.json");

        // Additional check: Verify that the product is accessible by both Admin and Customer
        AuditLogger.logInfo("Validating product accessibility for both Admin and Customer...");
        response.then().body("data.access", equalTo("public"));  // Assuming "access" is a field indicating visibility

        AuditLogger.logInfo("Test testGetProductById_AccessByAdminAndCustomer_Success passed.");
    }

    // Negative Scenario: Unauthorized user should not be able to get a product by ID
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testGetProductById_UnauthorizedAccess() {
        AuditLogger.logInfo("Starting testGetProductById_UnauthorizedAccess...");

        // Simulate unauthorized access if the user is not allowed to view the product (e.g., restricted role)
        String userRole = getUserRole();
        if ("restricted".equals(userRole)) {  // Assuming a "restricted" role that shouldn't have access
            AuditLogger.logWarn("Unauthorized user: Restricted user is not allowed to view the product.");

            // Execute the HTTP GET request to fetch the product
            Response response = getHttpRequestExecutor().executeRequest(
                    HttpMethod.GET,
                    ProductEndpoints.GET_PRODUCT_BY_ID.replace("{id}", productId),
                    null,
                    getJwtToken()  // Pass the JWT token for authorization
            );

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only admin or customer can view products");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");

            AuditLogger.logInfo("Test testGetProductById_UnauthorizedAccess passed.");
        } else {
            AuditLogger.logWarn("Test skipped: The user is not restricted.");
        }
    }
}
