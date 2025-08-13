package matchers;


import io.restassured.response.Response;
import org.hamcrest.Description;
import org.hamcrest.TypeSafeMatcher;

public class JsonPathMatcher extends TypeSafeMatcher<Response> {

    private final String jsonPath;
    private final Object expectedValue;

    public JsonPathMatcher(String jsonPath, Object expectedValue) {
        this.jsonPath = jsonPath;
        this.expectedValue = expectedValue;
    }

    @Override
    protected boolean matchesSafely(Response response) {
        return response.jsonPath().get(jsonPath).equals(expectedValue);
    }

    @Override
    public void describeTo(Description description) {
        description.appendText("JSON path ").appendValue(jsonPath)
                .appendText(" should be ").appendValue(expectedValue);
    }

    public static JsonPathMatcher hasJsonPathValue(String jsonPath, Object expectedValue) {
        return new JsonPathMatcher(jsonPath, expectedValue);
    }
}
