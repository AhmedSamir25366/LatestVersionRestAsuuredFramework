package matchers;


import io.restassured.response.Response;
import org.hamcrest.Description;
import org.hamcrest.TypeSafeMatcher;

public class StatusCodeMatcher extends TypeSafeMatcher<Response> {

    private final int expectedStatusCode;

    public StatusCodeMatcher(int expectedStatusCode) {
        this.expectedStatusCode = expectedStatusCode;
    }

    @Override
    protected boolean matchesSafely(Response response) {
        return response.getStatusCode() == expectedStatusCode;
    }

    @Override
    public void describeTo(Description description) {
        description.appendText("Status code should be ").appendValue(expectedStatusCode);
    }

    public static StatusCodeMatcher hasStatusCode(int expectedStatusCode) {
        return new StatusCodeMatcher(expectedStatusCode);
    }
}
