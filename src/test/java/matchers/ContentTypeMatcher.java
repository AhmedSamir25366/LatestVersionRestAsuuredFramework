package matchers;

import io.restassured.response.Response;
import org.hamcrest.Description;
import org.hamcrest.TypeSafeMatcher;

public class ContentTypeMatcher extends TypeSafeMatcher<Response> {

    private final String expectedContentType;

    public ContentTypeMatcher(String expectedContentType) {
        this.expectedContentType = expectedContentType;
    }

    @Override
    protected boolean matchesSafely(Response response) {
        return response.getHeader("Content-Type").contains(expectedContentType);
    }

    @Override
    public void describeTo(Description description) {
        description.appendText("Expected Content-Type to be ").appendValue(expectedContentType);
    }

    @Override
    protected void describeMismatchSafely(Response response, Description description) {
        description.appendText("But was ").appendValue(response.getHeader("Content-Type"));
    }

    // Factory method to create the matcher
    public static ContentTypeMatcher hasContentType(String expectedContentType) {
        return new ContentTypeMatcher(expectedContentType);
    }
}

