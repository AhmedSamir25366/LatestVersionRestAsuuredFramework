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



public class SearchProductsByPriceRangeTest extends TestBase {

    private String jwtToken;
    private String userRole;

    @BeforeClass
    public void setUp() throws JwtTokenException {
        AuditLogger.logInfo("Setting up SearchProductsByPriceRangeTest...");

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

    // Positive Scenario: Admin and Customer should be able to search products by price range
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testSearchProductsByPriceRange_AccessByAdminAndCustomer_Success() {
        AuditLogger.logInfo("Executing testSearchProductsByPriceRange_AccessByAdminAndCustomer_Success...");

        // Ensure the user is either Admin or Customer
        if (!(userRole.equals("Admin") || userRole.equals("Customer"))) {
            AuditLogger.logError("User role " + userRole + " is not authorized to access the search products by price range API.");
            throw new AuthorizationException("User role " + userRole + " is not authorized to access the search products by price range API.");
        }

        // Define the search query for price range and endpoint
        double minPrice = 100.0;  // Minimum price
        double maxPrice = 500.0;  // Maximum price
        AuditLogger.logInfo("Searching for products with price range: " + minPrice + " - " + maxPrice);

        // Execute the HTTP GET request to search for products within the price range (Admin or Customer can search)
        Response response = getHttpRequestExecutor().executeRequest(
                HttpMethod.GET,
                SearchEndpoints.SEARCH_PRODUCTS + "?minPrice=" + minPrice + "&maxPrice=" + maxPrice,  // Price range parameters
                null,  // No body needed for GET requests
                jwtToken  // Pass the JWT token for authorization (Admin or Customer role)
        );

        // Log response details
        AuditLogger.logInfo("Received response for price range search: " + minPrice + " - " + maxPrice);
        AuditLogger.logInfo("Response Status Code: " + response.getStatusCode());

        // Validate the status code (should be 200 for successful search)
        ApiValidator.validateStatusCode(response, 200);

        // Validate the content type (should be JSON)
        ApiValidator.validateContentType(response, "application/json");

        // Validate that the response body contains products
        response.then().body("data", notNullValue());  // Ensure that the 'data' field exists
        response.then().body("data", hasSize(greaterThan(0)));  // Ensure that at least one product is returned

        // Use Matchers to check that all products are within the price range
        response.then().body("data.price", everyItem(greaterThanOrEqualTo(minPrice)));
        response.then().body("data.price", everyItem(lessThanOrEqualTo(maxPrice)));

        // Optionally, validate the response against a JSON schema for structure (optional but recommended)
        ApiValidator.validateSchema(response, "search_products_by_price_range_response_schema.json");

        AuditLogger.logInfo("Products successfully retrieved for price range: " + minPrice + " - " + maxPrice);
    }

    // Negative Scenario: Searching for products with an invalid price range (e.g., minPrice > maxPrice) should return no products
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testSearchProductsByPriceRange_InvalidRange_Fail() {
        AuditLogger.logInfo("Executing testSearchProductsByPriceRange_InvalidRange_Fail...");

        // Ensure the user is either Admin or Customer
        if (!(userRole.equals("Admin") || userRole.equals("Customer"))) {
            AuditLogger.logError("User role " + userRole + " is not authorized to access the search products by price range API.");
            throw new AuthorizationException("User role " + userRole + " is not authorized to access the search products by price range API.");
        }

        // Define an invalid price range (e.g., minPrice > maxPrice)
        double minPrice = 500.0;
        double maxPrice = 100.0;
        AuditLogger.logInfo("Searching for products with invalid price range: " + minPrice + " - " + maxPrice);

        // Execute the HTTP GET request to search for products with the invalid price range
        Response response = getHttpRequestExecutor().executeRequest(
                HttpMethod.GET,
                SearchEndpoints.SEARCH_PRODUCTS + "?minPrice=" + minPrice + "&maxPrice=" + maxPrice,
                null,
                jwtToken  // Pass the JWT token for authorization (Admin or Customer role)
        );

        // Log response details
        AuditLogger.logInfo("Received response for invalid price range search: " + minPrice + " - " + maxPrice);
        AuditLogger.logInfo("Response Status Code: " + response.getStatusCode());

        // Validate the status code (should be 200, even if no products are found)
        ApiValidator.validateStatusCode(response, 200);

        // Validate the content type (should be JSON)
        ApiValidator.validateContentType(response, "application/json");

        // Validate that the response body contains no products (empty list)
        response.then().body("data", hasSize(0));  // Ensure that the 'data' field is empty

        // Optionally, validate the response against a JSON schema for structure (optional but recommended)
        ApiValidator.validateSchema(response, "search_products_by_price_range_response_schema.json");

        AuditLogger.logInfo("No products found for invalid price range: " + minPrice + " - " + maxPrice);
    }
}
