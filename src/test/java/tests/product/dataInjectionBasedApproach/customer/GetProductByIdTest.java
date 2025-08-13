package tests.product.dataInjectionBasedApproach.customer;
import auditlogging.AuditLogger;
import data.dataProviderBasedApproach.ProductDataProvider;
import exceptions.JwtTokenException;
import exceptions.MissingIdException;
import io.restassured.response.Response;
import models.pojos.Product;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import base.TestBase;
import endpoints.product.ProductEndpoints;
import enums.HttpMethod;
import exceptions.AuthorizationException;
import retry.RetryAnalyzer;
import tests.product.dataInjectionBasedApproach.admin.CreateProductTest;
import validations.ApiValidator;
import static org.hamcrest.Matchers.*;




public class GetProductByIdTest extends TestBase {

    // Common instance variables
    private String jwtToken;
    private String userRole;
    private String productId;  // Defined a new instance variable for productId

    @BeforeClass
    public void setUp() throws MissingIdException, JwtTokenException {
        // Ensure the JWT token is available for API calls
        jwtToken = getJwtToken();
        if (jwtToken == null || jwtToken.isEmpty()) {
            AuditLogger.logError("JWT token is not available. Ensure the login test is run first.");
            throw new JwtTokenException("JWT token is not available. Ensure the login test is run first.");
        }

        // Ensure the productId from CreateProductTest is available
        if (CreateProductTest.productId == null || CreateProductTest.productId.isEmpty()) {
            AuditLogger.logError("Product ID is not available. Ensure the CreateProductTest has been run first.");
            throw new MissingIdException("Product ID is not available. Ensure the CreateProductTest has been run first.");
        }

        // Assign the productId from CreateProductTest to this instance variable
        this.productId = CreateProductTest.productId;

        // Ensure the user role is available for API authorization checks
        userRole = getUserRole();
        if (userRole == null || userRole.isEmpty()) {
            userRole = security.SecurityManager.getInstance().getUserRole();
        }

        AuditLogger.logInfo("Test setup completed. JWT token, productId, and userRole initialized.");
    }

    // Positive Scenario: Customer should be able to get a product by ID
    @Test(dataProvider = "createProductData", dataProviderClass = ProductDataProvider.class, retryAnalyzer = RetryAnalyzer.class)
    public void testGetProductById_CustomerAuthorization_Success(Product product) throws Exception {
        // Ensure the user is a customer by checking the role
        if (!"customer".equals(userRole)) {
            AuditLogger.logError("User is not authorized to access product details. Customer role is required.");
            throw new AuthorizationException("User is not authorized to access product details. Customer role is required.");
        }

        AuditLogger.logInfo("Customer role confirmed. Executing GET request to retrieve product by ID.");

        // Build the full endpoint URL by including the productId
        String getEndpoint = ProductEndpoints.GET_PRODUCT_BY_ID + "/" + this.productId;

        // Execute the HTTP GET request to retrieve the product by its ID
        Response response = getHttpRequestExecutor().executeRequest(HttpMethod.GET, getEndpoint, null, jwtToken);

        // Validate the status code (should be 200 for successful retrieval)
        ApiValidator.validateStatusCode(response, 200);
        AuditLogger.logInfo("Status code validated. 200 OK received for product retrieval.");

        // Validate the content type (should be JSON)
        ApiValidator.validateContentType(response, "application/json");
        AuditLogger.logInfo("Content type validated as JSON.");

        // Validate the response body - ensure the correct product details are returned
        response.then().body("data.productName", equalTo(product.getProductName()));
        response.then().body("data.productDescription", equalTo(product.getProductDescription()));
        response.then().body("data.price", equalTo(product.getPrice()));
        response.then().body("data.quantity", equalTo(product.getQuantity()));
        response.then().body("data.category", equalTo(product.getCategory()));
        response.then().body("data.sku", equalTo(product.getSku()));
        AuditLogger.logInfo("Response body validated for product details.");

        // Ensure the response contains the correct product ID
        response.then().body("data.id", equalTo(this.productId));
        AuditLogger.logInfo("Product ID validated in response.");

        // Optionally, validate the response against a JSON schema for structure (optional but recommended)
        ApiValidator.validateSchema(response, "get_product_by_id_response_schema.json");
        AuditLogger.logInfo("Response schema validated against 'get_product_by_id_response_schema.json'.");
    }

    // Negative Scenario: Non-Customer should not be able to get a product by ID
    @Test(dataProvider = "createProductData", dataProviderClass = ProductDataProvider.class, retryAnalyzer = RetryAnalyzer.class)
    public void testGetProductById_UnauthorizedAccess(Product product) throws Exception {
        // Simulate unauthorized access if the user is not a customer
        if (!"customer".equals(userRole)) {
            AuditLogger.logInfo("User is not a customer. Attempting to access product details.");

            // Build the full endpoint URL by including the productId
            String getEndpoint = ProductEndpoints.GET_PRODUCT_BY_ID + "/" + this.productId;

            // Execute the HTTP GET request to retrieve the product by ID and expect unauthorized response (403 Forbidden)
            Response response = getHttpRequestExecutor().executeRequest(HttpMethod.GET, getEndpoint, null, jwtToken);

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);
            AuditLogger.logInfo("Unauthorized response received. Status code 403 validated.");

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only customers can access the product details");
            AuditLogger.logInfo("Error message validated: Unauthorized: Only customers can access the product details.");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");
            AuditLogger.logInfo("Error response schema validated against 'unauthorized_error_response_schema.json'.");
        }
    }
}
