package validations;
import exceptions.ValidationException;
import io.restassured.response.Response;
import java.util.concurrent.TimeoutException;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;



public class ApiValidator {

    /**
     * Validates the HTTP status code.
     */
    public static void validateStatusCode(Response response, int expectedStatusCode) {
        int actual = response.statusCode();
        if (actual != expectedStatusCode) {
            throw new ValidationException("Expected status: " + expectedStatusCode + ", but got: " + actual);
        }
    }

    /**
     * Validates that the response time is below the threshold.
     */
    public static void validateResponseTime(Response response, long maxMillis) throws TimeoutException {
        long actual = response.time();
        System.out.println("Actual Response Time: " + actual + " ms");  // Log response time

        if (actual > maxMillis) {
            throw new TimeoutException("Response time " + actual + " ms exceeded max allowed " + maxMillis + " ms");
        }
    }

    /**
     * Validates the content type.
     */
    public static void validateContentType(Response response, String expectedContentType) {
        String actual = response.contentType();
        if (actual == null || !actual.contains(expectedContentType)) {
            throw new ValidationException("Expected Content-Type: " + expectedContentType + ", but got: " + actual);
        }
    }

    /**
     * Validates a specific field in the response body.
     */
    public static void validateFieldEquals(Response response, String jsonPath, Object expectedValue) {
        Object actual = response.jsonPath().get(jsonPath);
        if (!expectedValue.equals(actual)) {
            throw new ValidationException("Expected " + jsonPath + " to be " + expectedValue + ", but was " + actual);
        }
    }

    /**
     * Validates error message returned from API.
     */
    public static void validateErrorMessage(Response response, String expectedMessage) {
        String actualMessage = response.jsonPath().getString("message");
        if (actualMessage == null || !actualMessage.contains(expectedMessage)) {
            throw new ValidationException("Expected error message to contain: '" + expectedMessage + "', but got: '" + actualMessage + "'");

        }
    }

    /**
     * Validates JSON schema.
     */
    public static void validateSchema(Response response, String schemaFileName) {
        response.then().assertThat().body(matchesJsonSchemaInClasspath("schemas/" + schemaFileName));
    }

    /**
     * Validates that the response body is empty.
     */
    public static void validateEmptyResponseBody(Response response) {
        String body = response.getBody().asString();
        if (body != null && !body.trim().isEmpty()) {
            throw new ValidationException("Expected empty response body, but got: " + body);
        }
    }
}
