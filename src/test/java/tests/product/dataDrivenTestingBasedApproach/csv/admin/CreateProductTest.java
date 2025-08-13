package tests.product.dataDrivenTestingBasedApproach.csv.admin;
import auditlogging.AuditLogger;
import base.TestBase;
import com.fasterxml.jackson.databind.ObjectMapper;
import endpoints.product.ProductEndpoints;
import enums.HttpMethod;
import exceptions.*;
import extractors.CSVDataExtractor;
import io.restassured.response.Response;
import models.pojos.Product;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import retry.RetryAnalyzer;
import validations.ApiValidator;
import java.io.IOException;
import java.util.List;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;



public class CreateProductTest extends TestBase {

    private String jsonRequestBody; // Json request body which will be sent as part of the API
    public static String productId;  // Declare productId as an instance variable

    // Create an instance of CSVDataExtractor to load product data from a CSV file
    private static final String CSV_FILE_PATH = "src/test/resources/data/csv/create-product-data.csv"; // Path to your CSV file
    private CSVDataExtractor csvDataExtractor = new CSVDataExtractor();
    private Product productData; // To hold product data extracted from CSV

    @BeforeClass
    public void setUp() throws JwtTokenException, IOException, PojoConversionFailureException, ReflectiveOperationException, DataNotFoundException {
        // Ensure JWT Token is available
        String jwtToken = getJwtToken();
        if (jwtToken == null || jwtToken.isEmpty()) {
            AuditLogger.logError("JWT token is not available. Ensure the login test is run first.");
            throw new JwtTokenException("JWT token is not available. Ensure the login test is run first.");
        }
        AuditLogger.logInfo("JWT token retrieved successfully.");

        // Extract product data from the CSV file using CSVDataExtractor
        List<Product> products = CSVDataExtractor.extractDataFromCSV(CSV_FILE_PATH, Product.class);

        // Check if CSV file is empty or missing data
        if (products == null || products.isEmpty()) {
            AuditLogger.logError("No product data found in the CSV file.");
            throw new DataNotFoundException("No product data found in the CSV file.");
        }
        AuditLogger.logInfo("Product data successfully loaded from CSV file.");

        // Assuming we only need the first product for this test
        productData = products.get(0); // Get the first product data from CSV

        // Convert the Product POJO to JSON using Jackson ObjectMapper
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            jsonRequestBody = objectMapper.writeValueAsString(productData); // Convert POJO to JSON
            AuditLogger.logInfo("Product POJO successfully converted to JSON.");
        } catch (Exception e) {
            AuditLogger.logError("Error converting Product POJO to JSON", e);
            throw new PojoConversionFailureException("Error converting Product POJO to JSON", e);
        }
    }

    // Positive Scenario: Admin should be able to create the product
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testCreateProduct_AdminAuthorization_Success() {
        // Ensure the user is an admin by checking the role from the setup
        String userRole = getUserRole();
        if (!"admin".equals(userRole)) {
            AuditLogger.logError("User is not authorized to create product. Admin role is required.");
            throw new AuthorizationException("User is not authorized to create product. Admin role is required.");
        }
        AuditLogger.logInfo("Admin role confirmed. Proceeding to create product.");

        // Execute the HTTP POST request to create the product and pass the JWT token
        Response response = getHttpRequestExecutor().executeRequest(HttpMethod.POST, ProductEndpoints.CREATE_PRODUCT, jsonRequestBody, getJwtToken());

        // Validate the status code (should be 201 for successful creation)
        ApiValidator.validateStatusCode(response, 201);
        AuditLogger.logInfo("Status code 201 validated. Product created successfully.");

        // Validate the response body using Hamcrest matchers
        response.then().body("data.productName", equalTo(productData.getProductName()));
        response.then().body("data.productDescription", equalTo(productData.getProductDescription()));
        response.then().body("data.price", equalTo(productData.getPrice()));
        response.then().body("data.quantity", equalTo(productData.getQuantity()));
        response.then().body("data.category", equalTo(productData.getCategory()));
        response.then().body("data.sku", equalTo(productData.getSku()));
        AuditLogger.logInfo("Response body validated with product details.");

        // Ensure the response contains specific fields (e.g., "data.id" should be present)
        response.then().body("data.id", notNullValue());
        AuditLogger.logInfo("Product ID validated in the response.");

        // Optionally, validate the response against a JSON schema for structure
        ApiValidator.validateSchema(response, "create_product_response_schema.json");
        AuditLogger.logInfo("Response schema validated against 'create_product_response_schema.json'.");
    }

    // Negative Scenario: Customer should not be able to create the product
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testCreateProduct_UnauthorizedAccess() {
        // Simulate unauthorized access if the user is a customer
        String userRole = getUserRole();
        if ("customer".equals(userRole)) {
            AuditLogger.logInfo("User is a customer. Simulating unauthorized access for creating product.");

            // Execute the HTTP POST request and expect unauthorized response (403 Forbidden)
            Response response = getHttpRequestExecutor().executeRequest(HttpMethod.POST, ProductEndpoints.CREATE_PRODUCT, jsonRequestBody, getJwtToken());

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);
            AuditLogger.logInfo("Unauthorized response received. Status code 403 validated.");

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only admin can create products");
            AuditLogger.logInfo("Error message validated: Unauthorized: Only admin can create products.");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");
            AuditLogger.logInfo("Error response schema validated against 'unauthorized_error_response_schema.json'.");
        }
    }
}
