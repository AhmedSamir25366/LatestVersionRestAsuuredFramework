package matchers;


import io.restassured.response.Response;
import org.hamcrest.Description;
import org.hamcrest.TypeSafeMatcher;

public class FieldExistenceMatcher extends TypeSafeMatcher<Response> {

    private final String fieldName;

    public FieldExistenceMatcher(String fieldName) {
        this.fieldName = fieldName;
    }

    @Override
    protected boolean matchesSafely(Response response) {
        return response.jsonPath().get(fieldName) != null;
    }

    @Override
    public void describeTo(Description description) {
        description.appendText("Field ").appendValue(fieldName).appendText(" should exist in the response body");
    }

    public static FieldExistenceMatcher hasField(String fieldName) {
        return new FieldExistenceMatcher(fieldName);
    }
}
