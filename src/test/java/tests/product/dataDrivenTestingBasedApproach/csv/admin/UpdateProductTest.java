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
import tests.product.dataDrivenTestingBasedApproach.Json.admin.CreateProductTest;
import validations.ApiValidator;
import java.io.IOException;
import java.util.List;
import static org.hamcrest.Matchers.equalTo;



public class UpdateProductTest extends TestBase {

    private String jsonRequestBody; // Json request body which will be sent as part of the API
    public static String productId;  // Declare productId as an instance variable

    // Create an instance of CSVDataExtractor to load product data from a CSV file
    private static final String CSV_FILE_PATH = "src/test/resources/data/csv/update-product-data.csv"; // Path to your CSV file
    private CSVDataExtractor csvDataExtractor = new CSVDataExtractor();
    private Product productData; // To hold product data extracted from CSV


    @BeforeClass
    public void setUp() throws JwtTokenException, IOException, PojoConversionFailureException, ReflectiveOperationException, MissingIdException, InvalidCsvDataException, DataNotFoundException {
        // Ensure JWT Token is available
        String jwtToken = getJwtToken();
        if (jwtToken == null || jwtToken.isEmpty()) {
            AuditLogger.logError("JWT token is not available. Ensure the login test is run first.");
            throw new JwtTokenException("JWT token is not available. Ensure the login test is run first.");
        }
        AuditLogger.logInfo("JWT token retrieved successfully.");

        // Ensure productId is available from CreateProductTest (no need to redeclare it)
        productId = CreateProductTest.productId;  // Get productId from CreateProductTest
        if (productId == null || productId.isEmpty()) {
            AuditLogger.logError("Product ID is not available. Ensure the CreateProductTest has been run first.");
            throw new MissingIdException("Product ID is not available. Ensure the CreateProductTest has been run first.");
        }
        AuditLogger.logInfo("Product ID retrieved from CreateProductTest: " + productId);

        // Extract product data from the CSV file using CSVDataExtractor
        List<Product> products = CSVDataExtractor.extractDataFromCSV(CSV_FILE_PATH, Product.class);

        // Check if CSV file is empty or missing data
        if (products == null || products.isEmpty()) {
            AuditLogger.logError("No product data found in the CSV file.");
            throw new DataNotFoundException("No product data found in the CSV file.");
        }

        // Assuming we only need the first product for this test
        productData = products.get(0); // Get the first product data from CSV
        AuditLogger.logInfo("Extracted product data from CSV: " + productData);

        // Validate CSV data (optionally)
        if (productData.getProductName() == null || productData.getProductName().isEmpty()) {
            AuditLogger.logError("Product name is missing in the CSV file.");
            throw new InvalidCsvDataException("Product name is missing in the CSV file.");
        }

        // Convert the Product POJO to JSON using Jackson ObjectMapper
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            jsonRequestBody = objectMapper.writeValueAsString(productData); // Convert POJO to JSON
        } catch (Exception e) {
            AuditLogger.logError("Error converting Product POJO to JSON: " + e.getMessage());
            throw new PojoConversionFailureException("Error converting Product POJO to JSON", e);
        }
        AuditLogger.logInfo("Product POJO converted to JSON.");
    }

    // Positive Scenario: Admin should be able to update the product
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testUpdateProduct_AdminAuthorization_Success() {
        // Ensure the user is an admin by checking the role from the setup
        String userRole = getUserRole();
        if (!"admin".equals(userRole)) {
            AuditLogger.logError("User is not authorized to update product. Admin role is required.");
            throw new AuthorizationException("User is not authorized to update product. Admin role is required.");
        }
        AuditLogger.logInfo("User is an admin. Proceeding with product update.");

        // Build the update URL with the productId
        String updateProductUrl = ProductEndpoints.UPDATE_PRODUCT + "/" + productId;

        // Execute the HTTP PUT request to update the product and pass the JWT token
        Response response = getHttpRequestExecutor().executeRequest(HttpMethod.PUT, updateProductUrl, jsonRequestBody, getJwtToken());

        // Validate the status code (should be 200 for successful update)
        ApiValidator.validateStatusCode(response, 200);
        AuditLogger.logInfo("Product update successful. Status code: " + response.getStatusCode());

        // Validate the response body using Hamcrest matchers to verify updated fields
        response.then().body("data.productName", equalTo(productData.getProductName()));
        response.then().body("data.productDescription", equalTo(productData.getProductDescription()));
        response.then().body("data.price", equalTo(productData.getPrice()));
        response.then().body("data.quantity", equalTo(productData.getQuantity()));
        response.then().body("data.category", equalTo(productData.getCategory()));
        response.then().body("data.sku", equalTo(productData.getSku()));
        AuditLogger.logInfo("Product details validated successfully.");

        // Ensure the response contains specific fields (e.g., "data.id" should be present)
        response.then().body("data.id", equalTo(productId));
        AuditLogger.logInfo("Product ID validated in the response.");

        // Optionally, validate the response against a JSON schema for structure
        ApiValidator.validateSchema(response, "update_product_response_schema.json");
        AuditLogger.logInfo("Response validated against JSON schema.");
    }


    // Negative Scenario: Customer should not be able to update the product
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testUpdateProduct_UnauthorizedAccess() {
        // Simulate unauthorized access if the user is a customer
        String userRole = getUserRole();
        if ("customer".equals(userRole)) {
            AuditLogger.logInfo("User is a customer. Attempting to update product...");

            // Build the update URL with the productId
            String updateProductUrl = ProductEndpoints.UPDATE_PRODUCT + "/" + productId;

            // Execute the HTTP PUT request and expect unauthorized response (403 Forbidden)
            Response response = getHttpRequestExecutor().executeRequest(HttpMethod.PUT, updateProductUrl, jsonRequestBody, getJwtToken());

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);
            AuditLogger.logInfo("Unauthorized access: Customer attempted to update product. Status code: " + response.getStatusCode());

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only admin can update products");
            AuditLogger.logInfo("Error message validated: 'Unauthorized: Only admin can update products'");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");
            AuditLogger.logInfo("Unauthorized error response validated against schema.");
        }
    }

}
