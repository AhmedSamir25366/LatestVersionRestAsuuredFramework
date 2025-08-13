package tests.product.dataDrivenTestingBasedApproach.excel.admin;
import auditlogging.AuditLogger;
import base.TestBase;
import com.fasterxml.jackson.databind.ObjectMapper;
import endpoints.product.ProductEndpoints;
import enums.HttpMethod;
import exceptions.*;
import extractors.ExcelDataExtractor;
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
import static org.hamcrest.Matchers.notNullValue;



public class UpdateProductTest extends TestBase {

    private String jsonRequestBody; // Json request body which will be sent as part of the API
    public static String productId;  // Declare productId as an instance variable

    // Create an instance of ExcelDataExtractor to load updated product data from an Excel file
    private static final String EXCEL_FILE_PATH = "src/test/resources/data/excel/update-product-data.xlsx"; // Path to your Excel file
    private ExcelDataExtractor excelDataExtractor = new ExcelDataExtractor();
    private Product productData; // To hold product data extracted from Excel

    @BeforeClass
    public void setUp() throws JwtTokenException, IOException, ReflectiveOperationException, PojoConversionFailureException, MissingIdException, DataNotFoundException {
        // Ensure JWT Token is available
        String jwtToken = getJwtToken();
        if (jwtToken == null || jwtToken.isEmpty()) {
            AuditLogger.logError("JWT token is not available. Ensure the login test is run first.");
            throw new JwtTokenException("JWT token is not available. Ensure the login test is run first.");
        }

        // Ensure productId is available from CreateProductTest (no need to redeclare it)
        productId = CreateProductTest.productId;  // Get productId from CreateProductTest
        if (productId == null || productId.isEmpty()) {
            AuditLogger.logError("Product ID is not available. Ensure the CreateProductTest has been run first.");
            throw new MissingIdException("Product ID is not available. Ensure the CreateProductTest has been run first.");
        }

        // Extract product data from the Excel file using ExcelDataExtractor
        List<Product> products = excelDataExtractor.extractDataFromExcel(EXCEL_FILE_PATH, Product.class);

        // Assuming we only have one product in the Excel sheet
        if (products != null && !products.isEmpty()) {
            productData = products.get(0); // Get the first product data
        } else {
            AuditLogger.logError("No product data found in the Excel file.");
            throw new DataNotFoundException("No product data found in the Excel file.");
        }

        // Convert the Product POJO to JSON using Jackson ObjectMapper
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            jsonRequestBody = objectMapper.writeValueAsString(productData); // Convert POJO to JSON
        } catch (Exception e) {
            AuditLogger.logError("Error converting Product POJO to JSON: " + e.getMessage());
            throw new PojoConversionFailureException("Error converting Product POJO to JSON", e);
        }

        // Log successful setup
        AuditLogger.logInfo("Setup completed successfully. Product ID for update: " + productId);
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

        // Execute the HTTP PUT request to update the product and pass the JWT token
        Response response = getHttpRequestExecutor().executeRequest(HttpMethod.PUT,
                ProductEndpoints.UPDATE_PRODUCT.replace("{id}", productId), jsonRequestBody, getJwtToken());

        // Validate the status code (should be 200 for successful update)
        ApiValidator.validateStatusCode(response, 200);

        // Validate the response body using Hamcrest matchers
        response.then().body("data.productName", equalTo(productData.getProductName()));
        response.then().body("data.productDescription", equalTo(productData.getProductDescription()));
        response.then().body("data.price", equalTo(productData.getPrice()));
        response.then().body("data.quantity", equalTo(productData.getQuantity()));
        response.then().body("data.category", equalTo(productData.getCategory()));
        response.then().body("data.sku", equalTo(productData.getSku()));

        // Ensure the response contains specific fields (e.g., "data.id" should be present)
        response.then().body("data.id", notNullValue());

        // Optionally, validate the response against a JSON schema for structure
        ApiValidator.validateSchema(response, "update_product_response_schema.json");

        // Log success
        AuditLogger.logInfo("Product updated successfully. Product ID: " + productId);
    }

    // Negative Scenario: Customer should not be able to update the product
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testUpdateProduct_UnauthorizedAccess() {
        // Simulate unauthorized access if the user is a customer
        String userRole = getUserRole();
        if ("customer".equals(userRole)) {
            // Execute the HTTP PUT request and expect unauthorized response (403 Forbidden)
            Response response = getHttpRequestExecutor().executeRequest(HttpMethod.PUT,
                    ProductEndpoints.UPDATE_PRODUCT.replace("{id}", productId), jsonRequestBody, getJwtToken());

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only admin can update products");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");

            // Log unauthorized access attempt
            AuditLogger.logError("Unauthorized access attempt to update product. User role: customer.");
        }
    }
}

