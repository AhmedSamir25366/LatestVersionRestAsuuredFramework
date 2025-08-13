package tests.product.dataGenerationBasedApproach.customer;
import auditlogging.AuditLogger;
import exceptions.JwtTokenException;
import exceptions.MissingIdException;
import io.restassured.response.Response;
import org.junit.Before;
import org.junit.Test;
import base.TestBase;
import endpoints.product.ProductEndpoints;
import enums.HttpMethod;
import exceptions.AuthorizationException;
import tests.product.dataGenerationBasedApproach.admin.CreateProductTest;
import validations.ApiValidator;
import static org.hamcrest.Matchers.equalTo;



public class GetProductByIdTest extends TestBase {

    private String jwtToken;
    private String userRole;
    private String productId;

    @Before
    public void setUp() throws JwtTokenException, MissingIdException {
        AuditLogger.logInfo("Setting up GetProductByIdTest...");

        // Ensure the JWT token is available
        jwtToken = getJwtToken();
        if (jwtToken == null || jwtToken.isEmpty()) {
            AuditLogger.logError("JWT token is not available. Ensure the login test is run first.");
            throw new JwtTokenException("JWT token is not available. Ensure the login test is run first.");
        }

        // Ensure productId is available (it should be set in the CreateProductTest)
        productId = CreateProductTest.productId; // Access productId from CreateProductTest
        if (productId == null || productId.isEmpty()) {
            AuditLogger.logError("Product ID is not available. Ensure the product creation test has run first.");
            throw new MissingIdException("Product ID is not available. Ensure the product creation test has run first.");
        }

        // Get the user role (ensure it's a customer or admin for role-based validation)
        userRole = getUserRole();
        if (userRole == null || userRole.isEmpty()) {
            AuditLogger.logError("User role is not available. Ensure the user is logged in correctly.");
            throw new AuthorizationException("User role is not available. Ensure the user is logged in correctly.");
        }

        AuditLogger.logInfo("JWT Token and User Role fetched successfully: " + userRole);
    }

    // Positive Scenario: Customer should be able to get the product by ID
    @Test
    public void testGetProductById_CustomerAuthorization_Success() {
        AuditLogger.logInfo("Executing testGetProductById_CustomerAuthorization_Success...");

        // Ensure the user is a customer by checking the role from the setup
        if (!"customer".equals(userRole)) {
            AuditLogger.logError("User is not authorized to get product by ID. Customer role is required.");
            throw new AuthorizationException("User is not authorized to get product by ID. Customer role is required.");
        }

        // Execute the HTTP GET request to get the product by ID and pass the JWT token
        AuditLogger.logInfo("Executing GET request to fetch product by ID...");
        Response response = getHttpRequestExecutor().executeRequest(
                HttpMethod.GET,
                ProductEndpoints.GET_PRODUCT_BY_ID.replace("{productId}", productId),
                null,
                jwtToken
        );

        // Log the response details
        AuditLogger.logInfo("Received response for GET product by ID request.");
        AuditLogger.logInfo("Response Status Code: " + response.getStatusCode());

        // Validate the status code (should be 200 for successful retrieval)
        ApiValidator.validateStatusCode(response, 200);

        // Fetch expected product details for comparison from CreateProductTest's randomProduct
        String expectedProductName = CreateProductTest.randomProduct.getProductName();
        String expectedProductDescription = CreateProductTest.randomProduct.getProductDescription();
        double expectedPrice = CreateProductTest.randomProduct.getPrice();
        int expectedQuantity = CreateProductTest.randomProduct.getQuantity();
        String expectedCategory = CreateProductTest.randomProduct.getCategory();
        String expectedSku = CreateProductTest.randomProduct.getSku();

        // Validate that the response contains correct product details
        response.then().body("data.productName", equalTo(expectedProductName));
        response.then().body("data.productDescription", equalTo(expectedProductDescription));
        response.then().body("data.price", equalTo(expectedPrice));
        response.then().body("data.quantity", equalTo(expectedQuantity));
        response.then().body("data.category", equalTo(expectedCategory));
        response.then().body("data.sku", equalTo(expectedSku));

        // Ensure the response contains specific fields (e.g., "data.id" should be present)
        response.then().body("data.id", equalTo(productId));

        // Optionally, validate the response against a JSON schema for structure
        ApiValidator.validateSchema(response, "get_product_by_id_response_schema.json");

        AuditLogger.logInfo("Test passed. Customer successfully retrieved product by ID.");
    }

    // Negative Scenario: Admin should not be able to get the product by ID
    @Test
    public void testGetProductById_UnauthorizedAccess() {
        AuditLogger.logInfo("Executing testGetProductById_UnauthorizedAccess...");

        // Ensure the user is an admin (this should not be allowed to access the GET API)
        if ("admin".equals(userRole)) {
            AuditLogger.logInfo("Admin role detected. Simulating unauthorized access to GET product by ID...");

            // Execute the HTTP GET request and expect unauthorized response (403 Forbidden)
            Response response = getHttpRequestExecutor().executeRequest(
                    HttpMethod.GET,
                    ProductEndpoints.GET_PRODUCT_BY_ID.replace("{productId}", productId),
                    null,
                    jwtToken
            );

            // Log the response details
            AuditLogger.logInfo("Received response for GET product by ID request.");
            AuditLogger.logInfo("Response Status Code: " + response.getStatusCode());

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only customer can view product details");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");

            AuditLogger.logInfo("Test passed. Admin was denied access as expected.");
        }
    }
}
