package tests.product.dataDrivenTestingBasedApproach.pdf.admin;
import auditlogging.AuditLogger;
import base.TestBase;
import com.fasterxml.jackson.databind.ObjectMapper;
import endpoints.product.ProductEndpoints;
import enums.HttpMethod;
import exceptions.*;
import extractors.PdfDataExtractor;
import io.restassured.response.Response;
import models.pojos.Product;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import retry.RetryAnalyzer;
import validations.ApiValidator;
import java.io.IOException;
import static org.hamcrest.Matchers.equalTo;


public class UpdateProductTest extends TestBase {

    private String jsonRequestBody; // JSON request body which will be sent as part of the API
    public static String productId;  // Declare productId as an instance variable

    // Path to your PDF file containing product data for update
    private static final String PDF_FILE_PATH = "src/test/resources/data/pdf/update-product-data.pdf"; // Path to your PDF file
    private PdfDataExtractor pdfDataExtractor = new PdfDataExtractor();

    @BeforeClass
    public void setUp() throws JwtTokenException, PojoConversionFailureException, IOException, Exception {
        // Ensure JWT Token is available
        String jwtToken = getJwtToken();
        if (jwtToken == null || jwtToken.isEmpty()) {
            AuditLogger.logError("JWT token is not available. Ensure the login test is run first.");
            throw new JwtTokenException("JWT token is not available. Ensure the login test is run first.");
        }

        // Log successful token retrieval
        AuditLogger.logInfo("JWT token retrieved successfully.");

        // Ensure productId is available from CreateProductTest (no need to redeclare it)
        productId = CreateProductTest.productId;  // Get productId from CreateProductTest
        if (productId == null || productId.isEmpty()) {
            AuditLogger.logError("Product ID is not available. Ensure the CreateProductTest has been run first.");
            throw new MissingIdException("Product ID is not available. Ensure the CreateProductTest has been run first.");
        }

        // Log successful productId retrieval
        AuditLogger.logInfo("Product ID retrieved successfully from CreateProductTest.");

        // Extract product data from the PDF file using PdfDataExtractor for update
        Product product = pdfDataExtractor.extractDataFromPdf(PDF_FILE_PATH, Product.class);

        // Convert the Product POJO to JSON using Jackson ObjectMapper
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            jsonRequestBody = objectMapper.writeValueAsString(product); // Convert POJO to JSON
        } catch (Exception e) {
            AuditLogger.logError("Error converting Product POJO to JSON: " + e.getMessage());
            throw new PojoConversionFailureException("Error converting Product POJO to JSON", e);
        }

        // Log the conversion of product POJO to JSON
        AuditLogger.logInfo("Product POJO successfully converted to JSON for update.");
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

        // Log admin authorization check
        AuditLogger.logInfo("User role verified as admin.");

        // Build the update URL with the productId
        String updateProductUrl = ProductEndpoints.UPDATE_PRODUCT + "/" + productId;

        // Execute the HTTP PUT request to update the product and pass the JWT token
        AuditLogger.logInfo("Sending PUT request to URL: " + updateProductUrl);
        Response response = getHttpRequestExecutor().executeRequest(HttpMethod.PUT, updateProductUrl, jsonRequestBody, getJwtToken());

        // Log the update attempt
        AuditLogger.logInfo("Product update request sent for Product ID: " + productId);

        // Validate the status code (should be 200 for successful update)
        ApiValidator.validateStatusCode(response, 200);

        // Validate the response body using Hamcrest matchers to verify updated fields
        response.then().body("data.productName", equalTo("Updated Gaming Laptop"));
        response.then().body("data.productDescription", equalTo("High-end gaming laptop with RTX 4090 GPU and 64GB RAM"));
        response.then().body("data.price", equalTo(2999.99));
        response.then().body("data.quantity", equalTo(30));
        response.then().body("data.category", equalTo("Electronics"));
        response.then().body("data.sku", equalTo("GLAP1234"));

        // Ensure the response contains specific fields (e.g., "data.id" should be present)
        response.then().body("data.id", equalTo(productId));

        // Optionally, validate the response against a JSON schema for structure
        ApiValidator.validateSchema(response, "update_product_response_schema.json");

        // Log successful product update
        AuditLogger.logInfo("Product updated successfully with ID: " + productId);
    }


    // Negative Scenario: Customer should not be able to update the product
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testUpdateProduct_UnauthorizedAccess() {
        // Simulate unauthorized access if the user is a customer
        String userRole = getUserRole();
        if ("customer".equals(userRole)) {
            // Log unauthorized access attempt by customer
            AuditLogger.logError("Unauthorized access attempt by customer to update product.");

            // Build the update URL with the productId
            String updateProductUrl = ProductEndpoints.UPDATE_PRODUCT + "/" + productId;

            // Execute the HTTP PUT request and expect unauthorized response (403 Forbidden)
            Response response = getHttpRequestExecutor().executeRequest(HttpMethod.PUT, updateProductUrl, jsonRequestBody, getJwtToken());

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only admin can update products");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");

            // Log the unauthorized access was successfully blocked
            AuditLogger.logInfo("Unauthorized access attempt by customer was successfully blocked.");
        }
    }
}
