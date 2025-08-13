package tests.product.dataGenerationBasedApproach.customer;
import auditlogging.AuditLogger;
import exceptions.JwtTokenException;
import io.restassured.response.Response;
import org.junit.Before;
import org.junit.Test;
import base.TestBase;
import endpoints.product.ProductEndpoints;
import enums.HttpMethod;
import exceptions.AuthorizationException;
import tests.product.dataGenerationBasedApproach.admin.CreateProductTest;
import validations.ApiValidator;
import static org.hamcrest.Matchers.*;



public class GetAllProductsTest extends TestBase {

    // Static fields to access from other test classes if needed
    private static String jwtToken;
    private static String userRole;

    @Before
    public void setUp() throws JwtTokenException {
        AuditLogger.logInfo("Setting up GetAllProductsTest...");

        // Ensure the JWT token is available
        jwtToken = getJwtToken();
        if (jwtToken == null || jwtToken.isEmpty()) {
            AuditLogger.logError("JWT token is not available. Ensure the login test is run first.");
            throw new JwtTokenException("JWT token is not available. Ensure the login test is run first.");
        }

        // Ensure user role is available
        userRole = getUserRole();
        if (userRole == null || userRole.isEmpty()) {
            AuditLogger.logError("User role is not available. Ensure the user is logged in correctly.");
            throw new AuthorizationException("User role is not available. Ensure the user is logged in correctly.");
        }

        AuditLogger.logInfo("JWT Token and User Role fetched successfully: " + userRole);
    }

    // Positive Scenario: Customer should be able to get all products
    @Test
    public void testGetAllProducts_CustomerAuthorization_Success() {
        AuditLogger.logInfo("Executing testGetAllProducts_CustomerAuthorization_Success...");

        // Ensure the user is a customer by checking the role from the setup
        if (!"customer".equals(userRole)) {
            AuditLogger.logError("User is not authorized to get all products. Customer role is required.");
            throw new AuthorizationException("User is not authorized to get all products. Customer role is required.");
        }

        // Execute the HTTP GET request to fetch all products and pass the JWT token
        AuditLogger.logInfo("Executing GET request to fetch all products...");
        Response response = getHttpRequestExecutor().executeRequest(
                HttpMethod.GET,
                ProductEndpoints.GET_ALL_PRODUCTS, // The endpoint to fetch all products
                null, // No body for GET request
                jwtToken
        );

        // Log the response details
        AuditLogger.logInfo("Received response for GET request.");
        AuditLogger.logInfo("Response Status Code: " + response.getStatusCode());

        // Validate the status code (should be 200 for successful retrieval)
        ApiValidator.validateStatusCode(response, 200);

        // Validate the content type (should be JSON)
        ApiValidator.validateContentType(response, "application/json");

        // Validate that the response contains a list of products (check if "data" field exists and is a list)
        response.then().body("data", notNullValue());  // Check that "data" exists
        response.then().body("data.size()", greaterThan(0));  // Check that there is at least one product

        // Optionally, validate that the first product contains correct product details
        response.then().body("data[0].productName", notNullValue());
        response.then().body("data[0].productDescription", notNullValue());
        response.then().body("data[0].price", notNullValue());
        response.then().body("data[0].quantity", notNullValue());
        response.then().body("data[0].category", notNullValue());
        response.then().body("data[0].sku", notNullValue());

        // If you want to ensure the first product matches the created product:
        if (CreateProductTest.randomProduct != null) {
            response.then().body("data[0].productName", equalTo(CreateProductTest.randomProduct.getProductName()));
            response.then().body("data[0].productDescription", equalTo(CreateProductTest.randomProduct.getProductDescription()));
            response.then().body("data[0].price", equalTo(CreateProductTest.randomProduct.getPrice()));
            response.then().body("data[0].quantity", equalTo(CreateProductTest.randomProduct.getQuantity()));
            response.then().body("data[0].category", equalTo(CreateProductTest.randomProduct.getCategory()));
            response.then().body("data[0].sku", equalTo(CreateProductTest.randomProduct.getSku()));
        }

        // Optionally, validate the response against a JSON schema for structure
        ApiValidator.validateSchema(response, "get_all_products_response_schema.json");

        AuditLogger.logInfo("Test passed. Customer successfully retrieved all products.");
    }

    // Negative Scenario: Admin should not be able to get all products
    @Test
    public void testGetAllProducts_UnauthorizedAccess() {
        AuditLogger.logInfo("Executing testGetAllProducts_UnauthorizedAccess...");

        // Ensure the user is an admin (this should not be allowed to access the GET API)
        if ("admin".equals(userRole)) {
            AuditLogger.logInfo("Admin role detected. Simulating unauthorized access to GET all products...");

            // Execute the HTTP GET request and expect unauthorized response (403 Forbidden)
            Response response = getHttpRequestExecutor().executeRequest(
                    HttpMethod.GET,
                    ProductEndpoints.GET_ALL_PRODUCTS, // The endpoint to fetch all products
                    null, // No body for GET request
                    jwtToken
            );

            // Log the response details
            AuditLogger.logInfo("Received response for GET request.");
            AuditLogger.logInfo("Response Status Code: " + response.getStatusCode());

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only customer can view all products");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");

            AuditLogger.logInfo("Test passed. Admin was denied access as expected.");
        }
    }
}
