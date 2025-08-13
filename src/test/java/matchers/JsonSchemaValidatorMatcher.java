package matchers;


import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.response.Response;
import org.hamcrest.Description;
import org.hamcrest.TypeSafeMatcher;

public class JsonSchemaValidatorMatcher extends TypeSafeMatcher<Response> {

    private final String jsonSchema;

    public JsonSchemaValidatorMatcher(String jsonSchema) {
        this.jsonSchema = jsonSchema;
    }

    @Override
    protected boolean matchesSafely(Response response) {
        try {
            response.then().assertThat().body(JsonSchemaValidator.matchesJsonSchemaInClasspath(jsonSchema));
            return true;
        } catch (AssertionError e) {
            return false;
        }
    }

    @Override
    public void describeTo(Description description) {
        description.appendText("Response should match JSON schema ").appendValue(jsonSchema);
    }

    @Override
    protected void describeMismatchSafely(Response response, Description description) {
        description.appendText("Response does not match the expected JSON schema.");
    }

    // Factory method to create the matcher
    public static JsonSchemaValidatorMatcher matchesJsonSchema(String jsonSchema) {
        return new JsonSchemaValidatorMatcher(jsonSchema);
    }
}

