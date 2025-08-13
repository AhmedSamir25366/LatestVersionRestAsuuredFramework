package tests.product.dataDrivenTestingBasedApproach.excel.admin;
import auditlogging.AuditLogger;
import base.TestBase;
import endpoints.product.ProductEndpoints;
import enums.HttpMethod;
import exceptions.AuthorizationException;
import exceptions.DataNotFoundException;
import exceptions.JwtTokenException;
import exceptions.MissingIdException;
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


public class DeleteProductTest extends TestBase {

    private static String productId;  // Declare productId for further tests

    // Create an instance of ExcelDataExtractor to load delete product data from an Excel file
    private static final String EXCEL_FILE_PATH = "src/test/resources/data/excel/delete-product-data.xlsx"; // Path to your Excel file
    private ExcelDataExtractor excelDataExtractor = new ExcelDataExtractor();
    private Product productData; // To hold product data extracted from Excel

    @BeforeClass
    public void setUp() throws JwtTokenException, IOException, ReflectiveOperationException, DataNotFoundException, MissingIdException {
        // Ensure JWT Token is available
        String jwtToken = getJwtToken();
        if (jwtToken == null || jwtToken.isEmpty()) {
            AuditLogger.logError("JWT token is not available. Ensure the login test is run first.");
            throw new JwtTokenException("JWT token is not available. Ensure the login test is run first.");
        }

        // Extract product data from the Excel file using ExcelDataExtractor
        List<Product> products = excelDataExtractor.extractDataFromExcel(EXCEL_FILE_PATH, Product.class);

        // Assuming we only have one product in the Excel sheet (same approach as CreateProductTest)
        if (products != null && !products.isEmpty()) {
            productData = products.get(0); // Get the first product data
        } else {
            AuditLogger.logError("No product data found in the Excel file.");
            throw new DataNotFoundException("No product data found in the Excel file.");
        }

        // Assuming productId was captured earlier in the test flow (either from CreateProductTest or as part of setup)
        productId = CreateProductTest.productId;
        if (productId == null || productId.isEmpty()) {
            AuditLogger.logError("Product ID is not available. Ensure a product has been created first.");
            throw new MissingIdException("Product ID is not available. Ensure a product has been created first.");
        }

        // Log successful setup
        AuditLogger.logInfo("Setup completed successfully. Product ID: " + productId);
    }

    // Positive Scenario: Admin should be able to delete a product
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testDeleteProduct_AdminAuthorization_Success() {
        // Ensure the user is an admin by checking the role from the setup
        String userRole = getUserRole();
        if (!"admin".equals(userRole)) {
            AuditLogger.logError("User is not authorized to delete product. Admin role is required.");
            throw new AuthorizationException("User is not authorized to delete product. Admin role is required.");
        }

        // Execute the HTTP DELETE request to delete the product and pass the JWT token
        Response response = getHttpRequestExecutor().executeRequest(HttpMethod.DELETE,
                ProductEndpoints.DELETE_PRODUCT.replace("{productId}", productId), null, getJwtToken());

        // Validate the status code (should be 200 for successful deletion)
        ApiValidator.validateStatusCode(response, 200);

        // Validate the response body (optional depending on the API's behavior)
        response.then().body("message", equalTo("Product deleted successfully"));

        // Optionally, validate the response against a JSON schema for structure
        ApiValidator.validateSchema(response, "delete_product_response_schema.json");

        // Log success
        AuditLogger.logInfo("Product deleted successfully. Product ID: " + productId);
    }

    // Negative Scenario: Customer should not be able to delete a product
    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void testDeleteProduct_UnauthorizedAccess() {
        // Simulate unauthorized access if the user is a customer
        String userRole = getUserRole();
        if ("customer".equals(userRole)) {
            // Execute the HTTP DELETE request and expect unauthorized response (403 Forbidden)
            Response response = getHttpRequestExecutor().executeRequest(HttpMethod.DELETE,
                    ProductEndpoints.DELETE_PRODUCT.replace("{productId}", productId), null, getJwtToken());

            // Validate the status code (should be 403 Forbidden)
            ApiValidator.validateStatusCode(response, 403);

            // Validate the error message indicating unauthorized access
            ApiValidator.validateErrorMessage(response, "Unauthorized: Only admin can delete products");

            // Optionally, validate the error response against a JSON schema
            ApiValidator.validateSchema(response, "unauthorized_error_response_schema.json");

            // Log unauthorized access attempt
            AuditLogger.logError("Unauthorized access attempt to delete product. User role: customer");
        }
    }

}
