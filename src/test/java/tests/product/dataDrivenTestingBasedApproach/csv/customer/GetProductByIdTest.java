package tests.product.dataDrivenTestingBasedApproach.csv.customer;
import auditlogging.AuditLogger;
import base.TestBase;
import endpoints.product.ProductEndpoints;
import enums.HttpMethod;
import exceptions.AuthorizationException;
import exceptions.JwtTokenException;
import exceptions.MissingIdException;
import exceptions.ResourceNotFoundException;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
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
            String errorMessage = "JWT token is not available. Ensure the login test is run first.";
            AuditLogger.logError(errorMessage);
            throw new JwtTokenException(errorMessage);
        }
        // Log successful JWT token retrieval
        AuditLogger.logInfo("JWT token successfully retrieved for authorization.");

        // Ensure productId is available from CreateProductTest (no need to redeclare it)
        productId = CreateProductTest.productId;  // Get productId from CreateProductTest
        if (productId == null || productId.isEmpty()) {
            String errorMessage = "Product ID is not available. Ensure the CreateProductTest has been run first.";
            AuditLogger.logError(errorMessage);
            throw new MissingIdException(errorMessage);
        }
        // Log successful product ID retrieval
        AuditLogger.logInfo("Product ID successfully retrieved from CreateProductTest.");
    }

    // Positive Scenario: Customer should be able to get product by ID
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testGetProductById_CustomerAuthorization_Success() {
        // Ensure the user is a customer by checking the role from the setup
        String userRole = getUserRole();
        if (!"customer".equals(userRole)) {
            String errorMessage = "User is not authorized to get product details. Customer role is required.";
            AuditLogger.logError(errorMessage);
            throw new AuthorizationException(errorMessage);
        }

        // Log customer authorization success
        AuditLogger.logInfo("Customer role confirmed, proceeding with product retrieval.");

        // Execute the HTTP GET request to get the product by ID using productId
        Response response = getHttpRequestExecutor().executeRequest(HttpMethod.GET,
                ProductEndpoints.GET_PRODUCT_BY_ID.replace("{id}", productId), null, jwtToken);

        // Validate the status code (should be 200 for successful retrieval)
        ApiValidator.validateStatusCode(response, 200);
        AuditLogger.logInfo("Successfully retrieved product by ID: " + productId);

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
        AuditLogger.logInfo("Response validated successfully against JSON schema.");
    }

    // Negative Scenario: Admin should not be able to get product by ID
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testGetProductById_AdminUnauthorizedAccess() {
        // Simulate unauthorized access if the user is an admin
        String userRole = getUserRole();
        if ("admin".equals(userRole)) {
            String errorMessage = "Admin role is not authorized to get product details. Only customers can view product details.";
            AuditLogger.logError(errorMessage);

            // Execute the HTTP GET request and expect unauthorized response (403 Forbidden)
            Response response = getHttpRequestExecutor().executeRequest(HttpMethod.GET,
                    ProductEndpoints.GET_PRODUCT_BY_ID.replace("{id}", productId), null, jwtToken);

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);
            AuditLogger.logInfo("Admin attempted to access product by ID and was blocked with 403 Forbidden.");

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only customers can view product details");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");
            AuditLogger.logInfo("Unauthorized error response validated.");
        }
    }
}
