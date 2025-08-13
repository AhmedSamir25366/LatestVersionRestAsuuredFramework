package matchers;


import io.restassured.response.Response;
import org.hamcrest.Description;
import org.hamcrest.TypeSafeMatcher;

public class HeaderMatcher extends TypeSafeMatcher<Response> {

    private final String headerName;
    private final String expectedValue;

    public HeaderMatcher(String headerName, String expectedValue) {
        this.headerName = headerName;
        this.expectedValue = expectedValue;
    }

    @Override
    protected boolean matchesSafely(Response response) {
        String headerValue = response.getHeader(headerName);
        return headerValue != null && headerValue.equals(expectedValue);
    }

    @Override
    public void describeTo(Description description) {
        description.appendText("Header ").appendValue(headerName)
                .appendText(" should be ").appendValue(expectedValue);
    }

    public static HeaderMatcher hasHeader(String headerName, String expectedValue) {
        return new HeaderMatcher(headerName, expectedValue);
    }
}
