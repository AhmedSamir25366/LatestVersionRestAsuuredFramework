package matchers;


import io.restassured.response.Response;
import org.hamcrest.Description;
import org.hamcrest.TypeSafeMatcher;

public class ResponseBodyMatcher extends TypeSafeMatcher<Response> {

    private final String expectedBody;

    public ResponseBodyMatcher(String expectedBody) {
        this.expectedBody = expectedBody;
    }

    @Override
    protected boolean matchesSafely(Response response) {
        return response.getBody().asString().equals(expectedBody);
    }

    @Override
    public void describeTo(Description description) {
        description.appendText("Expected body to be ").appendValue(expectedBody);
    }

    @Override
    protected void describeMismatchSafely(Response response, Description description) {
        description.appendText("But was ").appendValue(response.getBody().asString());
    }

    // Factory method to create the matcher
    public static ResponseBodyMatcher hasResponseBody(String expectedBody) {
        return new ResponseBodyMatcher(expectedBody);
    }
}
