package tests.product.dataDrivenTestingBasedApproach.xml.customer;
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
import tests.product.dataDrivenTestingBasedApproach.xml.admin.CreateProductTest;
import validations.ApiValidator;
import java.io.IOException;
import static org.hamcrest.Matchers.*;



public class GetProductByIdTest extends TestBase {

    private static String productId;  // Declare productId as an instance variable

    @BeforeClass
    public void setUp() throws JwtTokenException, IOException, MissingIdException {
        // Ensure JWT Token is available
        String jwtToken = getJwtToken();
        if (jwtToken == null || jwtToken.isEmpty()) {
            AuditLogger.logError("JWT token is not available. Ensure the login test is run first.");
            throw new JwtTokenException("JWT token is not available. Ensure the login test is run first.");
        }

        // Log successful retrieval of JWT token
        AuditLogger.logInfo("JWT token retrieved successfully.");

        // Ensure productId is available from CreateProductTest (no need to redeclare it)
        productId = CreateProductTest.productId;  // Get productId from CreateProductTest
        if (productId == null || productId.isEmpty()) {
            AuditLogger.logError("Product ID is not available. Ensure the CreateProductTest has been run first.");
            throw new MissingIdException("Product ID is not available. Ensure the CreateProductTest has been run first.");
        }

        // Log successful retrieval of productId
        AuditLogger.logInfo("Product ID retrieved from CreateProductTest: " + productId);
    }


    // Positive Scenario: Customer should be able to get the product details by its ID
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testGetProductById_CustomerAuthorization_Success() {
        // Ensure the user is a customer by checking the role from the setup
        String userRole = getUserRole();
        if (!"customer".equals(userRole)) {
            AuditLogger.logError("User is not authorized to get product details. Customer role is required.");
            throw new AuthorizationException("User is not authorized to get product details. Customer role is required.");
        }

        // Log successful authorization of customer role
        AuditLogger.logInfo("User role verified as customer.");

        // Build the get product URL with the productId
        String getProductByIdUrl = ProductEndpoints.GET_PRODUCT_BY_ID + "/" + productId;

        // Log the GET request to retrieve product details
        AuditLogger.logInfo("Sending GET request to retrieve product details for productId: " + productId);

        // Execute the HTTP GET request to retrieve the product details and pass the JWT token
        Response response = getHttpRequestExecutor().executeRequest(HttpMethod.GET, getProductByIdUrl, null, getJwtToken());

        // Log request execution
        AuditLogger.logInfo("GET request sent to retrieve product details for productId: " + productId);

        // Validate the status code (should be 200 for successful retrieval)
        ApiValidator.validateStatusCode(response, 200);

        // Validate the response body using Hamcrest matchers to verify product details
        response.then().body("data.productName", equalTo("Gaming Laptop"));
        response.then().body("data.productDescription", equalTo("High-end gaming laptop with RTX 3080 GPU and 32GB RAM"));
        response.then().body("data.price", equalTo(2499.99));
        response.then().body("data.quantity", equalTo(50));
        response.then().body("data.category", equalTo("Electronics"));
        response.then().body("data.sku", equalTo("GLAP123"));

        // Ensure the response contains specific fields (e.g., "data.id" should be the correct productId)
        response.then().body("data.id", equalTo(productId));

        // Optionally, validate the response against a JSON schema for structure
        ApiValidator.validateSchema(response, "get_product_by_id_response_schema.json");

        // Log successful retrieval and validation of product details
        AuditLogger.logInfo("Successfully retrieved and validated product details for productId: " + productId);
    }

    // Negative Scenario: Admin should NOT be able to get the product details
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testGetProductById_AdminUnauthorizedAccess() {
        // Ensure the user is an admin by checking the role from the setup
        String userRole = getUserRole();
        if ("admin".equals(userRole)) {
            // Log unauthorized access attempt by admin
            AuditLogger.logError("Admin role attempted to access product details, which is unauthorized.");

            // Build the get product URL with the productId
            String getProductByIdUrl = ProductEndpoints.GET_PRODUCT_BY_ID + "/" + productId;

            // Log the GET request for admin access
            AuditLogger.logInfo("Sending GET request to retrieve product details for admin (should be unauthorized) for productId: " + productId);

            // Execute the HTTP GET request and expect unauthorized response (403 Forbidden)
            Response response = getHttpRequestExecutor().executeRequest(HttpMethod.GET, getProductByIdUrl, null, getJwtToken());

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only customers can access product details");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");

            // Log blocked unauthorized access by admin
            AuditLogger.logInfo("Unauthorized access by admin blocked. Admin cannot retrieve product details.");
        }
    }

}

