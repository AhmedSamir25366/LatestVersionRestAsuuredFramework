package matchers;


import io.restassured.response.Response;
import org.hamcrest.Description;
import org.hamcrest.TypeSafeMatcher;

public class CustomErrorMatcher extends TypeSafeMatcher<Response> {

    private final String expectedErrorCode;
    private final String expectedErrorMessage;

    public CustomErrorMatcher(String expectedErrorCode, String expectedErrorMessage) {
        this.expectedErrorCode = expectedErrorCode;
        this.expectedErrorMessage = expectedErrorMessage;
    }

    @Override
    protected boolean matchesSafely(Response response) {
        String errorCode = response.jsonPath().getString("errorCode");
        String errorMessage = response.jsonPath().getString("errorMessage");
        return expectedErrorCode.equals(errorCode) && expectedErrorMessage.equals(errorMessage);
    }

    @Override
    public void describeTo(Description description) {
        description.appendText("Expected error code ").appendValue(expectedErrorCode).appendText(" and error message ").appendValue(expectedErrorMessage);
    }

    @Override
    protected void describeMismatchSafely(Response response, Description description) {
        String actualErrorCode = response.jsonPath().getString("errorCode");
        String actualErrorMessage = response.jsonPath().getString("errorMessage");
        description.appendText("But was errorCode ").appendValue(actualErrorCode).appendText(" and errorMessage ").appendValue(actualErrorMessage);
    }

    // Factory method to create the matcher
    public static CustomErrorMatcher hasError(String expectedErrorCode, String expectedErrorMessage) {
        return new CustomErrorMatcher(expectedErrorCode, expectedErrorMessage);
    }
}
