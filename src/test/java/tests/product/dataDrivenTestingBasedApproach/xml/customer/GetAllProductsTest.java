package tests.product.dataDrivenTestingBasedApproach.xml.customer;
import auditlogging.AuditLogger;
import base.TestBase;
import endpoints.product.ProductEndpoints;
import enums.HttpMethod;
import exceptions.AuthorizationException;
import exceptions.JwtTokenException;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import retry.RetryAnalyzer;
import validations.ApiValidator;
import java.io.IOException;
import static org.hamcrest.Matchers.*;


public class GetAllProductsTest extends TestBase {

    @BeforeClass
    public void setUp() throws JwtTokenException, IOException {
        // Ensure JWT Token is available
        String jwtToken = getJwtToken();
        if (jwtToken == null || jwtToken.isEmpty()) {
            AuditLogger.logError("JWT token is not available. Ensure the login test is run first.");
            throw new JwtTokenException("JWT token is not available. Ensure the login test is run first.");
        }

        // Log successful retrieval of JWT token
        AuditLogger.logInfo("JWT token retrieved successfully.");
    }


    // Positive Scenario: Customer should be able to get the list of all products
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testGetAllProducts_CustomerAuthorization_Success() {
        // Ensure the user is a customer by checking the role from the setup
        String userRole = getUserRole();
        if (!"customer".equals(userRole)) {
            AuditLogger.logError("User is not authorized to get product details. Customer role is required.");
            throw new AuthorizationException("User is not authorized to get product details. Customer role is required.");
        }

        // Log successful authorization of customer role
        AuditLogger.logInfo("User role verified as customer.");

        // Execute the HTTP GET request to retrieve all product details and pass the JWT token
        AuditLogger.logInfo("Sending GET request to retrieve all products.");
        Response response = getHttpRequestExecutor().executeRequest(HttpMethod.GET, ProductEndpoints.GET_ALL_PRODUCTS, null, getJwtToken());

        // Log request execution
        AuditLogger.logInfo("GET request sent to retrieve all products.");

        // Validate the status code (should be 200 for successful retrieval)
        ApiValidator.validateStatusCode(response, 200);

        // Validate that the response contains the list of products (this can vary based on response structure)
        response.then().body("data", not(empty())); // Assert that the response is not empty
        response.then().body("data.size()", greaterThan(0)); // Assert that the number of products is greater than 0

        // Optionally, you can also validate the details of the first product (example)
        response.then().body("data[0].productName", notNullValue());
        response.then().body("data[0].price", greaterThan(0.0));

        // Optionally, validate the response against a JSON schema for structure
        ApiValidator.validateSchema(response, "get_all_products_response_schema.json");

        // Log successful retrieval and validation of products
        AuditLogger.logInfo("Successfully retrieved and validated the list of all products.");
    }





    // Negative Scenario: Admin should NOT be able to get the list of all products
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testGetAllProducts_AdminUnauthorizedAccess() {
        // Ensure the user is an admin by checking the role from the setup
        String userRole = getUserRole();
        if ("admin".equals(userRole)) {
            // Log unauthorized access attempt by admin
            AuditLogger.logError("Admin role attempted to access the list of all products, which is unauthorized.");

            // Execute the HTTP GET request to retrieve all product details and expect unauthorized response (403 Forbidden)
            AuditLogger.logInfo("Sending GET request to retrieve all products for admin (should be unauthorized).");
            Response response = getHttpRequestExecutor().executeRequest(HttpMethod.GET, ProductEndpoints.GET_ALL_PRODUCTS, null, getJwtToken());

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only customers can access all products");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");

            // Log the blocked unauthorized access
            AuditLogger.logInfo("Unauthorized access by admin blocked. Admin cannot retrieve all products.");
        }
    }

}
