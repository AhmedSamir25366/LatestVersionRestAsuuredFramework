package tests.product.dataDrivenTestingBasedApproach.pdf.admin;
import auditlogging.AuditLogger;
import base.TestBase;
import com.fasterxml.jackson.databind.ObjectMapper;
import endpoints.product.ProductEndpoints;
import enums.HttpMethod;
import exceptions.AuthorizationException;
import exceptions.JwtTokenException;
import exceptions.PojoConversionFailureException;
import extractors.PdfDataExtractor;
import io.restassured.response.Response;
import models.pojos.Product;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import retry.RetryAnalyzer;
import validations.ApiValidator;
import java.io.IOException;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;



public class CreateProductTest extends TestBase {

    private String jsonRequestBody; // JSON request body which will be sent as part of the API
    public static String productId;  // Declare productId as an instance variable

    // Path to your PDF file containing product data
    private static final String PDF_FILE_PATH = "src/test/resources/data/pdf/create-product-data.pdf"; // Path to your PDF file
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

        // Extract product data from the PDF file using PdfDataExtractor
        Product product = pdfDataExtractor.extractDataFromPdf(PDF_FILE_PATH, Product.class);

        // Convert the Product POJO to JSON using Jackson ObjectMapper
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            jsonRequestBody = objectMapper.writeValueAsString(product); // Convert POJO to JSON
        } catch (Exception e) {
            AuditLogger.logError("Error converting Product POJO to JSON", e);
            throw new PojoConversionFailureException("Error converting Product POJO to JSON", e);
        }

        // Log successful extraction and conversion of product data
        AuditLogger.logInfo("Product data successfully extracted from PDF and converted to JSON.");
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

        // Log admin authorization check
        AuditLogger.logInfo("User role verified as admin.");

        // Execute the HTTP POST request to create the product and pass the JWT token
        Response response = getHttpRequestExecutor().executeRequest(HttpMethod.POST, ProductEndpoints.CREATE_PRODUCT, jsonRequestBody, getJwtToken());

        // Log the creation attempt
        AuditLogger.logInfo("Creating product with data: " + jsonRequestBody);

        // Validate the status code (should be 201 for successful creation)
        ApiValidator.validateStatusCode(response, 201);

        // Validate the response body using Hamcrest matchers
        response.then().body("data.productName", equalTo("Gaming Laptop"));
        response.then().body("data.productDescription", equalTo("High-end gaming laptop with RTX 3080 GPU and 32GB RAM"));
        response.then().body("data.price", equalTo(2499.99));
        response.then().body("data.quantity", equalTo(50));
        response.then().body("data.category", equalTo("Electronics"));
        response.then().body("data.sku", equalTo("GLAP123"));

        // Ensure the response contains specific fields (e.g., "data.id" should be present)
        response.then().body("data.id", notNullValue());

        // Optionally, validate the response against a JSON schema for structure
        ApiValidator.validateSchema(response, "create_product_response_schema.json");

        // Log successful product creation
        AuditLogger.logInfo("Product created successfully with ID: " + response.jsonPath().getString("data.id"));
    }


    // Negative Scenario: Customer should not be able to create the product
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testCreateProduct_UnauthorizedAccess() {
        // Simulate unauthorized access if the user is a customer
        String userRole = getUserRole();
        if ("customer".equals(userRole)) {
            // Log unauthorized access attempt by customer

            AuditLogger.logError("Unauthorized access attempt by customer to create product.");

            // Execute the HTTP POST request and expect unauthorized response (403 Forbidden)
            Response response = getHttpRequestExecutor().executeRequest(HttpMethod.POST, ProductEndpoints.CREATE_PRODUCT, jsonRequestBody, getJwtToken());

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only admin can create products");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");

            // Log the unauthorized access was successfully blocked
            AuditLogger.logInfo("Unauthorized access attempt by customer was successfully blocked.");
        }
    }
}
