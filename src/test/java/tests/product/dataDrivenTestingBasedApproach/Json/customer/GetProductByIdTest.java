package tests.product.dataDrivenTestingBasedApproach.Json.customer;
import auditlogging.AuditLogger;
import exceptions.JwtTokenException;
import exceptions.MissingIdException;
import exceptions.ResourceNotFoundException;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import base.TestBase;
import endpoints.product.ProductEndpoints;
import enums.HttpMethod;
import exceptions.AuthorizationException;
import retry.RetryAnalyzer;
import tests.product.dataDrivenTestingBasedApproach.Json.admin.CreateProductTest;
import validations.ApiValidator;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;


public class GetProductByIdTest extends TestBase {

    private String productId;  // Declare productId to be used across tests
    private String jwtToken;   // Declare jwtToken for authorization

    @BeforeClass
    public void setUp() throws JwtTokenException, ResourceNotFoundException, MissingIdException {
        // Ensure JWT Token is available
        jwtToken = getJwtToken();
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
    }

    // Positive Scenario: Customer should be able to get product by ID
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testGetProductById_CustomerAuthorization_Success() {
        // Ensure the user is a customer by checking the role from the setup
        String userRole = getUserRole();
        if (!"customer".equals(userRole)) {
            AuditLogger.logError("User is not authorized to get product details. Customer role is required.");
            throw new AuthorizationException("User is not authorized to get product details. Customer role is required.");
        }

        // Log customer authorization check
        AuditLogger.logInfo("User role verified as customer.");

        // Execute the HTTP GET request to get the product by ID using productId
        Response response = getHttpRequestExecutor().executeRequest(HttpMethod.GET,
                ProductEndpoints.GET_PRODUCT_BY_ID.replace("{id}", productId), null, jwtToken);

        // Validate the status code (should be 200 for successful retrieval)
        ApiValidator.validateStatusCode(response, 200);

        // Validate the response body with expected product details
        response.then().body("data.id", equalTo(productId));
        response.then().body("data.productName", notNullValue());
        response.then().body("data.productDescription", notNullValue());
        response.then().body("data.price", notNullValue());
        response.then().body("data.quantity", notNullValue());
        response.then().body("data.category", notNullValue());
        response.then().body("data.sku", notNullValue());

        // Optionally, validate the response against a JSON schema for structure
        ApiValidator.validateSchema(response, "get_product_by_id_response_schema.json");

        // Log successful retrieval of product by ID
        AuditLogger.logInfo("Successfully retrieved product by ID: " + productId);
    }

    // Negative Scenario: Admin should not be able to get product by ID
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testGetProductById_AdminUnauthorizedAccess() {
        // Simulate unauthorized access if the user is an admin
        String userRole = getUserRole();
        if ("admin".equals(userRole)) {
            // Log unauthorized access attempt by admin
            AuditLogger.logError("Unauthorized access attempt by admin to get product details.");

            // Execute the HTTP GET request and expect unauthorized response (403 Forbidden)
            Response response = getHttpRequestExecutor().executeRequest(HttpMethod.GET,
                    ProductEndpoints.GET_PRODUCT_BY_ID.replace("{id}", productId), null, jwtToken);

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only customers can view product details");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");

            // Log the unauthorized access was successfully blocked
            AuditLogger.logInfo("Unauthorized access attempt by admin was successfully blocked.");
        }
    }
}
