package tests.search.adminAndCustomer;
import auditlogging.AuditLogger;
import base.TestBase;
import endpoints.search.SearchEndpoints;
import enums.HttpMethod;
import exceptions.*;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import retry.RetryAnalyzer;
import validations.ApiValidator;
import static org.hamcrest.Matchers.*;



public class SearchProductsByNameTest extends TestBase {

    private String jwtToken;
    private String userRole;

    @BeforeClass
    public void setUp() throws JwtTokenException {
        AuditLogger.logInfo("Setting up SearchProductsByNameTest...");

        // Ensure JWT Token is available
        jwtToken = getJwtToken();  // Fetch JWT token from TestBase
        if (jwtToken == null || jwtToken.isEmpty()) {
            AuditLogger.logError("JWT token is not available. Ensure the login test is run first.");
            throw new JwtTokenException("JWT token is not available. Ensure the login test is run first.");
        }

        AuditLogger.logInfo("JWT token successfully fetched.");

        // Ensure userRole is available
        userRole = getUserRole();  // Fetch user role from TestBase
        if (userRole == null || userRole.isEmpty()) {
            AuditLogger.logError("User role is not available. Ensure the login test is run first.");
            throw new AuthorizationException("User role is not available. Ensure the login test is run first.");
        }

        AuditLogger.logInfo("User role successfully fetched: " + userRole);
    }

    // Positive Scenario: Admin and Customer should be able to search products by name
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testSearchProductsByName_AccessByAdminAndCustomer_Success() {
        AuditLogger.logInfo("Executing testSearchProductsByName_AccessByAdminAndCustomer_Success...");

        // Ensure the user is either Admin or Customer
        if (!(userRole.equals("Admin") || userRole.equals("Customer"))) {
            AuditLogger.logError("User role " + userRole + " is not authorized to access the search products by name API.");
            throw new AuthorizationException("User role " + userRole + " is not authorized to access the search products by name API.");
        }

        // Define the search query and endpoint (for example, search by product name)
        String productName = "laptop";  // This could be a search term like 'laptop'
        AuditLogger.logInfo("Searching for products with name: " + productName);

        // Execute the HTTP GET request to search for products by name (Admin or Customer can search)
        Response response = getHttpRequestExecutor().executeRequest(
                HttpMethod.GET,
                SearchEndpoints.SEARCH_PRODUCTS + "?query=" + productName,  // Query parameter for searching by name
                null,  // No body needed for GET requests
                jwtToken  // Pass the JWT token for authorization (Admin or Customer role)
        );

        // Log response details
        AuditLogger.logInfo("Received response for product search with name: " + productName);
        AuditLogger.logInfo("Response Status Code: " + response.getStatusCode());

        // Validate the status code (should be 200 for successful search)
        ApiValidator.validateStatusCode(response, 200);

        // Validate the content type (should be JSON)
        ApiValidator.validateContentType(response, "application/json");

        // Validate that the response body contains products
        response.then().body("data", notNullValue());  // Ensure that the 'data' field exists
        response.then().body("data", hasSize(greaterThan(0)));  // Ensure that at least one product is returned

        // Use Matchers to check if the product name contains the search query term
        response.then().body("data.productName", everyItem(containsString(productName)));

        // Optionally, validate the response against a JSON schema for structure (optional but recommended)
        ApiValidator.validateSchema(response, "search_products_by_name_response_schema.json");

        AuditLogger.logInfo("Products successfully retrieved for name: " + productName);
    }

    // Negative Scenario: Searching for a non-existent product by name should return an empty result
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testSearchProductsByName_NoResults_Fail() {
        AuditLogger.logInfo("Executing testSearchProductsByName_NoResults_Fail...");

        // Ensure the user is either Admin or Customer
        if (!(userRole.equals("Admin") || userRole.equals("Customer"))) {
            AuditLogger.logError("User role " + userRole + " is not authorized to access the search products by name API.");
            throw new AuthorizationException("User role " + userRole + " is not authorized to access the search products by name API.");
        }

        // Define a non-existent search query by product name
        String productName = "nonexistentproduct";  // Searching for a non-existent product
        AuditLogger.logInfo("Searching for a non-existent product with name: " + productName);

        // Execute the HTTP GET request to search for products by name
        Response response = getHttpRequestExecutor().executeRequest(
                HttpMethod.GET,
                SearchEndpoints.SEARCH_PRODUCTS + "?query=" + productName,
                null,
                jwtToken  // Pass the JWT token for authorization (Admin or Customer role)
        );

        // Log response details
        AuditLogger.logInfo("Received response for non-existent product search with name: " + productName);
        AuditLogger.logInfo("Response Status Code: " + response.getStatusCode());

        // Validate the status code (should be 200, even if no products are found)
        ApiValidator.validateStatusCode(response, 200);

        // Validate the content type (should be JSON)
        ApiValidator.validateContentType(response, "application/json");

        // Validate that the response body contains no products (empty list)
        response.then().body("data", hasSize(0));  // Ensure that the 'data' field is empty

        // Optionally, validate the response against a JSON schema for structure (optional but recommended)
        ApiValidator.validateSchema(response, "search_products_by_name_response_schema.json");

        AuditLogger.logInfo("No products found for name: " + productName);
    }
}
