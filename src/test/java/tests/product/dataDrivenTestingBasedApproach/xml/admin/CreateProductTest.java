package tests.product.dataDrivenTestingBasedApproach.xml.admin;
import auditlogging.AuditLogger;
import base.TestBase;
import com.fasterxml.jackson.databind.ObjectMapper;
import endpoints.product.ProductEndpoints;
import enums.HttpMethod;
import exceptions.AuthorizationException;
import exceptions.JwtTokenException;
import exceptions.PojoConversionFailureException;
import extractors.XmlDataExtractor;
import io.restassured.response.Response;
import models.pojos.Product;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import retry.RetryAnalyzer;
import validations.ApiValidator;
import java.io.File;
import java.io.IOException;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;




public class CreateProductTest extends TestBase {

    private String jsonRequestBody; // JSON request body which will be sent as part of the API
    public static String productId;  // Declare productId as an instance variable

    // Path to your XML file containing product data
    private static final String XML_FILE_PATH = "src/test/resources/data/xml/create-product-data.xml";

    // Create an instance of XmlDataExtractor to load product data from the XML file
    private XmlDataExtractor xmlDataExtractor = new XmlDataExtractor();


    @BeforeClass
    public void setUp() throws JwtTokenException, PojoConversionFailureException, IOException {
        // Ensure JWT Token is available
        String jwtToken = getJwtToken();
        if (jwtToken == null || jwtToken.isEmpty()) {
            AuditLogger.logError("JWT token is not available. Ensure the login test is run first.");
            throw new JwtTokenException("JWT token is not available. Ensure the login test is run first.");
        }

        // Log the successful retrieval of the JWT token
        AuditLogger.logInfo("JWT token retrieved successfully.");

        // Extract product data from the XML file using XmlDataExtractor
        Product product = (Product) xmlDataExtractor.extractDataFromXml(new File(XML_FILE_PATH), Product.class);

        // Convert the Product POJO to JSON using Jackson ObjectMapper
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            jsonRequestBody = objectMapper.writeValueAsString(product); // Convert POJO to JSON
        } catch (Exception e) {
            AuditLogger.logError("Error converting Product POJO to JSON", e);
            throw new PojoConversionFailureException("Error converting Product POJO to JSON", e);
        }

        // Log successful product data extraction and conversion to JSON
        AuditLogger.logInfo("Product data extracted from XML and converted to JSON.");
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

        // Log successful role verification for admin
        AuditLogger.logInfo("User role verified as admin.");

        // Execute the HTTP POST request to create the product and pass the JWT token
        AuditLogger.logInfo("Sending POST request to create the product.");
        Response response = getHttpRequestExecutor().executeRequest(HttpMethod.POST, ProductEndpoints.CREATE_PRODUCT, jsonRequestBody, getJwtToken());

        // Log the request execution
        AuditLogger.logInfo("Product creation request sent.");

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

        // Log successful creation of the product
        AuditLogger.logInfo("Successfully created product with name: Gaming Laptop and SKU: GLAP123.");
    }


    // Negative Scenario: Customer should not be able to create the product
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testCreateProduct_UnauthorizedAccess() {
        // Simulate unauthorized access if the user is a customer
        String userRole = getUserRole();
        if ("customer".equals(userRole)) {
            // Log unauthorized access attempt by a customer
            AuditLogger.logError("Customer role attempted to create product, which is unauthorized.");

            // Execute the HTTP POST request and expect unauthorized response (403 Forbidden)
            AuditLogger.logInfo("Sending POST request to create the product.");
            Response response = getHttpRequestExecutor().executeRequest(HttpMethod.POST, ProductEndpoints.CREATE_PRODUCT, jsonRequestBody, getJwtToken());

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only admin can create products");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");

            // Log that the unauthorized access was successfully blocked
            AuditLogger.logInfo("Customer's unauthorized attempt to create product was successfully blocked.");
        }
    }
}

