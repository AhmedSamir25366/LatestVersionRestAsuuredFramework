package tests.product.dataDrivenTestingBasedApproach.xml.admin;
import auditlogging.AuditLogger;
import base.TestBase;
import com.fasterxml.jackson.databind.ObjectMapper;
import endpoints.product.ProductEndpoints;
import enums.HttpMethod;
import exceptions.*;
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


public class UpdateProductTest extends TestBase {

    private String jsonRequestBody; // JSON request body which will be sent as part of the API
    public static String productId;  // Declare productId as an instance variable

    // Path to your XML file containing update product data
    private static final String XML_FILE_PATH = "src/test/resources/data/xml/update-product-data.xml";

    // Create an instance of XmlDataExtractor to load product data from the XML file
    private XmlDataExtractor xmlDataExtractor = new XmlDataExtractor();




    @BeforeClass
    public void setUp() throws JwtTokenException, PojoConversionFailureException, IOException, MissingIdException {
        // Ensure JWT Token is available
        String jwtToken = getJwtToken();
        if (jwtToken == null || jwtToken.isEmpty()) {
            AuditLogger.logError("JWT token is not available. Ensure the login test is run first.");
            throw new JwtTokenException("JWT token is not available. Ensure the login test is run first.");
        }

        // Log successful retrieval of JWT token
        AuditLogger.logInfo("JWT token retrieved successfully.");

        // Ensure productId is available from CreateProductTest (no need to redeclare it)
        productId = CreateProductTest.productId;  // Get productId from CreateProductTest
        if (productId == null || productId.isEmpty()) {
            AuditLogger.logError("Product ID is not available. Ensure the CreateProductTest has been run first.");
            throw new MissingIdException("Product ID is not available. Ensure the CreateProductTest has been run first.");
        }

        // Log successful productId retrieval
        AuditLogger.logInfo("Product ID retrieved successfully from CreateProductTest: " + productId);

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

        // Log successful conversion of POJO to JSON
        AuditLogger.logInfo("Product POJO converted to JSON successfully.");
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

        // Log successful admin role verification
        AuditLogger.logInfo("User role verified as admin.");

        // Build the update URL with the productId
        String updateProductUrl = ProductEndpoints.UPDATE_PRODUCT + "/" + productId;

        // Log the URL for the update request
        AuditLogger.logInfo("Sending PUT request to update product with ID: " + productId);

        // Execute the HTTP PUT request to update the product and pass the JWT token
        Response response = getHttpRequestExecutor().executeRequest(HttpMethod.PUT, updateProductUrl, jsonRequestBody, getJwtToken());

        // Log the request execution
        AuditLogger.logInfo("PUT request sent for updating product.");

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

        // Log successful update of the product
        AuditLogger.logInfo("Product with ID: " + productId + " updated successfully.");
    }





    // Negative Scenario: Customer should not be able to update the product
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testUpdateProduct_UnauthorizedAccess() {
        // Simulate unauthorized access if the user is a customer
        String userRole = getUserRole();
        if ("customer".equals(userRole)) {
            // Log unauthorized access attempt by a customer
            AuditLogger.logError("Customer role attempted to update product, which is unauthorized.");

            // Build the update URL with the productId
            String updateProductUrl = ProductEndpoints.UPDATE_PRODUCT + "/" + productId;

            // Execute the HTTP PUT request and expect unauthorized response (403 Forbidden)
            AuditLogger.logInfo("Sending PUT request to update product with ID: " + productId);
            Response response = getHttpRequestExecutor().executeRequest(HttpMethod.PUT, updateProductUrl, jsonRequestBody, getJwtToken());

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only admin can update products");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");

            // Log the blocked unauthorized access
            AuditLogger.logInfo("Unauthorized access by customer blocked. Product update not allowed.");
        }
    }

}
